package hms.spm.orm.model;

import org.hibernate.annotations.Index;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * Created by yasitha on 7/4/16.
 */
@Entity
@Table(name = "question")
@DiscriminatorColumn(
        name = "question_type",
        discriminatorType = DiscriminatorType.STRING
)
@org.hibernate.annotations.Table(
        appliesTo = "question",
        indexes = {
                @Index(name = "status_index", columnNames = {"status"}),
                @Index(name = "start_time_index", columnNames = {"start_time"}),
                @Index(name = "end_time_index", columnNames = {"end_time"})
        }
)
public abstract class Question implements Serializable {

    private static final long serialVersionUID = 3062470838118018501L;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id")
    private Long id;

    @Column(name = "question")
    private String question;

    @Enumerated(EnumType.STRING)
    @Column(name = "type")
    private QuestionType questionType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private QuestionStatus status;

    @ManyToOne
    @JoinColumn(name = "campaign_id")
    private QuizCampaign quizCampaign;

    @Column(name = "start_time")
    private Date startTime;

    @Column(name = "end_time")
    private Date endTime;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "winning_response_id")
    private QuizCampaignResponse winningResponse;

    public Question(QuestionType questionType) {
        this.questionType = questionType;
    }

    public Question(String question, QuestionType questionType, QuizCampaign quizCampaign) {
        this.question = question;
        this.questionType = questionType;
        this.quizCampaign = quizCampaign;
    }

    public Question() {
    }

    public String getQuestion() {
        return question;
    }

    public QuestionType getQuestionType() {
        return questionType;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public void setQuestionType(QuestionType questionType) {
        this.questionType = questionType;
    }

    public QuestionStatus getStatus() {
        return status;
    }

    public void setStatus(QuestionStatus status) {
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public QuizCampaign getQuizCampaign() {
        return quizCampaign;
    }

    public void setQuizCampaign(QuizCampaign quizCampaign) {
        this.quizCampaign = quizCampaign;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public QuizCampaignResponse getWinningResponse() {
        return winningResponse;
    }

    public void setWinningResponse(QuizCampaignResponse winningResponse) {
        this.winningResponse = winningResponse;
    }

    public enum QuestionType {
        TRUE_FALSE("True False question"),
        MULTI_CHOICE("Multi choice question"),
        OPEN_ENDED("Open ended question");

        String displayName;

        QuestionType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getName() {
            return this.name();
        }
    }

    public enum QuestionStatus {
        ENABLED,
        DISABLED,
        DELETED
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Question question1 = (Question) o;

        if (id != question1.id) return false;
        if (question != null ? !question.equals(question1.question) : question1.question != null) return false;
        if (questionType != question1.questionType) return false;
        if (quizCampaign != null ? !quizCampaign.equals(question1.quizCampaign) : question1.quizCampaign != null) {
            return false;
        }

        return true;
    }

    @Override
    public int hashCode() {
        int result = (int) (id ^ (id >>> 32));
        result = 31 * result + (question != null ? question.hashCode() : 0);
        result = 31 * result + (questionType != null ? questionType.hashCode() : 0);
        result = 31 * result + (quizCampaign != null ? quizCampaign.hashCode() : 0);
        return result;
    }
}
