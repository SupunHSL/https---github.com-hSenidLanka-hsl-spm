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

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class SPMGMCClient extends SPMClient {

    public static String mtForwardUrl = "http://localhost:8080/spm-messenger/mo-receiver";
    private static final String SUCCESS_RESPONSE = "success";

    public static final String MESSAGE = "message";
    private static final String SENDER = "sender";
    private static final String GATEWAY = "gateway";
    private static final String CORRELATION_ID = "correlationId";
    private static final String RECEIVED_TIME = "receivedTime";

    public SPMGMCClient() {
        super();
    }

    public SendStatus sendMessage(String message, String sender, String gateway) {
        Map<String, Object> data = new HashMap();
        data.put(MESSAGE, message);
        data.put(GATEWAY, gateway);
        data.put(SENDER, sender);
        data.put(RECEIVED_TIME, System.currentTimeMillis());
        data.put(CORRELATION_ID, System.currentTimeMillis());

        return super.sendMessage(data, mtForwardUrl, SUCCESS_RESPONSE);
    }
}