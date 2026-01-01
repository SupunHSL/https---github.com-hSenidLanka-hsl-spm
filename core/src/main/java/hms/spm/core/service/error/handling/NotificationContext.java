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
 * @Since 1/16/17 4:19 PM
 */

package hms.spm.core.service.error.handling;

/**
 * This class has been defined to be used as execution result passing context between caller and callee methods.
 */
public class NotificationContext {

    private Status status;

    private String message;

    private ErrorCode errorCode;

    public static NotificationContext getErrorNotification(ErrorCode errorCode, String message) {
        NotificationContext notification = new NotificationContext(Status.ERROR, message);
        notification.errorCode = errorCode;
        return notification;
    }

    public static NotificationContext getSuccessNotification(String message) {
        return new NotificationContext(Status.SUCCESS, message);
    }

    private NotificationContext(Status status, String message) {
        this.status = status;
        this.message = message;
    }

    public boolean isSuccess() {
        return this.status == Status.SUCCESS;
    }

    public Status getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public enum Status {
        SUCCESS,
        ERROR
    }
}
