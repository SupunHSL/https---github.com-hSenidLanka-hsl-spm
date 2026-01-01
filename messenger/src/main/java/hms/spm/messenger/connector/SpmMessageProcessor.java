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

package hms.spm.messenger.connector;

import hms.spm.core.service.CampaignResponseService;
import hms.spm.core.service.CampaignService;
import hms.spm.core.service.MoMessageService;
import hms.spm.core.service.MtMessageService;
import hms.spm.messenger.executor.*;
import hms.spm.orm.model.CampaignType;
import hms.spm.orm.model.MessageContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SpmMessageProcessor {
    @Autowired
    private MoMessageService moMessageService;
    @Autowired
    private MtMessageService mtMessageService;
    @Autowired
    private CampaignService campaignService;
    @Autowired
    private FeedbackCampaignExecutor feedbackCampaignExecutor;
    @Autowired
    private CodeVerifyCampaignExecutor codeVerifyCampaignExecutor;
    @Autowired
    private VoteCampaignExecutor voteCampaignExecutor;
    @Autowired
    QuizCampaignExecutor quizCampaignExecutor;
    @Autowired
    private ThreadPoolTaskExecutor moTaskExecutor;
    @Autowired
    private ThreadPoolTaskExecutor mtTaskExecutor;

    private Map<CampaignType, CampaignExecutor> campaignExecutors = new ConcurrentHashMap<>();

    @PostConstruct
    private void construct() {
        campaignExecutors.put(CampaignType.FEEDBACK, feedbackCampaignExecutor);
        campaignExecutors.put(CampaignType.CODE_VERIFY, codeVerifyCampaignExecutor);
        campaignExecutors.put(CampaignType.VOTE, voteCampaignExecutor);
        campaignExecutors.put(CampaignType.QUIZ, quizCampaignExecutor);
    }

    public void startCampaignProcessor(MessageContext messageContext, Connector connector) {
        CampaignRunner moRunner = new CampaignRunner(messageContext, campaignService, moMessageService,
                mtMessageService, campaignExecutors, connector, mtTaskExecutor);
        moTaskExecutor.execute(moRunner);
    }

}
