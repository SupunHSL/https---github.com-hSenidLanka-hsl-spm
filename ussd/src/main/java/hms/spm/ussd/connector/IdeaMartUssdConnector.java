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
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Component
public class IdeaMartUssdConnector extends AbstractUssdConnector {

    private static final Logger logger = LoggerFactory.getLogger(IdeaMartUssdConnector.class);

    private static final String MESSAGE = "message";
    private static final String USSD_OPERATION = "ussdOperation";
    private static final String REQUEST_ID = "requestId";
    private static final String SESSION_ID = "sessionId";
    private static final String ENCODING = "encoding";
    private static final String SOURCE_ADDRESS = "sourceAddress";
    private static final String APPLICATION_ID = "applicationId";
    private static final String VERSION = "version";
    private static final String PASSWORD = "password";
    private static final String DESTINATION_ADDRESS = "destinationAddress";

    @Value("${mtForwardUrl.ideamart}")
    private String mtForwardUrl;

    @Value("${ideaMart.request.applicationPWD}")
    private String ideaMartAppPwd;

    @Value("${rest.template.read.timeout}")
    private int readTimeout;

    @Value("${rest.template.connection.timeout}")
    private int connectionTimeout;

    RestTemplate restTemplate;
    HttpHeaders httpHeaders;

    public IdeaMartUssdConnector() {
        restTemplate = new RestTemplate();
        httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);

        ((SimpleClientHttpRequestFactory)restTemplate.getRequestFactory()).setReadTimeout(readTimeout);
        ((SimpleClientHttpRequestFactory)restTemplate.getRequestFactory()).setConnectTimeout(connectionTimeout);
    }

    @Override
    public UssdMoMessage extractUssdMoMessage(Map<String, String> request) {
        String message = request.get(MESSAGE).trim();
        String ussdOperation = request.get(USSD_OPERATION);
        String requestId = request.get(REQUEST_ID);
        String sessionId = request.get(SESSION_ID);
        String encoding = request.get(ENCODING);
        String sourceAddress = request.get(SOURCE_ADDRESS);
        String applicationId = request.get(APPLICATION_ID);
        String version = request.get(VERSION);

        if(StringUtils.isBlank(ussdOperation)){
            throw new IllegalStateException("Invalid USSD opration");
        }

        if(StringUtils.isBlank(sourceAddress)){
            throw new IllegalStateException("Invalid source address");
        }

        // todo validate
        String msisdn = sourceAddress.trim().substring(4);

        return new UssdMoMessage(message, ussdOperation, requestId, sessionId, encoding, msisdn, applicationId,
                version);
    }

    @Override
    public void sendUssdMtMessage(UssdMtMessage ussdMtMessage) {
        try {
            Map<String, Object> dataMap = new HashMap<>();
            dataMap.put(MESSAGE, ussdMtMessage.getMessage());
            dataMap.put(APPLICATION_ID, ussdMtMessage.getApplicationId());
            dataMap.put(PASSWORD, ideaMartAppPwd);
            dataMap.put(SESSION_ID, ussdMtMessage.getSessionId());
            dataMap.put(USSD_OPERATION, ussdMtMessage.getUssdOperation());
            dataMap.put(DESTINATION_ADDRESS, "tel:" + ussdMtMessage.getDestinationAddress());

            HttpEntity<?> entity = new HttpEntity<Object>(dataMap, httpHeaders);

            logger.debug("MtMessage pkt [{}]", dataMap);

            ResponseEntity<String> response = restTemplate.exchange(mtForwardUrl, HttpMethod.POST, entity,
                    String.class);

            logger.debug("MtMessage notification end point returned [{}]", response);

        } catch (Exception e) {
            logger.debug("Ussd MT Exception occurred ", e);

        }
    }
}
