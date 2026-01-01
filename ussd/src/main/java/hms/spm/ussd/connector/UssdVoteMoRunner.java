/*
 *  (C) Copyright 2015 hSenid Mobile Solutions (Pvt) Limited.
 *  All Rights Reserved.
 * <p/>
 * These materials are unpublished, proprietary, confidential source code of
 * hSenid Mobile Solutions (Pvt) Limited and constitute a TRADE SECRET
 * of hSenid Mobile Solutions (Pvt) Limited.
 * <p/>
 * hSenid Mobile Solutions (Pvt) Limited retains all title to and intellectual
 * property rights in these materials.
 *
 */

package hms.spm.ussd.connector;

import hms.spm.core.service.UssdPromoService;
import hms.spm.messenger.connector.SpmMessageProcessor;
import hms.spm.orm.model.Campaign;
import hms.spm.orm.model.CampaignStatus;
import hms.spm.orm.model.MessageContext;
import hms.spm.orm.model.MoMessage;
import hms.spm.orm.model.UssdPromo;
import hms.spm.orm.model.VoteCampaign;
import hms.spm.orm.model.VoteOption;
import hms.spm.ussd.menu.UssdPage;
import hms.spm.ussd.menu.model.UssdMenuItem;
import hms.spm.ussd.menu.model.UssdScreen;
import hms.spm.ussd.menu.service.UssdScreenService;
import hms.spm.ussd.session.RequestHistory;
import hms.spm.ussd.session.UssdContext;
import hms.spm.ussd.session.UssdMoMessage;
import hms.spm.ussd.session.UssdMtMessage;
import hms.spm.ussd.util.PaginationProcessor;
import org.apache.commons.lang.StringEscapeUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UssdVoteMoRunner implements Runnable {
    private static final Logger logger = LoggerFactory.getLogger(UssdVoteMoRunner.class);

    private static final String MO_INIT_OPERATION = "mo-init";
    private static final String MO_CONT_OPERATION = "mo-cont";
    private static final String MT_CONT_OPERATION = "mt-cont";
    private static final String MT_FINAL_OPERATION = "mt-fin";

    private static final String DYNAMIC_MENU_CAMPAIGN = "Campaign";
    private static final String DYNAMIC_MENU_VOTEOPTION = "VoteOption";

    private static final String MENU_OPTION_NEXT = "91";
    private static final String MENU_OPTION_BACK = "99";
    private static final String MENU_OPTION_MAIN_MENU = "00";

    private static final String USSD_CODE_PARAM = "{ussdCode}";
    private static final String CAMPAIGN_NAME_PARAM = "{campaignName}";
    private static final String VOTE_NAME_PARAM = "{voteName}";
    private static final String ERROR_MSG_PARAM = "{errorMsg}";

    private static final int WELCOME_SCREEN_ID = 1;
    private static final int SELECT_VOTE_SCREEN_ID = 2;
    private static final int VOTE_SUCCESS_SCREEN_ID = 3;
    private static final int INIT_ERROR_SCREEN_ID = 4;
    private static final int CONT_ERROR_SCREEN_ID = 5;
    private static final int SELECTION_ERROR_SCREEN_ID = 6;

    private static final String SELECT_CAMPAIGN_SCREEN_NAME = "select_campaign";
    private static final String UNSUPPORTED_SERVICE_ERROR = "Unsupported Service, Please try again.";
    private static final String INVALID_VOTE_OPTION_ERROR = "Invalid Vote Option. Please Try Again";
    private static final String INTERNAL_PROCESSING_ERROR = "Internal error occurred";

    private UssdContext ussdContext;
    private UssdScreenService ussdScreenService;
    private UssdPromoService ussdPromoService;
    private UssdMtSender ussdMtSender;
    private RequestHistory requestHistory;
    private SpmMessageProcessor spmMessageProcessor;
    private Pattern numericCodePattern;

//    private String ussdServiceCode;

    public UssdVoteMoRunner(UssdContext ussdContext) {
        this.ussdContext = ussdContext;
    }

    public UssdVoteMoRunner(UssdContext ussdContext, UssdScreenService ussdScreenService,
            UssdPromoService ussdPromoService, UssdMtSender ussdMtSender, RequestHistory requestHistory,
            SpmMessageProcessor spmMessageProcessor, Pattern numericCodePattern) {
        this.ussdContext = ussdContext;
        this.ussdScreenService = ussdScreenService;
        this.ussdPromoService = ussdPromoService;
        this.ussdMtSender = ussdMtSender;
        this.requestHistory = requestHistory;
        this.spmMessageProcessor = spmMessageProcessor;
        this.numericCodePattern = numericCodePattern;
    }

    @Override
    public void run() {

        if (MO_INIT_OPERATION.equals(ussdContext.getMoMessage().getUssdOperation())) {
            initiateUssdFlow();
        } else {
            requestHistory.prepareContext(ussdContext);
            continueUssdFlow();
        }
    }

    private void initiateUssdFlow() {
        requestHistory.resetRequestHistory(ussdContext.getMsisdn());
        logger.debug("Initializing ussd flow for msisdn [{}]", ussdContext.getMsisdn());

        UssdScreen nextScreen = null;
        try {
            String initMessage = ussdContext.getMoMessage().getMessage();

            if (StringUtils.isBlank(initMessage) || !initMessage.endsWith("#")) {
                nextScreen = ussdScreenService.getUssdScreenById(INIT_ERROR_SCREEN_ID);
                ussdContext.setErrorMsg(UNSUPPORTED_SERVICE_ERROR);

            } else {
                List<String> commands = extractCommandsFromInitRequest(initMessage);
                String ussdServiceCode = initMessage
                        .substring(0, initMessage.indexOf(commands.get(0)) + commands.get(0).length()) + "#";
                UssdPromo ussdPromo = ussdPromoService.getActiveUssdPromoByServiceCode(ussdServiceCode);

                if (ussdPromo == null) {
                    nextScreen = ussdScreenService.getUssdScreenById(INIT_ERROR_SCREEN_ID);
                    ussdContext.setErrorMsg(UNSUPPORTED_SERVICE_ERROR);

                } else {
                    ussdContext.setUssdPromo(ussdPromo);
                    ussdContext.setSeriviceCode(ussdServiceCode);
                    nextScreen = getNextScreenForServiceCommand(commands, ussdPromo);
                }
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            nextScreen = ussdScreenService.getUssdScreenById(INIT_ERROR_SCREEN_ID);
            ussdContext.setErrorMsg("Unexpected Error occurred. Try again");
        }

        if (nextScreen == null || StringUtils.isNotEmpty(ussdContext.getErrorMsg())) {
            nextScreen = ussdScreenService.getUssdScreenById(INIT_ERROR_SCREEN_ID);
        }

        List<UssdPage> nextPageList = prepareNextScreenPages(nextScreen);
        int nextPageNo = getNextPageNo(nextScreen);
        String mtMessage = prepareMessage(nextPageList, nextPageNo, nextScreen);

        if (VOTE_SUCCESS_SCREEN_ID == nextScreen.getId()) {
            processCampaignResponse();
        }

        sendUssdMtMessage(mtMessage, nextScreen);

        if (ussdContext.getUssdPromo() != null && INIT_ERROR_SCREEN_ID != nextScreen.getId()) {
            requestHistory.addLastRequestData(ussdContext.getMsisdn(), ussdContext.getUssdPromo().getUssdServiceCode(),
                    ussdContext.getUssdPromo(), nextScreen, nextPageList, nextPageNo);
        }
    }

    private List<String> extractCommandsFromInitRequest(String initMessage) {
        Matcher m = numericCodePattern.matcher(initMessage);
        List<String> commands = new ArrayList<>();

        while (m.find()) {
            commands.add(m.group());
        }
        return commands;
    }

    private UssdScreen getNextScreenForServiceCommand(List<String> commands, UssdPromo ussdPromo) {
        UssdScreen nextScreen = null;

        Campaign selectedCampaign = null;
        VoteOption selectedVote = null;
        if (commands.size() == 1) {
            nextScreen = ussdScreenService.getUssdScreenById(WELCOME_SCREEN_ID);

        } else if (commands.size() == 2) {
            String campaignShortCut = commands.get(1);
            try {
                selectedCampaign = ussdPromo.getUssdCampaigns().get(Integer.parseInt(campaignShortCut));
            } catch (NumberFormatException e) {
                logger.error("Invalid Campaign shortcut");
            }

            if (selectedCampaign == null) {
                nextScreen = ussdScreenService.getUssdScreenById(INIT_ERROR_SCREEN_ID);
                ussdContext.setErrorMsg(INVALID_VOTE_OPTION_ERROR);

            } else {
                nextScreen = ussdScreenService.getUssdScreenById(SELECT_VOTE_SCREEN_ID);
            }

        } else if (commands.size() == 3) {
            try {
                selectedCampaign = ussdPromo.getUssdCampaigns().get(Integer.parseInt(commands.get(1)));
            } catch (NumberFormatException e) {
                logger.error("Invalid Campaign shortcut");
            }

            if (selectedCampaign == null) {
                nextScreen = ussdScreenService.getUssdScreenById(INIT_ERROR_SCREEN_ID);
                ussdContext.setErrorMsg(INVALID_VOTE_OPTION_ERROR);
            } else {
                String voteShortCut = commands.get(2);
                selectedVote = getSelectedVote(voteShortCut, selectedCampaign);

                if (selectedVote == null) {
                    nextScreen = ussdScreenService.getUssdScreenById(INIT_ERROR_SCREEN_ID);
                    ussdContext.setErrorMsg(INVALID_VOTE_OPTION_ERROR);
                } else {
                    nextScreen = ussdScreenService.getUssdScreenById(VOTE_SUCCESS_SCREEN_ID);
                }
            }

        } else {
            nextScreen = ussdScreenService.getUssdScreenById(INIT_ERROR_SCREEN_ID);
            ussdContext.setErrorMsg(UNSUPPORTED_SERVICE_ERROR);
        }

        requestHistory.addInputData(ussdContext.getMsisdn(), DYNAMIC_MENU_CAMPAIGN, selectedCampaign);
        requestHistory.addInputData(ussdContext.getMsisdn(), DYNAMIC_MENU_VOTEOPTION, selectedVote);

        return nextScreen;
    }

    private void continueUssdFlow() {
        logger.debug("Continuing ussd flow for msisdn [{}]", ussdContext.getMsisdn());

        UssdScreen nextScreen = null;
        UssdScreen lastScreen = ussdContext.getLastScreen();
        try {
            if (lastScreen == null || ussdContext.getUssdPromo() == null) {
                throw new IllegalStateException("Unexpected request state");
            }
            UssdMenuItem selectedMenuItem = getSelectedMenuItem();

            if (selectedMenuItem == null) {
                nextScreen = ussdScreenService.getUssdScreenById(SELECTION_ERROR_SCREEN_ID);
            } else {
                if (lastScreen.getDynamicMenuClass() != null) {
                    nextScreen = getNextScreeForDynamicMenu(selectedMenuItem);
                } else {
                    nextScreen = getNextScreenForFixedMenu(selectedMenuItem);
                }
            }
            if (nextScreen == null) {
                throw new IllegalStateException("No screen is selected to display");
            }

        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            nextScreen = ussdScreenService.getUssdScreenById(CONT_ERROR_SCREEN_ID);
        }

        List<UssdPage> nextPageList = prepareNextScreenPages(nextScreen);
        int nextPageNo = getNextPageNo(nextScreen);
        String mtMessage = prepareMessage(nextPageList, nextPageNo, nextScreen);

        if (VOTE_SUCCESS_SCREEN_ID == nextScreen.getId()) {
            processCampaignResponse();
        }

        sendUssdMtMessage(mtMessage, nextScreen);

        requestHistory.addLastRequestData(ussdContext.getMsisdn(), nextScreen, nextPageList, nextPageNo);
        if (!lastScreen.getName().contains("error") && VOTE_SUCCESS_SCREEN_ID != lastScreen.getId()
                && !nextScreen.equals(lastScreen) &&
                !MENU_OPTION_BACK.equals(ussdContext.getMoMessage().getMessage())) {
            requestHistory.pushToScreenStack(ussdContext.getMsisdn(), lastScreen);
        }

        if (VOTE_SUCCESS_SCREEN_ID == nextScreen.getId()) {
            requestHistory.resetScreenStack(ussdContext.getMsisdn());

        } else if (SELECT_CAMPAIGN_SCREEN_NAME.equals(nextScreen.getName())) {
            requestHistory.resetScreenStack(ussdContext.getMsisdn());
            requestHistory.resetDataMap(ussdContext.getMsisdn());
        }
    }

    private UssdScreen getNextScreenForFixedMenu(UssdMenuItem selectedMenuItem) {
        UssdScreen nextScreen = null;

        if (MENU_OPTION_BACK.equals(selectedMenuItem.getMenuId())) {
            if (selectedMenuItem.getNextScreenId() != 0) {
                nextScreen = ussdScreenService.getUssdScreenById(selectedMenuItem.getNextScreenId());
            } else {
                nextScreen = requestHistory.popScreenStack(ussdContext.getMsisdn());
            }

            if (nextScreen == null) {
                nextScreen = ussdScreenService.getUssdScreenById(WELCOME_SCREEN_ID);
            }
        } else {
            nextScreen = ussdScreenService.getUssdScreenById(selectedMenuItem.getNextScreenId());
        }

        return nextScreen;
    }

    private UssdScreen getNextScreeForDynamicMenu(UssdMenuItem selectedMenuItem) {
        UssdScreen lastScreen = ussdContext.getLastScreen();
        int lastPageNo = requestHistory.getLastPageNo(ussdContext.getMsisdn());
        UssdScreen nextScreen = null;

        if (MENU_OPTION_BACK.equals(selectedMenuItem.getMenuId())) {
            if (lastPageNo <= 1) {
                if (selectedMenuItem.getNextScreenId() != 0) {
                    nextScreen = ussdScreenService.getUssdScreenById(selectedMenuItem.getNextScreenId());
                } else {
                    nextScreen = requestHistory.popScreenStack(ussdContext.getMsisdn());
                }
            } else {
                nextScreen = lastScreen;
            }

            if (nextScreen == null) {
                nextScreen = ussdScreenService.getUssdScreenById(WELCOME_SCREEN_ID);
            }

        } else if (MENU_OPTION_NEXT.equals(selectedMenuItem.getMenuId())) {
            nextScreen = lastScreen;

        } else {
            if (DYNAMIC_MENU_CAMPAIGN.equals(lastScreen.getDynamicMenuClass())) {
                UssdPromo ussdPromo = ussdContext.getUssdPromo();
                Campaign selectedCampaign = ussdPromo.getUssdCampaigns().get(Integer.parseInt(
                        selectedMenuItem.getMenuId()));
                if (selectedCampaign != null) {
                    requestHistory.addInputData(ussdContext.getMsisdn(), DYNAMIC_MENU_CAMPAIGN, selectedCampaign);
                }

            } else if (DYNAMIC_MENU_VOTEOPTION.equals(lastScreen.getDynamicMenuClass())) {
                VoteOption selectedVoteOption = getSelectedVote(selectedMenuItem.getMenuId(),
                        (Campaign) requestHistory.getDataMap(ussdContext.getMsisdn()).get(DYNAMIC_MENU_CAMPAIGN));
                if (selectedVoteOption != null) {
                    requestHistory.addInputData(ussdContext.getMsisdn(), DYNAMIC_MENU_VOTEOPTION, selectedVoteOption);
                }
            }
            nextScreen = ussdScreenService.getUssdScreenById(lastScreen.getNextScreenId());
        }

        return nextScreen;
    }

    VoteOption getSelectedVote(String selectedOption, Campaign campaign) {
        VoteOption selectedVote = null;
        if (campaign != null && campaign instanceof VoteCampaign) {
            Set<VoteOption> voteOptions = ((VoteCampaign) campaign).getVoteOptions();
            for (VoteOption voteOption : voteOptions) {
                if (selectedOption.equals(voteOption.getVoteOption())) {
                    selectedVote = voteOption;
                    break;
                }
            }
        }

        return selectedVote;
    }

    private UssdMenuItem getSelectedMenuItem() {
        String userInput = ussdContext.getMoMessage().getMessage();
        UssdPage lastPage = requestHistory.getLastPage(ussdContext.getMsisdn());

        UssdMenuItem selectedMenuItem = null;
        if (lastPage.getMenuItems() != null) {
            List<UssdMenuItem> ussdMenuItems = lastPage.getMenuItems();
            for (UssdMenuItem ussdMenuItem : ussdMenuItems) {
                if (ussdMenuItem.getMenuId().equalsIgnoreCase(userInput.trim())) {
                    selectedMenuItem = ussdMenuItem;
                    break;
                }
            }
        }

        return selectedMenuItem;
    }

    public List<UssdPage> prepareNextScreenPages(UssdScreen nextScreen) {
        if (nextScreen.equals(ussdContext.getLastScreen())) {
            return requestHistory.getLastPages(ussdContext.getMsisdn());
        }

        List<UssdPage> pageList;
        List<UssdMenuItem> menuItems;
        if (nextScreen.getDynamicMenuClass() != null && !nextScreen.getDynamicMenuClass().isEmpty()) {
            menuItems = prepareDynamicMenuItems(nextScreen.getDynamicMenuClass());
            pageList = PaginationProcessor.paginate(nextScreen, menuItems, 180);
        } else {
            UssdPage ussdPage = new UssdPage();
            ussdPage.setMessage(nextScreen.getMessage());
            menuItems = nextScreen.getUssdMenuItems();
            ussdPage.setMenuItems(menuItems);
            pageList = new ArrayList<>(1);
            pageList.add(ussdPage);
        }
        return pageList;
    }

    private int getNextPageNo(UssdScreen nextScreen) {
        String userInput = ussdContext.getMoMessage().getMessage();
        int lastPageNo = ussdContext.getLastPageNo();
        int nextPageNo;

        if (MENU_OPTION_BACK.equals(userInput)) {
            if (lastPageNo <= 1) {
                nextPageNo = 1;
            } else {
                nextPageNo = lastPageNo - 1;
            }
        } else if (MENU_OPTION_NEXT.equals(userInput)) {
            if (nextScreen.equals(ussdContext.getLastScreen())) {
                nextPageNo = lastPageNo + 1;
            } else {
                nextPageNo = 1;
            }
        } else {
            nextPageNo = 1;
        }

        return nextPageNo;
    }

    private String prepareMessage(List<UssdPage> nextPageList, int nextPageNo, UssdScreen nextSreen) {
        if (nextPageList == null || nextPageList.isEmpty()) {
            logger.error("Page list is empty.");
            return INTERNAL_PROCESSING_ERROR;
        }
        UssdPage nextPage = nextPageList.get(nextPageNo - 1);

        StringBuilder ussdMtMessage = new StringBuilder(180);
        ussdMtMessage.append(nextPage.getMessage()).append("\n\n");
        String menuItemString = prepareMenuItemString(nextPage.getMenuItems(), nextSreen);

        return ussdMtMessage.append(menuItemString).toString();
    }

    private String prepareMenuItemString(List<UssdMenuItem> menuItems, UssdScreen nextSreen) {
        StringBuilder ussdMtMessage = new StringBuilder("");

        boolean newLineSeparatorAdded = false;
        if (!(menuItems == null || menuItems.isEmpty())) {
            Collections.sort(menuItems, UssdMenuItem.menuItemComparator);
            for (UssdMenuItem ussdMenuItem : menuItems) {
                if (!newLineSeparatorAdded && (MENU_OPTION_NEXT.equals(ussdMenuItem.getMenuId())
                        || MENU_OPTION_BACK.equals(ussdMenuItem.getMenuId())
                        || MENU_OPTION_MAIN_MENU.equals(ussdMenuItem.getMenuId()))) {
                    ussdMtMessage.append("\n");
                    newLineSeparatorAdded = true;
                }
                ussdMtMessage.append(ussdMenuItem.getMenuId())
                             .append(" -")
                             .append(ussdMenuItem.getLabel().trim())
                             .append("\n");
            }
        } else {
            if (nextSreen.getDynamicMenuClass() != null) {
                ussdMtMessage.append("No ").append(nextSreen.getDynamicMenuClass().toLowerCase()).append("s found");
            }
        }
        return ussdMtMessage.toString();
    }

    private List<UssdMenuItem> prepareDynamicMenuItems(String dynamicMenuClass) {
        List<UssdMenuItem> dynamicMenuItems = null;

        if (DYNAMIC_MENU_CAMPAIGN.equals(dynamicMenuClass)) {
            UssdPromo ussdPromo = ussdContext.getUssdPromo();

            Map<Integer, Campaign> ussdCampaigns = ussdPromo.getUssdCampaigns();
            dynamicMenuItems = prepareCampaignMenuItems(ussdCampaigns);

        } else if (DYNAMIC_MENU_VOTEOPTION.equals(dynamicMenuClass)) {
            VoteCampaign selectedCampaign = (VoteCampaign) requestHistory.getDataMap(ussdContext.getMsisdn()).get(
                    DYNAMIC_MENU_CAMPAIGN);

            Set<VoteOption> voteOptions = selectedCampaign.getVoteOptions();
            dynamicMenuItems = prepareVoteOptionMenuItems(voteOptions);
        }
        return dynamicMenuItems;
    }

    private List<UssdMenuItem> prepareCampaignMenuItems(Map<Integer, Campaign> ussdCampaigns) {
        List<UssdMenuItem> campaignMenuItems = new ArrayList<>();

        if (ussdCampaigns == null || ussdCampaigns.isEmpty()) {
            return Collections.EMPTY_LIST;
        }

        for (Map.Entry<Integer, Campaign> ussdCampaign : ussdCampaigns.entrySet()) {
            Campaign campaign = ussdCampaign.getValue();
            if (CampaignStatus.RUNNING.equals(campaign.getStatus())) {
                campaignMenuItems.add(new UssdMenuItem(ussdCampaign.getValue().getId(),
                        ussdCampaign.getKey().toString(), ussdCampaign.getValue().getName()));
            }
        }
        return campaignMenuItems;
    }

    private List<UssdMenuItem> prepareVoteOptionMenuItems(Set<VoteOption> voteOptions) {
        List<UssdMenuItem> voteIptionMenuItems = new ArrayList<>();

        if (voteOptions == null || voteOptions.isEmpty()) {
            return Collections.EMPTY_LIST;
        }

        for (VoteOption voteOption : voteOptions) {
            if (VoteOption.ENABLED.equals(voteOption.getStatus())) {
                voteIptionMenuItems.add(new UssdMenuItem(voteOption.getId(), voteOption.getVoteOption(),
                        voteOption.getDisplayValue()));
            }
        }
        return voteIptionMenuItems;
    }

    private void processCampaignResponse() {
        UssdMoMessage ussdMoMessage = ussdContext.getMoMessage();

        MoMessage internalMessage = new MoMessage(ussdMoMessage.getMessage(), ussdMoMessage.getSourceAddress(),
                ussdContext.getSeriviceCode(), ussdMoMessage.getSessionId(), ussdMoMessage.getReceivedTime());

        VoteCampaign selectedCampaign = (VoteCampaign) requestHistory.getDataMap(ussdContext.getMsisdn()).get(
                DYNAMIC_MENU_CAMPAIGN);
        VoteOption selectedVoteOption = (VoteOption) requestHistory.getDataMap(ussdContext.getMsisdn()).get(
                DYNAMIC_MENU_VOTEOPTION);

        MessageContext messageContext = new MessageContext(internalMessage, MessageContext.PROCESSING,
                MessageContext.USSD_GATEWAY);
        messageContext.setCampaign(selectedCampaign);
        messageContext.setResponseText(selectedVoteOption.getVoteOption());

        spmMessageProcessor.startCampaignProcessor(messageContext, null);
    }

    private void sendUssdMtMessage(String mtMessage, UssdScreen nextScreen) {
        UssdMoMessage ussdMoMessage = ussdContext.getMoMessage();
        String mtMessageString = formatMtMessage(mtMessage);
        UssdMtMessage ussdMtMessage;

        if (!isMtFinScreen(nextScreen)) {
            logger.debug("Sending USSD MtMessage of type [{}]", MT_CONT_OPERATION);
            ussdMtMessage = new UssdMtMessage(ussdMoMessage.getApplicationId(), null, mtMessageString,
                    ussdMoMessage.getSessionId(), MT_CONT_OPERATION, ussdMoMessage.getSourceAddress());
        } else {
            logger.debug("Sending USSD MtMessage of type [{}]", MT_FINAL_OPERATION);
            ussdMtMessage = new UssdMtMessage(ussdMoMessage.getApplicationId(), null, mtMessageString,
                    ussdMoMessage.getSessionId(), MT_FINAL_OPERATION, ussdMoMessage.getSourceAddress());
        }
        ussdMtSender.sendUssdMtMessage(ussdMtMessage);
    }

    private String formatMtMessage(String mtMessage) {
        String processedMessage;
        processedMessage = mtMessage.replace(USSD_CODE_PARAM, ussdContext.getSeriviceCode());

        if (requestHistory.getDataMap(ussdContext.getMsisdn()) != null) {
            Campaign campaign = (Campaign) requestHistory.getDataMap(ussdContext.getMsisdn()).get(
                    DYNAMIC_MENU_CAMPAIGN);
            if (campaign != null) {
                processedMessage = processedMessage.replace(CAMPAIGN_NAME_PARAM, campaign.getName());
            }
            VoteOption voteOption = (VoteOption) requestHistory.getDataMap(ussdContext.getMsisdn()).get(
                    DYNAMIC_MENU_VOTEOPTION);
            if (voteOption != null) {
                processedMessage = processedMessage.replace(VOTE_NAME_PARAM, voteOption.getDisplayValue());
            }
        }

        if (ussdContext.getErrorMsg() != null) {
            processedMessage = processedMessage.replace(ERROR_MSG_PARAM, ussdContext.getErrorMsg());
        }
        return StringEscapeUtils.unescapeJava(processedMessage);
    }

    private boolean isMtFinScreen(UssdScreen nextScreen) {
        return nextScreen.getDynamicMenuClass() == null && nextScreen.getNextScreenId() == 0 &&
                (nextScreen.getUssdMenuItems() == null || nextScreen.getUssdMenuItems().size() == 0);
    }
}
