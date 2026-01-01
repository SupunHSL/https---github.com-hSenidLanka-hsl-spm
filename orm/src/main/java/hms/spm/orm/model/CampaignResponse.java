/*
 *  (C) Copyright 2015 hSenid Mobile Solutions (Pvt) Limited.
 *  All Rights Reserved.
 * <p/>
 * These materials are unpublished, proprietary, confidential source code of
 * hSenid Mobile Solutions (Pvt) Limited and constitute a TRADE SECRET
 * of hSenid Mobile Solutions (Pvt) Limited.
 * <p/>
 * hSenid Mobile Solutions (Pvt) Limited retains all title to and intellectual
 * property rights in these materials.
 *
 */

package hms.spm.orm.model;

import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * Created by kusala on 10/18/15.
 */

@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
public abstract class CampaignResponse implements Serializable {

    private static final long serialVersionUID = -4652647233917345974L;

    public static final String PROCESSED = "PROCESSED";
    public static final String DELETED = "DELETED";

    @Id
    @GeneratedValue(generator = "table", strategy=GenerationType.TABLE)
    @TableGenerator(name = "table", allocationSize = 10000)
    long id;

    @Column(name="phone_number")
    String phoneNumber;

    @Column(name="response")
    String response;

    @Column(name="received_time")
    Date receivedTime;

    @Column(name = "mt_msg")
    String mtMsg;

    @Column(name ="status")
    String status;

    @Column(name="corelation_id")
    private long corelationId;

    public CampaignResponse() {
    }

    public CampaignResponse(String phoneNumber, String response, Date receivedTime, long corelationId, Campaign campaign) {
        this.phoneNumber = phoneNumber;
        this.response = response;
        this.receivedTime = receivedTime;
        this.corelationId = corelationId;
    }

    public CampaignResponse(String phoneNumber, String response, Date receivedTime, long corelationId, Campaign campaign, String mtMsg) {
        this.phoneNumber = phoneNumber;
        this.response = response;
        this.receivedTime = receivedTime;
        this.corelationId = corelationId;
        this.mtMsg = mtMsg;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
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

    public long getCorelationId() {
        return corelationId;
    }

    public void setCorelationId(long corelationId) {
        this.corelationId = corelationId;
    }

    public String getMtMsg() {
        return mtMsg;
    }

    public void setMtMsg(String mtMsg) {
        this.mtMsg = mtMsg;
    }
}
