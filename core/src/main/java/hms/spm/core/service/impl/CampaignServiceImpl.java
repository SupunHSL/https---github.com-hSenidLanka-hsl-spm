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
import hms.spm.core.service.CampaignService;
import hms.spm.core.service.error.handling.ErrorCode;
import hms.spm.core.service.utils.CommonUtils;
import hms.spm.orm.dao.CampaignDao;
import hms.spm.orm.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * @author Sadupa Wijeratne
 * @since 9/7/15 4:01 PM
 */

@Service("campaignService")
@Transactional
public class CampaignServiceImpl implements CampaignService {

    @Autowired
    private CampaignDao campaignDao;

    @Value("${max.vote.options:0}")
    private int maxVoteOptions;

    public Campaign getCampaignByKeywordAndShortCode(String keyword, String shortCode) {
        return campaignDao.findCampaignByKeywordAndShortCode(keyword, shortCode);
    }

    public List<Campaign> getAllCampaigns(String name, Integer limit, Integer offset, String order, String orderField) {
        return campaignDao.findAllCampaigns(name, limit, offset, order, orderField);
    }

    public Long getAllCampaignsCount(String name) {
        return campaignDao.findAllCampaignsCount(name);
    }

    public List<Campaign> getAllActiveCampaigns() {
        return campaignDao.findActiveCampaigns();
    }

    public List<Campaign> getCampaignsByStatus(CampaignStatus status) {
        return campaignDao.findCampaignsByStatus(status);
    }

    public List<Campaign> getAllCampaignsOfUser(User user, String name, Integer limit, Integer offset, String order,
                                                String orderField) {
        return campaignDao.findCampaignsOfUser(user, name, limit, offset, order, orderField);
    }

    public Long getUserCampaignCount(User user, String name) {
        return campaignDao.findUserCampaignCount(user, name);
    }

    public List<Campaign> getAllActiveCampaignsOfUser(User user) {
        return campaignDao.findAllActiveCampaignsOfUser(user);
    }

    public List<Campaign> getCampaignsOfUserByStatus(User user, CampaignStatus status) {
        return campaignDao.findCampaignsOfUserByStatus(user, status);
    }

    public Campaign getCampaignsOfUserByName(User user, String name) {
        return campaignDao.findCampaignsOfUserByCampaignName(user, name);
    }

    public Campaign getCampaignsOfUserByShortCodeAndKeyWord(User user, ShortCode shortCode, String keyWord) {
        return campaignDao.findCampaignsOfUserByShortCodeAndKeyWord(user, shortCode, keyWord);
    }

    public Campaign getCampaignById(long id) {
        Campaign campaign = campaignDao.findCampaignById(id);

        if (campaign == null) {
            throw new CampaignManagementException(ErrorCode.CAMPAIGN_NOT_FOUND);
        }

        return campaign;
    }

    public List<Campaign> getAllRunningCampaignsByCampaignType(CampaignType campaignType) {
        List<Campaign> campaigns = campaignDao.findRunningCampaignsByCampaignType(campaignType);
        return campaigns;
    }

    public List<Campaign> getActiveCampaignsByUserAndCampaignType(CampaignType campaignType, User user,
                                                                  Boolean ussdSupported) {
        return campaignDao.findActiveCampaignsByUserAndCampaignType(campaignType, user, ussdSupported);
    }

    public List<Campaign> getCampaignListByIdList(List<Long> ids) {
        return campaignDao.findCampaignListByIdList(ids);
    }

    public long createCampaign(Campaign campaign) throws CampaignManagementException {

        if (campaign.getKeyword().trim().isEmpty()) {
            campaign.setKeyword(null);
        }
        validateCampaignDetails(campaign);

        campaign.setStatus(CampaignStatus.PENDING);
        return campaignDao.save(campaign);
    }

    public void updateCampaign(Campaign campaign) throws CampaignManagementException {

        if (campaign.getKeyword().trim().isEmpty()) {
            campaign.setKeyword(null);
        }

        validateCampaignDetails(campaign);

        campaign.setStatus(CampaignStatus.PENDING);

        campaignDao.merge(campaign);
    }

    public CampaignStatus startCampaign(long id) throws CampaignManagementException {

        Campaign campaign = getCampaignById(id);

        Date now = new Date();

        Date start = campaign.getStartTime();
        Date end = campaign.getEndTime();

        if (start.after(end)) {
            throw new CampaignManagementException(ErrorCode.CAMPAIGN_START_TIME_MUST_BE_BEFORE_END_TIME);
        }

        CampaignStatus newStatus;
        if (end.before(now)) {
            throw new CampaignManagementException(ErrorCode.CAMPAIGN_ALREADY_EXPIRED);
        } else if (start.after(now)) {
            newStatus = CampaignStatus.SCHEDULED;
        } else {
            newStatus = CampaignStatus.RUNNING;
        }
        campaign.setStatus(newStatus);

        campaignDao.merge(campaign);

        return newStatus;
    }

