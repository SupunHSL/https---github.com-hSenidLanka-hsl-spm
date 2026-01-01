package hms.spm.core.service;

import hms.spm.orm.model.*;

import java.util.List;

/**
 * (C) Copyright 2015 hSenid Mobile Solutions (Pvt) Limited.
 * All Rights Reserved.
 * <p/>
 * These materials are unpublished, proprietary, confidential source code of
 * hSenid Mobile Solutions (Pvt) Limited and constitute a TRADE SECRET
 * of hSenid Mobile Solutions (Pvt) Limited.
 * <p/>
 * hSenid Mobile Solutions (Pvt) Limited retains all title to and intellectual
 * property rights in these materials.
 *
 * @author Sadupa Wijeratne
 * @since 9/7/15 4:00 PM
 */
public interface CampaignService {

    Campaign getCampaignByKeywordAndShortCode(String keyword, String shortCode);

    /**
     * @param name       set to filter by name. Set null to ignore
     * @param limit      Set null to get all values from database
     * @param offset     Set null to ignore
     * @param order      Set null to ignore
     * @param orderField Set null to ignore
     * @return ALl campaigns including campaigns in DELETED state
     */
    List<Campaign> getAllCampaigns(String name, Integer limit, Integer offset, String order, String orderField);

    Long getAllCampaignsCount(String name);

    List<Campaign> getAllActiveCampaigns();

    List<Campaign> getCampaignsByStatus(CampaignStatus status);

    Campaign getCampaignById(long id) throws CampaignManagementException;

    /**
     * @param name       set to filter by name. Set null to ignore
     * @param user       campaign user to filter. required
     * @param limit      Set null to get all values from database
     * @param offset     Set null to ignore
     * @param order      Set null to ignore
     * @param orderField Set null to ignore
     * @return ALl campaigns of user including campaigns in DELETED state
     */
    List<Campaign> getAllCampaignsOfUser(User user, String name, Integer limit, Integer offset, String order,
                                         String orderField);

    Long getUserCampaignCount(User user, String name);

    List<Campaign> getAllActiveCampaignsOfUser(User user);

    List<Campaign> getCampaignsOfUserByStatus(User user, CampaignStatus status);

    Campaign getCampaignsOfUserByName(User user, String name);

    Campaign getCampaignsOfUserByShortCodeAndKeyWord(User user, ShortCode shortCode, String keyWord);

    List<Campaign> getAllRunningCampaignsByCampaignType(CampaignType campaignType);

    /**
     * @param campaignType  campaign Type
     * @param user          campaign user
     * @param ussdSupported ussdSupported for vote campaign type. Can set null to ignore
     * @return all campaigns by user and type. Excludes DELETED, EXPIRED, STOPPED campaigns
     */

    List<Campaign> getActiveCampaignsByUserAndCampaignType(CampaignType campaignType, User user, Boolean ussdSupported);

    List<Campaign> getCampaignListByIdList(List<Long> ids);

    long createCampaign(Campaign campaign) throws CampaignManagementException;

    void updateCampaign(Campaign campaign) throws CampaignManagementException;

    CampaignStatus startCampaign(long id) throws CampaignManagementException;

    void pauseCampaign(long id) throws CampaignManagementException;

    void stopCampaign(long id) throws CampaignManagementException;

    void removeCampaign(long id) throws CampaignManagementException;

    void setActiveQuestion(QuizCampaign campaign, Question question,
                           QuizCampaign.ActiveQuestionSetting activeQuestionSetting)
            throws CampaignManagementException;
}
