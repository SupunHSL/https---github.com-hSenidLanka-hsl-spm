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
 * @author Kusala Rajakaruna
 */

package hms.spm.orm.dao.impl;

import hms.spm.orm.dao.CampaignResponseDao;
import hms.spm.orm.dto.CampaignResponseCountDto;
import hms.spm.orm.dto.CampaignResponseDailyCountDto;
import hms.spm.orm.dto.TotalResponseDailyCountDto;
import hms.spm.orm.dto.VoteCountDto;
import hms.spm.orm.model.*;
import org.hibernate.Criteria;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.Session;
import org.hibernate.criterion.Projections;
import org.hibernate.criterion.Restrictions;
import org.hibernate.transform.Transformers;
import org.hibernate.type.DateType;
import org.hibernate.type.LongType;
import org.hibernate.type.StandardBasicTypes;
import org.hibernate.type.Type;
import org.springframework.stereotype.Repository;

import javax.annotation.PostConstruct;
import javax.persistence.Column;
import java.util.*;

@Repository("CampaignResponseDao")
public class CampaignResponseDaoImpl extends UniversalDaoImpl<CampaignResponse> implements CampaignResponseDao {

    private static String recievedTimeColumnName;

    static {
        try {
            recievedTimeColumnName = CampaignResponse.class.getField("receivedTime").getAnnotation(Column.class).name();
        } catch (NoSuchFieldException e) {
            recievedTimeColumnName = "received_time";
        }
    }

    public CampaignResponse findCampaignResponseById(long id) {
        Session session = getCurrentSession();

        return (CampaignResponse) session.createCriteria(CampaignResponse.class).add(Restrictions.eq("id", id))
                .uniqueResult();
    }

    @SuppressWarnings("unchecked")
    public List<CampaignResponse> findCampaignResponsesByIds(List<Long> identifiers) {
        Session session = getCurrentSession();
        Query query = session.createQuery("FROM CampaignResponse cr WHERE cr.id IN (:ids)");
        query.setParameterList("ids", identifiers);
        return query.list();
    }

    @SuppressWarnings("unchecked")
    public List<CampaignResponse> findResponseByCampaign(Campaign campaign, String sender, String response,
                                                         String status, Date from, Date to, Boolean selected,
                                                         Integer limit, Integer offset, String order, String orderField,
                                                         Boolean isValidVote, Boolean correctAnswers) {
        Session session = getCurrentSession();

        StringBuilder hql = new StringBuilder("FROM ");
        hql.append(campaign.getCampaignType().getResponseClass().getSimpleName());
        hql.append(" WHERE campaign = :campaign AND status = :status");

        if ((sender != null && !sender.isEmpty()) && (response != null && !response.isEmpty())) {
            hql.append(" AND (phoneNumber = :phoneNumber OR response = :response)");
        }

        if (campaign instanceof FeedBackCampaign) {
            hql.append(" AND selected = :selected");
        }

        if (campaign instanceof VoteCampaign) {
            if (isValidVote) {
                hql.append(" AND voteOption IS NOT NULL");
            } else {
                hql.append(" AND voteOption IS NULL");
            }
        }

        if (campaign instanceof QuizCampaign && correctAnswers != null) {
            hql.append(" AND isCorrect= :isCorrect");
        }

        if (from != null && to != null) {
            hql.append(" AND receivedTime BETWEEN :fromTime AND :toTime");
        }

        if (order != null && !order.isEmpty()) {
            hql.append(" ORDER BY ").append(orderField).append(" ").append(order);
        } else {
            hql.append(" ORDER BY id desc");
        }

        Query query = session.createQuery(hql.toString());

        query.setParameter("campaign", campaign);
        query.setParameter("status", status);

        if ((sender != null && !sender.isEmpty()) && (response != null && !response.isEmpty())) {
            query.setParameter("phoneNumber", sender);
            query.setParameter("response", response);
        }

        if (campaign instanceof FeedBackCampaign) {
            query.setParameter("selected", selected);
        }

        if (campaign instanceof QuizCampaign && correctAnswers != null) {
            query.setParameter("isCorrect", correctAnswers);
        }

        if (from != null && to != null) {
            query.setParameter("fromTime", from);
            query.setParameter("toTime", to);
        }

        if (limit != null) {
            query.setMaxResults(limit);
        }
        if (offset != null) {
            query.setFirstResult(offset);
        }

        return query.list();
    }

