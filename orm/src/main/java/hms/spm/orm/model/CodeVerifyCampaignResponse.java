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
 * @Since 5/25/16 1:07 PM
 */

package hms.spm.orm.model;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "code_verify_campaign_response")
public class CodeVerifyCampaignResponse extends CampaignResponse {

    private static final long serialVersionUID = -21744389079935266L;

    @Column(name = "verification_status")
    @Enumerated(EnumType.STRING)
    private CodeVerifyResponseStatus verificationStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id")
    private CodeVerifyCampaign campaign;

    public enum CodeVerifyResponseStatus {
        INVALID_CODE_FORMAT,
        CODE_NOT_MATCHED,
        CODE_MATCHED
    }

    public CodeVerifyResponseStatus getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(CodeVerifyResponseStatus verificationStatus) {
        this.verificationStatus = verificationStatus;
    }

    public CodeVerifyCampaign getCampaign() {
        return campaign;
    }

    public void setCampaign(CodeVerifyCampaign campaign) {
        this.campaign = campaign;
    }

    public CodeVerifyCampaignResponse(String phoneNumber, String response, Date receivedTime, long corelationId,
                                      CodeVerifyCampaign campaign, String mtMsg, CodeVerifyResponseStatus verificationStatus) {
        super(phoneNumber, response, receivedTime, corelationId, campaign, mtMsg);
        this.verificationStatus = verificationStatus;
        this.campaign = campaign;
    }

    public CodeVerifyCampaignResponse() {}
}
