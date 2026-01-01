/*
 * (C) Copyright 2016 hSenid Mobile Solutions (Pvt) Limited.
 * All Rights Reserved.
 * <p/>
 * These materials are unpublished, proprietary, confidential source code of
 * hSenid Mobile Solutions (Pvt) Limited and constitute a TRADE SECRET
 * of hSenid Mobile Solutions (Pvt) Limited.
 * <p/>
 * hSenid Mobile Solutions (Pvt) Limited retains all title to and intellectual
 * property rights in these materials.
 *
 * @Author Yasitha Thilakaratne
 * @Since 10/27/16 4:55 PM
 */

import hms.spm.core.service.CampaignService;
import hms.spm.core.service.MoMessageService;
import hms.spm.core.service.MtMessageService;
import hms.spm.messenger.connector.Connector;
import hms.spm.messenger.connector.GmcConnector;
import hms.spm.messenger.connector.SpmMessageProcessor;
import hms.spm.messenger.executor.*;
import hms.spm.orm.factory.CampaignFactory;
import hms.spm.orm.model.*;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.mockito.verification.Timeout;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration("classpath:mvc-dispatcher-servlet.xml")
public class TestSPMMessageProcessor {

    @Mock
    private MoMessageService moMessageService;

    @Mock
    private MtMessageService mtMessageService;

    @Mock
    private CampaignService campaignService;

    @Mock
    private FeedbackCampaignExecutor feedbackCampaignExecutor;

    @Mock
    private CodeVerifyCampaignExecutor codeVerifyCampaignExecutor;

    @Mock
    private VoteCampaignExecutor voteCampaignExecutor;

    @Mock
    private QuizCampaignExecutor quizCampaignExecutor;

    @Spy
    private ThreadPoolTaskExecutor moTaskExecutor;

    @Spy
    private ThreadPoolTaskExecutor mtTaskExecutor;

    @Spy
    private Connector connector = new GmcConnector();

    @Spy
    private Map<CampaignType, CampaignExecutor> campaignExecutors = new HashMap<>();

    MessageContext messageContext;

    MtMessage mtMessage;

    @InjectMocks
    SpmMessageProcessor spmMessageProcessor;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        moTaskExecutor.setMaxPoolSize(1);
        moTaskExecutor.setQueueCapacity(10);
        moTaskExecutor.initialize();

        mtTaskExecutor.setMaxPoolSize(1);
        mtTaskExecutor.setQueueCapacity(10);
        mtTaskExecutor.initialize();

        connector.setMtForwardUrl("http://localhost1:8080/test-url");

        campaignExecutors.put(CampaignType.FEEDBACK, feedbackCampaignExecutor);
        campaignExecutors.put(CampaignType.CODE_VERIFY, codeVerifyCampaignExecutor);
        campaignExecutors.put(CampaignType.VOTE, voteCampaignExecutor);
        campaignExecutors.put(CampaignType.QUIZ, quizCampaignExecutor);
    }

    @After
    public void tearDown() {
        ThreadPoolExecutor moExecutor = moTaskExecutor.getThreadPoolExecutor();
        if (!moExecutor.isShutdown()) {
            moExecutor.shutdownNow();
        }
        ThreadPoolExecutor mtExecutor = mtTaskExecutor.getThreadPoolExecutor();
        if (!mtExecutor.isShutdown()) {
            mtExecutor.shutdownNow();
        }
    }

    @Test(timeout = 10000)
    public void messageProcessor_process_success() throws InterruptedException {

        String keyword = "AA";
        String shortCode = "7788";
        String productName = "testProduct";

        MoMessage moMessage = new MoMessage(keyword + " " + productName, "0700000000", shortCode, "", new Date());
        messageContext = new MessageContext(moMessage, MessageContext.PENDING, MessageContext.SMS_GATEWAY);

        mtMessage = new MtMessage();

        CodeVerifyCampaign campaign = CampaignFactory.createCampaign(CampaignType.CODE_VERIFY);
        campaign.setName("test campaign");
        campaign.setKeyword(keyword);
        campaign.setShortCode(new ShortCode(shortCode, ShortCode.ShortCodeStatus.ENABLED, ShortCode.ShortCodeType.SHARED, null));
        campaign.setStatus(CampaignStatus.RUNNING);

        when(campaignService.getCampaignByKeywordAndShortCode(keyword, shortCode)).thenReturn(campaign);

        Answer campaignExecutorAnswer = new Answer() {
            @Override
            public Object answer(InvocationOnMock invocationOnMock) throws Throwable {
                messageContext.addMtMessage(mtMessage);
                messageContext.setStatus(MessageContext.PROCESSED);
                messageContext.getMoMessage().setStatus(MoMessage.PROCESSED);
                return null;
            }
        };

        Mockito.doAnswer(campaignExecutorAnswer).when(feedbackCampaignExecutor).execute(messageContext);
        Mockito.doAnswer(campaignExecutorAnswer).when(codeVerifyCampaignExecutor).execute(messageContext);
        Mockito.doAnswer(campaignExecutorAnswer).when(voteCampaignExecutor).execute(messageContext);
        Mockito.doAnswer(campaignExecutorAnswer).when(quizCampaignExecutor).execute(messageContext);

        doReturn(true).when(connector).sendMtMessage(any(MtMessage.class));

        spmMessageProcessor.startCampaignProcessor(messageContext, connector);

        moTaskExecutor.shutdown();
        moTaskExecutor.getThreadPoolExecutor().awaitTermination(10000, TimeUnit.MILLISECONDS);

        verify(codeVerifyCampaignExecutor).execute(any(MessageContext.class));

        assertEquals(MessageContext.PROCESSED, messageContext.getStatus());

        assertEquals(MoMessage.PROCESSED, messageContext.getMoMessage().getStatus());

    }
}
