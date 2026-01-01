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
import org.slf4j.MDC;

public class UssdMtRunner implements Runnable {
    private UssdMtMessage ussdMtMessage;
    private AbstractUssdConnector ussdConnector;

    public UssdMtRunner(UssdMtMessage ussdMtMessage, AbstractUssdConnector ussdConnector) {
        this.ussdMtMessage = ussdMtMessage;
        this.ussdConnector = ussdConnector;
    }

    @Override
    public void run() {
        MDC.put("correlationId", ussdMtMessage.getDestinationAddress());
        ussdConnector.sendUssdMtMessage(ussdMtMessage);
    }
}
