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
 * @Since 10/17/16 12:13 PM
 */

package hms.spm.core.service;

import hms.spm.orm.model.BlackListedUser;
import hms.spm.orm.model.Campaign;

import java.util.List;

public interface BlackListedUserService {

    BlackListedUser getBlacklistedUserById(long id);

    BlackListedUser getBlacklistedUserByCampaignAndMsisdn(Campaign campaign, String msisdn);

    void saveBlacklistedUser(BlackListedUser blockedUser) throws CampaignManagementException;

    void updateBlacklistedUser(Campaign campaign, long id, String msisdn, String remark) throws CampaignManagementException;

    void deleteBlacklistedUser(BlackListedUser blackListedUser) throws CampaignManagementException;

    List<BlackListedUser> getBlackList(Campaign campaign, String msisdn, Integer limit, Integer offset);

    long getBlackListCount(Campaign campaign, String msisdn);
}
