package hms.spm.core.service.impl;

import hms.spm.core.service.CampaignManagementException;
import hms.spm.core.service.CampaignService;
import hms.spm.core.service.error.handling.ErrorCode;
import hms.spm.core.service.QuestionService;
import hms.spm.orm.dao.QuestionDao;
import hms.spm.orm.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * @author Yasitha Thilakaratne
 * @since 7/5/16 12:27 AM
 */
@Service("questionService")
@Transactional
public class QuestionServiceImpl implements QuestionService {

    @Autowired
    QuestionDao questionDao;

    @Value("${max.questions.per.campaign:0}")
    int maxQuestionsPerCampaign;

    @Value("${max.answers.per.question:0}")
    int maxAnswersPerQuestion;

    @Autowired
    CampaignService campaignService;

    public Question getQuestionById(long id) {
        return questionDao.findQuestionById(id);
    }

    public List<Question> getAllQuestionsByCampaign(QuizCampaign quizCampaign) {
        return questionDao.findAllQuestionsByCampaign(quizCampaign);
    }

    public List<Question> getNonDeletedQuestionsByCampaign(QuizCampaign quizCampaign, String question, Integer limit,
                                                           Integer offset,
                                                           String order, String orderField) {
        return questionDao.findNonDeletedQuestionsByCampaign(quizCampaign, question, limit, offset, order, orderField);
    }

    public long getNonDeletedQuestionCountByCampaign(QuizCampaign quizCampaign, String question) {
        return questionDao.findNonDeletedQuestionCountByCampaign(quizCampaign, question);
    }

    public void createQuestion(Question question) {
        validateQuestion(question);
        validateQuestionActiveDuration(question);
        question.setStatus(Question.QuestionStatus.ENABLED);
        questionDao.save(question);
    }

    public void updateQuestion(Question question) {
        validateQuestion(question);
        validateQuestionStatus(question);
        questionDao.merge(question);
    }

    public void deleteQuestion(long questionId) {
        Question question = questionDao.findQuestionById(questionId);
        question.setStatus(Question.QuestionStatus.DELETED);
        questionDao.merge(question);
    }

    public Question getTimedQuestionForCurrentTimeStamp(QuizCampaign quizCampaign) {
        Date currentTime = new Date();
        Question currentActiveQuestion = quizCampaign.getActiveQuestion();
        if (currentActiveQuestion == null || currentActiveQuestion.getEndTime().before(currentTime)) {
            Question newActiveQuestion = questionDao.findQuestionByDate(quizCampaign, currentTime);
            campaignService.setActiveQuestion(quizCampaign, newActiveQuestion,
                    QuizCampaign.ActiveQuestionSetting.SCHEDULED);
            return newActiveQuestion;
        } else {
            return currentActiveQuestion;
        }
    }

    public boolean isOverlappingTimeRange(QuizCampaign quizCampaign, Date from, Date to) {
        return questionDao.isOverlappingTimeRange(quizCampaign, from, to);
    }

    private void validateQuestion(Question question) {
        if (question == null) {
            throw new CampaignManagementException(ErrorCode.CAMPAIGN_QUESTION_IS_NULL);
        }

        if (question.getQuestion() == null || question.getQuestion().isEmpty()) {
            throw new CampaignManagementException(ErrorCode.CAMPAIGN_QUESTION_TEXT_IS_EMPTY);
        }

        if (question.getQuestionType() == null) {
            throw new CampaignManagementException(ErrorCode.CAMPAIGN_QUESTION_TYPE_IS_NULL);
        }

        if (question instanceof MultiChoiceQuestion) {

            if (((MultiChoiceQuestion) question).getMCQAnswers().isEmpty()) {
                throw new CampaignManagementException(ErrorCode.CAMPAIGN_QUESTION_ANSWERS_ARE_EMPTY);
            }

            if (((MultiChoiceQuestion) question).getMCQAnswers().size() > maxAnswersPerQuestion) {
                throw new CampaignManagementException(ErrorCode.CAMPAIGN_QUESTION_ANSWERS_EXCEEDS_MAX_LIMIT);
            }
        }

        if (question instanceof OpenEndedQuestion) {
            if (((OpenEndedQuestion) question).getAnswers().isEmpty()) {
                throw new CampaignManagementException(ErrorCode.CAMPAIGN_QUESTION_ANSWERS_ARE_EMPTY);
            }

            if (((OpenEndedQuestion) question).getAnswers().size() > maxAnswersPerQuestion) {
                throw new CampaignManagementException(ErrorCode.CAMPAIGN_QUESTION_ANSWERS_EXCEEDS_MAX_LIMIT);
            }
        }
    }

    private void validateQuestionStatus(Question question) {
        if (Question.QuestionStatus.DELETED.equals(question.getStatus())) {
            throw new CampaignManagementException(ErrorCode.CAMPAIGN_QUESTION_IS_DELETED);
        }
    }

    private void validateQuestionActiveDuration(Question question) {
        QuizCampaign quizCampaign = question.getQuizCampaign();
        if (QuizCampaign.ActiveQuestionSetting.SCHEDULED
                .equals(quizCampaign.getActiveQuestionSetting())) {
            if (question.getStartTime() == null || question.getEndTime() == null) {
                throw new CampaignManagementException(ErrorCode.CAMPAIGN_QUESTION_TIME_RANGE_NOT_DEFINED);
            }

            if (questionDao.isOverlappingTimeRange(quizCampaign, question.getStartTime(), question.getEndTime())) {
                throw new CampaignManagementException(ErrorCode.CAMPAIGN_QUESTION_OVERLAPPING_TIME_RANGE);
            }
        }
    }
}
