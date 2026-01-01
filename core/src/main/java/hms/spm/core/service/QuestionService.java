package hms.spm.core.service;

import hms.spm.orm.model.Question;
import hms.spm.orm.model.QuizCampaign;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * @author Yasitha Thilakaratne
 * @since 7/5/16 12:25 AM
 */
@Service("questionService")
@Transactional
public interface QuestionService {

    Question getQuestionById(long id);

    List<Question> getAllQuestionsByCampaign(QuizCampaign quizCampaign);

    /**
     * @param quizCampaign owning quiz campaign
     * @param question     set null to ignore
     * @param limit        Set null to get all values from database
     * @param offset       set null to ignore
     * @param order        set null to ignore
     * @param orderField   set null to ignore
     * @return all questions of campaign excluding in DELETED state
     */
    List<Question> getNonDeletedQuestionsByCampaign(QuizCampaign quizCampaign, String question, Integer limit,
                                                    Integer offset,
                                                    String order, String orderField);

    long getNonDeletedQuestionCountByCampaign(QuizCampaign quizCampaign, String question);

    void createQuestion(Question question);

    void updateQuestion(Question question);

    void deleteQuestion(long questionId);

    /**
     *
     * @param quizCampaign owning quiz campaign
     * @return question where current timestamp is in between active time duration of the question
     */
    Question getTimedQuestionForCurrentTimeStamp(QuizCampaign quizCampaign);

    boolean isOverlappingTimeRange(QuizCampaign quizCampaign, Date from, Date to);
}
