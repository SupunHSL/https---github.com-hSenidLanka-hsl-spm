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

import hms.spm.orm.model.Campaign;
import hms.spm.orm.model.User;
import hms.spm.orm.model.UssdPromo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service("ussdPromoService")
public interface UssdPromoService {

    UssdPromo getUssdPromoById(long id);

    List<UssdPromo> getAllActiveUssdPromosByName(String name, Integer offset, Integer limit, String order,
                                                 String orderField, boolean includeDeleted);

    long getAllActiveUssdPromoCountByName(String name, boolean includeDeleted);

    List<UssdPromo> getAllActiveUssdPromosByNameAndUser(String name, User user, Integer offset, Integer limit,
                                                        String order, String orderField, boolean includeDeleted);

    long getAllActiveUssdPromoCountByNameAndUser(String name, User user, boolean includeDeleted);

    UssdPromo getActiveUssdPromoByServiceCode(String serviceCode);

    void saveUssdPromo(UssdPromo ussdPromo) throws UssdPromoException;

    void updateUssdPromo(long id, String name, String serviceCode, Map<Integer, Campaign> ussdCampaigns) throws UssdPromoException;

    void enableUssdPromo(long id);

    void disableUssdPromo(long id);

    void deleteUssdPromo(long id);
}
