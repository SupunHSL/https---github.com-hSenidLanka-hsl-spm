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
 * @Since 2/14/17 11:36 AM
 */

package hms.spm.simulator.client;

import hms.spm.simulator.context.USSDOperation;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class SPMUSSDClient extends SPMClient {

    public static final String MESSAGE = "message";
    private static final String USSD_OPERATION = "ussdOperation";
    private static final String REQUEST_ID = "requestId";
    private static final String SESSION_ID = "sessionId";
    private static final String ENCODING = "encoding";
    private static final String SOURCE_ADDRESS = "sourceAddress";
    private static final String APPLICATION_ID = "applicationId";
    private static final String VERSION = "version";
    private static final String PASSWORD = "password";

    public static String encording = "0";
    public static String applicationId = "99999";
    public static String version = "1.0";
    public static String password = "123";

    public static String mtForwardUrl = "http://localhost:8080/spm-ussd-connector/mo-listener";
    private String successResponse = "{\"statusCode\": \"S2000\"," + "  \"statusDetail\": \"Success\"}";

    public SPMUSSDClient() {
        super();
    }

    public SendStatus sendMessage(String message, USSDOperation ussdOperation, String sender, Integer encoding) {

        Map<String, Object> data = new HashMap();
        data.put(MESSAGE, message);
        data.put(USSD_OPERATION, ussdOperation.getValue());
        data.put(REQUEST_ID, System.currentTimeMillis());
        data.put(SESSION_ID, "0000" + sender + "00100");
        data.put(ENCODING, encoding);
        data.put(SOURCE_ADDRESS, sender);
        data.put(APPLICATION_ID, applicationId);
        data.put(VERSION, version);

        return super.sendMessage(data, mtForwardUrl, successResponse);
    }
}