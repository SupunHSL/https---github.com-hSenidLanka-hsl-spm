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

import hms.spm.orm.dao.CampaignDao;
import hms.spm.orm.model.*;
import org.hibernate.Criteria;
import org.hibernate.Hibernate;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.criterion.*;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Sadupa Wijeratne
 * @since 9/7/15 3:56 PM
 */

@Repository("campaignDao")
public class CampaignDaoImpl extends UniversalDaoImpl<Campaign> implements CampaignDao {

    @SuppressWarnings("unchecked")
    public List<Campaign> findAllCampaigns(String name, Integer limit, Integer offset, String order, String orderField) {

        Session session = getCurrentSession();
        Criteria criteria = session.createCriteria(Campaign.class)
                .setFetchMode("activeQuestion", org.hibernate.FetchMode.SELECT)
                .setFetchMode("voteOptions", org.hibernate.FetchMode.SELECT);

        if (name != null && !name.isEmpty()) {
            criteria.add(Restrictions.like("name", name, MatchMode.ANYWHERE));
        }

        if (order != null && orderField != null) {

            if (order.equalsIgnoreCase("ASC")) {
                criteria.addOrder(Order.asc(orderField));
            } else if (order.equalsIgnoreCase("DESC")) {
                criteria.addOrder(Order.desc(orderField));
            }
        }

        if (limit != null && offset != null) {
            criteria.setFirstResult(offset);
            criteria.setMaxResults(limit);
        }

        return criteria.list();
    }

    @SuppressWarnings("unchecked")
    public Long findAllCampaignsCount(String name) {

        Session session = getCurrentSession();
        Criteria criteria = session.createCriteria(Campaign.class)/*.setResultTransformer(
                CriteriaSpecification.DISTINCT_ROOT_ENTITY)*/.setProjection(Projections.rowCount());

        if (name != null && !name.isEmpty()) {
            criteria.add(Restrictions.eq("name", name));
        }

        return (Long) criteria.uniqueResult();
    }

    @SuppressWarnings("unchecked")
    public List<Campaign> findActiveCampaigns() {
        Session session = getCurrentSession();

        return session.createCriteria(Campaign.class).add(Restrictions.ne("status", CampaignStatus.DELETED))
                .setResultTransformer(CriteriaSpecification.DISTINCT_ROOT_ENTITY).addOrder(Order.asc("id"))
                .list();
    }

    @SuppressWarnings("unchecked")
    public Campaign findCampaignById(long id) {
        Session session = getCurrentSession();

        return (Campaign) session.createCriteria(Campaign.class).add(Restrictions.eq("id", id)).uniqueResult();
    }

    @SuppressWarnings("unchecked")
    public List<Campaign> findCampaignsByStatus(CampaignStatus status) {
        Session session = getCurrentSession();

        return session.createCriteria(Campaign.class).add(Restrictions.eq("status", status)).list();
    }

    public Campaign findCampaignByKeywordAndShortCode(String key, String shortCode) {

        Session session = getCurrentSession();

        Campaign campaign;
        if (key == null) {
            campaign = (Campaign) session.createCriteria(Campaign.class).add(Restrictions.isNull("keyword")).createAlias(
                    "shortCode", "shortCode").add(Restrictions.eq("shortCode.code", shortCode))
                    .add(Restrictions.ne("status", CampaignStatus.DELETED)).uniqueResult();
        } else {
            campaign = (Campaign) session.createCriteria(Campaign.class).add(Restrictions.eq("keyword", key).ignoreCase())
                    .createAlias(
                            "shortCode", "shortCode").add(Restrictions.eq("shortCode.code", shortCode))
                    .add(Restrictions.ne("status", CampaignStatus.DELETED)).uniqueResult();
        }
        if (campaign != null && campaign.isValidateForBlocked()) {
            Hibernate.initialize(campaign.getBlackListedUserMap());
        }
        return campaign;
    }

    @SuppressWarnings("unchecked")
    public List<Campaign> findCampaignsOfUser(User user, String name, Integer limit, Integer offset, String order, String orderField) {
        Session session = getCurrentSession();

        Criteria criteria = session.createCriteria(Campaign.class).add(Restrictions.eq("user", user))
                .setFetchMode("activeQuestion", org.hibernate.FetchMode.SELECT)
                .setFetchMode("voteOptions", org.hibernate.FetchMode.SELECT);

        if (name != null && !name.isEmpty()) {
            criteria.add(Restrictions.like("name", name, MatchMode.ANYWHERE));
        }

        if (order != null && orderField != null) {

            if (order.equalsIgnoreCase("ASC")) {
                criteria.addOrder(Order.asc(orderField));
            } else if (order.equalsIgnoreCase("DESC")) {
                criteria.addOrder(Order.desc(orderField));
            }
        }

        if (limit != null && offset != null) {
            criteria.setFirstResult(offset);
            criteria.setMaxResults(limit);
        }

        return criteria.list();
    }

