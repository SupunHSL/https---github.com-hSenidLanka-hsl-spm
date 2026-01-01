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
import sun.reflect.generics.reflectiveObjects.NotImplementedException;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

@Component
public class SPMSMPPClient extends SPMClient {

    public static final String MESSAGE = "message";
    private static final String SENDER_ADDRESS = "sender-address";
    private static final String RECIPIENT_ADDRESS = "recipient-address";
    private static final String OPERATOR = "operator";
    private static final String CORRELATION_ID = "correlation-id";
    private static final String NCS_TYPE = "ncs-type";
    private static final String ENCODING = "encoding";
    private static final String VERSION = "version";

    private static final String SUCCESS_RESPONSE = "success";
    public static String mtForwardUrl = "http://localhost:8080/spm-messenger/mo-receiver";
    public static String nscType = "smsc";
    public static String operator = "test";
    public static int encoding = 0;

    public SPMSMPPClient() {
        super();
    }

    public SendStatus sendMessage(String message, String sender, String receiver) {
        message = encodeMessage(message);

        Map<String, Object> data = new HashMap<String, Object>();
        data.put(MESSAGE, message);
        data.put(SENDER_ADDRESS, sender);
        data.put(RECIPIENT_ADDRESS, receiver);
        data.put(OPERATOR, SPMSMPPClient.operator);
        data.put(NCS_TYPE, SPMSMPPClient.nscType);
        data.put(CORRELATION_ID, System.currentTimeMillis());
        data.put(ENCODING, SPMSMPPClient.encoding);

        return super.sendMessage(data, mtForwardUrl, SUCCESS_RESPONSE);
    }

    private String encodeMessage(String message) {
        switch (SPMSMPPClient.encoding) {
            case 0:
                return message;
            case 6:
                return String.format("%040x", new BigInteger(1, message.getBytes()));
            default:
                logger.warn("Encoding type has not implemented : {}", SPMSMPPClient.encoding);
                return message;
        }
    }
}