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
 */

package hms.spm.orm.dao.impl;

import hms.spm.orm.dao.UssdPromoDao;
import hms.spm.orm.model.User;
import hms.spm.orm.model.UssdPromo;
import org.hibernate.Query;
import org.hibernate.Session;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository("ussdPromoDao")
public class UssdPromoDaoImpl extends UniversalDaoImpl<UssdPromo> implements UssdPromoDao {

    public UssdPromo findUssdPromoById(long id) {

        Session session = getCurrentSession();

        return (UssdPromo) session.createQuery("FROM UssdPromo WHERE id= :id").setParameter("id", id).uniqueResult();
    }

    @SuppressWarnings("unchecked")
    public List<UssdPromo> findAllActiveUssdPromosByName(String name, Integer offset, Integer limit, String order,
                                                  String orderField, boolean includeDeleted) {
        Session session = getCurrentSession();
        StringBuilder hql = new StringBuilder("FROM UssdPromo");
        if (!includeDeleted) {
            hql.append(" WHERE status!= :status");
        }
        if (name != null && !name.isEmpty()) {
            if (includeDeleted) {
                hql.append(" AND");
            } else {
                hql.append(" WHERE");
            }
            hql.append(" name= :name");
        }
        if (order != null && !order.isEmpty()) {
            hql.append(" order by ").append(orderField).append(" ").append(order);
        }
        Query query = session.createQuery(hql.toString());
        if (offset != null) {
            query.setFirstResult(offset);
        }
        if (limit != null) {
            query.setMaxResults(limit);
        }
        if (!includeDeleted) {
            query.setParameter("status", UssdPromo.DELETED);
        }
        if (name != null && !name.isEmpty()) {
            query.setParameter("name", name);
        }
        return query.list();
    }

    public long findAllActiveUssdPromoCountByName(String name, boolean includeDeleted) {
        Session session = getCurrentSession();
        StringBuilder hql = new StringBuilder("SELECT COUNT(*) FROM UssdPromo");
        if (!includeDeleted) {
            hql.append(" WHERE status!= :status");
        }
        if (name != null && !name.isEmpty()) {
            if (includeDeleted) {
                hql.append(" AND");
            } else {
                hql.append(" WHERE");
            }
            hql.append(" name= :name");
        }
        Query query = session.createQuery(hql.toString());
        if (!includeDeleted) {
            query.setParameter("status", UssdPromo.DELETED);
        }
        if (name != null && !name.isEmpty()) {
            query.setParameter("name", name);
        }
        return (Long) query.uniqueResult();
    }

    @SuppressWarnings("unchecked")
    public List<UssdPromo> findAllActiveUssdPromosByNameAndUser(String name, User user, Integer offset, Integer limit, String order,
                                                         String orderField, boolean includeDeleted) {
        Session session = getCurrentSession();
        StringBuilder hql = new StringBuilder("FROM UssdPromo WHERE user = :user");
        if (!includeDeleted) {
            hql.append(" WHERE status!= :status");
        }
        if (name != null && !name.isEmpty()) {
            hql.append(" AND name= :name");
        }
        if (order != null && !order.isEmpty()) {
            hql.append(" order by ").append(orderField).append(" ").append(order);
        }
        Query query = session.createQuery(hql.toString());
        if (offset != null) {
            query.setFirstResult(offset);
        }
        if (limit != null) {
            query.setMaxResults(limit);
        }
        if (!includeDeleted) {
            query.setParameter("status", UssdPromo.DELETED);
        }
        query.setParameter("user", user);
        if (name != null && !name.isEmpty()) {
            query.setParameter("name", name);
        }
        return query.list();
    }

    public long findAllActiveUssdPromoCountByNameAndUser(String name, User user, boolean includeDeleted) {
        Session session = getCurrentSession();
        StringBuilder hql = new StringBuilder("SELECT COUNT(*) FROM UssdPromo WHERE user = :user");
        if (!includeDeleted) {
            hql.append(" WHERE status!= :status");
        }
        if (name != null && !name.isEmpty()) {
            hql.append(" AND name= :name");
        }
        Query query = session.createQuery(hql.toString());
        if (!includeDeleted) {
            query.setParameter("status", UssdPromo.DELETED);
        }
        query.setParameter("user", user);
        if (name != null && !name.isEmpty()) {
            query.setParameter("name", name);
        }
        return (Long) query.uniqueResult();
    }

    public UssdPromo findUssdPromoByServiceCode(String serviceCode) {
        Session session = getCurrentSession();

        Query query = session.createQuery("from UssdPromo where ussdServiceCode=:serviceCode and status!= :status ");
        query.setParameter("serviceCode", serviceCode);
        query.setParameter("status", UssdPromo.DELETED);

        return (UssdPromo) query.uniqueResult();
    }

    public UssdPromo findActiveUssdPromoByServiceCode(String serviceCode) {
        Session session = getCurrentSession();

        Query query = session.createQuery("from UssdPromo where ussdServiceCode=:serviceCode and status=:status ");
        query.setParameter("serviceCode", serviceCode);
        query.setParameter("status", UssdPromo.ACTIVE);

        return (UssdPromo) query.uniqueResult();
    }
}
