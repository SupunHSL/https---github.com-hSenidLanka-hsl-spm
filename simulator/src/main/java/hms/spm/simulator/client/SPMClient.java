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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
public abstract class SPMClient {

    Logger logger = LoggerFactory.getLogger(SPMClient.class);

    private final static String NOT_FOUND_ERROR = "404 Not Found";
    private final static String NOT_FOUND_ERROR_2 = "Connection refused";

    private RestTemplate restTemplate;
    private HttpHeaders jsonHttpHeaders;

    public SPMClient() {
        restTemplate = new RestTemplate();
        jsonHttpHeaders = new HttpHeaders();
        jsonHttpHeaders.setContentType(MediaType.APPLICATION_JSON);
    }

    protected SendStatus sendMessage(Map data, String mtForwardUrl, String successResponse) {
        try {
            HttpEntity<?> entity = new HttpEntity<Object>(data, jsonHttpHeaders);
            ResponseEntity<String> response = restTemplate.exchange(mtForwardUrl, HttpMethod.POST, entity,
                    String.class);

            if (HttpStatus.OK.equals(response.getStatusCode()) && successResponse.equals(response.getBody())) {
                return SendStatus.SENT;
            }
        } catch (HttpClientErrorException e) {
            if (NOT_FOUND_ERROR.equals(e.getMessage())) {
                return SendStatus.NOT_FOUND;
            }
            logger.error("Error while sending message: ", e);
        } catch (ResourceAccessException e) {
            if (e.getMessage().endsWith(NOT_FOUND_ERROR_2)) {
                return SendStatus.NOT_FOUND;
            }
            logger.error("Error while sending message: ", e);
        } catch (Exception e) {
            logger.error("Error while sending message: ", e);
        }
        return SendStatus.ERROR;
    }

    public enum SendStatus {
        SENT,
        ERROR,
        NOT_FOUND
    }
}
