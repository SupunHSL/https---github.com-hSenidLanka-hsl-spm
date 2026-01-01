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
 * @since 9/4/15 5:20 PM
 */

package hms.spm.orm.model;

import org.hibernate.FetchMode;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import javax.persistence.*;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "user")
public class User implements Serializable {

    private static final long serialVersionUID = 7907557244205936381L;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id")
    private long id;

    @Column(name = "username", unique = true, nullable = false)
    private String name;

    @Column(name = "email", nullable = false)
    private String email;

    @Column(name = "password")
    private String password;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private UserStatus status;

    @ManyToOne
    @JoinColumn(name = "user_category_id")
    private UserCategory userCategory;

    @OneToMany(mappedBy = "user", cascade=CascadeType.ALL)
    private Set<ShortCode> privateShortCodes;

    @ManyToMany
    @JoinTable(
            name = "user_shared_short_codes",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "short_code_id"))
    private Set<ShortCode> sharedShortCodes;

    @Column(name = "enabled")
    private boolean enabled;

    public User() {
        sharedShortCodes = new HashSet<ShortCode>(5);
        privateShortCodes = new HashSet<ShortCode>(5);
    }

    public User(String name) {
        this.name = name;
        sharedShortCodes = new HashSet<ShortCode>(5);
        privateShortCodes = new HashSet<ShortCode>(5);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        this.password = passwordEncoder.encode(password);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public UserStatus getStatus() {
        return status;
    }

    public void setStatus(UserStatus status) {
        this.status = status;

        switch (status) {
            case ACTIVE:
                this.setEnabled(true);
                break;
            case INACTIVE:
                this.setEnabled(false);
                break;
            case TERMINATED:
                this.setEnabled(false);
        }
    }

    public UserCategory getUserCategory() {
        return userCategory;
    }

    public void setUserCategory(UserCategory userCategory) {
        this.userCategory = userCategory;
    }

    public Set<ShortCode> getPrivateShortCodes() {
        return privateShortCodes;
    }

    public void addPrivateShortCode(ShortCode shortCode) {
        privateShortCodes.add(shortCode);
    }

    public Set<ShortCode> getSharedShortCodes() {
        return sharedShortCodes;
    }

    public void addSharedShortCode(ShortCode shortCode) {
        sharedShortCodes.add(shortCode);
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (enabled) {
            this.status = UserStatus.ACTIVE;
        } else {
            this.status = UserStatus.INACTIVE;
        }
    }

    @Override
    public String toString() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        User user = (User) o;
        return Objects.equals(id, user.id) &&
               Objects.equals(name, user.name) &&
               Objects.equals(email, user.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, email);
    }
}
