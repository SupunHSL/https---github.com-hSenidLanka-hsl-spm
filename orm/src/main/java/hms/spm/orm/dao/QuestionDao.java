package hms.spm.orm.dao;

import hms.spm.orm.model.Question;
import hms.spm.orm.model.QuizCampaign;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * @author Yasitha Thilakaratne
 * @since 7/5/16 11:48 AM
 */
@Repository("questionDao")
public interface QuestionDao extends UniversalDao<Question> {

    Question findQuestionById(long id);

    List<Question> findAllQuestionsByCampaign(QuizCampaign quizCampaign);

    /**
     * @param quizCampaign quizCampaign owning quiz campaign
     * @param question     set null to ignore
     * @param limit        Set null to get all values from database
     * @param offset       set null to ignore
     * @param order        set null to ignore
     * @param orderField   set null to ignore
     * @return all questions of campaign excluding in DELETED state
     */
    List<Question> findNonDeletedQuestionsByCampaign(QuizCampaign quizCampaign, String question, Integer limit,
                                                     Integer offset, String order, String orderField);

    long findNonDeletedQuestionCountByCampaign(QuizCampaign quizCampaign, String question);

    Question findQuestionByDate(QuizCampaign quizCampaign, Date date);

    boolean isOverlappingTimeRange(QuizCampaign quizCampaign, Date from, Date to);
}
