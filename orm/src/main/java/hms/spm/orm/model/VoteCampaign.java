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

import org.hibernate.annotations.Index;

import javax.persistence.*;
import java.util.Set;

/**
 * Created by kusala on 11/23/15.
 */
@Entity
@Table(name = "vote_campaign")
@org.hibernate.annotations.Table(
        appliesTo = "vote_campaign",
        indexes = {
                @Index(name="keyword_short_code_id_index", columnNames = {"keyword", "short_code_id"}),
                @Index(name="status_index", columnNames = {"status"})
        }
)
public class VoteCampaign extends Campaign {

    private static final long serialVersionUID = -5779818928365746420L;

    public VoteCampaign() {
        super(CampaignType.VOTE);
    }

    @OneToMany(fetch = FetchType.EAGER, mappedBy = "voteCampaign", cascade= CascadeType.ALL, orphanRemoval = true)
    private Set<VoteOption> voteOptions;

    @Column(name = "ussdSupported")
    private boolean ussdSupported;

    public Set<VoteOption> getVoteOptions() {
        return voteOptions;
    }

    public void setVoteOptions(Set<VoteOption> voteOptions) {
        this.voteOptions = voteOptions;
    }

    public boolean isUssdSupported() {
        return ussdSupported;
    }

    public void setUssdSupported(boolean ussdSupported) {
        this.ussdSupported = ussdSupported;
    }
}
