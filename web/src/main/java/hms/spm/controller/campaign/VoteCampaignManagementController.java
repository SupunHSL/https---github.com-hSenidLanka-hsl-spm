/*
 * (C) Copyright 2016 hSenid Mobile Solutions (Pvt) Limited.
 * All Rights Reserved.
 * <p/>
 * These materials are unpublished, proprietary, confidential source code of
 * hSenid Mobile Solutions (Pvt) Limited and constitute a TRADE SECRET
 * of hSenid Mobile Solutions (Pvt) Limited.
 * <p/>
 * hSenid Mobile Solutions (Pvt) Limited retains all title to and intellectual
 * property rights in these materials.
 *
 * @Author Yasitha Thilakaratne
 * @Since 10/14/16 5:13 PM
 */

package hms.spm.controller.campaign;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import hms.spm.core.service.CampaignManagementException;
import hms.spm.core.service.error.handling.ErrorCode;
import hms.spm.orm.dto.*;
import hms.spm.orm.model.*;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

@Controller
@RequestMapping("campaign-manager/vote-campaign")
public class VoteCampaignManagementController extends CampaignManagementController {

    private static final Logger logger = LoggerFactory.getLogger(VoteCampaignManagementController.class);

    @RequestMapping(value = "/admin/save", method = RequestMethod.POST)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    public String createCampaignByAdmin(@ModelAttribute VoteCampaign currentCampaign,
                                        @RequestParam Map<String, String> request,
                                        @RequestParam("daterange") String dateRange,
                                        ModelMap modelMap,
                                        RedirectAttributes redirectAttributes) {
        try {
            if (!isAdmin()) {
                return "redirect:/403";
            }

            try {
                Set<VoteOption> voteOptions = extractVoteOptions(request, currentCampaign);
                currentCampaign.setVoteOptions(voteOptions);
            } catch (CampaignManagementException e) {
                logger.info("Error while creating campaign: {}", e.getErrorCode());
                setUImessageRedirectAttributeValues(redirectAttributes, CSS_DANGER,
                        readResourceBundle("campaign.controller.campaign.create.fail") + " " + readResourceBundle(
                                e.getErrorCode().getErrorMessageKey()));
                return "redirect:/campaign-manager/user/create/" + CampaignType.VOTE;
            }

            return saveCampaignByAdmin(currentCampaign, dateRange, modelMap, redirectAttributes);

        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/error/500";
        }
    }

    @RequestMapping(value = "/user/save", method = RequestMethod.POST)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    public String createCampaignByUser(@ModelAttribute("currentCampaign") VoteCampaign currentCampaign,
                                       @RequestParam("daterange") String dateRange,
                                       @RequestParam Map<String, String> request,
                                       RedirectAttributes redirectAttributes) {
        try {
            try {
                Set<VoteOption> voteOptions = extractVoteOptions(request, currentCampaign);
                currentCampaign.setVoteOptions(voteOptions);
            } catch (CampaignManagementException e) {
                logger.info("Error while creating campaign: {}", e.getErrorCode());
                if (currentCampaign.getId() > 0) {
                    setUImessageRedirectAttributeValues(redirectAttributes, CSS_DANGER,
                            readResourceBundle("campaign.controller.campaign.update.fail") + " " +
                                    readResourceBundle(e.getErrorCode().getErrorMessageKey()));
                    return "redirect:/campaign-manager/edit/" + currentCampaign.getId() + "/" + CampaignType.VOTE;
                } else {
                    setUImessageRedirectAttributeValues(redirectAttributes, CSS_DANGER,
                            readResourceBundle("campaign.controller.campaign.create.fail") + " " +
                                    readResourceBundle(e.getErrorCode().getErrorMessageKey()));
                    return "redirect:/campaign-manager/user/create/" + CampaignType.VOTE;
                }
            }

            return saveCampaignByUser(currentCampaign, dateRange, redirectAttributes, CampaignType.VOTE);

        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/error/500";
        }
    }

