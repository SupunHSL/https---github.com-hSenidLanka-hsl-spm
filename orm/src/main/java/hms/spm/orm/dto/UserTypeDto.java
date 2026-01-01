package hms.spm.orm.dto;

import java.util.List;

/**
 * Created by yasitha on 11/30/15.
 */
public class UserTypeDto {

    long id;
    String name;
    List<PermissionDto> permissionDtos;

    public UserTypeDto (long id, String name, List<PermissionDto> permissionDtos) {
        this.id = id;
        this.name = name;
        this.permissionDtos = permissionDtos;
    }

    public  UserTypeDto() {
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<PermissionDto> getPermissionDtos() {
        return permissionDtos;
    }
}
