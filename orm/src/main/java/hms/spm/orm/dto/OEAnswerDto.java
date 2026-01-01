package hms.spm.orm.dto;

/**
 * Created by yasitha on 7/8/16.
 */
public class OEAnswerDto {

    private long id;
    private String answer;
    private String status;

    public OEAnswerDto(long id, String answer, String status) {
        this.id = id;
        this.answer = answer;
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public String getAnswer() {
        return answer;
    }

    public String getStatus() {
        return status;
    }
}
