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

package hms.spm.messenger.connector;

import hms.spm.core.service.CampaignService;
import hms.spm.core.service.MoMessageService;
import hms.spm.core.service.MtMessageService;
import hms.spm.messenger.executor.CampaignExecutor;
import hms.spm.messenger.executor.MtSender;
import hms.spm.orm.model.*;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.List;
import java.util.Map;

public class CampaignRunner implements Runnable {
    private MessageContext messageContext;
    private CampaignService campaignService;
    private MoMessageService moMessageService;
    private MtMessageService mtMessageService;
    private Map<CampaignType, CampaignExecutor> campaignExecutors;
    private Connector connector;
    private ThreadPoolTaskExecutor mtTaskexcecutor;

    public CampaignRunner(MessageContext messageContext, CampaignService campaignService,
                          MoMessageService moMessageService, MtMessageService mtMessageService,
                          Map<CampaignType, CampaignExecutor> campaignExecutors,
                          Connector connector, ThreadPoolTaskExecutor mtTaskExcecutor) {
        this.messageContext = messageContext;
        this.campaignService = campaignService;
        this.moMessageService = moMessageService;
        this.mtMessageService = mtMessageService;
        this.campaignExecutors = campaignExecutors;
        this.connector = connector;
        this.mtTaskexcecutor = mtTaskExcecutor;
    }

    private static final Logger logger = LoggerFactory.getLogger(CampaignRunner.class);

    public void run() {
        logger.debug("Starting to process MoMessage");

        if (MessageContext.SMS_GATEWAY.equals(messageContext.getGatewayType())) {
            processMoMessage(messageContext);
        }

        if (MessageContext.ERROR.equals(messageContext.getStatus())) {
            logger.info("Error while processing MoMessage, Stopping MO-Runner....");
            saveMoMessage(messageContext.getMoMessage());
            return;
        }

        if (messageContext.getCampaign() == null) {
            logger.info("Error while processing MoMessage, no fitting campaign found, Stopping MO-Runner....");
            saveMoMessage(messageContext.getMoMessage());
            return;
        }

        validateForBlacklistedUsers(messageContext);

        if (MessageContext.ERROR.equals(messageContext.getStatus())) {
            logger.info("Blocked user [{}] for [{}] campaign....", messageContext.getMoMessage().getSender(),
                    messageContext.getCampaign().getName());
            saveMoMessage(messageContext.getMoMessage());
            return;
        }

        blockInvalidMSISDNs(messageContext);

        if (MessageContext.ERROR.equals(messageContext.getStatus())) {
            logger.info("Invalid MSISDN [{}] for [{}] campaign....", messageContext.getMoMessage().getSender(),
                    messageContext.getCampaign().getName());
            saveMoMessage(messageContext.getMoMessage());
            return;
        }

        if (MessageContext.PROCESSING.equals(messageContext.getStatus())) {
            CampaignExecutor campaignExecutor = campaignExecutors.get(
                    messageContext.getCampaign().getCampaignType());
            campaignExecutor.execute(messageContext);
        }

        saveMoMessage(messageContext.getMoMessage());

        if (MessageContext.ERROR.equals(messageContext.getStatus())) {
            logger.info("Error while executing Campaign, Stopping  Stopping MO-Runner....");
            return;
        }

        if (MessageContext.PROCESSING.equals(messageContext.getStatus())) {
            sendMtMessages(messageContext);
        }

        if (MessageContext.PROCESSED.equals(messageContext.getStatus())) {
            logger.info("Successfully finished processing the MoMessage with id [{}]",
                    messageContext.getMoMessage().getId());
        }

    }

    private void sendMtMessages(MessageContext messageContext) {
        List<MtMessage> mtMessages = messageContext.getMtMessageList();

        if (mtMessages == null || mtMessages.isEmpty()) {
            logger.info("No reply MtMessages are found to send for MoMessage with id [{}]",
                    messageContext.getMoMessage().getId());
            return;
        }

        for (MtMessage mtMessage : mtMessages) {
            logger.info("Processing MtMessage [{}]", mtMessage);

            MtSender mtSender = new MtSender(connector, mtMessage, mtMessageService);
            mtTaskexcecutor.execute(mtSender);
            logger.info("MtMessage queued for forwarding");
        }

        messageContext.setStatus(MessageContext.PROCESSED);
    }

    private void processMoMessage(MessageContext messageContext) {
        messageContext.setStatus(MessageContext.PROCESSING);

        MoMessage moMessage = messageContext.getMoMessage();
        Campaign campaign = findFittingCampaign(moMessage);

        messageContext.setCampaign(campaign);

        validateCampaign(messageContext);

        if (MessageContext.ERROR.equals(messageContext.getStatus())) {
            return;
        }

        extractCampaignResponse(messageContext);
    }

