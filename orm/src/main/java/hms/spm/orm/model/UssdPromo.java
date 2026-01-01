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

import javax.persistence.ManyToMany;
import javax.persistence.*;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToOne;
import javax.persistence.MapKeyColumn;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;
import java.util.Map;

@Entity
@Table(name = "ussd_promo")
public class UssdPromo implements Serializable {

    private static final long serialVersionUID = 2070232233699385285L;

    public final static String ACTIVE = "ACTIVE";
    public final static String INACTIVE = "INACTIVE";
    public final static String DELETED = "DELETED";

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id")
    private long id;

    @Column(name = "name")
    private String name;

    @Column(name = "created_date")
    private Date createdDate;

    @Column(name = "status")
    private String status;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinTable(name = "ussd_campaigns",
            joinColumns = {@JoinColumn(name = "ussd_promo_id")},
            inverseJoinColumns = {@JoinColumn(name = "campaign_id")})
    @MapKeyColumn(name = "ussd_short_cut")
    Map<Integer, Campaign> ussdCampaigns;

    @Column(name = "ussd_code")
    private String ussdServiceCode;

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

    public Date getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getUssdServiceCode() {
        return ussdServiceCode;
    }

    public void setUssdServiceCode(String ussdServiceCode) {
        this.ussdServiceCode = ussdServiceCode;
    }

    public Map<Integer, Campaign> getUssdCampaigns() {
        return ussdCampaigns;
    }

    public void setUssdCampaigns(Map<Integer, Campaign> ussdCampaigns) {
        this.ussdCampaigns = ussdCampaigns;
    }
}
