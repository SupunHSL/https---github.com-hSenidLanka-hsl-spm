package hms.spm.orm.model;

import org.hibernate.annotations.*;

import javax.persistence.*;
import javax.persistence.Entity;
import javax.persistence.Parameter;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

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
 * @since 9/10/15 9:22 AM
 */
@Entity
@Table(name = "mt_message")
public class MtMessage implements Serializable {

    private static final long serialVersionUID = 2675837222824964915L;

    public static final String QUEUED = "QUEUED";
    public static final String SENT = "SENT";
    public static final String FAILED = "FAILED";

    @Id
    @GeneratedValue(generator = "table", strategy=GenerationType.TABLE)
    @TableGenerator(name = "table", allocationSize = 10000)
    private long id;

    @Column(name = "message")
    private String message;

    @Column(name = "receiver")
    private String receiver;

    @Column(name = "sender")
    private String sender;

    @Column(name = "correlation_id")
    private String correlationId;

    @Column(name = "sent_time")
    private Date sentTime;

    @Column(name = "status")
    private String status;

    @ManyToOne
    @JoinColumn(name = "campaign_id")
    private Campaign campaign;

    public MtMessage() {
    }

    public MtMessage(String message, String receiver, String sender, String correlationId, Date sentTime,
            Campaign campaign) {
        this.message = message;
        this.receiver = receiver;
        this.sender = sender;
        this.correlationId = correlationId;
        this.sentTime = sentTime;
        this.campaign = campaign;
        this.status = QUEUED;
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

    public String getReceiver() {
        return receiver;
    }

    public void setReceiver(String receiver) {
        this.receiver = receiver;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }

    public Date getSentTime() {
        return sentTime;
    }

    public void setSentTime(Date sentTime) {
        this.sentTime = sentTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Campaign getCampaign() {
        return campaign;
    }

    public void setCampaign(Campaign campaign) {
        this.campaign = campaign;
    }

    @Override
    public String toString() {
        return "MtMessage{" +
               "id=" + id +
               ", message='" + message + '\'' +
               ", receiver='" + receiver + '\'' +
               ", sender='" + sender + '\'' +
               ", correlationId='" + correlationId + '\'' +
               ", sentTime=" + sentTime +
               ", status='" + status + '\'' +
               '}';
    }
}
