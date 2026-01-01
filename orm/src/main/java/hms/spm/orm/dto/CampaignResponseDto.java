package hms.spm.orm.dto;

import java.text.SimpleDateFormat;
import java.util.Date;

public class CampaignResponseDto extends JsonResponseDto {

    private static SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss a");

    private long id;
    private String phoneNumber;
    private String response;
    private String receivedTime;
    private String status;
    private long campaignId;
    private String campaignName;
    private long corelationId;
    private boolean selected;

    public CampaignResponseDto(long id, String phoneNumber, String response, Date receivedTime, String status, long campaignId, long corelationId, boolean selected) {
        this.id = id;
        this.phoneNumber = phoneNumber;
        this.response = response;
        this.receivedTime = dateFormat.format(receivedTime);
        this.status = status;
        this.campaignId = campaignId;
        this.corelationId = corelationId;
        this.selected = selected;
    }

    public long getId() {
        return id;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getResponse() {
        return response;
    }

    public String getReceivedTime() {
        return receivedTime;
    }

    public String getStatus() {
        return status;
    }

    public long getCampaignId() {
        return campaignId;
    }

    public String getCampaignName() {
        return campaignName;
    }

    public long getCorelationId() {
        return corelationId;
    }

    public boolean isSelected() {
        return selected;
    }
}
