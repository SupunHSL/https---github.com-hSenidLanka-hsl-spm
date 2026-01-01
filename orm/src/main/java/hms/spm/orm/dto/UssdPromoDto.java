package hms.spm.orm.dto;

import java.util.Date;

/**
 * Created by yasitha on 6/6/16.
 */
public class UssdPromoDto {

    private long id;
    private String name;
    private Date createdDate;
    private String user;
    private String ussdServiceCode;
    private String status;

    public UssdPromoDto(long id, String name, Date createdDate, String user, String ussdServiceCode, String status) {
        this.id = id;
        this.name = name;
        this.createdDate = createdDate;
        this.user = user;
        this.ussdServiceCode = ussdServiceCode;
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Date getCreatedDate() {
        return createdDate;
    }

    public String getUser() {
        return user;
    }

    public String getUssdServiceCode() {
        return ussdServiceCode;
    }

    public String getStatus() {
        return status;
    }
}
