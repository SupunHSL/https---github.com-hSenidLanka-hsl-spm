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
 * @Since 10/18/16 11:22 AM
 */

import hms.spm.core.service.CampaignService;
import hms.spm.core.service.MoMessageService;
import hms.spm.core.service.MtMessageService;
import hms.spm.messenger.connector.CampaignRunner;
import hms.spm.messenger.connector.Connector;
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
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration("classpath:mvc-dispatcher-servlet.xml")
public class TestCampaignRunner {

    @Spy
    private MessageContext messageContext;

    @Mock
    private CampaignService campaignService;

    @Mock
    private MoMessageService moMessageService;

    @Mock
    private MtMessageService mtMessageService;

    @Spy
    private Map<CampaignType, CampaignExecutor> campaignExecutors = new HashMap<>();

    @Mock
    private FeedbackCampaignExecutor feedbackCampaignExecutor;

    @Mock
    private CodeVerifyCampaignExecutor codeVerifyCampaignExecutor;

    @Mock
    private VoteCampaignExecutor voteCampaignExecutor;

    @Mock
    private QuizCampaignExecutor quizCampaignExecutor;

    @Mock
    private Connector connector;

    @Mock
    private ThreadPoolTaskExecutor mtTaskexcecutor;

    @InjectMocks
    private CampaignRunner campaignRunner;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        campaignExecutors.put(CampaignType.FEEDBACK, feedbackCampaignExecutor);
        campaignExecutors.put(CampaignType.CODE_VERIFY, codeVerifyCampaignExecutor);
        campaignExecutors.put(CampaignType.VOTE, voteCampaignExecutor);
        campaignExecutors.put(CampaignType.QUIZ, quizCampaignExecutor);
    }

    @After
    public void tearDown() {

    }

    @Test
    public void runner_codeVerifyCampaignMessage_success() {

        String keyword = "AA";
        String shortCode = "7788";
        String productName = "testProduct";

        MoMessage moMessage = new MoMessage(keyword + " " + productName, "0700000000", shortCode, "", new Date());
        messageContext.setMoMessage(moMessage);
        messageContext.setGatewayType(MessageContext.SMS_GATEWAY);

        CodeVerifyCampaign campaign = CampaignFactory.createCampaign(CampaignType.CODE_VERIFY);
        campaign.setName("test campaign");
        campaign.setKeyword(keyword);
        campaign.setShortCode(new ShortCode(shortCode, ShortCode.ShortCodeStatus.ENABLED, ShortCode.ShortCodeType.SHARED, null));
        campaign.setStatus(CampaignStatus.RUNNING);

        when(campaignService.getCampaignByKeywordAndShortCode(keyword, shortCode)).thenReturn(campaign);

        Mockito.doAnswer(new Answer() {
            @Override
            public Object answer(InvocationOnMock invocationOnMock) throws Throwable {
                messageContext.setStatus(MessageContext.PROCESSED);
                return null;
            }
        }).when(codeVerifyCampaignExecutor).execute(messageContext);

        when(moMessageService.saveMoMessage(moMessage)).thenReturn(1L);

        campaignRunner.run();

        assertEquals(messageContext.getStatus(), MessageContext.PROCESSED);

        verify(campaignService).getCampaignByKeywordAndShortCode(keyword, shortCode);
    }

    @Test
    public void runner_invalidKeywordOrShortCode_error() {
        String keyword = "AA";
        String shortCode = "7788";
        String message = "test";

        MoMessage moMessage = new MoMessage(keyword + " " + message, "0700000000", shortCode, "", new Date());
        messageContext.setMoMessage(moMessage);
        messageContext.setGatewayType(MessageContext.SMS_GATEWAY);

        when(campaignService.getCampaignByKeywordAndShortCode(keyword, shortCode)).thenReturn(null);

        campaignRunner.run();

        assertEquals(moMessage.getStatus(), MoMessage.INVALID);
        assertEquals(messageContext.getStatus(), MessageContext.ERROR);

        verify(campaignService).getCampaignByKeywordAndShortCode(keyword, shortCode);
    }

    /**
     * Invalid MSISDN: shorter then 8 characters
     */
    @Test
    public void runner_invalidSender_error() {
        String keyword = "AA";
        String shortCode = "7788";
        String message = "test";

        MoMessage moMessage = new MoMessage(keyword + " " + message, "9999", shortCode, "", new Date());
        messageContext.setMoMessage(moMessage);
        messageContext.setGatewayType(MessageContext.SMS_GATEWAY);

        CodeVerifyCampaign campaign = CampaignFactory.createCampaign(CampaignType.CODE_VERIFY);
        campaign.setName("test campaign");
        campaign.setKeyword(keyword);
        campaign.setShortCode(new ShortCode(shortCode, ShortCode.ShortCodeStatus.ENABLED, ShortCode.ShortCodeType.SHARED, null));
        campaign.setStatus(CampaignStatus.RUNNING);

        campaign.setBlockInvalidMSINDNs(true);

        when(campaignService.getCampaignByKeywordAndShortCode(keyword, shortCode)).thenReturn(campaign);

        campaignRunner.run();

        assertEquals(moMessage.getStatus(), MoMessage.INVALID_MSISDN);
        assertEquals(messageContext.getStatus(), MessageContext.ERROR);

        verify(campaignService).getCampaignByKeywordAndShortCode(keyword, shortCode);
        verify(codeVerifyCampaignExecutor, atMost(0)).execute(messageContext);
    }

    /**
     * Invalid MSISDN: longer than 15 characters
     */
    @Test
    public void runner_invalidSender2_error() {
        String keyword = "AA";
        String shortCode = "7788";
        String message = "test";

        MoMessage moMessage = new MoMessage(keyword + " " + message, "+123456789012345", shortCode, "", new Date());
        messageContext.setMoMessage(moMessage);
        messageContext.setGatewayType(MessageContext.SMS_GATEWAY);

        CodeVerifyCampaign campaign = CampaignFactory.createCampaign(CampaignType.CODE_VERIFY);
        campaign.setName("test campaign");
        campaign.setKeyword(keyword);
        campaign.setShortCode(new ShortCode(shortCode, ShortCode.ShortCodeStatus.ENABLED, ShortCode.ShortCodeType.SHARED, null));
        campaign.setStatus(CampaignStatus.RUNNING);

        campaign.setBlockInvalidMSINDNs(true);

        when(campaignService.getCampaignByKeywordAndShortCode(keyword, shortCode)).thenReturn(campaign);

        campaignRunner.run();

        assertEquals(moMessage.getStatus(), MoMessage.INVALID_MSISDN);
        assertEquals(messageContext.getStatus(), MessageContext.ERROR);

        verify(campaignService).getCampaignByKeywordAndShortCode(keyword, shortCode);
        verify(codeVerifyCampaignExecutor, atMost(0)).execute(messageContext);
    }

    /**
     * Invalid MSISDN: contains letters in last 8 characters of sender ID
     */
    @Test
    public void runner_invalidSender3_error() {
        String keyword = "AA";
        String shortCode = "7788";
        String message = "test";

        MoMessage moMessage = new MoMessage(keyword + " " + message, "HMSSPMTEST", shortCode, "", new Date());
        messageContext.setMoMessage(moMessage);
        messageContext.setGatewayType(MessageContext.SMS_GATEWAY);

        CodeVerifyCampaign campaign = CampaignFactory.createCampaign(CampaignType.CODE_VERIFY);
        campaign.setName("test campaign");
        campaign.setKeyword(keyword);
        campaign.setShortCode(new ShortCode(shortCode, ShortCode.ShortCodeStatus.ENABLED, ShortCode.ShortCodeType.SHARED, null));
        campaign.setStatus(CampaignStatus.RUNNING);

        campaign.setBlockInvalidMSINDNs(true);

        when(campaignService.getCampaignByKeywordAndShortCode(keyword, shortCode)).thenReturn(campaign);

        campaignRunner.run();

        assertEquals(moMessage.getStatus(), MoMessage.INVALID_MSISDN);
        assertEquals(messageContext.getStatus(), MessageContext.ERROR);

        verify(campaignService).getCampaignByKeywordAndShortCode(keyword, shortCode);
        verify(codeVerifyCampaignExecutor, atMost(0)).execute(messageContext);
    }

    @Test
    public void runner_blockedUser_error() {
        String keyword = "AA";
        String shortCode = "7788";
        String message = "test";

        MoMessage moMessage = new MoMessage(keyword + " " + message, "0700000000", shortCode, "", new Date());
        messageContext.setMoMessage(moMessage);
        messageContext.setGatewayType(MessageContext.SMS_GATEWAY);

        CodeVerifyCampaign campaign = CampaignFactory.createCampaign(CampaignType.CODE_VERIFY);
        campaign.setName("test campaign");
        campaign.setKeyword(keyword);
        campaign.setShortCode(new ShortCode(shortCode, ShortCode.ShortCodeStatus.ENABLED, ShortCode.ShortCodeType.SHARED, null));
        campaign.setStatus(CampaignStatus.RUNNING);

        Map<String, BlackListedUser> blackListedUserMap = new HashMap<>();
        blackListedUserMap.put("0700000000", new BlackListedUser(1L, "0700000000", "", campaign));
        blackListedUserMap.put("0700000001", new BlackListedUser(2L, "0700000001", "", campaign));

        campaign.setBlackListedUserMap(blackListedUserMap);
        campaign.setValidateForBlocked(true);

        when(campaignService.getCampaignByKeywordAndShortCode(keyword, shortCode)).thenReturn(campaign);

        campaignRunner.run();

        assertEquals(moMessage.getStatus(), MoMessage.BLOCKED_USER);
        assertEquals(messageContext.getStatus(), MessageContext.ERROR);

        verify(campaignService).getCampaignByKeywordAndShortCode(keyword, shortCode);
        verify(codeVerifyCampaignExecutor, atMost(0)).execute(messageContext);
    }
}
