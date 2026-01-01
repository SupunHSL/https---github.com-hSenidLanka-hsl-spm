package hms.spm.orm.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Comparator;

/**
 * @author Yasitha Thilakaratne
 * @since 7/4/16 05:46 PM
 */
@Entity
@Table(name = "open_ended_answer")
public class OEAnswer implements Serializable {

    private static final long serialVersionUID = 3394044088065820984L;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id")
    private Long id;

    @Column(name = "answer")
    private String answer;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private OEAnswerStatus status;

    @ManyToOne
    @JoinColumn(name = "question_id")
    private OpenEndedQuestion question;

    public Long getId() {
        return id;
    }

    public String getAnswer() {
        return answer;
    }

    public OpenEndedQuestion getQuestion() {
        return question;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public void setQuestion(OpenEndedQuestion question) {
        this.question = question;
    }

    public OEAnswerStatus getStatus() {
        return status;
    }

    public void setStatus(OEAnswerStatus status) {
        this.status = status;
    }

    public static Comparator<OEAnswer> oeAnswerComparator = new Comparator<OEAnswer>() {
        @Override
        public int compare(OEAnswer o1, OEAnswer o2) {
            return o1.getAnswer().compareTo(o1.getAnswer());
        }
    };

    public enum OEAnswerStatus {
        ENABLED,
        DISABLED
    }
}