    public long findResponseCountByCampaign(Campaign campaign, String sender, String response, Boolean selected,
                                            String status, Date from, Date to, Boolean isValidVote,
                                            Boolean correctAnswers) {
        Session session = getCurrentSession();

        StringBuilder hql = new StringBuilder("SELECT COUNT(*) FROM ");
        hql.append(campaign.getCampaignType().getResponseClass().getSimpleName());
        hql.append(" WHERE campaign = :campaign AND status = :status");

        if ((sender != null && !sender.isEmpty()) && (response != null && !response.isEmpty())) {
            hql.append(" AND (phoneNumber = :phoneNumber OR response = :response)");
        }

        if (from != null && to != null) {
            hql.append(" AND receivedTime BETWEEN :fromTime AND :toTime");
        }

        if (campaign instanceof FeedBackCampaign && selected != null) {
            hql.append(" AND selected = :selected");
        }

        if (campaign instanceof VoteCampaign && isValidVote != null) {
            if (isValidVote) {
                hql.append(" AND voteOption IS NOT NULL");
            } else {
                hql.append(" AND voteOption IS NULL");
            }
        }

        if (campaign instanceof QuizCampaign && correctAnswers != null) {
            hql.append(" AND isCorrect= :isCorrect");
        }

        Query query = session.createQuery(hql.toString());

        query.setParameter("campaign", campaign);
        query.setParameter("status", status);

        if ((sender != null && !sender.isEmpty()) && (response != null && !response.isEmpty())) {
            query.setParameter("phoneNumber", sender);
            query.setParameter("response", response);
        }

        if (campaign instanceof FeedBackCampaign) {
            query.setParameter("selected", selected);
        }

        if (campaign instanceof QuizCampaign && correctAnswers != null) {
            query.setParameter("isCorrect", correctAnswers);
        }

        if (from != null && to != null) {
            query.setParameter("fromTime", from);
            query.setParameter("toTime", to);
        }

        return (Long) query.uniqueResult();
    }

    @SuppressWarnings("unchecked")
    public List<CampaignResponse> findAllResponsesForCampaign(Campaign campaign) {
        Session session = getCurrentSession();

        return session.createCriteria(CampaignResponse.class).add(Restrictions.eq("campaign", campaign)).list();
    }

    @SuppressWarnings("unchecked")
    public List<CampaignResponse> findAllResponsesForCampaignByStatus(Campaign campaign, String status) {
        Session session = getCurrentSession();

        Query query = session.createQuery(
                "FROM CampaignResponse WHERE campaign = :campaign AND status = :status ORDER BY id desc");
        query.setParameter("campaign", campaign);
        query.setParameter("status", status);
        return query.list();
    }

    @SuppressWarnings("unchecked")
    public List<CampaignResponse> findCampaignResponsesWithinRange(Campaign campaign, Date fromTime, Date toTime) {
        Session session = getCurrentSession();

        Query query = session.createQuery(
                "FROM CampaignResponse WHERE campaign = :campaign AND status = :status AND receivedTime BETWEEN :fromTime AND :toTime ORDER BY id desc");


        query.setParameter("campaign", campaign);
        query.setParameter("status", CampaignResponse.PROCESSED);
        query.setParameter("fromTime", fromTime);
        query.setParameter("toTime", toTime);
        return query.list();
    }

    public Integer countCampaignResponses(Campaign campaign) {
        Session session = getCurrentSession();

        Query query = session.createQuery("select count(*) from  CampaignResponse where campaign =:campaign");
        query.setParameter("campaign", campaign);
        return (Integer) query.uniqueResult();

    }

