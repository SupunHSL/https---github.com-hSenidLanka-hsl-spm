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
 * @Since 10/17/16 11:57 AM
 */

package hms.spm.orm.model;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "blocked_user",
        uniqueConstraints = {@UniqueConstraint(columnNames = {"campaign_id", "msisdn"})})
public class BlackListedUser implements Serializable {

    private static final long serialVersionUID = 2851198222949323409L;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id")
    private Long id;

    @Column(name = "msisdn")
    private String msisdn;

    @Column(name = "remarks")
    private String remarks;

    @ManyToOne
    @JoinColumn(name = "campaign_id")
    private Campaign campaign;

    public BlackListedUser() {
    }

    public BlackListedUser(Long id, String msisdn, String remarks, Campaign campaign) {
        this.id = id;
        this.msisdn = msisdn;
        this.remarks = remarks;
        this.campaign = campaign;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMsisdn() {
        return msisdn;
    }

    public void setMsisdn(String msisdn) {
        this.msisdn = msisdn;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public Campaign getCampaign() {
        return campaign;
    }

    public void setCampaign(Campaign campaign) {
        this.campaign = campaign;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        BlackListedUser that = (BlackListedUser) o;

        if (!campaign.equals(that.campaign)) return false;
        if (!msisdn.equals(that.msisdn)) return false;

        return true;
    }

    @Override
    public int hashCode() {
        int result = msisdn.hashCode();
        result = 31 * result + campaign.hashCode();
        return result;
    }
}
