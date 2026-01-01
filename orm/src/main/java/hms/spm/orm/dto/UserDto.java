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
 * @Since 11/8/16 4:23 PM
 */

package hms.spm.orm.dto;

import hms.spm.orm.model.UserCategory;
import hms.spm.orm.model.UserStatus;

public class UserDto {

    private long id;
    private String name;
    private String email;
    private UserStatus status;
    private long userCategoryId;
    private String getUserCategoryName;

    public UserDto(long id, String name, String email, UserStatus status, UserCategory userCategory) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.status = status;
        this.userCategoryId = userCategory.getId();
        this.getUserCategoryName = userCategory.getName();
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public UserStatus getStatus() {
        return status;
    }

    public long getUserCategoryId() {
        return userCategoryId;
    }

    public String getGetUserCategoryName() {
        return getUserCategoryName;
    }
}
