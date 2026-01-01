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
 */
package hms.spm.orm.model;

import org.hibernate.annotations.*;

import javax.persistence.*;
import javax.persistence.Entity;
import javax.persistence.Parameter;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * @author Sadupa Wijeratne
 * @since 9/4/15 4:17 PM
 */
@Entity
@Table(name = "mo_message")
public class MoMessage implements Serializable {

    private static final long serialVersionUID = -6149201388255966884L;

    public static final String PROCESSING = "PROCESSING";
    public static final String PROCESSED = "PROCESSED";
    public static final String INVALID = "INVALID";
    public static final String BLOCKED_USER = "BLOCKED_USER";
    public static final String INVALID_MSISDN = "INVALID_MSISDN";

    @Id
    @GeneratedValue(generator = "table", strategy=GenerationType.TABLE)
    @TableGenerator(name = "table", allocationSize = 10000)
    private long id;

    @Column(name = "message")
    private String message;

    @Column(name = "sender")
    private String sender;

    @Column(name = "receiver")
    private String receiver;

    @Column(name = "correlation_id")
    private String correlationId;

    @Column(name = "received_time")
    private Date receivedTime;

    @Column(name = "status")
    private String status;

    public MoMessage() {
    }

    public MoMessage(String message, String sender, String receiver, String correlationId, Date receivedTime) {
        this.message = message;
        this.sender = sender;
        this.receiver = receiver;
        this.correlationId = correlationId;
        this.receivedTime = receivedTime;
        this.status = PROCESSING;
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

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getReceiver() {
        return receiver;
    }

    public void setReceiver(String receiver) {
        this.receiver = receiver;
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }

    public Date getReceivedTime() {
        return receivedTime;
    }

    public void setReceivedTime(Date receivedTime) {
        this.receivedTime = receivedTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "MoMessage{" +
               "id=" + id +
               ", message='" + message + '\'' +
               ", sender='" + sender + '\'' +
               ", receiver='" + receiver + '\'' +
               ", correlationId='" + correlationId + '\'' +
               ", receivedTime=" + receivedTime +
               ", status='" + status + '\'' +
               '}';
    }
}
