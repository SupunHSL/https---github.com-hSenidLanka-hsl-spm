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
 * @Since 3/10/17 5:00 PM
 */

package hms.spm.orm.dto;

import hms.spm.orm.model.Notification;

public class NotificationDto {

    private long id;
    private String message;
    private Notification.NotificationType type;
    private String timeAgo;

    public NotificationDto(long id, String message, Notification.NotificationType type, String timeAgo) {
        this.id = id;
        this.message = message;
        this.type = type;
        this.timeAgo = timeAgo;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Notification.NotificationType getStatus() {
        return type;
    }

    public void setStatus(Notification.NotificationType type) {
        this.type = type;
    }

    public String getTimeAgo() {
        return timeAgo;
    }

    public void setTimeAgo(String timeAgo) {
        this.timeAgo = timeAgo;
    }
}
