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
 * @author: Yasitha Thilakaratne
 * @since: 5/31/16
 *
 */
package hms.spm.controller;

import hms.spm.controller.campaign.CampaignManagementController;
import hms.spm.core.service.CampaignResponseService;
import hms.spm.core.service.CampaignService;
import hms.spm.orm.dto.ResponseReportDto;
import hms.spm.orm.dto.VoteStatisticDto;
import hms.spm.orm.dto.VoteCountDto;
import hms.spm.orm.model.*;
import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.*;

@Controller
@RequestMapping("reporting-manager")
public class ReportController extends BaseController {
    public final static String REPORT_TYPE_PDF = "pdf";
    public final static String REPORT_TYPE_CSV = "csv";

    private static final Logger logger = LoggerFactory.getLogger(CampaignManagementController.class);

    @Autowired
    CampaignService campaignService;

    @Autowired
    CampaignResponseService campaignResponseService;

    @RequestMapping(value = "/", method = RequestMethod.GET)
    public String viewReports(ModelMap modelMap) {

        try {
            return "Report/reportOptions";
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/error/500";
        }
    }

    @RequestMapping(method = RequestMethod.GET, value = "/campaignReport/{type}/{id}")
    public ModelAndView generateReport(@PathVariable("type") String type, @PathVariable("id") Long id,
                                       @RequestParam("dateRange") String dateRange) {

        try {
            Campaign campaign = campaignService.getCampaignById(id);

            if (!isAuthenticated()) {
                return new ModelAndView("redirect:/login");
            }

            if (!isAuthorizedUser(campaign.getUser()) ||
                    !hasPermission(Permission.PermissionEnum.ROLE_ViEW_REPORTS.name())) {
                return new ModelAndView("redirect:/error/403");
            }

            Map<String, Object> parameterMap = new HashMap<String, Object>();

            List<CampaignResponse> campaignResponses;
            if (dateRange.isEmpty()) {
                campaignResponses = campaignResponseService.getAllResponsesOfCampaign(campaign);
            } else {
                Date [] datesFromRange = extractDatesFromRange(dateRange);
                if (REPORT_TYPE_PDF.equals(type)) {
                    parameterMap.put("fromDate", datesFromRange[0]);
                    parameterMap.put("toDate", datesFromRange[1]);
                }
                campaignResponses = campaignResponseService
                        .getResponsesOfCampaignWithinRange(campaign, datesFromRange[0], datesFromRange[1]);
            }

            List<ResponseReportDto> responseReportDtos = new ArrayList<>();
            for (CampaignResponse campaignResponse : campaignResponses) {
                responseReportDtos
                        .add(new ResponseReportDto(campaignResponse.getPhoneNumber(), campaignResponse.getResponse(),
                                campaignResponse.getReceivedTime(), campaignResponse.getMtMsg()));
            }

            JRDataSource JRdataSource = new JRBeanCollectionDataSource(responseReportDtos);

            parameterMap.put("dataSource", JRdataSource);
            ModelAndView modelAndView = null;
            if (REPORT_TYPE_PDF.equals(type)) {
                parameterMap.put("title", campaign.getName() + " Response Report");
                modelAndView = new ModelAndView("responseReportPdf", parameterMap);
            } else if (REPORT_TYPE_CSV.equals(type)) {
                modelAndView = new ModelAndView("responseReportCSV", parameterMap);
            }
            return modelAndView;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new ModelAndView("redirect:/error/500");
        }
    }

    @RequestMapping(method = RequestMethod.GET, value = "/votes/{id}")
    public ModelAndView generateGraphReport(@PathVariable("id") Long id) {
        try {
            VoteCampaign campaign = (VoteCampaign) campaignService.getCampaignById(id);

            if (!isAuthenticated()) {
                return new ModelAndView("redirect:/login");
            }

            if (!isAuthorizedUser(campaign.getUser()) ||
                    !hasPermission(Permission.PermissionEnum.ROLE_ViEW_REPORTS.name())) {
                return new ModelAndView("redirect:/error/403");
            }

            Map<String, Object> parameterMap = new HashMap<>();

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

            parameterMap.put("title", campaign.getName() + " Voting Summary");

            JRDataSource JRdataSource = new JRBeanCollectionDataSource(voteStatisticDtos);

            parameterMap.put("dataSource", JRdataSource);

            ModelAndView modelAndView = new ModelAndView("voteStatisticPDF", parameterMap);

            return modelAndView;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new ModelAndView("redirect:/error/500");
        }
    }
}
