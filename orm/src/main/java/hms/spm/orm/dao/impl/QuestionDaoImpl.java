package hms.spm.orm.dao.impl;

import hms.spm.orm.dao.QuestionDao;
import hms.spm.orm.model.Question;
import hms.spm.orm.model.QuizCampaign;
import org.hibernate.Criteria;
import org.hibernate.NonUniqueObjectException;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.criterion.Criterion;
import org.hibernate.criterion.Projections;
import org.hibernate.criterion.Restrictions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * @author Yasitha Thilakaratne
 * @since 7/5/16 11:46 AM
 */
@Repository("questionDao")
public class QuestionDaoImpl extends UniversalDaoImpl<Question> implements QuestionDao {

    Logger logger = LoggerFactory.getLogger(QuestionDaoImpl.class);

    public Question findQuestionById(long id) {
        Session session = getCurrentSession();

        return (Question) session.createCriteria(Question.class).add(Restrictions.eq("id",
                id)).uniqueResult();
    }

    @SuppressWarnings("unchecked")
    public List<Question> findAllQuestionsByCampaign(QuizCampaign quizCampaign) {
        Session session = getCurrentSession();
        Query query = session.createQuery("FROM Question WHERE quizCampaign= :quizCampaign");

        return query.list();
    }

    @SuppressWarnings("unchecked")
    public List<Question> findNonDeletedQuestionsByCampaign(QuizCampaign quizCampaign, String question, Integer limit,
                                                            Integer offset, String order, String orderField) {
        Session session = getCurrentSession();

        StringBuilder hql = new StringBuilder("FROM Question WHERE quizCampaign= :quizCampaign AND status != :status");

        if (question != null && !question.isEmpty()) {
            hql.append(" AND question like :question");
        }

        if (order != null && !order.isEmpty() && orderField != null && !orderField.isEmpty()) {
            hql.append(" ORDER BY ").append(orderField).append(" ").append(order);
        }
        Query query = session.createQuery(hql.toString());

        query.setParameter("quizCampaign", quizCampaign);
        query.setParameter("status", Question.QuestionStatus.DELETED);
        if (question != null && !question.isEmpty()) {
            query.setParameter("question", '%' + question + '%');
        }

        if (limit != null) {
            query.setMaxResults(limit);
        }
        if (offset != null) {
            query.setFirstResult(offset);
        }

        return query.list();
    }

    public long findNonDeletedQuestionCountByCampaign(QuizCampaign quizCampaign, String question) {
        Session session = getCurrentSession();

        StringBuilder hql = new StringBuilder(
                "SELECT COUNT(*) FROM Question WHERE quizCampaign= :quizCampaign AND status != :status");

        if (question != null && !question.isEmpty()) {
            hql.append(" AND question= :question");
        }

        Query query = session.createQuery(hql.toString());

        query.setParameter("quizCampaign", quizCampaign);
        query.setParameter("status", Question.QuestionStatus.DELETED);
        if (question != null && !question.isEmpty()) {
            query.setParameter("question", question);
        }

        return (Long) query.uniqueResult();
    }

    public Question findQuestionByDate(QuizCampaign quizCampaign, Date date) {
        Session session = getCurrentSession();

        String hql =
                "FROM Question WHERE quizCampaign= :quizCampaign AND status != :status AND startTime <= :date AND endTime >= :date";

        Query query = session.createQuery(hql);

        query.setParameter("quizCampaign", quizCampaign);
        query.setParameter("status", Question.QuestionStatus.DELETED);
        query.setParameter("date", date);

        try {
            return (Question) query.uniqueResult();
        } catch (NonUniqueObjectException nue) {
            logger.error("Database integrity failed ", nue);
            return (Question) query.list().get(0);
        }
    }

    public boolean isOverlappingTimeRange(QuizCampaign quizCampaign, Date fromDate, Date toDate) {
        Session session = getCurrentSession();

        Criteria criteria = session.createCriteria(Question.class).setProjection(Projections.rowCount())
                .add(Restrictions.ne("status", Question.QuestionStatus.DELETED))
                .add(Restrictions.le("startTime", toDate)).add(Restrictions.ge("endTime", fromDate));

        return (Long) criteria.uniqueResult() > 0;
    }
}
