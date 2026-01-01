package hms.spm.orm.dto;

public class UserNameDto {
    private long id;
    private String userName;

    public UserNameDto() {
    }

    public UserNameDto(long id, String userName) {
        this.id = id;
        this.userName = userName;
    }

    public long getId() {
        return id;
    }

    public String getUserName() {
        return userName;
    }
}
