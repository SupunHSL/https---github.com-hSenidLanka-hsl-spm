package hms.spm.orm.model;

import java.util.ArrayList;
import java.util.List;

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
 * @since 9/4/15 4:15 PM
 */
public class MessageContext {

    public static final String PENDING = "PENDING";
    public static final String PROCESSING = "PROCESSING";
    public static final String ERROR = "ERROR";
    public static final String PROCESSED = "PROCESSED";

    public static final String USSD_GATEWAY = "USSD";
    public static final String SMS_GATEWAY = "SMS";

    private String responseText;
    private String code;
    private MoMessage moMessage;
    private Campaign campaign;
    private String status;
    private List<MtMessage> mtMessageList;
    private String gatewayType;

    public MessageContext() {
    }

    public MessageContext(MoMessage moMessage, String status, String gatewayType) {
        this.moMessage = moMessage;
        this.status = status;
        this.gatewayType = gatewayType;
    }

    public void addMtMessage(MtMessage mtMessage) {
        if (mtMessageList == null) {
            mtMessageList = new ArrayList<MtMessage>();
        }
        mtMessageList.add(mtMessage);
    }

    public String getResponseText() {
        return responseText;
    }

    public void setResponseText(String responseText) {
        this.responseText = responseText;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public MoMessage getMoMessage() {
        return moMessage;
    }

    public void setMoMessage(MoMessage moMessage) {
        this.moMessage = moMessage;
    }

    public Campaign getCampaign() {
        return campaign;
    }

    public void setCampaign(Campaign campaign) {
        this.campaign = campaign;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<MtMessage> getMtMessageList() {
        return mtMessageList;
    }

    public void setMtMessageList(List<MtMessage> mtMessageList) {
        this.mtMessageList = mtMessageList;
    }

    public String getGatewayType() {
        return gatewayType;
    }

    public void setGatewayType(String gatewayType) {
        this.gatewayType = gatewayType;
    }
}
