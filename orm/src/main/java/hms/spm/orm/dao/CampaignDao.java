package hms.spm.orm.dao;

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
 * @since 9/7/15 3:55 PM
 */
public interface CampaignDao extends UniversalDao<Campaign> {

    List<Campaign> findActiveCampaigns();

    /**
     * @param name       set to filter by name. Set null to ignore
     * @param limit      limit. Can set null to get all in the database
     * @param offset     offset. Can set null to get all in the database
     * @param order      order. Can set null to ignore ordering
     * @param orderField orderField. Can set null to ignore ordering
     * @return List of all campaigns
     */
    List<Campaign> findAllCampaigns(String name, Integer limit, Integer offset, String order, String orderField);

    Long findAllCampaignsCount(String name);

    Campaign findCampaignById(long id);

    List<Campaign> findCampaignsByStatus(CampaignStatus status);

    Campaign findCampaignByKeywordAndShortCode(String key, String shortCode);

    /**
     * @param user       user to filter
     * @param name       set to filter by name. Set null to ignore
     * @param limit      limit. Can set null to get all in the database
     * @param offset     offset. Can set null to get all in the database
     * @param order      order. Can set null to ignore ordering
     * @param orderField orderField. Can set null to ignore ordering
     * @return List of campaigns of the user
     */
    List findCampaignsOfUser(User user, String name, Integer limit, Integer offset, String order, String orderField);

    Long findUserCampaignCount(User user, String name);

    List<Campaign> findAllActiveCampaignsOfUser(User user);

    List<Campaign> findCampaignsOfUserByStatus(User user, CampaignStatus status);

    Campaign findCampaignsOfUserByCampaignName(User user, String campaignName);

    Campaign findCampaignsOfUserByShortCodeAndKeyWord(User user, ShortCode shortCode, String keyWord);

    /**
     * Set campaign and all it's responses to deleted state //TODO Delete campaign products and vote options. Might have performance overhead
     *
     * @param campaign campaign to be deleted
     */
    void removeCampaign(Campaign campaign);

    List<Campaign> findRunningCampaignsByCampaignType(CampaignType campaignType);

    /**
     * @param campaignType  campaign Type
     * @param user          campaign user
     * @param ussdSupported ussdSupported for vote campaign type. Can set null to ignore
     * @return all campaigns by user and type. Excludes DELETED, EXPIRED, STOPPED campaigns
     */
    List<Campaign> findActiveCampaignsByUserAndCampaignType(CampaignType campaignType, User user,
                                                            Boolean ussdSupported);

    /**
     * @param ids list of identifiers
     * @return list of campaigns
     */
    List<Campaign> findCampaignListByIdList(List<Long> ids);

    List<Integer> findCampaignsWithHighestResponseCount(int limit);
}