    @SuppressWarnings("unchecked")
    public Map<Long, VoteCountDto> findVoteCountForCampaign(VoteCampaign voteCampaign) {
        Session session = getCurrentSession();

        List<VoteCountDto> voteCountDtos = session.createCriteria(VoteCampaignResponse.class).add(Restrictions.eq(
                "status", CampaignResponse.PROCESSED)).setProjection(
                Projections.projectionList().add(Projections.groupProperty("voteOption"), "voteOption")
                        .add(Projections.rowCount(), "count")).setResultTransformer(
                Transformers.aliasToBean(VoteCountDto.class))
                .list();
        Map<Long, VoteCountDto> voteCountDtoMap = new HashMap<Long, VoteCountDto>();
        for (VoteCountDto voteCountDto : voteCountDtos) {
            if (voteCountDto.getVoteOption() != null) {
                voteCountDtoMap.put(voteCountDto.getVoteOption().getId(), voteCountDto);
            }
        }
        return voteCountDtoMap;
    }

    public CampaignResponse findResponseByPosition(Campaign campaign, int position) {
        Session session = getCurrentSession();

        StringBuilder hql = new StringBuilder("FROM CampaignResponse WHERE campaign= :campaign");
        if (campaign instanceof QuizCampaign) {
            hql.append(" AND isCorrect= :isCorrect");
        }
        hql.append(" ORDER BY receivedTime ASC");
        Query query = session.createQuery(hql.toString());
        if (campaign instanceof QuizCampaign) {
            query.setParameter("isCorrect", true);
        }
        query.setParameter("campaign", campaign);
        query.setFirstResult(position);
        query.setMaxResults(1);

        return (CampaignResponse) query.uniqueResult();
    }

