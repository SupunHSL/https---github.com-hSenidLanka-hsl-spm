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

package hms.spm.core.service;

import hms.spm.orm.model.CampaignProduct;
import hms.spm.orm.model.CodeVerifyCampaign;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.List;

/**
 * Created by kusala on 12/9/15.
 */
@Service("campaignProductService")
public interface CampaignProductService {

    CampaignProduct getCampaignProductByCampaignAndCode(CodeVerifyCampaign campaign, String code);

    List<CampaignProduct> getActiveProductsForCampaign(CodeVerifyCampaign codeVerifyCampaign, String code, Integer limit,
                                                       Integer offset);

    long getActiveProductCountForCampaign(CodeVerifyCampaign codeVerifyCampaign, String code);

    void createCampaignProduct(String code, Date expDate, long campaignId);

    void updateCampaignProduct(long id, String code, Date expDate, long campaignId);

    public void removeCampaignProduct(long id);

    void enableCampaignProduct(long id);

    void disableCampaignProduct(long id);

    int uploadProductsCSV(MultipartFile multipartFile, Long campaignId);
}
