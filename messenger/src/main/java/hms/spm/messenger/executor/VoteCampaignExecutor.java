package hms.spm.messenger.executor;

import hms.spm.orm.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;

/**
 * Created by yasitha on 5/26/16.
 */
public class VoteCampaignExecutor extends AbstractCampaignExecutor {

    private static final Logger logger = LoggerFactory.getLogger(VoteCampaignExecutor.class);

    @Override
    protected void process(MessageContext messageContext) {
        if (!(messageContext.getCampaign() instanceof VoteCampaign)) {
            logger.error("Wrong campaign type [{}], expected a [VoteCampaign]",
                    messageContext.getCampaign().getClass());

            messageContext.setStatus(MessageContext.ERROR);
            return;
        }

        VoteCampaign voteCampaign = (VoteCampaign) messageContext.getCampaign();
        MoMessage moMessage = messageContext.getMoMessage();
        String messageText = messageContext.getResponseText();

        Set<VoteOption> voteOptionsForCampaign = voteCampaign.getVoteOptions();

        VoteCampaignResponse campaignResponse =
                new VoteCampaignResponse(moMessage.getSender(), messageText, moMessage.getReceivedTime(),
                        Long.parseLong(moMessage.getCorrelationId()), voteCampaign);

        boolean isValidVoteOption = false;
        for (VoteOption voteOption : voteOptionsForCampaign) {
            if (VoteOption.ENABLED.equals(voteOption.getStatus()) &&
                    voteOption.getVoteOption().equalsIgnoreCase(messageText)) {
                isValidVoteOption = true;
                campaignResponse.setVoteOption(voteOption);
                break;
            }
        }

        if (isValidVoteOption) {
            if (voteCampaign.getSuccessResponse() != null && !voteCampaign.getSuccessResponse().isEmpty()) {
                campaignResponse.setMtMsg(messageContext.getCampaign().getSuccessResponse());
            }
        } else {
            if (voteCampaign.getFailResponse() != null && !voteCampaign.getFailResponse().isEmpty()) {
                campaignResponse.setMtMsg(messageContext.getCampaign().getFailResponse());
            }
        }

        campaignResponse.setStatus(CampaignResponse.PROCESSED);
        campaignResponseService.saveCampaignResponse(campaignResponse);

        if (MessageContext.SMS_GATEWAY.equals(messageContext.getGatewayType())) {
            prepareReplyMessages(messageContext, isValidVoteOption);
        }

        moMessage.setStatus(MoMessage.PROCESSED);
    }

    private void prepareReplyMessages(MessageContext messageContext, boolean isValidVoteOption) {
        VoteCampaign voteCampaign = (VoteCampaign) messageContext.getCampaign();
        MoMessage moMessage = messageContext.getMoMessage();
        String replyMessageText = "";

        if (isValidVoteOption) {
            if (voteCampaign.getSuccessResponse() != null && !voteCampaign.getSuccessResponse().isEmpty()) {
                replyMessageText = voteCampaign.getSuccessResponse();
            }
        } else {
            if (voteCampaign.getFailResponse() != null && !voteCampaign.getFailResponse().isEmpty()) {
                replyMessageText = voteCampaign.getFailResponse();
            }
        }

        if (!replyMessageText.isEmpty()) {
            MtMessage replyMtMessage = new MtMessage(replyMessageText, moMessage.getSender(),
                    moMessage.getReceiver(), moMessage.getCorrelationId(), moMessage.getReceivedTime(), voteCampaign);
            messageContext.addMtMessage(replyMtMessage);
        }
    }
}
