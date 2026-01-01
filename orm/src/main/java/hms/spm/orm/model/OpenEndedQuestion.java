package hms.spm.orm.model;

import javax.persistence.*;
import java.util.Date;
import java.util.Set;

/**
 * @author Yasitha Thilakaratne
 * @since 7/5/16 11:48 AM
 */
@Entity
@DiscriminatorValue("Open Ended Question")
public class OpenEndedQuestion extends Question{

    private static final long serialVersionUID = -1494844463275259548L;

    @OneToMany(fetch = FetchType.EAGER, mappedBy = "question", cascade= CascadeType.ALL)
    private Set<OEAnswer> answers;

    public OpenEndedQuestion() {
        super(QuestionType.OPEN_ENDED);
    }

    public OpenEndedQuestion(String question, QuizCampaign quizCampaign) {
        super(question, QuestionType.OPEN_ENDED, quizCampaign);
    }

    public Set<OEAnswer> getAnswers() {
        return answers;
    }

    public void setAnswers(Set<OEAnswer> answers) {
        this.answers = answers;
    }
}