    public CampaignResponse findRandomResponse(Campaign campaign) {
        Session session = getCurrentSession();

        StringBuilder hql1 = new StringBuilder("SELECT COUNT(*) FROM CampaignResponse WHERE campaign= :campaign");
        if (campaign instanceof QuizCampaign) {
            hql1.append(" AND isCorrect= :isCorrect");
        }
        Query query1 = session.createQuery(hql1.toString());

        if (campaign instanceof QuizCampaign) {
            query1.setParameter("isCorrect", true);
        }
        query1.setParameter("campaign", campaign);
        int count = ((Number) query1.uniqueResult()).intValue();

        if (0 != count) {
            int index = new Random().nextInt(count);
            StringBuilder hql2 = new StringBuilder("FROM CampaignResponse WHERE campaign= :campaign");
            if (campaign instanceof QuizCampaign) {
                hql2.append(" AND isCorrect= :isCorrect");
            }
            Query query2 = session.createQuery(hql2.toString());

            if (campaign instanceof QuizCampaign) {
                query2.setParameter("isCorrect", true);
            }
            query2.setParameter("campaign", campaign);
            query2.setFirstResult(index);
            query2.setMaxResults(1);
            return (CampaignResponse) query2.uniqueResult();
        } else {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    public List<CampaignResponseCountDto> findTopCampaignsFromCampaignResponseCount(Date from, Date to, User user, int limit) {

        List<CampaignResponseCountDto> intermediateResults = new ArrayList<>();

        for (CampaignType campaignType : CampaignType.values()) {
            String hql;
            if (user == null) {
                hql = "SELECT cr.campaign.id as id, cr.campaign.name as name, COUNT(cr.id) as responseCount FROM " + campaignType.getResponseClass().getSimpleName() + " AS cr WHERE cr.receivedTime BETWEEN :fromDate AND :toDate GROUP BY cr.campaign ORDER BY COUNT(cr.id) DESC";
            } else {
                hql = "SELECT cr.campaign.id as id, cr.campaign.name as name, COUNT(cr.id) as responseCount FROM " + campaignType.getResponseClass().getSimpleName() + " AS cr LEFT JOIN cr.campaign AS c WHERE cr.receivedTime BETWEEN :fromDate AND :toDate AND c.user = :user GROUP BY cr.campaign ORDER BY COUNT(cr.id) DESC";
            }

            Query query = getCurrentSession().createQuery(hql);
            query.setResultTransformer(Transformers.aliasToBean(CampaignResponseCountDto.class));

            query.setParameter("fromDate", from);
            query.setParameter("toDate", to);
            query.setMaxResults(limit);

            if (user != null) {
                query.setParameter("user", user);
            }
            intermediateResults.addAll(query.list());
        }

        Collections.sort(intermediateResults, CampaignResponseCountDto.countComparator);
        return intermediateResults.size() <= limit ? intermediateResults : intermediateResults.subList(0, limit - 1);
    }

    @SuppressWarnings("unchecked")
    public List<CampaignResponseDailyCountDto> findDailyCampaignViseResponseCount(Date from, Date to, List<Long> campaignIds) {

        List<CampaignResponseDailyCountDto> results = new ArrayList<>();

        for (CampaignType campaignType : CampaignType.values()) {
            Query query = getCurrentSession().createQuery("SELECT count(cr.id) AS responseCount, date(cr.receivedTime) AS date, cr.campaign.id AS campaignId FROM " + campaignType.getResponseClass().getSimpleName() + " cr WHERE (cr.receivedTime BETWEEN :fromDate AND :toDate) AND (cr.campaign.id IN (:campaignIds)) GROUP BY DATE(cr.receivedTime), cr.campaign.id");
            query.setParameter("fromDate", from);
            query.setParameter("toDate", to);
            query.setParameterList("campaignIds", campaignIds);
            query.setResultTransformer(Transformers.aliasToBean(CampaignResponseDailyCountDto.class));
            results.addAll(query.list());
        }

        return results;
    }

    @SuppressWarnings("unchecked")
    public List<TotalResponseDailyCountDto> findDailyAllResponseCount(Date from, Date to, User user) {
        List<TotalResponseDailyCountDto> result;

        if (user  == null) {
            result = getCurrentSession().createCriteria(CampaignResponse.class)
                    .setProjection(Projections.projectionList().add(Projections.rowCount(), "count")
                            .add(Projections.sqlGroupProjection("date(" + recievedTimeColumnName
                                    + ") date", "date", new String[]{"date"}, new Type[]{StandardBasicTypes.DATE})))
                    .setResultTransformer(Transformers.aliasToBean(TotalResponseDailyCountDto.class)).list();
        } else {
            result = new ArrayList<>();
            for (CampaignType campaignType : CampaignType.values()) {
                result.addAll(getCurrentSession().createCriteria(campaignType.getResponseClass())
                        .createAlias("campaign", "campaign")
                        .add(Restrictions.eq("campaign.user", user))
                        .setProjection(Projections.projectionList().add(Projections.rowCount(), "count")
                                .add(Projections.sqlGroupProjection("date(" + recievedTimeColumnName
                                        + ") date", "date", new String[]{"date"}, new Type[]{StandardBasicTypes.DATE})))
                        .setResultTransformer(Transformers.aliasToBean(TotalResponseDailyCountDto.class)).list());
            }
        }

        return result;
    }

    public List<TotalResponseDailyCountDto> findDailyResponseCount(Date from, Date to, Campaign campaign) {
        Criteria criteria = getCurrentSession().createCriteria(campaign.getCampaignType().getResponseClass())
                .setProjection(Projections.projectionList().add(Projections.rowCount(), "count")
                        .add(Projections.sqlGroupProjection("date(" + recievedTimeColumnName
                                + ") date", "date", new String[]{"date"}, new Type[]{StandardBasicTypes.DATE})))
                .add(Restrictions.eq("campaign", campaign))
                .setResultTransformer(Transformers.aliasToBean(TotalResponseDailyCountDto.class));

        return criteria.list();
    }
}