    private Campaign findFittingCampaign(MoMessage moMessage) {

        String[] splitMessage = moMessage.getMessage().trim().split(" ");
        Campaign campaign = null;

        if (splitMessage.length == 1 && !splitMessage[0].trim().isEmpty()) {
            campaign = campaignService.getCampaignByKeywordAndShortCode(null, moMessage.getReceiver());

        } else if (splitMessage.length > 1) {
            campaign = campaignService.getCampaignByKeywordAndShortCode(splitMessage[0].trim(),
                    messageContext.getMoMessage().getReceiver());

            if (campaign == null) {
                campaign = campaignService.getCampaignByKeywordAndShortCode(null, moMessage.getReceiver());
            }
        }

        return campaign;
    }

    private void validateCampaign(MessageContext messageContext) {
        MoMessage moMessage = messageContext.getMoMessage();
        Campaign campaign = messageContext.getCampaign();

        if (campaign == null) {
            messageContext.setStatus(MessageContext.ERROR);
            moMessage.setStatus(MoMessage.INVALID);

            logger.info("Invalid keyword, Couldn't find a relevant campaign");
            return;
        }

        if (!CampaignStatus.RUNNING.equals(campaign.getStatus())) {
            moMessage.setStatus(MoMessage.INVALID);
            messageContext.setStatus(MessageContext.ERROR);
            logger.info("Invalid campaign status [{}], must be in [RUNNING] state", campaign.getStatus().name());
            return;
        }

        if (!ShortCode.ShortCodeStatus.ENABLED.equals(campaign.getShortCode().getStatus())) {
            moMessage.setStatus(MoMessage.INVALID);
            messageContext.setStatus(MessageContext.ERROR);
            logger.info("Invalid short code status [{}], must be in [ENABLED] state",
                    campaign.getShortCode().getStatus());
        }
    }

    private void extractCampaignResponse(MessageContext messageContext) {
        logger.debug("Extracting campaign response");
        MoMessage moMessage = messageContext.getMoMessage();
        Campaign campaign = messageContext.getCampaign();

        String responseText;

        if (campaign.getKeyword() == null) {
            responseText = moMessage.getMessage().trim();

        } else {
            String keyAndResponse[] = moMessage.getMessage().trim().split(" ", 2);

            if (campaign.getKeyword().equalsIgnoreCase(keyAndResponse[0])) {
                responseText = keyAndResponse[1].trim();
            } else {
                logger.error("Invalid campaign, keyword not matching");
                messageContext.setStatus(MessageContext.ERROR);
                moMessage.setStatus(MoMessage.INVALID);
                long id = moMessageService.saveMoMessage(moMessage);
                logger.debug("MoMessage with id [{}] is saved", id);
                return;
            }
        }

        messageContext.setResponseText(responseText);
        logger.debug("Campaign response saved");
    }

    private void validateForBlacklistedUsers(MessageContext messageContext) {
        Campaign campaign = messageContext.getCampaign();
        if (MessageContext.SMS_GATEWAY.equals(messageContext.getGatewayType()) && campaign.isValidateForBlocked()) {
            Map<String, BlackListedUser> blackListedUsers = messageContext.getCampaign().getBlackListedUserMap();
            if (blackListedUsers.containsKey(messageContext.getMoMessage().getSender().trim())) {
                messageContext.setStatus(MessageContext.ERROR);
                messageContext.getMoMessage().setStatus(MoMessage.BLOCKED_USER);
            }
        }
    }

    /**
     * MSISDN = CC + NPA + SN
     * CC = Country Code
     * NDC = National Destination Code
     * SN = Subscriber Number
     * maximum length of an MSISDN (ITU-T recommendation E.164) - 15 digits
     *
     * This method validates MSISDN against international MSISDN standard if enabled for the campaign.
     * Purpose is to block non mobile originated messages
     */
    private void blockInvalidMSISDNs(MessageContext messageContext) {
        Campaign campaign = messageContext.getCampaign();
        if (campaign.isBlockInvalidMSINDNs()) {
            String sender = messageContext.getMoMessage().getSender();
            if (sender.length() < 8 || sender.length() > 15) {
                messageContext.setStatus(MessageContext.ERROR);
                messageContext.getMoMessage().setStatus(MoMessage.INVALID_MSISDN);
            } else {
                String senderSN = sender.substring(sender.length() - 8, sender.length() - 1);
                if (!StringUtils.isNumeric(senderSN)) {
                    messageContext.setStatus(MessageContext.ERROR);
                    messageContext.getMoMessage().setStatus(MoMessage.INVALID_MSISDN);
                }
            }
        }
    }

    private void saveMoMessage (MoMessage moMessage) {
        long id = moMessageService.saveMoMessage(moMessage);
        logger.debug("MoMessage with id [{}] is saved", id);
    }
}
