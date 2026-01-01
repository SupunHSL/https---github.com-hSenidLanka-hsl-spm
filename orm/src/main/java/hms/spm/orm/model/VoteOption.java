package hms.spm.orm.model;

import org.apache.commons.lang.StringUtils;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Comparator;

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
 * @author Yasitha Thilakaratne
 * @since 01/6/16 4:00 PM
 */
@Entity
@Table(name = "vote_option")
public class VoteOption implements Serializable {

    private static final long serialVersionUID = -2458700941262027223L;

    public final static String ENABLED = "ENABLED";
    public final static String DISABLED = "DISABLED";
    public final static String DELETED = "DELETED";

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id")
    private long id;

    @Column(name = "voteOption")
    private String voteOption;

    @Column(name = "description")
    private String description;

    @ManyToOne
    @JoinColumn(name = "campaign_id")
    private VoteCampaign voteCampaign;

    @Column(name = "display_value")
    private String displayValue;

    @Column(name = "status")
    private String status;

    public void setId(long id) {
        this.id = id;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public long getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public void setVoteOption(String voteOption) {
        this.voteOption = voteOption;
    }

    public String getVoteOption() {
        return voteOption;
    }

    public void setVoteCampaign(VoteCampaign voteCampaign) {
        this.voteCampaign = voteCampaign;
    }

    public VoteCampaign getVoteCampaign() {
        return voteCampaign;
    }

    public void setDisplayValue(String displayValue) {
        this.displayValue = displayValue;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDisplayValue() {

        return displayValue;
    }

    public String getStatus() {
        return status;
    }

    public static Comparator<VoteOption> voteOptionComparator = new Comparator<VoteOption>() {

        public int compare(VoteOption v1, VoteOption v2) {

            if (v1 == null) {
                return -1;
            } else if (v2 == null) {
                return 1;
            } else {
                if (StringUtils.isNumeric(v1.getVoteOption()) && StringUtils.isNumeric(v2.getVoteOption())) {
                    Integer i1 = Integer.parseInt(v1.getVoteOption());
                    Integer i2 = Integer.parseInt(v2.getVoteOption());
                    return i1.compareTo(i2);
                }
                return v1.getVoteOption().compareTo(v2.getVoteOption());
            }
        }
    };

    public static Comparator<VoteOption> voteDisplayValueComparator = new Comparator<VoteOption>() {

        public int compare(VoteOption v1, VoteOption v2) {

            if (v1 == null) {
                return -1;
            } else if (v2 == null) {
                return 1;
            } else {
                if (StringUtils.isNumeric(v1.getDisplayValue()) && StringUtils.isNumeric(v2.getDisplayValue())) {
                    Integer i1 = Integer.parseInt(v1.getDisplayValue());
                    Integer i2 = Integer.parseInt(v2.getDisplayValue());
                    return i1.compareTo(i2);
                }
                return v1.getDisplayValue().compareTo(v2.getDisplayValue());
            }
        }
    };

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        VoteOption that = (VoteOption) o;

        if (voteCampaign != null ? !voteCampaign.equals(that.voteCampaign) : that.voteCampaign != null) return false;
        if (voteOption != null ? !voteOption.equals(that.voteOption) : that.voteOption != null) return false;

        return true;
    }

    @Override
    public int hashCode() {
        int result = voteOption != null ? voteOption.hashCode() : 0;
        result = 31 * result + (voteCampaign != null ? voteCampaign.hashCode() : 0);
        return result;
    }
}
