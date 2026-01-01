package hms.spm.orm.model;

import javax.persistence.*;
import java.util.Date;

/**
 * Created by yasitha on 5/25/16.
 */
@Entity
@Table(name = "vote_campaign_response")
public class VoteCampaignResponse extends CampaignResponse {

    private static final long serialVersionUID = 8433806229978129563L;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vote_option_id")
    private VoteOption voteOption;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id")
    private VoteCampaign campaign;

    public VoteCampaign getCampaign() {
        return campaign;
    }

    public void setCampaign(VoteCampaign campaign) {
        this.campaign = campaign;
    }

    public VoteOption getVoteOption() {
        return voteOption;
    }

    public void setVoteOption(VoteOption voteOption) {
        this.voteOption = voteOption;
    }

    public VoteCampaignResponse (String phoneNumber, String response, Date receivedTime, long corelationId, VoteCampaign campaign) {
        super(phoneNumber, response, receivedTime, corelationId, campaign);
        this.campaign = campaign;
    }

    public VoteCampaignResponse (String phoneNumber, String response, Date receivedTime, long corelationId, VoteCampaign campaign, String mtMsg) {
        super(phoneNumber, response, receivedTime, corelationId, campaign, mtMsg);
        this.campaign = campaign;
    }

    public VoteCampaignResponse () {}
}
