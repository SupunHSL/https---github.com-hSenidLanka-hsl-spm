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

package hms.spm.orm.dao;

import hms.spm.orm.model.Campaign;
import hms.spm.orm.model.CampaignProduct;
import hms.spm.orm.model.CodeVerifyCampaign;

import java.util.List;

/**
 * Created by kusala on 12/9/15.
 */

public interface CampaignProductDao extends UniversalDao<CampaignProduct> {

    CampaignProduct findProductByCampaignAndCode(CodeVerifyCampaign codeVerifyCampaign, String code);

    CampaignProduct findProductById(long id);

    List<CampaignProduct> findAllProductsForCampaign(Campaign campaign);

    List<CampaignProduct> findAllActiveProductsForCampaign(CodeVerifyCampaign codeVerifyCampaign);

    List<CampaignProduct> findActiveProductsForCampaign(CodeVerifyCampaign codeVerifyCampaign, String code, Integer limit,
                                                        Integer offset);

    long findActiveProductCountForCampaign(CodeVerifyCampaign codeVerifyCampaign, String code);

}
