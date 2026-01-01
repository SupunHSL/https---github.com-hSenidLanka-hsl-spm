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
package hms.spm.messenger.executor;

import hms.spm.core.service.MtMessageService;
import hms.spm.messenger.connector.Connector;
import hms.spm.orm.model.MtMessage;
import org.jboss.logging.MDC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MtSender implements Runnable {

    private MtMessage mtMessage;
    private Connector connector;
    private MtMessageService mtMessageService;

    private static final Logger logger = LoggerFactory.getLogger(MtSender.class);

    public MtSender(Connector connector, MtMessage mtMessage, MtMessageService mtMessageService) {
        this.connector = connector;
        this.mtMessage = mtMessage;
        this.mtMessageService = mtMessageService;
    }

    @Override
    public void run() {
        try {
            boolean success = false;

            if(connector != null) {
                success = connector.sendMtMessage(mtMessage);
            }

            if (success) {
                mtMessage.setStatus(MtMessage.SENT);
            } else {
                mtMessage.setStatus(MtMessage.FAILED);
            }

            mtMessageService.saveMtMessage(mtMessage);
            logger.debug("MtMessage saved [{}]", mtMessage);

        } finally {
            MDC.remove("correlationId");
        }
    }
}