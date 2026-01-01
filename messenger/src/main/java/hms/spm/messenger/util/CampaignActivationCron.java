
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
 * @Since 5/18/16 3:39 PM
 */

package hms.spm.messenger.util;

import hms.spm.core.service.NotificationService;
import hms.spm.orm.dao.CampaignDao;
import hms.spm.orm.model.Campaign;
import hms.spm.orm.model.CampaignStatus;
import hms.spm.orm.model.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

public class CampaignActivationCron {

    private static final Logger logger = LoggerFactory.getLogger(CampaignActivationCron.class);

    @Autowired
    private CampaignDao campaignDao;

    @Autowired
    private NotificationService notificationService;

    @Transactional
    public void activateAndExpireCampaigns() {
        logger.debug("Campaign state change cron started");

        List<Campaign> campaigns = campaignDao.findActiveCampaigns();
        Date currentTime = new Date();

        for (Campaign campaign : campaigns) {
            if (!CampaignStatus.EXPIRED.equals(campaign.getStatus()) && !campaign.getEndTime().after(currentTime)) {
                campaign.setStatus(CampaignStatus.EXPIRED);
                campaignDao.update(campaign);
                notificationService.addNotification(new Notification(campaign.getName() + " expired.",
                        currentTime, campaign.getUser(), Notification.NotificationType.CAMPAIGN_EXPIRE));
            } else if (CampaignStatus.SCHEDULED.equals(campaign.getStatus()) &&
                    !campaign.getStartTime().after(currentTime)) {
                campaign.setStatus(CampaignStatus.RUNNING);
                campaignDao.update(campaign);
                notificationService.addNotification(new Notification(campaign.getName() + " started.",
                        currentTime, campaign.getUser(), Notification.NotificationType.CAMPAIGN_START));
            }
        }
    }
}
