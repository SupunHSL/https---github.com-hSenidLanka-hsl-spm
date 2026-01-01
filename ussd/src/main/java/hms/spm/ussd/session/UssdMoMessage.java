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

package hms.spm.ussd.session;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;

public class UssdMoMessage implements Serializable {

    private String message;
    private String ussdOperation;
    private String requestId;
    private String sessionId;
    private String encoding;
    private String sourceAddress;
    private String applicationId;
    private String version;
    private Date receivedTime;

    public UssdMoMessage() {
    }

    public UssdMoMessage(Map<String, String> moMessage) {
        setMessage(moMessage.get("message"));
        setUssdOperation(moMessage.get("ussdOperation"));
        setRequestId(moMessage.get("requestId"));
        setSessionId(moMessage.get("sessionId"));
        setEncoding(moMessage.get("encoding"));
        setSourceAddress(moMessage.get("sourceAddress"));
        setApplicationId(moMessage.get("applicationId"));
        setVersion(moMessage.get("version"));
    }

    public UssdMoMessage(String message, String ussdOperation, String requestId, String sessionId, String encoding,
            String sourceAddress, String applicationId, String version) {
        this.message = message;
        this.ussdOperation = ussdOperation;
        this.requestId = requestId;
        this.sessionId = sessionId;
        this.encoding = encoding;
        this.sourceAddress = sourceAddress;
        this.applicationId = applicationId;
        this.version = version;
        receivedTime = new Date(System.currentTimeMillis());
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getUssdOperation() {
        return ussdOperation;
    }

    public void setUssdOperation(String ussdOperation) {
        this.ussdOperation = ussdOperation;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getEncoding() {
        return encoding;
    }

    public void setEncoding(String encoding) {
        this.encoding = encoding;
    }

    public String getSourceAddress() {
        return sourceAddress;
    }

    public void setSourceAddress(String sourceAddress) {
        this.sourceAddress = sourceAddress;
    }

    public String getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(String applicationId) {
        this.applicationId = applicationId;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public Date getReceivedTime() {
        return receivedTime;
    }

    public void setReceivedTime(Date receivedTime) {
        this.receivedTime = receivedTime;
    }
}
