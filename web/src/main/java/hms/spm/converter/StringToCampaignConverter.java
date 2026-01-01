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
 * @Since 10/18/16 4:54 PM
 */

package hms.spm.converter;

import hms.spm.core.service.CampaignService;
import hms.spm.orm.model.Campaign;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.convert.converter.Converter;


public class StringToCampaignConverter implements Converter<String, Campaign> {

    @Autowired
    private CampaignService campaignService;

    @Override
    public Campaign convert(String s) {
        try {
            return campaignService.getCampaignById(Long.parseLong(s));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
