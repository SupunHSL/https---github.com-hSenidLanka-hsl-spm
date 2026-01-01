package hms.spm.orm.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.List;

import static javax.persistence.GenerationType.AUTO;
import static javax.persistence.GenerationType.IDENTITY;

@Entity
@Table(name = "permission")
public class Permission implements Serializable {

    private static final long serialVersionUID = -1550816135594806834L;

    public static final String ROLE_LOGIN = "ROLE_LOGIN";
    public static final String ROLE_VIEW_CAMPAIGNS = "ROLE_VIEW_CAMPAIGNS";
    public static final String ROLE_EDIT_CAMPAIGNS = "ROLE_EDIT_CAMPAIGNS";
    public static final String ROLE_VIEW_USERS = "ROLE_VIEW_USERS";
    public static final String ROLE_EDIT_USERS = "ROLE_EDIT_USERS";
    public static final String ROLE_VIEW_SHORT_CODES = "ROLE_VIEW_SHORT_CODES";
    public static final String ROLE_EDIT_SHORT_CODES = "ROLE_EDIT_SHORT_CODES";
    public static final String ROLE_ViEW_REPORTS = "ROLE_ViEW_REPORTS";
    public static final String ROLE_VIEW_USSD_PROMOS = "ROLE_VIEW_USSD_PROMOS";
    public static final String ROLE_EDIT_USSD_PROMOS = "ROLE_EDIT_USSD_PROMOS";

    public static final String ROLE_LOGIN_CHECK = "hasRole('" + ROLE_LOGIN + "')";
    public static final String ROLE_VIEW_CAMPAIGNS_CHECK = "hasRole('" + ROLE_VIEW_CAMPAIGNS + "')";
    public static final String ROLE_EDIT_CAMPAIGNS_CHECK = "hasRole('" + ROLE_EDIT_CAMPAIGNS + "')";
    public static final String ROLE_VIEW_USERS_CHECK = "hasRole('" + ROLE_VIEW_USERS + "')";
    public static final String ROLE_EDIT_USERS_CHECK = "hasRole('" + ROLE_EDIT_USERS + "')";
    public static final String ROLE_VIEW_SHORT_CODES_CHECK = "hasRole('" + ROLE_VIEW_SHORT_CODES + "')";
    public static final String ROLE_EDIT_SHORT_CODES_CHECK = "hasRole('" + ROLE_EDIT_SHORT_CODES + "')";
    public static final String ROLE_ViEW_REPORTS_CHECK = "hasRole('" + ROLE_ViEW_REPORTS + "')";
    public static final String ROLE_VIEW_USSD_PROMOS_CHECK = "hasRole('" + ROLE_VIEW_USSD_PROMOS + "')";
    public static final String ROLE_EDIT_USSD_PROMOS_CHECK = "hasRole('" + ROLE_EDIT_USSD_PROMOS + "')";

    @Id
    @GeneratedValue(strategy = AUTO)
    @Column(name = "id", unique = true, nullable = false)
    private Long id;

    @Column(name = "permission_name", unique = true, nullable = false)
    private String name;

    @Column(name = "description")
    private String description;

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "permissionList")
    private List<UserCategory> userCategoryList;

    @OneToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "depends_on_permission_id", nullable = true)
    private Permission dependsOn;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Permission getDependsOn() {
        return dependsOn;
    }

    public void setDependsOn(Permission dependsOn) {
        this.dependsOn = dependsOn;
    }

    public List<UserCategory> getUserCategoryList() {
        return userCategoryList;
    }

    public void setUserCategoryList(List<UserCategory> userCategoryList) {
        this.userCategoryList = userCategoryList;
    }

    public enum PermissionEnum {
        ROLE_LOGIN,
        ROLE_VIEW_CAMPAIGNS,
        ROLE_EDIT_CAMPAIGNS,
        ROLE_VIEW_USERS,
        ROLE_EDIT_USERS,
        ROLE_VIEW_SHORT_CODES,
        ROLE_EDIT_SHORT_CODES,
        ROLE_ViEW_REPORTS,
        ROLE_VIEW_USSD_PROMOS,
        ROLE_EDIT_USSD_PROMOS
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Permission that = (Permission) o;

        if (name != null ? !name.equals(that.name) : that.name != null) return false;

        return true;
    }

    @Override
    public int hashCode() {
        return name != null ? name.hashCode() : 0;
    }
}
