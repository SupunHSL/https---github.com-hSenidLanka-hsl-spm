package hms.spm.messenger.executor;

import hms.spm.core.service.CampaignResponseService;
import hms.spm.core.service.CampaignService;
import hms.spm.core.service.MoMessageService;
import hms.spm.orm.model.MessageContext;
import org.jboss.logging.MDC;
import org.springframework.beans.factory.annotation.Autowired;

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
 * @since 9/9/15 1:00 PM
 */
public abstract class AbstractCampaignExecutor implements CampaignExecutor {

    @Autowired
    CampaignService campaignService;
    @Autowired
    MoMessageService moMessageService;
    @Autowired
    CampaignResponseService campaignResponseService;

    public void execute(MessageContext messageContext) {
        MDC.put("correlationId", messageContext.getMoMessage().getCorrelationId());

        process(messageContext);
    }

    /**
     * Campaign related processing is done within this method
     *
     * @param messageContext
     * @return
     */
    protected abstract void process(MessageContext messageContext);

}
