package hms.spm.orm.model;

import javax.persistence.*;
import java.util.Date;

/**
 * @author Yasitha Thilakaratne
 * @since 7/5/16 01:16 PM
 */
@Entity
@Table(name = "quiz_campaign_response")
public class QuizCampaignResponse extends CampaignResponse {

    private static final long serialVersionUID = -5022386860277110978L;

    @Column(name = "is_correct")
    private boolean isCorrect;

    @ManyToOne
    @JoinColumn(name = "question_id")
    private Question question;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mcq_answer_id")
    private MCQAnswer mcqAnswer;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "open_ended_answer_id")
    private OEAnswer oeAnswer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id")
    private QuizCampaign campaign;

    public QuizCampaign getCampaign() {
        return campaign;
    }

    public void setCampaign(QuizCampaign campaign) {
        this.campaign = campaign;
    }

    public Question getQuestion() {
        return question;
    }

    public void setQuestion(Question question) {
        this.question = question;
    }

    public boolean getIsCorrect() {
        return isCorrect;
    }

    public void setIsCorrect(boolean isCorrect) {
        this.isCorrect = isCorrect;
    }

    public MCQAnswer getMcqAnswer() {
        return mcqAnswer;
    }

    public void setMcqAnswer(MCQAnswer mcqAnswer) {
        this.mcqAnswer = mcqAnswer;
    }

    public OEAnswer getOeAnswer() {
        return oeAnswer;
    }

    public void setOeAnswer(OEAnswer oeAnswer) {
        this.oeAnswer = oeAnswer;
    }

    public QuizCampaignResponse(String phoneNumber, String response, Date receivedTime, long corelationId,
                                QuizCampaign campaign, String mtMsg, Question question) {
        super(phoneNumber, response, receivedTime, corelationId, campaign, mtMsg);
        this.question = question;
        this.campaign = campaign;
    }

    public QuizCampaignResponse() {
    }
}
