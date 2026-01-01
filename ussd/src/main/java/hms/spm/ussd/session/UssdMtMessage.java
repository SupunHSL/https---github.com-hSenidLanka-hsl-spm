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

import java.util.Objects;

/**
 * Created by udara on 1/6/16.
 */
public class UssdMtMessage {

    private String applicationId;
    private String password;
    private String message;
    private String sessionId;
    private String ussdOperation;
    private String destinationAddress;

    public UssdMtMessage(){}

    public UssdMtMessage(String applicationId, String password, String message, String sessionId, String ussdOperation,
            String destinationAddress) {
        this.applicationId = applicationId;
        this.password = password;
        this.message = message;
        this.sessionId = sessionId;
        this.ussdOperation = ussdOperation;
        this.destinationAddress = destinationAddress;
    }

    public String getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(String applicationId) {
        this.applicationId = applicationId;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getUssdOperation() {
        return ussdOperation;
    }

    public void setUssdOperation(String ussdOperation) {
        this.ussdOperation = ussdOperation;
    }

    public String getDestinationAddress() {
        return destinationAddress;
    }

    public void setDestinationAddress(String destinationAddress) {
        this.destinationAddress = destinationAddress;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        UssdMtMessage that = (UssdMtMessage) o;
        return Objects.equals(message, that.message) &&
               Objects.equals(ussdOperation, that.ussdOperation) &&
               Objects.equals(destinationAddress, that.destinationAddress);
    }

    @Override
    public int hashCode() {
        return Objects.hash(message, ussdOperation, destinationAddress);
    }
}
