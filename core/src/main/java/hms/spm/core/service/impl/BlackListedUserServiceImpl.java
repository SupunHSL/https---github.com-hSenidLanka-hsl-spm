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
 * @Since 10/17/16 12:14 PM
 */

package hms.spm.core.service.impl;


import hms.spm.core.service.BlackListedUserService;
import hms.spm.core.service.CampaignManagementException;
import hms.spm.core.service.error.handling.ErrorCode;
import hms.spm.orm.dao.BlackListedUserDao;
import hms.spm.orm.model.BlackListedUser;
import hms.spm.orm.model.Campaign;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service("blackListedUserService")
@Transactional
public class BlackListedUserServiceImpl implements BlackListedUserService {

    @Autowired
    private BlackListedUserDao blackListedUserDao;

    @Override
    public BlackListedUser getBlacklistedUserById(long id) {
        return blackListedUserDao.findBlacklistedUserById(id);
    }

    @Override
    public BlackListedUser getBlacklistedUserByCampaignAndMsisdn(Campaign campaign, String msisdn) {
        return blackListedUserDao.findBlacklistedUserByCampaignAndMsisdn(campaign, msisdn);
    }

    @Override
    public void saveBlacklistedUser(BlackListedUser blockedUser) throws CampaignManagementException {
        validateBlacklistedUser(blockedUser);
        blackListedUserDao.save(blockedUser);
    }

    @Override
    public void updateBlacklistedUser(Campaign campaign, long id, String msisdn, String remark) throws CampaignManagementException {
        BlackListedUser blackListedUser = new BlackListedUser(id, msisdn, remark, campaign);
        validateBlacklistedUser(blackListedUser);
        blackListedUserDao.merge(blackListedUser);
    }

    @Override
    public void deleteBlacklistedUser(BlackListedUser blackListedUser) throws CampaignManagementException {
        if (blackListedUser == null) {
            throw new CampaignManagementException(ErrorCode.CAMPAIGN_BLACKLISTED_USER_DOES_NOT_EXIST);
        }
        blackListedUserDao.delete(blackListedUser);
    }

    @Override
    public List<BlackListedUser> getBlackList(Campaign campaign, String msisdn, Integer limit, Integer offset) {
        return blackListedUserDao.getBlackList(campaign, msisdn, limit, offset);
    }

    @Override
    public long getBlackListCount(Campaign campaign, String msisdn) {
        return blackListedUserDao.getBlackListCount(campaign, msisdn);
    }

    private void validateBlacklistedUser(BlackListedUser blackListedUser) {
        if (blackListedUser.getMsisdn() == null || blackListedUser.getMsisdn().isEmpty()) {
            throw new CampaignManagementException(ErrorCode.CAMPAIGN_BLACKLISTED_USER_MSISDN_REQUIRED);
        }

        BlackListedUser temp = blackListedUserDao.findBlacklistedUserByCampaignAndMsisdn(blackListedUser.getCampaign(),
                blackListedUser.getMsisdn());
        if (temp != null && temp.getId() != blackListedUser.getId()) {
            throw new CampaignManagementException(ErrorCode.CAMPAIGN_BLACKLISTED_USER_ALREADY_EXISTS);
        }
    }
}
