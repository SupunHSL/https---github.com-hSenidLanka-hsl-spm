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

import org.hibernate.annotations.*;

import javax.persistence.*;
import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.Parameter;
import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
public abstract class Campaign implements Serializable {
    private static final long serialVersionUID = 3851960890734623964L;

    @Id
    @GeneratedValue(generator = "table", strategy=GenerationType.TABLE)
    @TableGenerator(name = "table", allocationSize = 10)
    private long id;

    @Column(name = "name")
    private String name;

    @Column(name = "keyword")
    private String keyword;

    @Enumerated(EnumType.STRING)
    @Column(name = "type")
    private CampaignType campaignType;

    @Column(name = "start_time")
    private Date startTime;

    @Column(name = "end_time")
    private Date endTime;

    @Column(name = "success_response")
    private String successResponse;

    @Column(name = "fail_response")
    private String failResponse;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private CampaignStatus status;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "short_code_id")
    private ShortCode shortCode;

    @Column(name = "validate_for_blocked")
    private boolean validateForBlocked;

    @Column(name = "block_invalid")
    private boolean blockInvalidMSINDNs;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "campaign", cascade = CascadeType.ALL)
    @MapKey(name = "msisdn")
    private Map<String, BlackListedUser> blackListedUserMap = new HashMap<String, BlackListedUser>();

    public Campaign() {
    }

    public Campaign(CampaignType campaignType) {
        this.campaignType = campaignType;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public CampaignType getCampaignType() {
        return campaignType;
    }

    public void setCampaignType(CampaignType campaignType) {
        this.campaignType = campaignType;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public String getSuccessResponse() {
        return successResponse;
    }

    public void setSuccessResponse(String successResponse) {
        this.successResponse = successResponse;
    }

    public String getFailResponse() {
        return failResponse;
    }

    public void setFailResponse(String failResponse) {
        this.failResponse = failResponse;
    }

    public CampaignStatus getStatus() {
        return status;
    }

    public void setStatus(CampaignStatus status) {
        this.status = status;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public ShortCode getShortCode() {
        return shortCode;
    }

    public void setShortCode(ShortCode shortCode) {
        this.shortCode = shortCode;
    }

    public static long getSerialVersionUID() {
        return serialVersionUID;
    }

    public boolean isValidateForBlocked() {
        return validateForBlocked;
    }

    public void setValidateForBlocked(boolean validateForBlocked) {
        this.validateForBlocked = validateForBlocked;
    }

    public Map<String, BlackListedUser> getBlackListedUserMap() {
        return blackListedUserMap;
    }

    public void setBlackListedUserMap(Map<String, BlackListedUser> blackListedUserMap) {
        this.blackListedUserMap = blackListedUserMap;
    }

    public boolean isBlockInvalidMSINDNs() {
        return blockInvalidMSINDNs;
    }

    public void setBlockInvalidMSINDNs(boolean blockInvalidMSINDNs) {
        this.blockInvalidMSINDNs = blockInvalidMSINDNs;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Campaign campaign = (Campaign) o;

        if (!keyword.equals(campaign.keyword)) return false;
        if (!shortCode.equals(campaign.shortCode)) return false;

        return true;
    }

    @Override
    public int hashCode() {
        int result = keyword.hashCode();
        result = 31 * result + shortCode.hashCode();
        return result;
    }
}
