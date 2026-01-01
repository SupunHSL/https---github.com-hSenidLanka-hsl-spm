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

import hms.spm.core.service.CampaignManagementException;
import hms.spm.core.service.CampaignResponseService;
import hms.spm.orm.dto.*;
import hms.spm.core.service.error.handling.ErrorCode;
import hms.spm.orm.dao.CampaignResponseDao;
import hms.spm.orm.dao.VoteOptionDao;
import hms.spm.orm.model.*;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Created by kusala on 10/20/15.
 */
@Transactional
@Service("campaignResponseService")
public class CampaignResponseServiceImpl implements CampaignResponseService {

    @Autowired
    CampaignResponseDao campaignResponseDao;

    @Autowired
    VoteOptionDao voteOptionDao;

    @Value("${vote.match.use.levenshtein.analysis:false}")
    boolean useLevenshteinMatch;

    @Value("${vote.match.levenshtein.max.distance:0}")
    int maxLevenshteinDistance;

    public long saveCampaignResponse(CampaignResponse campaignResponse) {
        return campaignResponseDao.save(campaignResponse);
    }

    public CampaignResponse getCampaignResponseById(long id) {
        return campaignResponseDao.findCampaignResponseById(id);
    }

    public List<CampaignResponse> getAllResponsesOfCampaign(Campaign campaign) {
        return campaignResponseDao.findAllResponsesForCampaignByStatus(campaign, CampaignResponse.PROCESSED);
    }

    public List<CampaignResponse> getResponsesOfCampaign(Campaign campaign, Boolean selected, Date from, Date to,
                                                         String searchKey, Integer limit, Integer offset, String order,
                                                         String orderField, Boolean isValidVote, Boolean correctAnswers) {
        return campaignResponseDao.findResponseByCampaign(campaign, searchKey, searchKey, CampaignResponse.PROCESSED,
                from, to, selected, limit, offset, order, orderField, isValidVote, correctAnswers);
    }

    public long getResponseCountForCampaign(Campaign campaign, String searchKey, Boolean selected, Date from, Date to,
                                            Boolean isValidVote, Boolean correctAnswers) {
        return campaignResponseDao.findResponseCountByCampaign(campaign, searchKey, searchKey, selected,
                CampaignResponse.PROCESSED, from, to, isValidVote, correctAnswers);
    }

    public List<CampaignResponse> getResponsesOfCampaignWithinRange(Campaign campaign, Date from, Date to) {
        if (campaign == null) {
            throw new CampaignManagementException(ErrorCode.INVALID_CAMPAIGN);
        }

        if (from == null || to == null) {
            throw new CampaignManagementException(ErrorCode.EMPTY_REQUIRED_PARAMETERS);
        }

        if (from.after(to)) {
            throw new CampaignManagementException(ErrorCode.FROM_TIME_MUST_BE_BEFORE_TO_TIME);
        }

        return campaignResponseDao.findCampaignResponsesWithinRange(campaign, from, to);
    }

    public void remove(long id) {

        CampaignResponse campaignResponse = getCampaignResponseById(id);
        campaignResponse.setStatus(CampaignResponse.DELETED);

        campaignResponseDao.update(campaignResponse);
    }

    public Integer getCampaignResponseCount(Campaign campaign) {

        return campaignResponseDao.countCampaignResponses(campaign);
    }


    public void markCampaignResponseAsSelected(List<Long> identifiers) {

        for (CampaignResponse campaignResponse : campaignResponseDao.findCampaignResponsesByIds(identifiers)) {
            ((FeedBackCampaignResponse) campaignResponse).setSelected(true);

            campaignResponseDao.update(campaignResponse);
        }
    }

    public void removeResponseFromSelectedList(long id) {
        FeedBackCampaignResponse campaignResponse = (FeedBackCampaignResponse) getCampaignResponseById(id);
        campaignResponse.setSelected(false);

        campaignResponseDao.update(campaignResponse);
    }

    public void removeAllResponsesFromSelectedList(Campaign campaign) {
        List<CampaignResponse> campaignResponses =
                getResponsesOfCampaign(campaign, true, null, null, null, null, null, null, null, null, null);

        for (CampaignResponse campaignResponse : campaignResponses) {
            ((FeedBackCampaignResponse) campaignResponse).setSelected(false);
            campaignResponseDao.update(campaignResponse);
        }
    }

