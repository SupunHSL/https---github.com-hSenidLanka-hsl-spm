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

package hms.spm.core.service;

import hms.spm.orm.model.Notification;
import hms.spm.orm.model.User;

import java.util.List;

public interface NotificationService {

    /**
     * @return list of notifications haven't seen by admin
     */
    List<Notification> getAdminNotifications();

    /**
     *
     * @param userId user owning campaign
     * @return  list of notifications haven't seen by user
     */
    List<Notification> getUserNotifications(long userId);

    /**
     * adds new notification.
     * @param notification Notification object
     */
    void addNotification(Notification notification);

    /**
     * mark notifications as admin notified. Deletes if user also has been notified
     * @param notificationIds identifiers
     */
    void adminNotified(Long... notificationIds);

    /**
     * mark notifications as user notified. Deletes if admin also has been notified
     * @param notificationIds identifiers
     */
    public void userNotified(Long... notificationIds);
}
