package hms.spm.orm.model;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "missed_call_campaign_response")
public class MissedCallCampaignResponse extends CampaignResponse{

    private static final long serialVersionUID = 548623177536232823L;

    @Column(name = "selected")
    boolean selected;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id")
    private MissedCallCampaign campaign;

    public Campaign getCampaign() {
        return campaign;
    }

    public void setCampaign(MissedCallCampaign campaign) {
        this.campaign = campaign;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public MissedCallCampaignResponse(String phoneNumber, String response, Date receivedTime, long corelationId,
                                    MissedCallCampaign campaign, boolean selected, String mtMsg) {
        super(phoneNumber, response, receivedTime, corelationId, campaign, mtMsg);
        this.selected = selected;
        this.campaign = campaign;
    }

    public MissedCallCampaignResponse () {}
}
