package hms.spm.orm.dto;

import hms.spm.orm.model.CampaignProduct;

import java.text.SimpleDateFormat;
import java.util.Date;

public class CampaignProductDto {

    private static SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss a");

    long id;
    public String code;
    CampaignProduct.ProductStatus productStatus;
    String insertedDate;
    String expireDate;
    String expireDateString;


    public CampaignProductDto(long id, String code, CampaignProduct.ProductStatus productStatus, Date insertedDate, Date expireDate, String expireDateString) {
        this.id = id;
        this.code = code;
        this.productStatus = productStatus;
        this.insertedDate = dateFormat.format(insertedDate);
        this.expireDate = dateFormat.format(expireDate);
        this.expireDateString = expireDateString;
    }

    public long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public CampaignProduct.ProductStatus getProductStatus() {
        return productStatus;
    }

    public String getInsertedDate() {
        return insertedDate;
    }

    public String getExpireDate() {
        return expireDate;
    }

    public String getExpireDateString() {
        return expireDateString;
    }
}