    @SuppressWarnings("unchecked")
    public Long findUserCampaignCount(User user, String name) {
        Session session = getCurrentSession();

        Criteria criteria = session.createCriteria(Campaign.class).add(Restrictions.eq("user", user))
                .setResultTransformer(CriteriaSpecification.DISTINCT_ROOT_ENTITY).setProjection(Projections.rowCount());

        if (name != null && !name.isEmpty()) {
            criteria.add(Restrictions.eq("name", name));
        }

        return (Long) criteria.uniqueResult();
    }

    @SuppressWarnings("unchecked")
    public List<Campaign> findAllActiveCampaignsOfUser(User user) {
        Session session = getCurrentSession();

        return session.createCriteria(Campaign.class).add(Restrictions.eq("user", user)).add(Restrictions.ne("status",
                CampaignStatus.DELETED)).setResultTransformer(CriteriaSpecification.DISTINCT_ROOT_ENTITY).list();
    }

    @SuppressWarnings("unchecked")
    public List<Campaign> findCampaignsOfUserByStatus(User user, CampaignStatus status) {
        Session session = getCurrentSession();

        return session.createCriteria(Campaign.class).add(Restrictions.eq("status", status)).add(Restrictions.eq("user",
                user)).list();
    }

    public Campaign findCampaignsOfUserByCampaignName(User user, String campaignName) {
        Session session = getCurrentSession();

        return (Campaign) session.createCriteria(Campaign.class).add(Restrictions.eq("name", campaignName)).add(
                Restrictions.eq("user", user)).add(Restrictions.ne("status", CampaignStatus.DELETED)).uniqueResult();
    }

    public Campaign findCampaignsOfUserByShortCodeAndKeyWord(User user, ShortCode shortCode, String keyWord) {
        Session session = getCurrentSession();

        if (keyWord == null) {
            return (Campaign) session.createCriteria(Campaign.class).add(Restrictions.eq("user", user)).add(
                    Restrictions.eq("shortCode", shortCode)).add(Restrictions.isNull("keyword"))
                    .add(Restrictions.ne("status", CampaignStatus.DELETED)).uniqueResult();

        } else {
            return (Campaign) session.createCriteria(Campaign.class).add(Restrictions.eq("user", user)).add(
                    Restrictions.eq("shortCode", shortCode)).add(Restrictions.eq("keyword", keyWord))
                    .add(Restrictions.ne("status", CampaignStatus.DELETED)).uniqueResult();
        }
    }

    public void removeCampaign(Campaign campaign) {

        Session session = getCurrentSession();

        Query query = session.createQuery(
                "update CampaignResponse set status = :status" + " where campaign = :campaign");
        query.setParameter("status", CampaignResponse.DELETED);
        query.setParameter("campaign", campaign);
        query.executeUpdate();

        campaign.setStatus(CampaignStatus.DELETED);
        update(campaign);
    }

    @SuppressWarnings("unchecked")
    public List<Campaign> findRunningCampaignsByCampaignType(CampaignType campaignType) {
        Session session = getCurrentSession();

//        return session.createCriteria(Campaign.class).add(Restrictions.eq("campaignType", campaignType)).add(Restrictions.eq(
//                "status", CampaignStatus.RUNNING)).list();


        Query query =
                session.createQuery("from Campaign c where c.campaignType = :campaignType and c.status = :status");
        query.setParameter("campaignType", campaignType);
        query.setParameter("status", CampaignStatus.RUNNING);

        return query.list();
    }

    @SuppressWarnings("unchecked")
    public List<Campaign> findActiveCampaignsByUserAndCampaignType(CampaignType campaignType, User user, Boolean ussdSupported) {
        Session session = getCurrentSession();
        StringBuilder hql = new StringBuilder("FROM Campaign c WHERE c.campaignType = :campaignType AND user = :user AND c.status NOT IN (:status)");
        if (campaignType.equals(CampaignType.VOTE) && ussdSupported != null) {
            hql.append(" AND ussdSupported = :ussdSupported");
        }
        Query query = session.createQuery(hql.toString());
        query.setParameter("campaignType", campaignType);
        query.setParameter("user", user);
        List<CampaignStatus> campaignStatuses = new ArrayList<CampaignStatus>();
        campaignStatuses.add(CampaignStatus.DELETED);
        campaignStatuses.add(CampaignStatus.EXPIRED);
        campaignStatuses.add(CampaignStatus.STOPPED);
        query.setParameterList("status", campaignStatuses);
        if (campaignType.equals(CampaignType.VOTE) && ussdSupported != null) {
            query.setParameter("ussdSupported", ussdSupported);
        }

        return query.list();
    }

    @SuppressWarnings("unchecked")
    public List<Campaign> findCampaignListByIdList(List<Long> identifiers) {
        Session session = getCurrentSession();
        Query query = session.createQuery("FROM Campaign c WHERE c.id IN (:ids)");
        query.setParameterList("ids", identifiers);
        return query.list();
    }

    @SuppressWarnings("unchecked")
    public List<Integer> findCampaignsWithHighestResponseCount(int limit) {
        Criteria criteria = getCurrentSession().createCriteria(Campaign.class).setProjection(Projections.id());

        return null;
    }
}
