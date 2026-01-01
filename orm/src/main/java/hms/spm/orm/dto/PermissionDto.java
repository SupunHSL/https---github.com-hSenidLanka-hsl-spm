package hms.spm.orm.dto;

public class PermissionDto {
    long id;
    String name;
    String description;

    public PermissionDto(long id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    public PermissionDto() {
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}
