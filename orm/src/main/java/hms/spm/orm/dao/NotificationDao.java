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
 * @Since 3/6/17 9:39 AM
 */

package hms.spm.orm.dao;

import hms.spm.orm.model.Notification;
import hms.spm.orm.model.User;

import java.util.List;

public interface NotificationDao extends UniversalDao<Notification> {

    /**
     *
     * @param id identifier
     * @return Notification object
     */
    Notification getNotificationById(long id);

    /**
     * @return list of notifications haven't seen by admin
     */
    List<Notification> getAdminNotifications();

    /**
     *
     * @param userId user id of user
     * @return  list of notifications haven't seen by user
     */
    List<Notification> getUserNotifications(long userId);

    /**
     * Marks notifications represents by ids as hasAdminSeen = true
     * @param ids list of ids
     */
    public void markAsAdminSeen(Long... ids);

    /**
     * Marks notifications represents by ids as hasUserSeen = true
     * @param ids list of ids
     */
    public void markAsUserSeen(Long... ids);

    /**
     * deletes all notifications where marked as user and admin both seen
     */
    void deletedMarkedAsSeenNotifications();
}
