package hms.spm.orm.model;

import javax.persistence.*;
import java.util.Date;
import java.util.Set;

/**
 * @author Yasitha Thilakaratne
 * @since 7/4/16 04:48 PM
 */
@Entity
@DiscriminatorValue("MultiChoice Question")
public class MultiChoiceQuestion extends Question {

    private static final long serialVersionUID = 8003866212011864276L;

    @OneToMany(fetch = FetchType.EAGER, mappedBy = "multiChoiceQuestion", cascade= CascadeType.ALL)
    private Set<MCQAnswer> MCQAnswers;

    public MultiChoiceQuestion() {
        super(QuestionType.MULTI_CHOICE);
    }

    public MultiChoiceQuestion(String question, QuizCampaign quizCampaign) {
        super(question, QuestionType.MULTI_CHOICE, quizCampaign);
    }

    public Set<MCQAnswer> getMCQAnswers() {
        return MCQAnswers;
    }

    public void setMCQAnswers(Set<MCQAnswer> MCQAnswers) {
        this.MCQAnswers = MCQAnswers;
    }
}