    public void pauseCampaign(long id) throws CampaignManagementException {
        Campaign campaign = getCampaignById(id);

        if (CampaignStatus.RUNNING.equals(campaign.getStatus()) || CampaignStatus.SCHEDULED.equals(
                campaign.getStatus())) {
            campaign.setStatus(CampaignStatus.PAUSED);
        }

        campaignDao.merge(campaign);
    }

    public void stopCampaign(long id) throws CampaignManagementException {
        Campaign campaign = getCampaignById(id);

        if (CampaignStatus.EXPIRED.equals(campaign.getStatus())) {
            throw new CampaignManagementException(ErrorCode.CAMPAIGN_ALREADY_EXPIRED);
        }

        campaign.setStatus(CampaignStatus.STOPPED);

        campaignDao.merge(campaign);
    }

    public void removeCampaign(long id) throws CampaignManagementException {

        Campaign campaign = getCampaignById(id);

        if (!(CampaignStatus.EXPIRED.equals(campaign.getStatus()) || CampaignStatus.STOPPED.equals(
                campaign.getStatus()))) {
            throw new CampaignManagementException(ErrorCode.CAMPAIGN_IN_ACTIVE_STATE);
        }

        campaignDao.removeCampaign(campaign);
    }

    public void setActiveQuestion(QuizCampaign campaign, Question question,
                                  QuizCampaign.ActiveQuestionSetting activeQuestionSetting)
            throws CampaignManagementException {
        validateCampaignQuestionCompatibility(campaign, question, activeQuestionSetting);
        campaign.setActiveQuestion(question);
        campaignDao.merge(campaign);
    }

    private void validateCampaignDetails(Campaign campaign) throws CampaignManagementException {

        if (campaign == null || CampaignStatus.DELETED.equals(campaign.getStatus())) {
            throw new CampaignManagementException(ErrorCode.INVALID_CAMPAIGN);
        }

        if (CampaignStatus.STOPPED.equals(campaign.getStatus())) {
            throw new CampaignManagementException(ErrorCode.STOPPED_CAMPAIGN);
        }

        if (campaign.getCampaignType() == null) {
            throw new CampaignManagementException(ErrorCode.CAMPAIGN_TYPE_IS_NULL);
        }

        validateCampaignUser(campaign);

        validateShortCodeAndKeyword(campaign);

        validateStartAndEndTime(campaign);

        if (campaign instanceof CodeVerifyCampaign) {
            validateCampaignSettings((CodeVerifyCampaign) campaign);
            validateProductRegexPattern((CodeVerifyCampaign) campaign);
        }

        if (campaign instanceof VoteCampaign) {
            validateVoteCampaign((VoteCampaign) campaign);
        }
    }

    private void validateCampaignUser(Campaign campaign) {
        User user = campaign.getUser();
        if (user == null) {
            throw new CampaignManagementException(ErrorCode.CAMPAIGN_USER_IS_NULL);
        }

        if (user.getStatus().equals(UserStatus.INACTIVE)) {
            throw new CampaignManagementException(ErrorCode.CAMPAIGN_USER_IS_INACTIVE);
        }

        Campaign tempCampaign = getCampaignsOfUserByName(user, campaign.getName());
        if (tempCampaign != null && tempCampaign.getId() != campaign.getId()) {
            throw new CampaignManagementException(ErrorCode.DUPLICATE_CAMPAIGN_NAME);
        }
    }

    private void validateShortCodeAndKeyword(Campaign campaign) {
        ShortCode shortCode = campaign.getShortCode();
        User user = campaign.getUser();
        Campaign tempCampaign = null;

        if (shortCode == null) {
            throw new CampaignManagementException(ErrorCode.SHORT_CODE_IS_NULL);
        }

        if (ShortCode.ShortCodeStatus.DISABLED.equals(shortCode.getStatus())) {
            throw new CampaignManagementException(ErrorCode.CAMPAIGN_SHORT_CODE_IS_DISABLED);
        }

        if (ShortCode.ShortCodeType.PRIVATE.equals(shortCode.getType()) && shortCode.getUser().getId() != user.getId()) {
            throw new CampaignManagementException(ErrorCode.UNAUTHORIZED_SHORT_CODE);
        }

        if (ShortCode.ShortCodeType.SHARED.equals(shortCode.getType()) && !shortCode.getUsers().contains(user)) {
            throw new CampaignManagementException(ErrorCode.UNAUTHORIZED_SHORT_CODE);
        }

        String keyword = campaign.getKeyword();
        if (keyword == null || keyword.isEmpty()) {
            tempCampaign = getCampaignsOfUserByShortCodeAndKeyWord(user, shortCode, null);
            if (tempCampaign != null && tempCampaign.getId() != campaign.getId()) {
                throw new CampaignManagementException(ErrorCode.NON_UNIQUE_EMPTY_KEYWORD_CAMPAIGN_CONFIGURATION);
            }

        } else {
            if (!CommonUtils.getKeywordRegex().matcher(keyword).matches()) {
                throw new CampaignManagementException(ErrorCode.INVALID_KEYWORD_FORMAT);
            }

            tempCampaign = getCampaignsOfUserByShortCodeAndKeyWord(user, shortCode, keyword);
            if (tempCampaign != null && tempCampaign.getId() != campaign.getId()) {
                throw new CampaignManagementException(ErrorCode.NON_UNIQUE_CAMPAIGN_CONFIGURATION);
            }
        }
    }

