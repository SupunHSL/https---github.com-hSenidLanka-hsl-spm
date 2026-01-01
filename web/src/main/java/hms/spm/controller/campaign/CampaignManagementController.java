package hms.spm.controller.campaign;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import hms.spm.controller.BaseController;
import hms.spm.core.service.*;
import hms.spm.orm.dto.*;
import hms.spm.orm.factory.CampaignFactory;
import hms.spm.orm.model.*;
import hms.spm.util.CommonConverterUtils;
import hms.spm.util.CommonDateTimeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;

@Controller
@RequestMapping("campaign-manager")
public class CampaignManagementController extends BaseController {

    private static final Logger logger = LoggerFactory.getLogger(CampaignManagementController.class);

    @Autowired
    protected CampaignService campaignService;

    @Autowired
    protected UserService userService;

    @Autowired
    protected CampaignResponseService campaignResponseService;

    @Autowired
    private BlackListedUserService blackListedUserService;

    @Value("${response.refresh.intervals}")
    private int refreshIntervals;

    @Value("${max.vote.options}")
    private int maxVoteOptions;

    @Value("${ussd.reserved.controller.values}")
    protected String[] ussdReservedValues;

    @Value("${display.value.max.length}")
    private int displayValueLength;

    @Value("${max.questions.per.campaign}")
    private int maxQuestionsPerCampaign;

    @Value("${max.answers.per.question}")
    private int maxAnswersPerQuestion;

    private static DateFormat df = new SimpleDateFormat("MM/d/YYYY h:mm a");

    @RequestMapping(value = "/", method = RequestMethod.GET)
    public String viewCampaigns(ModelMap modelMap) {

        try {
            User currentUser = getCurrentUser();

            logger.debug("{} is redirected to campaigns page", currentUser.getName());

            modelMap.put("campaignTypes", CampaignType.values());
            modelMap.put("currentUser", getCurrentUser());

            return "campaign/campaignManager";

        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/error/500";
        }
    }

