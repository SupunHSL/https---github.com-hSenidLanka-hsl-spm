package hms.spm.orm.dto;

public class ResponseEntityDto extends JsonResponseDto {

    public enum Status {
        SUCCESS,
        ERROR
    }

    private Status type;
    private String message;

    public ResponseEntityDto (Status type, String message) {
        this.type = type;
        this.message = message;
    }

    public Status getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }
}
