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

package hms.spm.ussd.connector;

import hms.spm.ussd.session.UssdMtMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

@Component
public class UssdMtSender {
    private static final Logger logger = LoggerFactory.getLogger(UssdMtRunner.class);

    @Autowired
    private ThreadPoolTaskExecutor ussdMtExecutor;

    private AbstractUssdConnector ussdConnector;

    public void sendUssdMtMessage(UssdMtMessage ussdMtMessage){

        UssdMtRunner ussdMtRunner = new UssdMtRunner(ussdMtMessage, ussdConnector);
        ussdMtExecutor.execute(ussdMtRunner);

        //monitor queue size
        int queueSize = ussdMtExecutor.getThreadPoolExecutor().getQueue().size();
        if (queueSize > 5) {
            int queueCapacity = queueSize + ussdMtExecutor.getThreadPoolExecutor().getQueue().remainingCapacity();
            logger.info("Queue size: [{}/{}]", queueSize, queueCapacity);
        }
    }

    public AbstractUssdConnector getUssdConnector() {
        return ussdConnector;
    }

    public void setUssdConnector(AbstractUssdConnector ussdConnector) {
        this.ussdConnector = ussdConnector;
    }
}
