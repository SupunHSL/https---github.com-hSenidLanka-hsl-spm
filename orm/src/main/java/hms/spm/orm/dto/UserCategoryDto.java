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
 * @Since 11/8/16 5:04 PM
 */

package hms.spm.orm.dto;

import hms.spm.orm.model.Permission;

import java.util.ArrayList;
import java.util.List;

public class UserCategoryDto {
    private long id;
    private String name;
    private List<String> permissionList;
    private List<Long> permissionIdList;

    public UserCategoryDto(long id, String name, List<Permission> permissions) {
        this.id = id;
        this.name = name;
        permissionList = new ArrayList<>();
        permissionIdList = new ArrayList<>();
        for (Permission permission: permissions) {
            permissionList.add(permission.getDescription());
            permissionIdList.add(permission.getId());
        }
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<String> getPermissionList() {
        return permissionList;
    }

    public List<Long> getPermissionIdList() {
        return permissionIdList;
    }
}
