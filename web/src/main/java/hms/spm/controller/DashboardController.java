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
 * @Since 2/28/17 5:20 PM
 */

package hms.spm.controller;

import hms.spm.core.service.CampaignResponseService;
import hms.spm.core.service.CampaignService;
import hms.spm.core.service.NotificationService;
import hms.spm.core.service.UssdPromoService;
import hms.spm.orm.dto.*;
import hms.spm.orm.model.CampaignType;
import hms.spm.orm.model.Notification;
import hms.spm.orm.model.User;
import hms.spm.orm.model.UssdPromo;
import hms.spm.util.CommonConverterUtils;
import hms.spm.util.CommonDateTimeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.*;

@Controller
@RequestMapping("dashboard")
public class DashboardController extends BaseController {

    private final static Logger LOGGER = LoggerFactory.getLogger(BaseController.class);

    @Autowired
    private CampaignService campaignService;

    @Autowired
    private UssdPromoService ussdPromoService;

    @Autowired
    private CampaignResponseService campaignResponseService;

    @Autowired
    private NotificationService notificationService;

    private int noOfDaysInGraph = 7;

    @RequestMapping(value = "stat-boxes", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public Map<String, Long> getStatBoxes() {
        try {
            long campaignCount, ussdPromoCount;

            if (isAdmin()) {
                campaignCount = campaignService.getUserCampaignCount(null, null);
                ussdPromoCount = ussdPromoService.getAllActiveUssdPromoCountByName(null, false);
            } else {
                User user = getCurrentUser();
                campaignCount = campaignService.getUserCampaignCount(user, null);
                ussdPromoCount = 0;
            }
            //TODO retrieve active information of defined stats
            Map<String, Long> stats = new HashMap<>();
            stats.put("activeCampaignCount", campaignCount);
            stats.put("activePromoCount", ussdPromoCount);

            return stats;
        } catch (Exception e) {
            LOGGER.debug("Unexpected error occurred", e);
            return Collections.emptyMap();
        }
    }

    @RequestMapping(value = "campaign-traffic", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public JsonResponseDto getCampaignTrafficChartData() {
        try {
            User user = getCurrentUser();

            Calendar calendar = Calendar.getInstance();

            calendar = CommonDateTimeUtils.goToStartOfTheDay(calendar);

            Date today = calendar.getTime();
            calendar.add(Calendar.DATE, -1 * noOfDaysInGraph);
            Date weekAgo = calendar.getTime();

            Map<Date, Integer> dateArrayPositions = new HashMap<>();

            String [] dateArr = new String[noOfDaysInGraph];

            for (int i = 0; i < noOfDaysInGraph; i++) {
                Date date = calendar.getTime();

                dateArr[i] = CommonConverterUtils.calenderToMonthString(calendar) + "-" + calendar.get(Calendar.DATE);
                dateArrayPositions.put(date, i);

                calendar.add(Calendar.DATE, 1);
            }

            List<CampaignResponseCountDto> topCampaigns = campaignResponseService.getTopCampaignsFromCampaignResponseCount(weekAgo, today, isAdmin() ? null : user, 5);

            List<CampaignResponseDailyStatDto.CampaignStat> serializableCampList = new ArrayList<>();

            if (topCampaigns.size() > 0) {

                List<Long> campaignIds = new ArrayList<>();
                Map<Long, CampaignResponseDailyStatDto.CampaignStat> tempMap = new LinkedHashMap<>();

                for (CampaignResponseCountDto campaign : topCampaigns) {
                    campaignIds.add(campaign.getId());
                    tempMap.put(campaign.getId(), new CampaignResponseDailyStatDto.CampaignStat(campaign.getName(), noOfDaysInGraph));
                }

                List<CampaignResponseDailyCountDto> perCampaignDailyResponseCount = campaignResponseService.getDailyCampaignViseResponseCount(weekAgo, today, campaignIds);

                for (CampaignResponseDailyCountDto foundStats : perCampaignDailyResponseCount) {
                    tempMap.get(foundStats.getCampaignId())
                            .setArrayValueAt(dateArrayPositions.get(foundStats.getDate()), foundStats.getResponseCount());
                }

                serializableCampList.addAll(tempMap.values());
            }

            return new CampaignResponseDailyStatDto(dateArr, serializableCampList);
        } catch (Exception e) {
            LOGGER.debug("Unexpected error occurred", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "system-traffic", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public List<TotalResponseDailyCountDto.SerializableDTO> getSystemTrafficChartData() {
        try {
            Calendar calendar = Calendar.getInstance();

            calendar = CommonDateTimeUtils.goToStartOfTheDay(calendar);

            Date today = calendar.getTime();
            calendar.add(Calendar.DATE, -1 * noOfDaysInGraph);
            Date weekAgo = calendar.getTime();

            List<TotalResponseDailyCountDto> responseCounts = campaignResponseService.getDailyAllResponseCount(weekAgo, today, isAdmin() ? null : getCurrentUser());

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
            LOGGER.debug("Unexpected error occurred", e);
            return Collections.emptyList();
        }
    }

    @RequestMapping(value = "get-notifications", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public List<NotificationDto> getNotifications() {
        try {
            List<Notification> notifications;
            if (isAdmin()) {
                notifications = notificationService.getAdminNotifications();
            } else {
                notifications = notificationService.getUserNotifications(getCurrentUserID());
            }

            List<NotificationDto> notificationDtos = new ArrayList<>();

            for (Notification notification : notifications) {
                notificationDtos.add(new NotificationDto(notification.getId(), notification.getMessage(),
                        notification.getType(), CommonConverterUtils.dateToTimeElapsed(notification.getTime())));
            }
            return notificationDtos;
        } catch (Exception e) {
            LOGGER.debug("Unexpected error occurred", e);
            return Collections.emptyList();
        }
    }

    @RequestMapping(value = "mark-notification-seen", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public String markNotificationsSeen(@RequestParam("ids") Long [] ids) {
        try {
            if (isAdmin()) {
                notificationService.adminNotified(ids);
            } else {
                notificationService.userNotified(ids);
            }
            return "success";
        } catch (Exception e) {
            LOGGER.debug("Unexpected error occurred", e);
            return ERROR_SERVER_PROCESS_FAILURE;
        }
    }
}
