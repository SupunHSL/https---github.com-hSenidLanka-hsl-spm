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
 * @Since 10/14/16 5:16 PM
 */

package hms.spm.controller.campaign;

import hms.spm.core.service.CampaignManagementException;
import hms.spm.orm.dto.CampaignResponseDto;
import hms.spm.orm.dto.JsonResponseDto;
import hms.spm.orm.dto.ObjectListWrapperDto;
import hms.spm.orm.dto.ResponseEntityDto;
import hms.spm.orm.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("campaign-manager/feedback-campaign")
public class FeedbackCampaignManagementController extends CampaignManagementController {

    private static final Logger logger = LoggerFactory.getLogger(FeedbackCampaignManagementController.class);

    @RequestMapping(value = "/admin/save", method = RequestMethod.POST)
    @PreAuthorize(Permission.ROLE_EDIT_CAMPAIGNS_CHECK)
    public String createCampaignByAdmin(@ModelAttribute FeedBackCampaign currentCampaign,
                                        @RequestParam("daterange") String dateRange,
                                        ModelMap modelMap,
                                        RedirectAttributes redirectAttributes) {
        try {
            if (!isAdmin()) {
                return "redirect:/403";
            }

            return saveCampaignByAdmin(currentCampaign, dateRange, modelMap, redirectAttributes);

        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/error/500";
        }
    }

    @RequestMapping(value = "/user/save", method = RequestMethod.POST)
    public String createCampaignByUser(@ModelAttribute("currentCampaign") FeedBackCampaign currentCampaign,
                                       @RequestParam("daterange") String dateRange,
                                       RedirectAttributes redirectAttributes) {
        try {
            return saveCampaignByUser(currentCampaign, dateRange, redirectAttributes, CampaignType.FEEDBACK);
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/error/500";
        }
    }

    @RequestMapping(value = "/selected_responses/json-data/{id}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public JsonResponseDto getSelectedCampaignResponsesJsonData(@PathVariable("id") long id,
                                                       @RequestParam("limit") int limit,
                                                       @RequestParam("offset") int offset,
                                                       @RequestParam(required = false, value = "search")
                                                       String searchKey) {

        try {
            Campaign selectedCampaign = campaignService.getCampaignById(id);

            User campaignUser = selectedCampaign.getUser();

            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            List<CampaignResponse> campaignResponses =
                    campaignResponseService
                            .getResponsesOfCampaign(selectedCampaign, true, null, null, searchKey, limit, offset, null,
                                    null, null, null);

            List<CampaignResponseDto> campaignResponseDtos = new ArrayList<>();
            for (CampaignResponse campaignResponse : campaignResponses) {
                CampaignResponseDto campaignResponseDto = new CampaignResponseDto(campaignResponse.getId(),
                        campaignResponse.getPhoneNumber(), campaignResponse.getResponse(),
                        campaignResponse.getReceivedTime(), campaignResponse.getStatus(),
                        selectedCampaign.getId(), campaignResponse.getCorelationId(),
                        ((FeedBackCampaignResponse) campaignResponse).isSelected());
                campaignResponseDtos.add(campaignResponseDto);
            }

            return new ObjectListWrapperDto(campaignResponseService
                    .getResponseCountForCampaign(selectedCampaign, searchKey, true, null, null, null, null),
                    campaignResponseDtos);
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/select/{campaignId}/{responseId}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public JsonResponseDto selectCampaignResponse(@PathVariable("campaignId") long campaignId,
                                         @PathVariable("responseId") List<Long> responseIds) {

        try {
            Campaign selectedCampaign = campaignService.getCampaignById(campaignId);
            User campaignUser = selectedCampaign.getUser();

            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            campaignResponseService.markCampaignResponseAsSelected(responseIds);
            logger.info("Selected Campaign Response with id [{}] of campaign with id [{}]", responseIds, campaignId);

            ResponseEntityDto responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS,
                    readResourceBundle("campaign.controller.campaign.response.select.success"));
            return responseEntityDto;

        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/deselect/{campaignId}/{responseId}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public JsonResponseDto deselectCampaignResponse(@PathVariable("campaignId") long campaignId,
                                           @PathVariable("responseId") String responseId) {

        try {
            Campaign selectedCampaign = campaignService.getCampaignById(campaignId);
            User campaignUser = selectedCampaign.getUser();

            if (!isAuthorizedUser(campaignUser) ||
                    !hasPermission(Permission.PermissionEnum.ROLE_EDIT_CAMPAIGNS.name())) {
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);
            }

            campaignResponseService.removeResponseFromSelectedList(Long.parseLong(responseId));
            logger.info("Deselected Campaign Response with id [{}] of campaign with id [{}]", responseId, campaignId);

            return new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS,
                    readResourceBundle("campaign.controller.campaign.response.deselect.success"));
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/deselect_all/{campaignId}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public JsonResponseDto deselectAllCampaignResponse(@PathVariable("campaignId") long campaignId) {
        try {
            Campaign selectedCampaign = campaignService.getCampaignById(campaignId);
            User campaignUser = selectedCampaign.getUser();

            if (!isAuthorizedUser(campaignUser))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            campaignResponseService.removeAllResponsesFromSelectedList(selectedCampaign);
            logger.info("Deselected all Campaign Response campaign with id [{}]", campaignId);

            return new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS,
                    readResourceBundle("campaign.controller.campaign.response.deselect.success"));
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/search_selected", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public JsonResponseDto searchSelectedCampaignResponsesWithDateRange(@RequestParam("id") long campaignId,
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
                return new JsonResponseDto.ErrorResponseDto("campaign.controller.campaign.response.search.fail.invalid.date.range");
            }

            Date [] dates = extractDatesFromRange(dateRange);

            List<CampaignResponse> campaignResponses;
            try {
                campaignResponses = campaignResponseService.getResponsesOfCampaign(campaign, true, dates[0],
                        dates[1], searchKey, limit, offset, null,
                        null, null, null);
            } catch (CampaignManagementException e) {
                return new JsonResponseDto.ErrorResponseDto(readResourceBundle("campaign.controller.campaign.response.search.fail")
                        + " " + readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }

            List<CampaignResponseDto> campaignResponseDtos = new ArrayList<>();
            for (CampaignResponse campaignResponse : campaignResponses) {
                CampaignResponseDto campaignResponseDto = new CampaignResponseDto(campaignResponse.getId(),
                        campaignResponse.getPhoneNumber(), campaignResponse.getResponse(),
                        campaignResponse.getReceivedTime(), campaignResponse.getStatus(),
                        campaign.getId(), campaignResponse.getCorelationId(),
                        ((FeedBackCampaignResponse) campaignResponse).isSelected());
                campaignResponseDtos.add(campaignResponseDto);
            }

            return new ObjectListWrapperDto(campaignResponseService.getResponseCountForCampaign(campaign, searchKey, true, dates[0],
                    dates[1], null, null), campaignResponseDtos);

        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }
}
