/*
 * (C) Copyright 2015 hSenid Mobile Solutions (Pvt) Limited.
 * All Rights Reserved.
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

import hms.spm.orm.dao.ShortCodeDao;
import hms.spm.orm.model.ShortCode;
import hms.spm.orm.model.User;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.*;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Created by kusala on 9/18/15.
 */
@Repository("shortCodeDao")
public class ShortCodeDaoImpl extends UniversalDaoImpl<ShortCode> implements ShortCodeDao {

    public ShortCode findShortCodeByCode(String code) {
        Session session = getCurrentSession();

        return (ShortCode) session.createCriteria(ShortCode.class)
                .add(Restrictions.eq("code", code)).uniqueResult();
    }

    @SuppressWarnings("unchecked")
    public List<ShortCode> findAllShortCodes() {
        Session session = getCurrentSession();

        return session.createCriteria(ShortCode.class).list();
    }

    @SuppressWarnings("unchecked")
    public List<ShortCode> findShortCodesOfUserByType(User user, ShortCode.ShortCodeType type) {
        Session session = getCurrentSession();

        return session.createCriteria(ShortCode.class)
                .add(Restrictions.eq("type", type))
                .add(Restrictions.eq("user", user)).list();
    }

    @SuppressWarnings("unchecked")
    public List<ShortCode> FindAllShortCodesOfUser(User user) {
        Session session = getCurrentSession();

        return session.createCriteria(ShortCode.class)
                .add(Restrictions.eq("user", user)).list();
    }

    @SuppressWarnings("unchecked")
    public List<ShortCode> findShortCodes(ShortCode.ShortCodeType type, User user, String code, Integer limit, Integer offset, String order, String orderField) {
        Session session = getCurrentSession();

        Criteria criteria =  session.createCriteria(ShortCode.class)
                .setResultTransformer(CriteriaSpecification.DISTINCT_ROOT_ENTITY);

        if (type != null) {
            criteria.add(Restrictions.eq("type", type));
        }

        if (user != null) {
            if (ShortCode.ShortCodeType.SHARED.equals(type)) {
                criteria.createAlias("users", "userAlias");
                criteria.add(Restrictions.eq("userAlias.id", user.getId()));
            } else if (ShortCode.ShortCodeType.PRIVATE.equals(type)) {
                criteria.add(Restrictions.eq("user", user));
            }
        }

        if (code != null && !code.isEmpty()) {
            criteria.add(Restrictions.like("code", code, MatchMode.ANYWHERE));
        }

        if (limit != null) {
            criteria.setMaxResults(limit);
        }

        if (offset != null) {
            criteria.setFirstResult(offset);
        }

        if (order != null && orderField != null) {
            if (order.equalsIgnoreCase("ASC")) {
                criteria.addOrder(Order.asc(orderField));
            } else if (order.equalsIgnoreCase("DESC")) {
                criteria.addOrder(Order.desc(orderField));
            }
        }

        return criteria.list();
    }

    public long findShortCodeCount(ShortCode.ShortCodeType type, User user, String code) {
        Session session = getCurrentSession();

        Criteria criteria = session.createCriteria(ShortCode.class).setProjection(Projections.rowCount());

        if (type != null) {
            criteria.add(Restrictions.eq("type", type));
        }

        if (user != null) {
            if (ShortCode.ShortCodeType.SHARED.equals(type)) {
                criteria.createAlias("users", "userAlias");
                criteria.add(Restrictions.eq("userAlias.id", user.getId()));
            } else if (ShortCode.ShortCodeType.PRIVATE.equals(type)) {
                criteria.add(Restrictions.eq("user", user));
            }
        }
        if (code != null && !code.isEmpty()) {
            criteria.add(Restrictions.like("code", code, MatchMode.ANYWHERE));
        }

        return (Long) criteria.uniqueResult();
    }

    public ShortCode findShortCodeById(long id) {
        Session session = getCurrentSession();

        return (ShortCode) session.createCriteria(ShortCode.class)
                .add(Restrictions.eq("id", id))
                .uniqueResult();
    }
}