    @RequestMapping(value = "/campaigns/get-all/json-data", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public JsonResponseDto getCampaignJsonData(@RequestParam("limit") int limit, @RequestParam("offset") int offset,
                                      @RequestParam(required = false, value = "search") String searchKey) {

        try {
            User currentUser = getCurrentUser();
            logger.debug("{} requested campaign table data.", currentUser.getName());

            List<Campaign> campaigns;
            long rowCount;
            if (isAdmin()) {
                campaigns = campaignService.getAllCampaigns(searchKey, limit, offset, null, null);
                rowCount = campaignService.getAllCampaignsCount(searchKey);
            } else {
                campaigns = campaignService.getAllCampaignsOfUser(currentUser, searchKey, limit, offset, null, null);
                rowCount = campaignService.getUserCampaignCount(currentUser, searchKey);
            }
            List<CampaignDto> campaignDtos = new ArrayList<>();
            for (Campaign campaign : campaigns) {
                campaignDtos
                        .add(new CampaignDto(campaign.getId(), campaign.getName(), campaign.getUser().getName(),
                                campaign.getShortCode().getCode(),
                                campaign.getKeyword(), campaign.getCampaignType(), campaign.getStartTime(),
                                campaign.getEndTime(),
                                campaign.getSuccessResponse(), campaign.getFailResponse(), campaign.getStatus()));
            }
            return new ObjectListWrapperDto(rowCount, campaignDtos);
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/admin/create/{type}", method = RequestMethod.GET)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    public String createCampaignByAdmin(@PathVariable("type") CampaignType campaignType, ModelMap modelMap) {

        try {
            if (!isAdmin())
                return "redirect:/error/403";

            logger.debug("Redirected admin user to {} campaign create page", campaignType);

            Campaign currentCampaign = CampaignFactory.createCampaign(campaignType);

            switch (campaignType) {
                case VOTE:
                    modelMap.put("maxVoteOptions", maxVoteOptions);
                    modelMap.put("ussdReservedValues", ussdReservedValues);
                    modelMap.put("displayValueLength", displayValueLength);
                    break;
                case QUIZ:
                    modelMap.put("winnerSelMethod", QuizCampaign.WinnerSelectionMethod.values());
                    modelMap.put("activeQuestionSetting", QuizCampaign.ActiveQuestionSetting.values());
                    break;
            }

            modelMap.put("currentCampaign", currentCampaign);
            modelMap.put("campaignType", campaignType);

            return "campaign/" + currentCampaign.getCampaignType().name().toLowerCase() + "/create" +
                    campaignType.getDisplayValue().replaceAll("\\s+", "") + "CampaignByAdmin";
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/error/500";
        }
    }

    protected String saveCampaignByAdmin(Campaign currentCampaign, String dateRange, ModelMap modelMap,
                                         RedirectAttributes redirectAttributes) {
        if (currentCampaign == null) {
            setUImessageRedirectAttributeValues(redirectAttributes, CSS_DANGER, readResourceBundle(
                    "campaign.controller.campaign.update.error"));
            return "redirect:/campaign-manager";
        }

        if (dateRange == null || dateRange.isEmpty()) {
            setUImessageRedirectAttributeValues(redirectAttributes, CSS_DANGER, readResourceBundle(
                    "campaign.controller.campaign.create.fail.running.period.null"));
            return "redirect:/campaign-manager/admin/create/" + currentCampaign.getCampaignType();
        }

        Date[] dates = extractDatesFromRange(dateRange);

        if (dates != null && dates.length == 2) {
            currentCampaign.setStartTime(dates[0]);
            currentCampaign.setEndTime(dates[1]);
        }

        try {
            campaignService.createCampaign(currentCampaign);
            setUImessageRedirectAttributeValues(redirectAttributes, CSS_SUCCESS, readResourceBundle(
                    "campaign.controller.campaign.create.success"));
        } catch (CampaignManagementException e) {
            logger.debug("Error while creating campaign {}", e.getErrorCode());
            setUImessageRedirectAttributeValues(redirectAttributes, CSS_DANGER, readResourceBundle(
                    "campaign.controller.campaign.create.fail") + readResourceBundle(
                    e.getErrorCode().getErrorMessageKey()));
            return "redirect:/campaign-manager/admin/create/" + currentCampaign.getCampaignType();
        }

        return "redirect:/campaign-manager/";
    }

    @RequestMapping(value = "/user/create/{type}", method = RequestMethod.GET)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    public String createCampaignByUser(@PathVariable("type") String type, ModelMap modelMap) {

        try {
            logger.debug("Redirected user to {} campaign create page", type);

            Campaign currentCampaign = CampaignFactory.createCampaign(CampaignType.valueOf(type));

            if (type.equals(CampaignType.VOTE.name())) {
                modelMap.put("maxVoteOptions", maxVoteOptions);
                modelMap.put("ussdReservedValues", ussdReservedValues);
                modelMap.put("displayValueLength", displayValueLength);
            } else if (type.equals(CampaignType.QUIZ.name())) {
                modelMap.put("winnerSelMethod", QuizCampaign.WinnerSelectionMethod.values());
                modelMap.put("activeQuestionSetting", QuizCampaign.ActiveQuestionSetting.values());
            }

            modelMap.put("currentCampaign", currentCampaign);

            User currentUser = getCurrentUser();

            modelMap.put("user", currentUser);
            modelMap.put("campaignType", type);
            modelMap.put("privateCodes", currentUser.getPrivateShortCodes());
            modelMap.put("sharedCodes", currentUser.getSharedShortCodes());
            modelMap.put("operation", "Create");

            return "campaign/" + currentCampaign.getCampaignType().name().toLowerCase() + "/create" +
                    CampaignType.valueOf(type).getDisplayValue().replaceAll("\\s+", "") +
                    "CampaignByUser";

        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/error/500";
        }
    }

    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    @RequestMapping(value = "/edit/{id}/{type}", method = RequestMethod.GET)
    public String editCampaign(@PathVariable("id") String id, @PathVariable("type") String type, ModelMap modelMap) {

        try {
            Campaign currentCampaign = campaignService.getCampaignById(Long.parseLong(id));

            if (currentCampaign == null || CampaignStatus.DELETED.equals(currentCampaign.getStatus())) {
                return "redirect:/404";
            }

            logger.debug("Edit campaign with id [{}]", currentCampaign.getId());

            User campaignUser = currentCampaign.getUser();

            User currentUser = getCurrentUser();

            if (!isCurrentUserAuthorizedForCampaign(campaignUser, modelMap)) {
                return "redirect:/error/403";
            }

            modelMap.put("currentCampaign", currentCampaign);
            modelMap.put("currentUser", currentUser);
            modelMap.put("user", campaignUser);
            modelMap.put("campaignType", currentCampaign.getCampaignType());
            modelMap.put("operation", "Edit");

            if (currentCampaign instanceof VoteCampaign) {
                List<VoteOption> voteOptions = new ArrayList<>(((VoteCampaign) currentCampaign).getVoteOptions());
                Collections.sort(voteOptions, VoteOption.voteOptionComparator);
                modelMap.put("voteOptions", voteOptions);
                modelMap.put("maxVoteOptions", maxVoteOptions);
                modelMap.put("ussdReservedValues", ussdReservedValues);
                modelMap.put("displayValueLength", displayValueLength);
            } else if (currentCampaign instanceof QuizCampaign) {
                modelMap.put("winnerSelMethod", QuizCampaign.WinnerSelectionMethod.values());
                modelMap.put("activeQuestionSetting", QuizCampaign.ActiveQuestionSetting.values());
            }

            List<ShortCode> activePrivateShortCodes = new ArrayList<>();
            for (ShortCode shortCode : campaignUser.getPrivateShortCodes()) {
                if (shortCode.getStatus().equals(ShortCode.ShortCodeStatus.ENABLED)) {
                    activePrivateShortCodes.add(shortCode);
                }
            }

            List<ShortCode> activeSharedShortCodes = new ArrayList<>();
            for (ShortCode shortCode : campaignUser.getSharedShortCodes()) {
                if (shortCode.getStatus().equals(ShortCode.ShortCodeStatus.ENABLED)) {
                    activeSharedShortCodes.add(shortCode);
                }
            }

            modelMap.put("privateCodes", activePrivateShortCodes);
            modelMap.put("sharedCodes", activeSharedShortCodes);

            modelMap.put("daterange",
                    prepareDateRangeString(currentCampaign.getStartTime(), currentCampaign.getEndTime()));

            return "campaign/" + currentCampaign.getCampaignType().name().toLowerCase() +
                    "/edit" + CampaignType.valueOf(type).getDisplayValue().replaceAll("\\s+", "") +
                    "Campaign";

        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/error/500";
        }
    }

    protected String saveCampaignByUser(Campaign currentCampaign, String dateRange,
                                        RedirectAttributes redirectAttributes, CampaignType campaignType) {

        if (currentCampaign == null) {
            setUImessageRedirectAttributeValues(redirectAttributes, CSS_DANGER, readResourceBundle(
                    "campaign.controller.campaign.update.error"));

            return "redirect:/campaign-manager/user/create/" + campaignType;
        }

        if (currentCampaign.getId() > 0) {
            return updateCampaign(currentCampaign, dateRange, redirectAttributes);
        } else {
            return createCampaign(currentCampaign, dateRange, redirectAttributes, campaignType);
        }
    }


    protected String createCampaign(Campaign currentCampaign, String dateRange, RedirectAttributes redirectAttributes,
                                    CampaignType campaignType) {

        String errorPrefix = "";
        try {
            errorPrefix = readResourceBundle("campaign.controller.campaign.create.fail") + " ";

            if (dateRange == null || dateRange.isEmpty()) {
                setUImessageRedirectAttributeValues(redirectAttributes, CSS_DANGER, readResourceBundle(
                        "campaign.controller.campaign.create.fail.running.period.null"));
                return "redirect:/campaign-manager/user/create/" + campaignType;
            }

            Date[] dates = extractDatesFromRange(dateRange);

            if (dates != null && dates.length == 2) {
                currentCampaign.setStartTime(dates[0]);
                currentCampaign.setEndTime(dates[1]);
            }

            long id = campaignService.createCampaign(currentCampaign);
            setUImessageRedirectAttributeValues(redirectAttributes, CSS_SUCCESS, readResourceBundle(
                    "campaign.controller.campaign.create.success"));
            logger.info("Created new campaign with id [{}]", id);

        } catch (CampaignManagementException e) {
            logger.info("Error while creating campaign: {}", e.getErrorCode());
            setUImessageRedirectAttributeValues(redirectAttributes, CSS_DANGER, errorPrefix + " " + readResourceBundle(
                    e.getErrorCode().getErrorMessageKey()));
            return "redirect:/campaign-manager/user/create/" + campaignType;
        }

        return "redirect:/campaign-manager/";
    }

    protected String updateCampaign(Campaign currentCampaign, String dateRange, RedirectAttributes redirectAttributes) {

        String errorPrefix = "";
        try {
            errorPrefix = readResourceBundle("campaign.controller.campaign.update.fail");

            if (dateRange == null || dateRange.isEmpty()) {
                setUImessageRedirectAttributeValues(redirectAttributes, CSS_DANGER, readResourceBundle(
                        "campaign.controller.campaign.create.fail.running.period.null"));
                return "redirect:/campaign-manager/edit/" + currentCampaign.getId() + "/" + currentCampaign
                        .getCampaignType().name();
            }

            Date[] dates = extractDatesFromRange(dateRange);

            if (dates != null && dates.length == 2) {
                currentCampaign.setStartTime(dates[0]);
                currentCampaign.setEndTime(dates[1]);
            }

            campaignService.updateCampaign(currentCampaign);
            setUImessageRedirectAttributeValues(redirectAttributes, CSS_SUCCESS, readResourceBundle(
                    "campaign.controller.campaign.update.success"));
            logger.info("Campaing with id [{}] updated successfully", currentCampaign.getId());

        } catch (CampaignManagementException e) {
            logger.info("Error while updating campaign: {}", e.getErrorCode());
            setUImessageRedirectAttributeValues(redirectAttributes, CSS_DANGER, errorPrefix + " " + readResourceBundle(
                    e.getErrorCode().getErrorMessageKey()));
            return "redirect:/campaign-manager/edit/" + currentCampaign.getId() + "/" + currentCampaign
                    .getCampaignType().name();
        }
        return "redirect:/campaign-manager/";
    }


    @RequestMapping(value = "/start/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    @ResponseBody
    public JsonResponseDto startCampaign(@PathVariable("id") String id) {

        try {
            Campaign selectedCampaign = campaignService.getCampaignById(Long.parseLong(id));
            User campaignUser = selectedCampaign.getUser();

            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            ResponseEntityDto responseEntityDto;

            try {
                CampaignStatus updatedStatus = campaignService.startCampaign(Long.parseLong(id));
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS, readResourceBundle(CampaignStatus.RUNNING.equals(updatedStatus) ? "campaign.controller.campaign.start.success" : "campaign.controller.campaign.scheduled.success"));
                logger.info("Campaign with id [{}] changed in to [{}] state", id, updatedStatus);

            } catch (CampaignManagementException e) {
                logger.info("Error while starting the campaign: {}", e.getErrorCode());
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.ERROR, readResourceBundle("campaign.controller.campaign.start.fail") + " " + readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }

            return responseEntityDto;

        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/pause/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    @ResponseBody
    public JsonResponseDto pauseCampaign(@PathVariable("id") long id) {

        try {
            Campaign selectedCampaign = campaignService.getCampaignById(id);
            User campaignUser = selectedCampaign.getUser();

            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            ResponseEntityDto responseEntityDto;

            try {
                campaignService.pauseCampaign(id);
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS, readResourceBundle("campaign.controller.campaign.pause.success"));
                logger.info("Paused the campaign with id [{}]", id);

            } catch (CampaignManagementException e) {
                logger.info("Error while pausing the campaign {}", e.getErrorCode());
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.ERROR, readResourceBundle("campaign.controller.campaign.pause.fail") + " " + readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }

            return responseEntityDto;

        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/stop/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    @ResponseBody
    public JsonResponseDto stopCampaign(@PathVariable("id") long id) {

        try {
            Campaign selectedCampaign = campaignService.getCampaignById(id);
            User campaignUser = selectedCampaign.getUser();

            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            ResponseEntityDto responseEntityDto;

            try {
                campaignService.stopCampaign(id);
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS, readResourceBundle("campaign.controller.campaign.stop.success"));
                logger.info("Stopped the campaign with id[{}]", id);

            } catch (CampaignManagementException e) {
                logger.info("Error while stopping campaign: {}", e.getErrorCode());
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.ERROR, readResourceBundle("campaign.controller.campaign.stop.fail") + " " + readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }

            return responseEntityDto;

        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/remove/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    @ResponseBody
    public JsonResponseDto removeCampaign(@PathVariable("id") String id) {

        try {
            Campaign selectedCampaign = campaignService.getCampaignById(Long.parseLong(id));
            User campaignUser = selectedCampaign.getUser();

            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            ResponseEntityDto responseEntityDto;

            try {
                campaignService.removeCampaign(Long.parseLong(id));
                logger.info("Removed campaign with id [{}]", id);
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS, readResourceBundle("campaign.controller.campaign.remove.success"));
            } catch (CampaignManagementException e) {
                logger.info("Error while removing campaign {}", e.getErrorCode());
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.ERROR, readResourceBundle("campaign.controller.campaign.remove.fail") + " " + readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }
            return responseEntityDto;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/details/{id}", method = RequestMethod.GET)
    public String viewCampaignDetails(@PathVariable("id") String id, ModelMap modelMap) {

        try {
            Campaign selectedCampaign = campaignService.getCampaignById(Long.parseLong(id));

            if (selectedCampaign == null || CampaignStatus.DELETED.equals(selectedCampaign.getStatus())) {
                return "redirect:/404";
            }

            User campaignUser = selectedCampaign.getUser();

            if (!isCurrentUserAuthorizedForCampaign(campaignUser, modelMap)) {
                return "error";
            }

            long responseCount = campaignResponseService.getResponseCountForCampaign(selectedCampaign, null, false, null, null, true, null);

            modelMap.put("selectedCampaign", selectedCampaign);

            modelMap.put("responseCount", responseCount);

            modelMap.put("refreshIntervals", refreshIntervals);

            if (selectedCampaign instanceof VoteCampaign) {
                List<VoteOption> voteOptions = new ArrayList<>(((VoteCampaign) selectedCampaign).getVoteOptions());
                Collections.sort(voteOptions, VoteOption.voteOptionComparator);
                modelMap.put("voteOptions", voteOptions);
            }
            if (selectedCampaign instanceof QuizCampaign) {
                modelMap.put("questionType", Question.QuestionType.values());
                modelMap.put("maxAnswersPerQuestion", maxAnswersPerQuestion);
                modelMap.put("campaignStartTime", selectedCampaign.getStartTime().getTime());
                modelMap.put("campaignEndTime", selectedCampaign.getEndTime().getTime());
                modelMap.put("totalResponses", campaignResponseService
                        .getResponseCountForCampaign(selectedCampaign, null, null, null, null, null, null));
                modelMap.put("totalCorrectResponses", campaignResponseService
                        .getResponseCountForCampaign(selectedCampaign, null, null, null, null, null, true));
            }

            logger.debug("Redirecting to campaign responses page for campaign with id [{}]", id);
            return "campaign/" + selectedCampaign.getCampaignType().name().toLowerCase() + "/view" +
                    selectedCampaign.getCampaignType().getDisplayValue().replaceAll("\\s+", "") +
                    "CampaignDetails";


        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/error/500";
        }
    }

    @RequestMapping(value = "/responses/json-data/{id}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public JsonResponseDto getCampaignResponsesJsonData(@PathVariable("id") String id, @RequestParam("limit") int limit,
                                               @RequestParam("offset") int offset,
                                               @RequestParam(required = false, value = "search") String searchKey) {

        try {
            Campaign selectedCampaign = campaignService.getCampaignById(Long.parseLong(id));

            User campaignUser = selectedCampaign.getUser();

            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            List<CampaignResponse> campaignResponses =
                    campaignResponseService
                            .getResponsesOfCampaign(selectedCampaign, false, null, null, searchKey, limit, offset, null,
                                    null, true, true);

            List<CampaignResponseDto> campaignResponseDtos = new ArrayList<>();

            for (CampaignResponse campaignResponse : campaignResponses) {
                CampaignResponseDto campaignResponseDto = new CampaignResponseDto(campaignResponse.getId(),
                        campaignResponse.getPhoneNumber(), campaignResponse.getResponse(),
                        campaignResponse.getReceivedTime(), campaignResponse.getStatus(),
                       selectedCampaign.getId(), campaignResponse.getCorelationId(),
                        selectedCampaign instanceof FeedBackCampaign && ((FeedBackCampaignResponse) campaignResponse)
                                .isSelected());
                campaignResponseDtos.add(campaignResponseDto);
            }

            return new ObjectListWrapperDto(campaignResponseService.getResponseCountForCampaign(selectedCampaign, searchKey, false, null, null, true, true),
                    campaignResponseDtos);

        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/remove/{campaignId}/{responseId}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    @ResponseBody
    public JsonResponseDto removeCampaignResponse(@PathVariable("campaignId") String campaignId,
                                         @PathVariable("responseId") String responseId) {

        try {
            Campaign selectedCampaign = campaignService.getCampaignById(Long.parseLong(campaignId));
            User campaignUser = selectedCampaign.getUser();

            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            campaignResponseService.remove(Long.parseLong(responseId));
            logger.info("Removed Campaign Response with id [{}] of campaign with id [{}]", responseId, campaignId);

            return new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS,
                    readResourceBundle("campaign.controller.campaign.response.remove.success"));

        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/search", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public JsonResponseDto searchCampaignResponsesWithDateRange(@RequestParam("id") String campaignId,
                                                       @RequestParam("daterange") String dateRange,
                                                       @RequestParam("limit") int limit,
                                                       @RequestParam("offset") int offset,
                                                       @RequestParam(required = false, value = "search")
                                                       String searchKey) {

        try {
            logger.debug("Searching campaign responses");
            Campaign campaign = campaignService.getCampaignById(Long.parseLong(campaignId));

            User campaignUser = campaign.getUser();

            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            if (dateRange == null || dateRange.isEmpty()) {
                logger.debug("Search date range is not specified");
                return new JsonResponseDto.ErrorResponseDto("campaign.controller.campaign.response.search.fail.invalid.date.range");
            }

            Date[] dates = extractDatesFromRange(dateRange);

            List<CampaignResponse> campaignResponses;
            try {
                campaignResponses = campaignResponseService
                        .getResponsesOfCampaign(campaign, false, dates[0], dates[1], searchKey, limit, offset,
                                null,
                                null, true, true);
            } catch (CampaignManagementException e) {
                return new JsonResponseDto.ErrorResponseDto(
                        readResourceBundle("campaign.controller.campaign.response.search.fail") + " " +
                        readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }

            List<CampaignResponseDto> campaignResponseDtos = new ArrayList<>();
            for (CampaignResponse campaignResponse : campaignResponses) {
                CampaignResponseDto campaignResponseDto = new CampaignResponseDto(campaignResponse.getId(),
                        campaignResponse.getPhoneNumber(), campaignResponse.getResponse(),
                        campaignResponse.getReceivedTime(), campaignResponse.getStatus(),
                        1, campaignResponse.getCorelationId(),
                        campaign instanceof FeedBackCampaign && ((FeedBackCampaignResponse) campaignResponse)
                                .isSelected());
                campaignResponseDtos.add(campaignResponseDto);
            }

            return new ObjectListWrapperDto(campaignResponseService
                    .getResponseCountForCampaign(campaign, searchKey, false, dates[0], dates[1], true, true), campaignResponseDtos);

        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/check-shortcode-keyword", method = RequestMethod.GET)
    @ResponseBody
    public String checkShortCodeKeyword(@RequestParam("shortCode") String shortCode,
                                        @RequestParam("keyword") String keyword, @RequestParam("campId") Long campId) {
        try {
            Campaign campaign = campaignService.getCampaignByKeywordAndShortCode(keyword, shortCode);
            if (campaign == null || (campId != null && campaign.getId() == campId)) {
                return "AVAILABLE";
            } else {
                return "NOT_AVAILABLE";
            }
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return ERROR_SERVER_PROCESS_FAILURE;
        }
    }

    @RequestMapping(value = "/blacklist/get-all/json-data/{campaignId}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public JsonResponseDto getBlacklistJsonData(@PathVariable("campaignId") long campaignId,
                                       @RequestParam(required = false, value = "search") String search,
                                       @RequestParam("limit") int limit, @RequestParam("offset") int offset) {
        try {
            Campaign campaign = campaignService.getCampaignById(campaignId);
            User campaignUser = campaign.getUser();
            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            List<BlackListedUser> blackListedUsers = blackListedUserService.getBlackList(campaign, search, limit, offset);
            List<BlackListedUserDto> blackListedUserDtos = new ArrayList<>();
            for (BlackListedUser blackListedUser : blackListedUsers) {
                blackListedUserDtos.add(new BlackListedUserDto(blackListedUser.getId(), blackListedUser.getMsisdn(),
                        blackListedUser.getRemarks()));
            }
            return new ObjectListWrapperDto(blackListedUserService.getBlackListCount(campaign, search), blackListedUserDtos);
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/blacklist/create", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    @ResponseBody
    public JsonResponseDto createBlacklistedUser(@ModelAttribute BlackListedUser blackListedUser) {
        try {
            Campaign campaign = blackListedUser.getCampaign();
            User campaignUser = campaign.getUser();
            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            try {
                blackListedUserService.saveBlacklistedUser(blackListedUser);
                return new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS, readResourceBundle(
                        "campaign.controller.blacklist.create.success"));
            } catch (CampaignManagementException e) {
                return new ResponseEntityDto(ResponseEntityDto.Status.ERROR,
                        readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/blacklist/update", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    @ResponseBody
    public JsonResponseDto updateBlacklistedUser(@RequestParam("campaign") Campaign campaign, @RequestParam("id") long id,
                                        @RequestParam("msisdn") String msisdn, @RequestParam("remarks") String remarks) {
        try {
            User campaignUser = campaign.getUser();
            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            try {
                blackListedUserService.updateBlacklistedUser(campaign, id, msisdn, remarks);
                return new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS,
                        readResourceBundle("campaign.controller.blacklist.update.success"));
            } catch (CampaignManagementException e) {
                return new ResponseEntityDto(ResponseEntityDto.Status.ERROR,
                        readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/blacklist/delete/{id}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    @ResponseBody
    public JsonResponseDto deletedBlacklistedUser(@PathVariable long id) {
        try {
            BlackListedUser blackListedUser = blackListedUserService.getBlacklistedUserById(id);
            User campaignUser = blackListedUser.getCampaign().getUser();
            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            try {
                blackListedUserService.deleteBlacklistedUser(blackListedUser);
                return new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS, readResourceBundle(
                        "campaign.controller.blacklist.delete.success"));
            } catch (CampaignManagementException e) {
                return new ResponseEntityDto(ResponseEntityDto.Status.ERROR,
                        readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/daily-responses/{id}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    @ResponseBody
    public List<TotalResponseDailyCountDto.SerializableDTO> getDailyResponses(@PathVariable long id) {
        try {
            Campaign campaign = campaignService.getCampaignById(id);

            if (!isAuthorizedUser(campaign.getUser()))
                return Collections.emptyList();

            int noOfDaysInGraph = 7;

            Calendar calendar = Calendar.getInstance();
            calendar = CommonDateTimeUtils.goToStartOfTheDay(calendar);
            Date today = calendar.getTime();
            calendar.add(Calendar.DATE, -1 * noOfDaysInGraph);
            Date weekAgo = calendar.getTime();

            List<TotalResponseDailyCountDto> responseCounts = campaignResponseService.getDailyResponseCount(weekAgo, today, campaign);

            List<TotalResponseDailyCountDto.SerializableDTO> serializableList = new ArrayList<>(noOfDaysInGraph);

            for (int i = 0; i < noOfDaysInGraph; i++) {
                Date date = calendar.getTime();
                TotalResponseDailyCountDto.SerializableDTO dtoForDateIndex = null;
                for (TotalResponseDailyCountDto countDto: responseCounts) {
                    if (countDto.getDate().equals(date)) {
                        dtoForDateIndex = new TotalResponseDailyCountDto.SerializableDTO(CommonConverterUtils.dateToMonthString(date), countDto.getCount());
                        break;
                    }
                }
                if (dtoForDateIndex == null) {
                    dtoForDateIndex = new TotalResponseDailyCountDto.SerializableDTO(CommonConverterUtils.dateToMonthString(date), 0);
                }
                serializableList.add(dtoForDateIndex);
                calendar.add(Calendar.DATE, 1);
            }

            return serializableList;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return Collections.emptyList();
        }
    }

    /**
     * Populates system users when the crete campaign page is loaded.
     * Called through a java script function.
     *
     * @return Set of users mapped with id and name.
     */
    @RequestMapping(value = "/users", method = RequestMethod.GET)
    public
    @ResponseBody
    Set<Map<String, String>> getUsers() {

        try {

            Set<Map<String, String>> usersMap = new HashSet<>();

            if (isAdmin()) {

                List<User> userList = userService.getAllNonAdminUsers();

                for (User user : userList) {
                    Map<String, String> userDetails = new HashMap<>();
                    userDetails.put("id", Long.toString(user.getId()));
                    userDetails.put("name", user.getName());
                    usersMap.add(userDetails);
                }

            } else {
                Map<String, String> userDetails = new HashMap<>();
                userDetails.put("id", Long.toString(getCurrentUserID()));
                userDetails.put("name", getCurrentUserName());
                usersMap.add(userDetails);
            }

            logger.debug("Return system users for campaign");

            return usersMap;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return Collections.emptySet();
        }
    }

    /**
     * Populates short codes of the selected user when user is selected in create campaign page.
     * Called through a java script function
     *
     * @param ownerId owner of the campaign
     * @return Set of short-codes
     */
    @RequestMapping(value = "/short-codes", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public
    @ResponseBody
    Map<String, Set<String>> getShortCodesForUser(@RequestParam(value = "ownerId", required = true) long ownerId) {

        try {
            User user = userService.getUserById(ownerId, false);

            Set<String> privateShortCodeSet = new HashSet<>();

            for (ShortCode shortCode : user.getPrivateShortCodes()) {
                if (ShortCode.ShortCodeStatus.ENABLED.equals(shortCode.getStatus())) {
                    privateShortCodeSet.add(shortCode.getCode());
                }
            }

            Set<String> sharedShortCodeSet = new HashSet<>();

            for (ShortCode shortCode : user.getSharedShortCodes()) {
                if (ShortCode.ShortCodeStatus.ENABLED.equals(shortCode.getStatus())) {
                    sharedShortCodeSet.add(shortCode.getCode());
                }
            }

            Map<String, Set<String>> shortCodeMap = new HashMap<>();

            shortCodeMap.put("private", privateShortCodeSet);
            shortCodeMap.put("shared", sharedShortCodeSet);

            logger.debug("Return short codes for selected user");

            return shortCodeMap;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return Collections.EMPTY_MAP;
        }
    }

    protected String changeDateFormat(Date date) {
        return date == null ? null : df.format(date);
    }

    /**
     * @param modelMap can set null if model map not presents
     */
    private boolean isCurrentUserAuthorizedForCampaign(User campaignUser, ModelMap modelMap) {

        if (getCurrentUserID() != campaignUser.getId() && !isAdmin()) {

            if (modelMap != null) {
                setModelMapParametersForErrorCodes(modelMap, ERROR_403);
            }
            logger.debug("user with id [{}] is not authorized to edit campaign", getCurrentUserID());
            return false;
        }
        return true;
    }

}
