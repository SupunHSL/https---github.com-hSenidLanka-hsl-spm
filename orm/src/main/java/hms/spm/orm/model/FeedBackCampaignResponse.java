package hms.spm.orm.model;

import javax.persistence.*;
import java.util.Date;

/**
 * Created by yasitha on 5/25/16.
 */
@Entity
@Table(name = "feedback_campaign_response")
public class FeedBackCampaignResponse extends CampaignResponse {

    private static final long serialVersionUID = 548623174411232823L;

    @Column(name = "selected")
    boolean selected;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id")
    private FeedBackCampaign campaign;

    public Campaign getCampaign() {
        return campaign;
    }

    public void setCampaign(FeedBackCampaign campaign) {
        this.campaign = campaign;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public FeedBackCampaignResponse(String phoneNumber, String response, Date receivedTime, long corelationId,
                                    FeedBackCampaign campaign, boolean selected, String mtMsg) {
        super(phoneNumber, response, receivedTime, corelationId, campaign, mtMsg);
        this.selected = selected;
        this.campaign = campaign;
    }

    public FeedBackCampaignResponse () {}
}
