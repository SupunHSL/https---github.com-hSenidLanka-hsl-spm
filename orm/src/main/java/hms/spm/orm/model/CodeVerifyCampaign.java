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
 * @Author Kusala Rajakaruna
 */

package hms.spm.orm.model;

import org.hibernate.annotations.Index;

import javax.persistence.*;
import java.util.List;

@Entity
@Table(name = "code_verify_campaign")
@org.hibernate.annotations.Table(
        appliesTo = "code_verify_campaign",
        indexes = {
                @Index(name="keyword_short_code_id_index", columnNames = {"keyword", "short_code_id"}),
                @Index(name="status_index", columnNames = {"status"})
        }
)
public class CodeVerifyCampaign extends Campaign {

    private static final long serialVersionUID = 9004391155492707546L;

    @Column(name = "validate_status")
    private boolean validateStatus;

    @Column(name = "validate_exp_date")
    private boolean validateExpireDate;

    @Column(name = "regex_pattern")
    private String regexPattern;

    @Column(name = "invalid_pattern_response")
    private String invalidPatternResponse;

    public boolean isValidateStatus() {
        return validateStatus;
    }

    public void setValidateStatus(boolean validateStatus) {
        this.validateStatus = validateStatus;
    }

    public boolean isValidateExpireDate() {
        return validateExpireDate;
    }

    public void setValidateExpireDate(boolean validateExpireDate) {
        this.validateExpireDate = validateExpireDate;
    }

    public String getRegexPattern() {
        return regexPattern;
    }

    public void setRegexPattern(String regexPattern) {
        this.regexPattern = regexPattern;
    }

    public String getInvalidPatternResponse() {
        return invalidPatternResponse;
    }

    public void setInvalidPatternResponse(String invalidPatternResponse) {
        this.invalidPatternResponse = invalidPatternResponse;
    }

    public CodeVerifyCampaign() {
        super(CampaignType.CODE_VERIFY);
    }
}
