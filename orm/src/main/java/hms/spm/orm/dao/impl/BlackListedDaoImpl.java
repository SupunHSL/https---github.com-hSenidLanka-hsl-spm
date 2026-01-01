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
 * @Since 10/17/16 12:09 PM
 */

package hms.spm.orm.dao.impl;


import hms.spm.orm.dao.BlackListedUserDao;
import hms.spm.orm.model.BlackListedUser;
import hms.spm.orm.model.Campaign;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.CriteriaSpecification;
import org.hibernate.criterion.MatchMode;
import org.hibernate.criterion.Projections;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository("blackListedUserDao")
public class BlackListedDaoImpl extends UniversalDaoImpl<BlackListedUser> implements BlackListedUserDao {

    @Override
    public BlackListedUser findBlacklistedUserById(long id) {
        Session session = getCurrentSession();
        return (BlackListedUser) session.createCriteria(BlackListedUser.class).add(Restrictions.eq("id", id)).uniqueResult();
    }

    @Override
    public BlackListedUser findBlacklistedUserByCampaignAndMsisdn(Campaign campaign, String msisdn) {
        Session session = getCurrentSession();
        return (BlackListedUser) session.createCriteria(BlackListedUser.class)
                .add(Restrictions.eq("campaign", campaign)).add(Restrictions.eq("msisdn", msisdn))
                .uniqueResult();
    }

    @SuppressWarnings("unchecked")
    @Override
    public List<BlackListedUser> getBlackList(Campaign campaign, String msisdn, Integer limit, Integer offset) {
        Session session = getCurrentSession();
        Criteria criteria = session.createCriteria(BlackListedUser.class).add(Restrictions.eq("campaign", campaign))
                .setResultTransformer(CriteriaSpecification.DISTINCT_ROOT_ENTITY);

        if (msisdn != null && !msisdn.isEmpty()) {
            criteria.add(Restrictions.like("msisdn", msisdn, MatchMode.ANYWHERE));
        }

        if (limit != null) {
            criteria.setMaxResults(limit);
        }

        if (offset != null) {
            criteria.setFirstResult(offset);
        }

        return criteria.list();
    }

    @Override
    public long getBlackListCount(Campaign campaign, String msisdn) {
        Session session = getCurrentSession();
        Criteria criteria = session.createCriteria(BlackListedUser.class).add(Restrictions.eq("campaign", campaign)).
                setResultTransformer(CriteriaSpecification.DISTINCT_ROOT_ENTITY);

        if (msisdn != null && !msisdn.isEmpty()) {
            criteria.add(Restrictions.like("msisdn", msisdn, MatchMode.ANYWHERE));
        }

        return (Long) criteria.setProjection(Projections.rowCount()).uniqueResult();
    }
}
