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
 * @Author: Kusala Rajakaruna
 *
 */

package hms.spm.core.service;

import hms.spm.orm.dto.*;
import hms.spm.orm.model.*;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Service("campaignResponseService")
public interface CampaignResponseService {

    long saveCampaignResponse(CampaignResponse campaignResponse);

    CampaignResponse getCampaignResponseById(long id);

    List<CampaignResponse> getAllResponsesOfCampaign(Campaign campaign);

    /**
     * Can pass null values for searchKey, from, to, selected, limit, offset, order and orderField
     * to exclude them as using search parameters.
     *
     * @param campaign   campaign
     * @param selected   selected filter value for feedback campaigns. Set null to ignore
     * @param from       from date. From and To date params are used to filter values in between. Set null to ignore
     * @param to         to date. Set null to ignore
     * @param searchKey  searchKey. to filter by msisdn or received message. Set null to ignore
     * @param limit      limit. Can set null to get all in the database
     * @param offset     offset. Can set null to get all in the database
     * @param order      order. Can set null to ignore ordering
     * @param orderField orderField. Can set null to ignore ordering
     * @return CampaignResponse list which are in processed state
     */
    List<CampaignResponse> getResponsesOfCampaign(Campaign campaign, Boolean selected, Date from, Date to,
                                                  String searchKey, Integer limit, Integer offset, String order,
                                                  String orderField, Boolean isValidVote, Boolean correctResponses);

    /**
     * Can pass null values for searchKey, from, to and selected
     * to exclude them as using search parameters.
     *
     * @param campaign  campaign campaign
     * @param searchKey searchKey. to filter by msisdn or received message. Set null to ignore
     * @param selected  selected filter value for feedback campaigns. Set null to ignore
     * @param from      from date. From and To date params are used to filter values in between. Set null to ignore
     * @param to        to date. Set null to ignore
     * @return CampaignResponse count within defined range and in processed state
     */
    long getResponseCountForCampaign(Campaign campaign, String searchKey, Boolean selected, Date from, Date to,
                                     Boolean isValidVote, Boolean correctAnswers);

    public List<CampaignResponse> getResponsesOfCampaignWithinRange(Campaign campaign, Date from, Date to);

    void remove(long id);

    void markCampaignResponseAsSelected(List<Long> identifiers);

    void removeResponseFromSelectedList(long id);

    void removeAllResponsesFromSelectedList(Campaign campaign);

    Integer getCampaignResponseCount(Campaign campaign);

    Map<Long, VoteCountDto> getVoteCountForCampaign(VoteCampaign voteCampaign);

    List<ResponseVoteMatches> analyzeInvalidVoteResponses(Long responseId, VoteCampaign campaign);

    void assignResponsesForVoteOption(Map<Long, Long> responseVoteMap, VoteCampaign campaign);

    /**
     * @param campaign owning campaign
     * @param position position to get
     * @return position (th) valid campaign response in the database when ordered by received time
     */
    CampaignResponse getResponseByPosition(Campaign campaign, int position);

    /**
     * @param campaign owning campaign
     * @return random valid response from database
     */
    CampaignResponse getRandomResponse(Campaign campaign);

    /**
     * @param from from date
     * @param to to date
     * @param user user of the campaign to filter. Set null to ignore.
     * @param limit number of campaigns to return
     * @return list of ids
     */
    List<CampaignResponseCountDto> getTopCampaignsFromCampaignResponseCount(Date from, Date to, User user, int limit);

    /**
     * @param from from date
     * @param to to date
     * @param campaignIds id's of campaigns to filter
     * @return DTO with response counts in given time range campaign vise
     */
    List<CampaignResponseDailyCountDto> getDailyCampaignViseResponseCount(Date from, Date to, List<Long> campaignIds);

    /**
     * @param from from from date
     * @param to to to date
     * @return DTO with response total counts in given time range
     */
    List<TotalResponseDailyCountDto> getDailyAllResponseCount(Date from, Date to, User user);

    List<TotalResponseDailyCountDto> getDailyResponseCount(Date from, Date to, Campaign campaign);
}
