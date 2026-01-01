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

package hms.spm.core.service.impl;

import hms.spm.core.service.*;
import hms.spm.core.service.error.handling.ErrorCode;
import hms.spm.orm.dao.UssdPromoDao;
import hms.spm.orm.model.Campaign;
import hms.spm.orm.model.User;
import hms.spm.orm.model.UssdPromo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Service("ussdPromoService")
@Transactional
public class UssdPromoServiceImpl implements UssdPromoService {

    @Autowired
    UssdPromoDao ussdPromoDao;

    @Autowired
    UserService userService;

    @Autowired
    CampaignService campaignService;

    public UssdPromo getUssdPromoById(long id) {
        return ussdPromoDao.findUssdPromoById(id);
    }

    public List<UssdPromo>  getAllActiveUssdPromosByName(String name, Integer offset, Integer limit, String order,
                                                        String orderField, boolean includeDeleted) {
        return ussdPromoDao.findAllActiveUssdPromosByName(name, offset, limit, order, orderField, includeDeleted);
    }

    public long getAllActiveUssdPromoCountByName(String name, boolean includeDeleted) {
        return ussdPromoDao.findAllActiveUssdPromoCountByName(name, includeDeleted);
    }

    public List<UssdPromo> getAllActiveUssdPromosByNameAndUser(String name, User user, Integer offset, Integer limit, String order,
                                                         String orderField, boolean includeDeleted) {
        return ussdPromoDao.findAllActiveUssdPromosByNameAndUser(name, user, offset, limit, order, orderField, includeDeleted);
    }

    public long getAllActiveUssdPromoCountByNameAndUser(String name, User user, boolean includeDeleted) {
        return ussdPromoDao.findAllActiveUssdPromoCountByNameAndUser(name, user, includeDeleted);
    }

    public UssdPromo getActiveUssdPromoByServiceCode(String serviceCode) {
        return ussdPromoDao.findActiveUssdPromoByServiceCode(serviceCode);
    }

    public void saveUssdPromo(UssdPromo ussdPromo) throws UssdPromoException {
        validateUssdPromo(ussdPromo);
        ussdPromo.setCreatedDate(new Date());
        ussdPromo.setStatus(UssdPromo.INACTIVE);
        ussdPromoDao.save(ussdPromo);
    }

    public void updateUssdPromo(long id, String name, String serviceCode, Map<Integer, Campaign> ussdCampaigns) throws UssdPromoException {
        UssdPromo existingObj = ussdPromoDao.findUssdPromoById(id);
        existingObj.setName(name);
        existingObj.setUssdServiceCode(serviceCode);
        existingObj.setUssdCampaigns(ussdCampaigns);

        validateUssdPromo(existingObj);

        //ussdPromoDao.merge(existingObj);
    }

    public void enableUssdPromo(long id) {
        UssdPromo existingObj = ussdPromoDao.findUssdPromoById(id);
        existingObj.setStatus(UssdPromo.ACTIVE);
        ussdPromoDao.merge(existingObj);
    }

    public void disableUssdPromo(long id) {
        UssdPromo existingObj = ussdPromoDao.findUssdPromoById(id);
        existingObj.setStatus(UssdPromo.INACTIVE);
        ussdPromoDao.merge(existingObj);
    }

    public void deleteUssdPromo(long id) {
        UssdPromo existingObj = ussdPromoDao.findUssdPromoById(id);
        existingObj.setStatus(UssdPromo.DELETED);
        ussdPromoDao.merge(existingObj);
    }

    private void validateUssdPromo(UssdPromo ussdPromo) throws UssdPromoException {
        if (ussdPromo == null || UssdPromo.DELETED.equals(ussdPromo.getStatus())) {
            throw new UssdPromoException(ErrorCode.INVALID_PROMO);
        }

        if (ussdPromo.getUser() == null) {
            throw new UssdPromoException(ErrorCode.INVALID_PROMO_USER);
        }

        if (ussdPromo.getUssdServiceCode() == null || ussdPromo.getUssdServiceCode().isEmpty()) {
            throw new UssdPromoException(ErrorCode.INVALID_SERVICE_CODE);
        }

        if (!ussdPromo.getUssdServiceCode().matches("[\\*0-9]*#$")) {
            throw new UssdPromoException(ErrorCode.INVALID_SERVICE_CODE_PATTERN);
        }

        if (ussdPromo.getUssdCampaigns() == null || ussdPromo.getUssdCampaigns().isEmpty()) {
            throw new UssdPromoException(ErrorCode.INVALID_CAMPAIGN_LIST);
        }
        UssdPromo tempUssdPromo = ussdPromoDao.findUssdPromoByServiceCode(ussdPromo.getUssdServiceCode());
        if (tempUssdPromo != null && tempUssdPromo.getId() != ussdPromo.getId()) {
            throw new UssdPromoException(ErrorCode.DUPLICATE_SERVICE_CODE);
        }
    }
}
