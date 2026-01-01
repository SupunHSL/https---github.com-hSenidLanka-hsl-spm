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


import hms.spm.ussd.session.UssdMoMessage;
import hms.spm.ussd.session.UssdMtMessage;

import java.util.Map;

public abstract class AbstractUssdConnector {

    public abstract UssdMoMessage extractUssdMoMessage(Map<String, String> request);

    public abstract void sendUssdMtMessage(UssdMtMessage ussdMtMessage);

}