    public Map<Long, VoteCountDto> getVoteCountForCampaign(VoteCampaign voteCampaign) {
        return campaignResponseDao.findVoteCountForCampaign(voteCampaign);
    }

    public List<ResponseVoteMatches> analyzeInvalidVoteResponses(Long responseId, VoteCampaign campaign) {

        List<VoteCampaignResponse> invalidResponses;
        if (responseId != null) {
            invalidResponses = new ArrayList<VoteCampaignResponse>();
            VoteCampaignResponse response =
                    (VoteCampaignResponse) campaignResponseDao.findCampaignResponseById(responseId);
            if (response.getVoteOption() == null) {
                invalidResponses.add(response);
            }
        } else {
            invalidResponses = (List<VoteCampaignResponse>) (List<?>) campaignResponseDao
                    .findResponseByCampaign(campaign, null, null, CampaignResponse.PROCESSED, null, null, null, null,
                            null, null, null, false, null);
        }

        List<ResponseVoteMatches> matches = new ArrayList<ResponseVoteMatches>();

        for (VoteCampaignResponse response : invalidResponses) {
            List<VoteOptionDto> voteOptions = new ArrayList<VoteOptionDto>();
            for (VoteOption voteOption : campaign.getVoteOptions()) {
                if (VoteOption.ENABLED.equals(voteOption.getStatus()) &&
                        response.getResponse() != null && !response.getResponse().isEmpty()) {
                    if (StringUtils.containsIgnoreCase(voteOption.getDisplayValue(), response.getResponse()) ||
                            StringUtils.containsIgnoreCase(voteOption.getDescription(), response.getResponse())) {
                        voteOptions.add(new VoteOptionDto(voteOption.getId(), voteOption.getVoteOption(),
                                voteOption.getDisplayValue(), voteOption.getDescription()));
                    }
                    if (useLevenshteinMatch && voteOption.getVoteOption() != null &&
                            response.getResponse() != null &&
                            StringUtils
                                    .getLevenshteinDistance(voteOption.getVoteOption(), response.getResponse()) <=
                                    maxLevenshteinDistance) {
                        voteOptions.add(new VoteOptionDto(voteOption.getId(), voteOption.getVoteOption(),
                                voteOption.getDisplayValue(), voteOption.getDescription()));
                    }
                }
            }
            if (voteOptions.size() > 0) {
                matches.add(
                        new ResponseVoteMatches(response.getId(), response.getResponse(), response.getPhoneNumber(),
                                voteOptions));
            }
        }

        return matches;
    }

    public void assignResponsesForVoteOption(Map<Long, Long> responseVoteMap, VoteCampaign campaign) {
        for (Map.Entry<Long, Long> entry : responseVoteMap.entrySet()) {
            VoteCampaignResponse voteCampaignResponse =
                    (VoteCampaignResponse) campaignResponseDao.findCampaignResponseById(entry.getKey());
            if (voteCampaignResponse.getVoteOption() != null || voteCampaignResponse.getCampaign() != campaign) {
                continue;
            }
            VoteOption voteOption = voteOptionDao.findVoteOptionById(entry.getValue());
            voteCampaignResponse.setVoteOption(voteOption);
            campaignResponseDao.merge(voteCampaignResponse);
        }
    }

    public CampaignResponse getResponseByPosition (Campaign campaign, int position) {
        return campaignResponseDao.findResponseByPosition(campaign, position);
    }

    public CampaignResponse getRandomResponse (Campaign campaign) {
        return campaignResponseDao.findRandomResponse(campaign);
    }

    public List<CampaignResponseCountDto> getTopCampaignsFromCampaignResponseCount(Date from, Date to, User user, int limit) {
        return campaignResponseDao.findTopCampaignsFromCampaignResponseCount(from, to, user, limit);
    }

    public List<CampaignResponseDailyCountDto> getDailyCampaignViseResponseCount(Date from, Date to, List<Long> campaignIds) {
        return campaignResponseDao.findDailyCampaignViseResponseCount(from, to, campaignIds);
    }
    
    public List<TotalResponseDailyCountDto> getDailyAllResponseCount(Date from, Date to, User user) {
        return campaignResponseDao.findDailyAllResponseCount(from, to, user);
    }

    public List<TotalResponseDailyCountDto> getDailyResponseCount(Date from, Date to, Campaign campaign) {
        return campaignResponseDao.findDailyResponseCount(from, to, campaign);
    }
}
