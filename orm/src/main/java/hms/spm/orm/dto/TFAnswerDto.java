package hms.spm.orm.dto;

/**
 * Created by yasitha on 7/13/16.
 */
public class TFAnswerDto {

    private long QuestionId;
    private boolean answer;
    private String correctResponse;
    private String incorrectResponse;

    public TFAnswerDto(long questionId, boolean answer, String correctResponse, String incorrectResponse) {
        QuestionId = questionId;
        this.answer = answer;
        this.correctResponse = correctResponse;
        this.incorrectResponse = incorrectResponse;
    }

    public long getQuestionId() {
        return QuestionId;
    }

    public boolean isAnswer() {
        return answer;
    }

    public String getCorrectResponse() {
        return correctResponse;
    }

    public String getIncorrectResponse() {
        return incorrectResponse;
    }
}
