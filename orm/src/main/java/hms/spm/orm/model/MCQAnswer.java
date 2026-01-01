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
 */
package hms.spm.orm.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Comparator;

/**
 * @author Yasitha Thilakaratne
 * @since 7/4/16 05:22 PM
 */
@Entity
@Table(name = "mcq_answer")
public class MCQAnswer implements Serializable {

    private static final long serialVersionUID = 4529218038655607802L;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id")
    private Long id;

    @Column(name = "choice_code")
    private String choiceCode;

    @Column(name = "choice")
    private String choice;

    @Column(name = "is_correct")
    private boolean isCorrect;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private MCQAnswerStatus status;

    @ManyToOne
    @JoinColumn(name = "question_id")
    private MultiChoiceQuestion multiChoiceQuestion;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getChoiceCode() {
        return choiceCode;
    }

    public void setChoiceCode(String choiceCode) {
        this.choiceCode = choiceCode;
    }

    public String getChoice() {
        return choice;
    }

    public void setChoice(String choice) {
        this.choice = choice;
    }

    public MultiChoiceQuestion getMultiChoiceQuestion() {
        return multiChoiceQuestion;
    }

    public void setMultiChoiceQuestion(MultiChoiceQuestion multiChoiceQuestion) {
        this.multiChoiceQuestion = multiChoiceQuestion;
    }

    public boolean isCorrect() {
        return isCorrect;
    }

    public void setCorrect(boolean isCorrect) {
        this.isCorrect = isCorrect;
    }

    public MCQAnswerStatus getStatus() {
        return status;
    }

    public void setStatus(MCQAnswerStatus status) {
        this.status = status;
    }

    public static Comparator<MCQAnswer> mcqAnswerComparator = new Comparator<MCQAnswer>() {
        @Override
        public int compare(MCQAnswer o1, MCQAnswer o2) {
            return o1.getChoice().compareTo(o2.getChoice());
        }
    };

    public enum MCQAnswerStatus {
        ENABLED,
        DISABLED
    }
}
