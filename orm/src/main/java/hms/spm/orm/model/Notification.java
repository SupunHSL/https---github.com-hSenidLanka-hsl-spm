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
 * @Since 3/6/17 9:39 AM
 */

package hms.spm.orm.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "notification")
public class Notification implements Serializable {

    private static final long serialVersionUID = 1021881260137336631L;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(name = "message", length = 100)
    private String message;

    @Column(name = "type")
    @Enumerated(EnumType.STRING)
    private NotificationType type;

    @Column(name = "time")
    private Date time;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "has_admin_seen")
    private boolean hasAdminSeen;

    @Column(name = "has_user_seen")
    private boolean hasUserSeen;

    public Notification() {
    }

    public Notification(String message, Date time, User user, NotificationType type) {
        this.message = message;
        this.time = time;
        this.user = user;
        this.type = type;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Date getTime() {
        return time;
    }

    public void setTime(Date time) {
        this.time = time;
    }

    public NotificationType getType() {
        return type;
    }

    public void setType(NotificationType type) {
        this.type = type;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public boolean isHasAdminSeen() {
        return hasAdminSeen;
    }

    public void setHasAdminSeen(boolean hasAdminSeen) {
        this.hasAdminSeen = hasAdminSeen;
    }

    public boolean isHasUserSeen() {
        return hasUserSeen;
    }

    public void setHasUserSeen(boolean hasUserSeen) {
        this.hasUserSeen = hasUserSeen;
    }

    public enum NotificationType {
        CAMPAIGN_START,
        CAMPAIGN_EXPIRE,
        WARN
    }
}
