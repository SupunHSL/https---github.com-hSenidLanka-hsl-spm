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
 * @author Kusala Rajakaruna
 */

package hms.spm.orm.dao;

import hms.spm.orm.dto.CampaignResponseCountDto;
import hms.spm.orm.dto.CampaignResponseDailyCountDto;
import hms.spm.orm.dto.TotalResponseDailyCountDto;
import hms.spm.orm.dto.VoteCountDto;
import hms.spm.orm.model.*;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Repository("campaignResponseDao")
public interface CampaignResponseDao extends UniversalDao<CampaignResponse> {

    CampaignResponse findCampaignResponseById(long id);

    /**
     * Can retrieve list of CampaignResponse by list of identifiers
     *
     * @param identifiers list of identifiers
     * @return CampaignResponse list
     */
    List<CampaignResponse> findCampaignResponsesByIds(List<Long> identifiers);

    /**
     * Can pass null values for sender, response, from, to, selected, limit, offset, order and orderField
     * to exclude them as using search parameters.
     *
     * @param campaign   campaign
     * @param sender     sender. to filter by sender or response message. Set null to ignore
     * @param response   response. to filter by sender or response message. Set null to ignore
     * @param status     Status of the response
     * @param from       from date. From and To date params are used to filter values in between. Set null to ignore
     * @param to         to date. Set null to ignore
     * @param selected   selected filter value for feedback campaigns. Set null to ignore
     * @param limit      limit. Can set null to get all in the database
     * @param offset     offset. Can set null to get all in the database
     * @param order      order. Can set null to ignore ordering
     * @param orderField orderField. Can set null to ignore ordering
     * @return query result
     */
    List<CampaignResponse> findResponseByCampaign(Campaign campaign, String sender, String response,
                                                  String status, Date from, Date to, Boolean selected,
                                                  Integer limit, Integer offset, String order, String orderField,
                                                  Boolean isValidVote, Boolean correctAnswers);

    /**
     * Can pass null values for sender, response, from, to and selected
     * to exclude them as using search parameters.
     *
     * @param campaign campaign
     * @param sender   sender. to filter by sender or response message. Set null to ignore
     * @param response response. to filter by sender or response message. Set null to ignore
     * @param status   Status of the response
     * @param from     from date. From and To date params are used to filter values in between. Set null to ignore
     * @param to       to date. Set null to ignore
     * @param selected selected filter value for feedback campaigns. Set null to ignore
     * @return query result
     */
    long findResponseCountByCampaign(Campaign campaign, String sender, String response, Boolean selected, String status,
                                     Date from, Date to, Boolean isValidVote, Boolean correctAnswers);

    List<CampaignResponse> findAllResponsesForCampaign(Campaign campaign);

    List<CampaignResponse> findAllResponsesForCampaignByStatus(Campaign campaign, String status);

    List<CampaignResponse> findCampaignResponsesWithinRange(Campaign campaign, Date fromTime, Date toTime);

    Integer countCampaignResponses(Campaign campaign);

    Map<Long, VoteCountDto> findVoteCountForCampaign(VoteCampaign voteCampaign);

    /**
     * @param campaign owning campaign
     * @param position position to get
     * @return position (th) valid campaign response in the database when ordered by received time
     */
    CampaignResponse findResponseByPosition(Campaign campaign, int position);

    /**
     * @param campaign owning campaign
     * @return random valid response from database
     */
    CampaignResponse findRandomResponse(Campaign campaign);

    /**
     * This method cannot be moved to campaign DAO since campaign class does not have an inverse relationship.
     *
     * @param from from date
     * @param to to date
     * @param user user of the campaign to filter. Set null to ignore.
     * @param limit number of campaigns to return
     * @return list of ids
     */
    List<CampaignResponseCountDto> findTopCampaignsFromCampaignResponseCount(Date from, Date to, User user, int limit);

    /**
     * @param from from date
     * @param to to date
     * @param campaignIds id's of campaigns to filter
     * @return DTO with response counts in given time range campaign vise
     */
    List<CampaignResponseDailyCountDto> findDailyCampaignViseResponseCount(Date from, Date to, List<Long> campaignIds);

    /**
     * @param from from from date
     * @param to to to date
     * @return DTO with response total counts in given time range
     */
    List<TotalResponseDailyCountDto> findDailyAllResponseCount(Date from, Date to, User user);

    List<TotalResponseDailyCountDto> findDailyResponseCount(Date from, Date to, Campaign campaign);
}
