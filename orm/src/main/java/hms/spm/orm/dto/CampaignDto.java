package hms.spm.orm.dto;

import hms.spm.orm.model.CampaignStatus;
import hms.spm.orm.model.CampaignType;

import java.text.SimpleDateFormat;
import java.util.Date;

public class CampaignDto {

    private static SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss a");

    private long id;
    private String name;
    private String user;
    private String shortCode;
    private String keyword;
    private CampaignType campaignTypeEnum;
    private String campaignType;
    private String startTime;
    private String endTime;
    private String successResponse;
    private String failResponse;
    private CampaignStatus status;

    public CampaignDto(long id, String name, String user, String shortCode, String keyword, CampaignType campaignType, Date startTime, Date endTime, String successResponse, String failResponse, CampaignStatus status) {
        this.id = id;
        this.user = user;
        this.name = name;
        this.shortCode = shortCode;
        this.keyword = keyword;
        this.campaignTypeEnum = campaignType;
        this.campaignType = campaignType.getDisplayValue();
        this.startTime = dateFormat.format(startTime);
        this.endTime = dateFormat.format(endTime);
        this.successResponse = successResponse;
        this.failResponse = failResponse;
        this.status = status;
    }

    public CampaignDto(long id, String name) {
        this.id = id;
        this.name = name;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getUser() {
        return user;
    }

    public String getShortCode() {
        return shortCode;
    }

    public String getKeyword() {
        return keyword;
    }

    public CampaignType getCampaignTypeEnum() {
        return campaignTypeEnum;
    }

    public String getCampaignType() {
        return campaignType;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public String getSuccessResponse() {
        return successResponse;
    }

    public String getFailResponse() {
        return failResponse;
    }

    public CampaignStatus getStatus() {
        return status;
    }
}