    private void validateStartAndEndTime(Campaign campaign) {
        if (campaign.getStartTime().after(campaign.getEndTime())) {
            throw new CampaignManagementException(ErrorCode.CAMPAIGN_START_TIME_MUST_BE_BEFORE_END_TIME);
        }

        Date now = new Date();
        if (campaign.getEndTime().before(now)) {
            throw new CampaignManagementException(ErrorCode.CAMPAIGN_END_TIME_MUST_BE_FUTURE_TIME);
        }
    }

    private void validateCampaignSettings(CodeVerifyCampaign campaign) {

        String successResponse = campaign.getSuccessResponse();
        String failResponse = campaign.getFailResponse();

        if (successResponse == null || successResponse.isEmpty()) {
            throw new CampaignManagementException(ErrorCode.CODE_VERIFY_CAMPAIGN_SUCCESS_RESPONSE_IS_EMPTY);
        }

        if (failResponse == null || failResponse.isEmpty()) {
            throw new CampaignManagementException(ErrorCode.CODE_VERIFY_CAMPAIGN_FAIL_RESPONSE_IS_EMPTY);
        }

        if (CommonUtils.getProductStatusRegex().matcher(successResponse.toLowerCase()).find() && !campaign.isValidateStatus()) {
            throw new CampaignManagementException(ErrorCode.STATUS_VALIDATION_NOT_CONFIGURED);
        }

        if (CommonUtils.getExpireDateRegex().matcher(successResponse.toLowerCase()).find() && !campaign.isValidateExpireDate()) {
            throw new CampaignManagementException(ErrorCode.EXPIRE_DATE_VALIDATION_NOT_CONFIGURED);
        }

        if (CommonUtils.getProductStatusRegex().matcher(failResponse.toLowerCase()).find()  && !campaign.isValidateStatus()) {
            throw new CampaignManagementException(ErrorCode.CANNOT_USE_PARAMETERISED_CONTENT_IN_FAIL_RESPONSE);
        }

        if (CommonUtils.getExpireDateRegex().matcher(failResponse.toLowerCase()).find() && !campaign.isValidateExpireDate()) {
            throw new CampaignManagementException(ErrorCode.CANNOT_USE_PARAMETERISED_CONTENT_IN_FAIL_RESPONSE);
        }

    }

    private void validateProductRegexPattern(CodeVerifyCampaign campaign) {
        if (campaign.getRegexPattern() != null && !campaign.getRegexPattern().isEmpty()) {
            try {
                Pattern.compile(campaign.getRegexPattern());
            } catch (PatternSyntaxException pse) {
                throw new CampaignManagementException(ErrorCode.CAMPAIGN_REGEX_PATTERN_IS_INVALID);
            }
        }
    }

    private void validateVoteCampaign(VoteCampaign campaign) {
        if (maxVoteOptions != 0 && campaign.getVoteOptions().size() > maxVoteOptions) {
            throw new CampaignManagementException(ErrorCode.CAMPAIGN_VOTE_OPTION_LIMIT_EXCEED);
        }
    }

    private void validateCampaignQuestionCompatibility(QuizCampaign campaign, Question question,
                                                       QuizCampaign.ActiveQuestionSetting activeQuestionSetting) {
        if (!activeQuestionSetting.equals(campaign.getActiveQuestionSetting())) {
            throw new CampaignManagementException(ErrorCode.CAMPAIGN_INCORRECT_QUESTION_SELECT_METHOD);
        }
        if (question == null) {
            throw new CampaignManagementException(ErrorCode.CAMPAIGN_QUESTION_IS_NULL);
        }
        if (Question.QuestionStatus.DELETED.equals(question.getStatus())) {
            throw new CampaignManagementException(ErrorCode.CAMPAIGN_QUESTION_IS_DELETED);
        }
        if (!question.getQuizCampaign().equals(campaign)) {
            throw new CampaignManagementException(ErrorCode.CAMPAIGN_QUESTION_NOT_AUTHORIZED);
        }
    }
}