    @RequestMapping(value = "/fail-vote-responses/json-data/{id}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public JsonResponseDto getFailVoteResponsesJsonData(@PathVariable("id") String id, @RequestParam("limit") int limit,
                                               @RequestParam("offset") int offset,
                                               @RequestParam(required = false, value = "search") String searchKey) {

        try {
            Campaign selectedCampaign = campaignService.getCampaignById(Long.parseLong(id));

            User campaignUser = selectedCampaign.getUser();

            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            List<CampaignResponse> campaignResponses = campaignResponseService
                    .getResponsesOfCampaign(selectedCampaign, false, null, null, searchKey, limit, offset, null, null, false, true);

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

            return new ObjectListWrapperDto(campaignResponseService.getResponseCountForCampaign(selectedCampaign, searchKey, false, null, null, false, null),
                    campaignResponseDtos);

        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/failed-votes-search", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public JsonResponseDto searchCampaignFailedVResponsesWithDateRange(@RequestParam("id") long campaignId,
                                                              @RequestParam("daterange") String dateRange,
                                                              @RequestParam("limit") int limit,
                                                              @RequestParam("offset") int offset,
                                                              @RequestParam(required = false, value = "search")
                                                              String searchKey) {

        try {
            logger.debug("Searching campaign responses");
            Campaign campaign = campaignService.getCampaignById(campaignId);

            User campaignUser = campaign.getUser();

            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            if (dateRange == null || dateRange.isEmpty()) {
                logger.debug("Search date range is not specified");
                return new JsonResponseDto.ErrorResponseDto(readResourceBundle("campaign.controller.campaign.response.search.fail.invalid.date.range"));
            }

            Date [] dates = extractDatesFromRange(dateRange);

            List<CampaignResponse> campaignResponses;
            try {
                campaignResponses = campaignResponseService
                        .getResponsesOfCampaign(campaign, false, dates[0], dates[1], searchKey, limit, offset, null, null, false, null);
            } catch (CampaignManagementException e) {
                return new JsonResponseDto.ErrorResponseDto( readResourceBundle("campaign.controller.campaign.response.search.fail") + " " +
                        readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }

            List<CampaignResponseDto> campaignResponseDtos = new ArrayList<>();
            for (CampaignResponse campaignResponse : campaignResponses) {
                CampaignResponseDto campaignResponseDto = new CampaignResponseDto(campaignResponse.getId(),
                        campaignResponse.getPhoneNumber(), campaignResponse.getResponse(),
                        campaignResponse.getReceivedTime(), campaignResponse.getStatus(),
                        campaign.getId(), campaignResponse.getCorelationId(),
                        campaign instanceof FeedBackCampaign && ((FeedBackCampaignResponse) campaignResponse)
                                .isSelected());
                campaignResponseDtos.add(campaignResponseDto);
            }

            return new ObjectListWrapperDto(campaignResponseService
                    .getResponseCountForCampaign(campaign, searchKey, false, dates[0], dates[1], false,
                            null), campaignResponseDtos);

        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "votes/{campaignId}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public List<VoteStatisticDto> getVoteCount(@PathVariable("campaignId") long campaignId) {

        try {
            VoteCampaign campaign = (VoteCampaign) campaignService.getCampaignById(campaignId);

            Map<Long, VoteCountDto> voteCountDtos = campaignResponseService.getVoteCountForCampaign(campaign);

            List<VoteOption> voteOptions = new ArrayList<>(campaign.getVoteOptions());
            Collections.sort(voteOptions, VoteOption.voteDisplayValueComparator);

            List<VoteStatisticDto> voteStatisticDtos = new ArrayList<>();
            for (VoteOption voteOption : voteOptions) {
                VoteStatisticDto voteStatisticDto;
                VoteCountDto voteCountDto = voteCountDtos.get(voteOption.getId());
                voteStatisticDto = new VoteStatisticDto(voteOption.getVoteOption(), voteOption.getDisplayValue(),
                        voteOption.getDescription(),
                        voteCountDto != null ? voteCountDto.getCount() : 0);
                voteStatisticDtos.add(voteStatisticDto);
            }

            return voteStatisticDtos;

        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return Collections.emptyList();
        }
    }

    @RequestMapping(value = "analyze/invalid-votes/{campaignId}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public JsonResponseDto analyzeInvalidVotes(@PathVariable("campaignId") long campaignId,
                                      @RequestParam(value = "responseId", required = false) Long responseId,
                                      @RequestParam(value = "offset", required = false) Integer offset,
                                      @RequestParam(value = "limit", required = false) Integer limit) {

        try {
            VoteCampaign campaign = (VoteCampaign) campaignService.getCampaignById(campaignId);

            if (!isAuthorizedUser(getCurrentUser()))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            List<ResponseVoteMatches> allSuggestions =
                    campaignResponseService.analyzeInvalidVoteResponses(responseId, campaign);

            List<ResponseVoteMatches> suggestions;
            if (limit != null && offset != null) {
                int minBound = offset - 1;
                int maxBound = (offset + limit) > allSuggestions.size() ? allSuggestions.size() : (offset + limit - 1);
                suggestions = new ArrayList<>(allSuggestions.subList(minBound, maxBound));
            } else {
                suggestions = allSuggestions;
            }

            return new ObjectListWrapperDto(allSuggestions.size(), suggestions);
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "assign/{campaignId}", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    @ResponseBody
    public JsonResponseDto assignVote(@RequestParam("data") String data, @PathVariable("campaignId") Long campaignId) {

        try {
            VoteCampaign campaign = (VoteCampaign) campaignService.getCampaignById(campaignId);

            if (!isAuthorizedUser(campaign.getUser()))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            Map<Long, Long> responseVoteMap = extractVoteOptionsForResponse(data);

            ResponseEntityDto responseEntityDto;
            try {
                campaignResponseService.assignResponsesForVoteOption(responseVoteMap, campaign);
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS, readResourceBundle(
                        "campaign.controller.campaign.response.vote.assign.success"));
            } catch (CampaignManagementException e) {
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.ERROR,
                        readResourceBundle("campaign.controller.campaign.response.vote.assign.fail") + " " +
                                readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }
            return responseEntityDto;

        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    protected Set<VoteOption> extractVoteOptions(Map<String, String> request, VoteCampaign voteCampaign)
            throws CampaignManagementException {
        Set<String> reservedValues = new HashSet<>(Arrays.asList(ussdReservedValues));

        Set<VoteOption> voteOptions = new LinkedHashSet<>();
        for (Map.Entry<String, String> param : request.entrySet()) {
            if (param.getKey().contains("vo")) {
                if (voteCampaign.isUssdSupported() && !StringUtils.isNumeric(param.getValue())) {
                    throw new CampaignManagementException(ErrorCode.CAMPAIGN_VOTE_MUST_BE_NUMERIC);
                }
                if (reservedValues.contains(param.getValue())) {
                    throw new CampaignManagementException(ErrorCode.CAMPAIGN_VOTE_RESERVED_CODE);
                }
                if (param.getValue().length() > 8) {
                    throw new CampaignManagementException(ErrorCode.CAMPAIGN_VOTE_EXCEED_MAX_LENGTH);
                }
                VoteOption voteOption = new VoteOption();
                voteOption.setVoteOption(param.getValue());
                voteOption.setVoteCampaign(voteCampaign);

                String index = param.getKey().split("vo")[1];

                String voteDescription = request.get("vd" + index);
                voteOption.setDescription(voteDescription);
                String voteDisplayValue = request.get("vv" + index);
                voteOption.setDisplayValue(voteDisplayValue);

                if ("on".equals(request.get("vs" + index))) {
                    voteOption.setStatus(VoteOption.ENABLED);
                } else {
                    voteOption.setStatus(VoteOption.DISABLED);
                }

                try {
                    int voteId = Integer.parseInt(request.get("vi" + index));
                    voteOption.setId(voteId);
                } catch (NumberFormatException nfe) {

                }
                voteOptions.add(voteOption);
            }
        }
        return voteOptions;
    }

    private Map<Long, Long> extractVoteOptionsForResponse(String data) {
        String[] responseVoteStringArr = data.split(",");

        Map<Long, Long> voteOptionsForResponse = new HashMap<>();
        for (String voteOpForResponse : responseVoteStringArr) {
            String[] voteOpForResponseArr = voteOpForResponse.split(("_"));
            try {
                voteOptionsForResponse
                        .put(Long.parseLong(voteOpForResponseArr[0]), Long.parseLong(voteOpForResponseArr[1]));
            } catch (NumberFormatException nfe) {
            }
        }
        return voteOptionsForResponse;
    }

}
