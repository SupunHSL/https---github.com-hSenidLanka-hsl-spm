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

package hms.spm.orm.dao.impl;

import hms.spm.orm.dao.NotificationDao;
import hms.spm.orm.model.Notification;
import hms.spm.orm.model.User;
import org.hibernate.Query;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;
import org.w3c.dom.ls.LSInput;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Repository("notificationDao")
public class NotificationDaoImpl extends UniversalDaoImpl<Notification> implements NotificationDao {

    public Notification getNotificationById(long id) {
        return (Notification) getCurrentSession().createCriteria(Notification.class).add(Restrictions.eq("id", id)).uniqueResult();
    }

    @SuppressWarnings("unchecked")
    public List<Notification> getAdminNotifications() {
        return getCurrentSession().createCriteria(Notification.class).add(Restrictions.eq("hasAdminSeen", false)).list();
    }

    @SuppressWarnings("unchecked")
    public List<Notification> getUserNotifications(long userId) {
        return getCurrentSession().createCriteria(Notification.class)
                .add(Restrictions.eq("user.id", userId))
                .add(Restrictions.eq("hasUserSeen", false)).list();
    }

    public void markAsAdminSeen(Long... ids) {
        Query query = getCurrentSession().createQuery("UPDATE Notification n SET n.hasAdminSeen = :hasAdminSeen  WHERE n.id IN (:ids)");
        query.setParameter("hasAdminSeen", true);
        query.setParameterList("ids", ids);
        query.executeUpdate();
    }

    public void markAsUserSeen(Long... ids) {
        Query query = getCurrentSession().createQuery("UPDATE Notification n SET n.hasUserSeen = :hasUserSeen  WHERE n.id IN (:ids)");
        query.setParameter("hasUserSeen", true);
        query.setParameterList("ids", ids);
        query.executeUpdate();
    }

    public void deletedMarkedAsSeenNotifications() {
        Query query = getCurrentSession().createQuery("DELETE FROM Notification n WHERE n.hasAdminSeen = :hasAdminSeen AND n.hasUserSeen = :hasUserSeen");
        query.setParameter("hasAdminSeen", true);
        query.setParameter("hasUserSeen", true);
        query.executeUpdate();
    }
}
