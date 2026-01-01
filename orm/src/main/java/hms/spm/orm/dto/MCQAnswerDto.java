package hms.spm.orm.dto;

/**
 * Created by yasitha on 7/8/16.
 */
public class MCQAnswerDto {

    private long id;
    private String choiceCode;
    private String choice;
    private boolean isCorrect;
    private String status;

    public MCQAnswerDto(long id, String choiceCode, String choice, boolean isCorrect, String status) {
        this.id = id;
        this.choiceCode = choiceCode;
        this.choice = choice;
        this.isCorrect = isCorrect;
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public String getChoiceCode() {
        return choiceCode;
    }

    public String getChoice() {
        return choice;
    }

    public boolean isCorrect() {
        return isCorrect;
    }

    public String getStatus() {
        return status;
    }
}
