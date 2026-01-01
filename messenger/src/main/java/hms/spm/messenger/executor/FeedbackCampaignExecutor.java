package hms.spm.messenger.executor;

import hms.spm.orm.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
 * @since 9/9/15 1:47 PM
 */
public class FeedbackCampaignExecutor extends AbstractCampaignExecutor {
    private static final Logger logger = LoggerFactory.getLogger(FeedbackCampaignExecutor.class);

    @Override
    protected void process(MessageContext messageContext) {

        Campaign campaign = messageContext.getCampaign();
        MoMessage moMessage = messageContext.getMoMessage();

        String responseMessage = null;
        if (!campaign.getSuccessResponse().isEmpty()) {
            responseMessage = messageContext.getCampaign().getSuccessResponse();
            MtMessage replyMessage = new MtMessage(responseMessage,
                    moMessage.getSender(), moMessage.getReceiver(), moMessage.getCorrelationId(),
                    moMessage.getReceivedTime(), campaign);
            messageContext.addMtMessage(replyMessage);
        }

        FeedBackCampaignResponse campaignResponse =
                new FeedBackCampaignResponse(moMessage.getSender(), messageContext.getResponseText(),
                        moMessage.getReceivedTime(), Long.parseLong(moMessage.getCorrelationId()),
                        (FeedBackCampaign) messageContext.getCampaign(), false, responseMessage);
        campaignResponse.setStatus(CampaignResponse.PROCESSED);
        campaignResponseService.saveCampaignResponse(campaignResponse);

        moMessage.setStatus(MoMessage.PROCESSED);
    }

}
