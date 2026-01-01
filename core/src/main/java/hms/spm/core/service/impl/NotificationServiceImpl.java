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
 * @Since 3/6/17 9:32 AM
 */

package hms.spm.core.service.impl;

import hms.spm.core.service.NotificationService;
import hms.spm.orm.dao.NotificationDao;
import hms.spm.orm.model.Notification;
import hms.spm.orm.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service("notificationService")
@Transactional
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationDao notificationDao;

    @Override
    public List<Notification> getAdminNotifications() {
        return notificationDao.getAdminNotifications();
    }

    @Override
    public List<Notification> getUserNotifications(long userId) {
        return notificationDao.getUserNotifications(userId);
    }

    public void addNotification(Notification notification) {
        notificationDao.save(notification);
    }

    public void adminNotified(Long... notificationIds) {
        notificationDao.markAsAdminSeen(notificationIds);
        notificationDao.deletedMarkedAsSeenNotifications();
    }

    public void userNotified(Long... notificationIds) {
        notificationDao.markAsUserSeen(notificationIds);
        notificationDao.deletedMarkedAsSeenNotifications();
    }
}
