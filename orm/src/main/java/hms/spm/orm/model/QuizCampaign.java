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

import org.hibernate.annotations.Index;

import javax.persistence.*;
import java.io.Serializable;
import java.util.List;

/**
 * Created by kusala on 11/23/15.
 */
@Entity
@Table(name = "quiz_campaign")
@org.hibernate.annotations.Table(
        appliesTo = "quiz_campaign",
        indexes = {
                @Index(name="keyword_short_code_id_index", columnNames = {"keyword", "short_code_id"}),
                @Index(name="status_index", columnNames = {"status"})
        }
)
public class QuizCampaign extends Campaign implements Serializable {

    private static final long serialVersionUID = -528895873924480137L;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "quizCampaign"/*, cascade= CascadeType.ALL, orphanRemoval = true*/)
    private List<Question> questions;

    @Column(name = "winner_selection_method")
    private WinnerSelectionMethod winnerSelectionMethod;

    @Column(name = "winner_position")
    private Integer winnerPosition;

    @Column(name = "activeQuestionSetting")
    private ActiveQuestionSetting activeQuestionSetting;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "active_question_id")
    private Question activeQuestion;

    public QuizCampaign() {
        super(CampaignType.QUIZ);
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public void setQuestions(List<Question> questions) {
        this.questions = questions;
    }

    public WinnerSelectionMethod getWinnerSelectionMethod() {
        return winnerSelectionMethod;
    }

    public void setWinnerSelectionMethod(WinnerSelectionMethod winnerSelectionMethod) {
        this.winnerSelectionMethod = winnerSelectionMethod;
    }

    public Integer getWinnerPosition() {
        return winnerPosition;
    }

    public void setWinnerPosition(Integer winnerPosition) {
        this.winnerPosition = winnerPosition;
    }

    public ActiveQuestionSetting getActiveQuestionSetting() {
        return activeQuestionSetting;
    }

    public void setActiveQuestionSetting(ActiveQuestionSetting activeQuestionSetting) {
        this.activeQuestionSetting = activeQuestionSetting;
    }

    public Question getActiveQuestion() {
        return activeQuestion;
    }

    public void setActiveQuestion(Question activeQuestion) {
        this.activeQuestion = activeQuestion;
    }

    public enum WinnerSelectionMethod {
        RANDOM("Random Winner"),
        POSITION_BASED("Position");

        String displayName;
        WinnerSelectionMethod(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public enum ActiveQuestionSetting {
        SELECT_MANUALLY("Set Manually"),
        SCHEDULED("Timed Questions");

        String displayName;
        ActiveQuestionSetting(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return this.displayName;
        }
    }
}
