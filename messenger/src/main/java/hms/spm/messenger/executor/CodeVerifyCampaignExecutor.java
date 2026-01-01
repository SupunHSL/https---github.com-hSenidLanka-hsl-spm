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

package hms.spm.messenger.executor;

import hms.spm.core.service.CampaignProductService;
import hms.spm.core.service.utils.CommonUtils;
import hms.spm.orm.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.PostConstruct;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

public class CodeVerifyCampaignExecutor extends AbstractCampaignExecutor {

    private static final Logger logger = LoggerFactory.getLogger(CodeVerifyCampaignExecutor.class);

    @Autowired
    private CampaignProductService campaignProductService;

    @Override
    protected void process(MessageContext messageContext) {

        if (!(messageContext.getCampaign() instanceof CodeVerifyCampaign)) {
            logger.error("Wrong campaign type [{}], expected a [CodeVerifyCampaign]",
                    messageContext.getCampaign().getClass());

            messageContext.setStatus(MessageContext.ERROR);
            return;
        }

        CodeVerifyCampaign codeVerifyCampaign = (CodeVerifyCampaign) messageContext.getCampaign();
        MoMessage moMessage = messageContext.getMoMessage();
        String messageText = messageContext.getResponseText();
        String correlationId = moMessage.getCorrelationId() != null ? moMessage.getCorrelationId() : String.valueOf(
                System.currentTimeMillis());

        String responseMessage = null;
        CodeVerifyCampaignResponse.CodeVerifyResponseStatus verificationStatus;

        if ((codeVerifyCampaign.getRegexPattern() != null && !codeVerifyCampaign.getRegexPattern().isEmpty()) &&
                !isPatternMatch(codeVerifyCampaign, messageText)) {
            verificationStatus = CodeVerifyCampaignResponse.CodeVerifyResponseStatus.INVALID_CODE_FORMAT;

            if (codeVerifyCampaign.getInvalidPatternResponse() != null &&
                    !codeVerifyCampaign.getInvalidPatternResponse().isEmpty()) {
                responseMessage = codeVerifyCampaign.getInvalidPatternResponse();
                MtMessage replyMessage = new MtMessage(responseMessage, moMessage.getSender(), moMessage.getReceiver(),
                        correlationId, new Date(), codeVerifyCampaign);
                messageContext.addMtMessage(replyMessage);
            }
        } else {
            CampaignProduct campaignProduct = campaignProductService.getCampaignProductByCampaignAndCode(codeVerifyCampaign,
                    messageText);

            if (campaignProduct != null && isValidProduct(campaignProduct)) {
                verificationStatus = CodeVerifyCampaignResponse.CodeVerifyResponseStatus.CODE_MATCHED;

                if (!codeVerifyCampaign.getSuccessResponse().isEmpty()) {
                    responseMessage = buildResponseMessage(codeVerifyCampaign, campaignProduct);
                    MtMessage replyMessage = new MtMessage(responseMessage, moMessage.getSender(), moMessage.getReceiver(),
                            correlationId, new Date(), codeVerifyCampaign);
                    messageContext.addMtMessage(replyMessage);
                } else {
                    logger.error("Success response not configured for campaign [{}]", codeVerifyCampaign.getName());
                }
            } else {
                verificationStatus = CodeVerifyCampaignResponse.CodeVerifyResponseStatus.CODE_NOT_MATCHED;

                if (!codeVerifyCampaign.getFailResponse().isEmpty()) {
                    responseMessage = messageContext.getCampaign().getFailResponse();
                    MtMessage replyMessage = new MtMessage(responseMessage,
                            moMessage.getSender(), moMessage.getReceiver(), correlationId, new Date(), codeVerifyCampaign);
                    messageContext.addMtMessage(replyMessage);
                } else {
                    logger.error("Fail response not configured for campaign [{}]", codeVerifyCampaign.getName());
                }
            }
        }

        CodeVerifyCampaignResponse campaignResponse = new CodeVerifyCampaignResponse(moMessage.getSender(), messageText,
                moMessage.getReceivedTime(), Long.parseLong(moMessage.getCorrelationId()),
                codeVerifyCampaign, responseMessage, verificationStatus);
        campaignResponse.setStatus(CampaignResponse.PROCESSED);
        campaignResponseService.saveCampaignResponse(campaignResponse);

        moMessage.setStatus(MoMessage.PROCESSED);
    }

    private String buildResponseMessage(CodeVerifyCampaign campaign, CampaignProduct campaignProduct) {

        String response = campaign.getSuccessResponse();

        if (campaign.isValidateStatus()) {
            response = CommonUtils.getProductStatusRegex().matcher(response).replaceAll(campaignProduct.getProductStatus().name());
        }

        if (campaign.isValidateExpireDate()) {
            //todo format expire date
            response = CommonUtils.getExpireDateRegex().matcher(response).replaceAll(campaignProduct.getExpiryDate().toString());
        }

        return response;
    }

    private boolean isPatternMatch(CodeVerifyCampaign codeVerifyCampaign, String messageText) {
        final String pattern = codeVerifyCampaign.getRegexPattern();
        return pattern == null || pattern.isEmpty() || messageText.matches(pattern);
    }

    private boolean isValidProduct(CampaignProduct campaignProduct) {
        if (campaignProduct.getProductStatus().equals(CampaignProduct.ProductStatus.DELETED)) {
            return false;
        }
        if (campaignProduct.getCodeVerifyCampaign().isValidateStatus() && !campaignProduct.getProductStatus().equals(
                CampaignProduct.ProductStatus.ACTIVE)) {
            return false;
        }
        if (campaignProduct.getCodeVerifyCampaign().isValidateExpireDate() &&
                campaignProduct.getExpiryDate() != null && campaignProduct.getExpiryDate().before(new Date())) {
            return false;
        }
        return true;
    }
}
