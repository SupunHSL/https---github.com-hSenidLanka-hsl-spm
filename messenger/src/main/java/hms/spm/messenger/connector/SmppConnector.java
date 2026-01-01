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
 * @author: kusala
 *
 */

package hms.spm.messenger.connector;

import hms.spm.orm.model.MoMessage;
import hms.spm.orm.model.MtMessage;
import org.apache.commons.codec.DecoderException;
import org.apache.commons.codec.binary.Hex;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.util.Map;

@Component
public class SmppConnector extends Connector {

    private static final String MESSAGE = "message";
    private static final String SENDER_ADDRESS = "sender-address";
    private static final String RECIPIENT_ADDRESS = "recipient-address";
    private static final String OPERATOR = "operator";
    private static final String CORRELATION_ID = "correlation-id";
    private static final String NCS_TYPE = "ncs-type";
    private static final String ENCODING = "encoding";
    private static final String VERSION = "version";

    private static final String DEFAULT_ENCODING = "0";

    private static final String RESPONSE_SUCCESS = "status-description=Message added to the mt dispatch queue.&status=accepted";

    private String operator;
    private String ncsType;
    private String encoding;
    private String version;

    RestTemplate restTemplate;
    HttpHeaders httpHeaders;

    private static final org.slf4j.Logger logger = LoggerFactory.getLogger(SmppConnector.class);

    @Override
    public MoMessage extractMessage(Map<String, String> request) {
        logger.info("Extracting MoMessage from request");

        String message = request.get(MESSAGE);
        String sender = request.get(SENDER_ADDRESS);
        String receiver = request.get(RECIPIENT_ADDRESS);
        String correlationId = request.get(CORRELATION_ID);
        String encoding = request.get(ENCODING);
        Date receivedTime = new Date();

        if (message == null) {
            throw new IllegalStateException("Missing message");
        }

        if (message.length() > 255) {
            throw new IllegalStateException("Too long message");
        }

        if (sender == null) {
            throw new IllegalStateException("Missing sender");
        }

        if (receiver == null) {
            throw new IllegalStateException("Missing receiver");
        }

        if (correlationId == null || correlationId.isEmpty()) {
            correlationId = String.valueOf(System.currentTimeMillis());
        }
        message = characterFilterProcess(message, encoding);
        return new MoMessage(message, sender, receiver, correlationId, receivedTime);
    }

    @Override
    public boolean sendMtMessage(MtMessage mtMessage) {

        try {
            MultiValueMap<String, String> data = new LinkedMultiValueMap<>();
            data.add(MESSAGE, mtMessage.getMessage());
            data.add(SENDER_ADDRESS, mtMessage.getSender());
            data.add(RECIPIENT_ADDRESS, mtMessage.getReceiver());
            data.add(OPERATOR, operator);
            data.add(NCS_TYPE, ncsType);
            data.add(ENCODING, encoding);
            data.add(VERSION, version);

            logger.debug("Sending MtMessage [{}] to MtMessage notification end point [{}]", mtMessage, mtForwardUrl);
            HttpEntity<?> entity = new HttpEntity<>(data, httpHeaders);
            ResponseEntity<String> response =
                    restTemplate.exchange(mtForwardUrl, HttpMethod.POST, entity, String.class);
            logger.debug("MtMessage notification end point returned [{}]", response);
            if (HttpStatus.OK.equals(response.getStatusCode()) && RESPONSE_SUCCESS.equals(response.getBody())) {
                logger.info("MtMessage successfully sent");
                return true;
            } else {
                logger.info("MtMessage sending failed with message: {}, {}", response.getStatusCode(),
                        response.getBody());
                return false;
            }

        } catch (Exception e) {
            logger.error("Error occurred while sending MtMessage", e);
            return false;
        }
    }

    public SmppConnector() {
        restTemplate = new RestTemplate();
        httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
    }

    public void setNcsType(String ncsType) {
        this.ncsType = ncsType;
    }

    public void setEncoding(String encoding) {
        this.encoding = encoding;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    private String characterFilterProcess(String message, String encoding) {
        if (!DEFAULT_ENCODING.equals(encoding) && message != null) {
            try {
                byte[] bytes = Hex.decodeHex(message.toCharArray());
                return new String(bytes, "UTF-8");
            } catch (DecoderException | UnsupportedEncodingException e) {
                logger.warn("Encoding {}", e.getMessage());
            }
        }
        return message;
    }
}
