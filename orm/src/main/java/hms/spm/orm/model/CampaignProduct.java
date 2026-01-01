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
import java.io.Serializable;
import java.util.Date;

/**
 * Created by kusala on 12/3/15.
 */
@Entity
@Table(name = "campaign_product")
/*@Table(name = "campaign_product",
        uniqueConstraints = {@UniqueConstraint(columnNames = {"campaign_id", "code"})})*/
@org.hibernate.annotations.Table(
        appliesTo = "campaign_product",
        indexes = {
                @Index(name="code_campaign_id_index", columnNames = {"code", "campaign_id"}),
                @Index(name="product_status_index", columnNames = {"product_status"})
        }
)
public class CampaignProduct implements Serializable {

    private static final long serialVersionUID = -1015465721186924421L;

    public enum ProductStatus {
        ACTIVE,
        INACTIVE,
        EXPIRED,
        DELETED;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id")
    long id;

    @Column(name = "code", nullable = false)
    String code;

    @Enumerated(EnumType.STRING)
    @Column(name = "product_status")
    ProductStatus productStatus;

    @Column(name = "inserted_date")
    Date insertedDate;

    @Column(name = "expire_date")
    Date ExpireDate;

    @ManyToOne
    @JoinColumn(name = "campaign_id")
    CodeVerifyCampaign codeVerifyCampaign;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public ProductStatus getProductStatus() {
        return productStatus;
    }

    public void setProductStatus(ProductStatus productStatus) {
        this.productStatus = productStatus;
    }

    public Date getInsertedDate() {
        return insertedDate;
    }

    public void setInsertedDate(Date insertedDate) {
        this.insertedDate = insertedDate;
    }

    public Date getExpiryDate() {
        return ExpireDate;
    }

    public void setExpiryDate(Date expiryDate) {
        ExpireDate = expiryDate;
    }

    public CodeVerifyCampaign getCodeVerifyCampaign() {
        return codeVerifyCampaign;
    }

    public void setCodeVerifyCampaign(CodeVerifyCampaign codeVerifyCampaign) {
        this.codeVerifyCampaign = codeVerifyCampaign;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        CampaignProduct that = (CampaignProduct) o;

        if (!code.equals(that.code)) return false;

        return true;
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }
}
