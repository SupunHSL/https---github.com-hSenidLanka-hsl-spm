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

import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import java.io.Serializable;
import java.util.Date;

/**
 * @author Yasitha Thilakaratne
 * @since 7/4/16 05:12 PM
 */
@Entity
@DiscriminatorValue("True False Question")
public class TrueFalseQuestion extends Question implements Serializable {

    private static final long serialVersionUID = -1632741409470085029L;

    @Column(name = "tf_answer")
    private boolean answer;

    @Column(name = "tf_correct_response")
    private String correctResponse;

    @Column(name = "tf_incorrect_response")
    private String incorrectResponse;

    public TrueFalseQuestion() {
        super(QuestionType.TRUE_FALSE);
    }

    public TrueFalseQuestion(String question, QuizCampaign quizCampaign) {
        super(question, QuestionType.TRUE_FALSE, quizCampaign);
    }



    public boolean isAnswer() {
        return answer;
    }

    public void setAnswer(boolean answer) {
        this.answer = answer;
    }

    public String getCorrectResponse() {
        return correctResponse;
    }

    public void setCorrectResponse(String correctResponse) {
        this.correctResponse = correctResponse;
    }

    public String getIncorrectResponse() {
        return incorrectResponse;
    }

    public void setIncorrectResponse(String incorrectResponse) {
        this.incorrectResponse = incorrectResponse;
    }
}
