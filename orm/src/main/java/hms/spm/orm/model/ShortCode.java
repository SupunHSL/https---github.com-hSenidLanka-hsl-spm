package hms.spm.orm.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Objects;
import java.util.Set;

/**
 * (C) Copyright 2015 hSenid Mobile Solutions (Pvt) Limited.
 * All Rights Reserved.
 * <p/>
 * These materials are unpublished, proprietary, confidential source code of
 * hSenid Mobile Solutions (Pvt) Limited and constitute a TRADE SECRET
 * of hSenid Mobile Solutions (Pvt) Limited.
 * <p/>
 * hSenid Mobile Solutions (Pvt) Limited retains all title to and intellectual
 * property rights in these materials.
 *
 * @author Sadupa Wijeratne
 * @since 9/9/15 12:26 PM
 */

@Entity
@Table(name = "short_code")
public class ShortCode implements Serializable {

    private static final long serialVersionUID = 3244711290819127427L;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id")
    private long id;

    @Column(name = "code")
    private String code;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private ShortCodeStatus status;

    @Column(name = "type")
    @Enumerated(EnumType.STRING)
    private ShortCodeType type;

    @ManyToOne(cascade=CascadeType.ALL)
    private User user;

    @ManyToMany(cascade = CascadeType.ALL)
    @JoinTable(
            name = "user_shared_short_codes",
            joinColumns = @JoinColumn(name = "short_code_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id"))
    private Set<User> users;

    public ShortCode() {
    }

    public ShortCode(String code, ShortCodeStatus status, ShortCodeType type, User user) {
        this.code = code;
        this.status = status;
        this.type = type;
        this.user = user;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public ShortCodeStatus getStatus() {
        return status;
    }

    public void setStatus(ShortCodeStatus status) {
        this.status = status;
    }

    public ShortCodeType getType() {
        return type;
    }

    public void setType(ShortCodeType type) {
        this.type = type;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Set<User> getUsers() {
        return users;
    }

    public void setUsers(Set<User> users) {this.users = users; }

    @Override
    public String toString() {
        return code;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ShortCode shortCode = (ShortCode) o;
        return Objects.equals(code, shortCode.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    public enum ShortCodeType {
        PRIVATE,
        SHARED
    }

    public enum ShortCodeStatus {
        ENABLED,
        DISABLED
    }
}
