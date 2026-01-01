package hms.spm.messenger.executor;

import hms.spm.core.service.QuestionService;
import hms.spm.orm.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Created by yasitha on 7/8/16.
 */
public class QuizCampaignExecutor extends AbstractCampaignExecutor {

    @Autowired
    QuestionService questionService;

    private static final Logger logger = LoggerFactory.getLogger(QuizCampaignExecutor.class);

    @Override
    protected void process(MessageContext messageContext) {
        if (!(messageContext.getCampaign() instanceof QuizCampaign)) {
            logger.error("Wrong campaign type [{}], expected a [QuizCampaign]",
                    messageContext.getCampaign().getClass());

            messageContext.setStatus(MessageContext.ERROR);
            return;
        }

        QuizCampaign campaign = (QuizCampaign) messageContext.getCampaign();
        MoMessage moMessage = messageContext.getMoMessage();
        String messageText = messageContext.getResponseText();

        Question question = getActiveQuestionBySettings(campaign);

        if (question == null) {
            logger.error("Could not find active question");
            return;
        }

        boolean isCorrect = isCorrectAnswer(question, messageText);

        if (MessageContext.SMS_GATEWAY.equals(messageContext.getGatewayType())) {
            prepareReplyMessages(messageContext, isCorrect);
        }

        QuizCampaignResponse campaignResponse =
                new QuizCampaignResponse(moMessage.getSender(), messageText, moMessage.getReceivedTime(),
                        Long.parseLong(moMessage.getCorrelationId()), campaign,
                        isCorrect ? campaign.getSuccessResponse() : campaign.getFailResponse(), question);

        campaignResponse.setStatus(CampaignResponse.PROCESSED);
        campaignResponse.setIsCorrect(isCorrect);
        campaignResponseService.saveCampaignResponse(campaignResponse);

        moMessage.setStatus(MoMessage.PROCESSED);
    }

    private Question getActiveQuestionBySettings(QuizCampaign campaign) {
        Question question = null;
        if (QuizCampaign.ActiveQuestionSetting.SELECT_MANUALLY.equals(campaign.getActiveQuestionSetting())) {
            question = campaign.getActiveQuestion();

        } else if (QuizCampaign.ActiveQuestionSetting.SCHEDULED.equals(campaign.getActiveQuestionSetting())) {
            question = questionService.getTimedQuestionForCurrentTimeStamp(campaign);
        }
        return question;
    }

    private boolean isCorrectAnswer(Question question, String messageText) {
        boolean isCorrectAnswer = false;
        if (question instanceof TrueFalseQuestion) {
            if (((TrueFalseQuestion) question).isAnswer()) {
                isCorrectAnswer = ((TrueFalseQuestion) question).getCorrectResponse().equalsIgnoreCase(messageText);
            } else {
                isCorrectAnswer = ((TrueFalseQuestion) question).getIncorrectResponse().equalsIgnoreCase(messageText);
            }
        } else if (question instanceof MultiChoiceQuestion) {
            for (MCQAnswer mcqAnswer : ((MultiChoiceQuestion) question).getMCQAnswers()) {
                if (mcqAnswer.getChoiceCode().equalsIgnoreCase(messageText) && mcqAnswer.isCorrect()) {
                    isCorrectAnswer = true;
                    break;
                }
            }
            //TODO override equals (answer code + isCorrect) of MCQAnswer and test with 'contains' since contains method in HashSet would be faster
        } else if (question instanceof OpenEndedQuestion) {
            for (OEAnswer oeAnswer : ((OpenEndedQuestion) question).getAnswers()) {
                if (oeAnswer.getAnswer().equalsIgnoreCase(messageText)) {
                    isCorrectAnswer = true;
                    break;
                }
            }
            //TODO override equals (answer text) of OEAnswer and test with 'contains' since contains method in HashSet would be faster
        }
        return isCorrectAnswer;
    }

    private void prepareReplyMessages(MessageContext messageContext, boolean isCorrectAnswer) {
        QuizCampaign campaign = (QuizCampaign) messageContext.getCampaign();
        MoMessage moMessage = messageContext.getMoMessage();

        String replyMessageText = "";
        if (isCorrectAnswer) {
            if (campaign.getSuccessResponse() != null && !campaign.getSuccessResponse().isEmpty()) {
                replyMessageText = campaign.getSuccessResponse();
            }
        } else {
            if (campaign.getFailResponse() != null && !campaign.getFailResponse().isEmpty()) {
                replyMessageText = campaign.getFailResponse();
            }
        }

        if (!replyMessageText.isEmpty()) {
            MtMessage replyMtMessage = new MtMessage(replyMessageText, moMessage.getSender(),
                    moMessage.getReceiver(), moMessage.getCorrelationId(), moMessage.getReceivedTime(), campaign);
            messageContext.addMtMessage(replyMtMessage);
        }
    }
}
