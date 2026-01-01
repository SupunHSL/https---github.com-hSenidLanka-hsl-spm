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
 * @Since 11/8/16 11:55 AM
 */

package hms.spm.orm.dto;

import hms.spm.orm.model.User;

public class ShortCodeDto {

    private long id;
    private String code;
    private String status;
    private String type;
    private Long userId;
    private String userName;

    public ShortCodeDto(long id, String code, String status, String type, Long userId, String userName) {
        this.id = id;
        this.code = code;
        this.status = status;
        this.type = type;
        this.userId = userId;
        this.userName = userName;
    }

    public long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getStatus() {
        return status;
    }

    public String getType() {
        return type;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }
}
