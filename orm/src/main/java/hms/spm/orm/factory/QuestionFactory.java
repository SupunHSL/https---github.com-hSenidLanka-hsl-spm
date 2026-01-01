/*
 * (C) Copyright 2016 hSenid Mobile Solutions (Pvt) Limited.
 * All Rights Reserved.
 * <p/>
 * These materials are unpublished, proprietary, confidential source code of
 * hSenid Mobile Solutions (Pvt) Limited and constitute a TRADE SECRET
 * of hSenid Mobile Solutions (Pvt) Limited.
 * <p/>
 * hSenid Mobile Solutions (Pvt) Limited retains all title to and intellectual
 * property rights in these materials.
 *
 * @Author Yasitha Thilakaratne
 * @Since 12/20/16 9:40 AM
 */

package hms.spm.orm.factory;

import hms.spm.orm.model.*;

public class QuestionFactory {

    public static <Q extends Question> Q createQuestion(Question.QuestionType questionType) throws IllegalArgumentException {
        Question question = null;

        if (questionType == null) {
            throw new IllegalArgumentException("Invalid question type");
        }

        switch (questionType) {
            case TRUE_FALSE:
                question = new TrueFalseQuestion();
                break;
            case MULTI_CHOICE:
                question = new MultiChoiceQuestion();
                break;
            case OPEN_ENDED:
                question = new OpenEndedQuestion();
                break;
        }
        return (Q) question;
    }

    public static <Q extends Question> Q createQuestion(Question.QuestionType questionType, String questionText, QuizCampaign quizCampaign)
            throws IllegalArgumentException {
        Question question = null;

        if (questionType == null) {
            throw new IllegalArgumentException("Invalid question type");
        }

        switch (questionType) {
            case TRUE_FALSE:
                question = new TrueFalseQuestion(questionText, quizCampaign);
                break;
            case MULTI_CHOICE:
                question = new MultiChoiceQuestion(questionText, quizCampaign);
                break;
            case OPEN_ENDED:
                question = new OpenEndedQuestion(questionText, quizCampaign);
                break;
        }
        return (Q) question;
    }
}
