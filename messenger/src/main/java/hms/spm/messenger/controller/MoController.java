package hms.spm.messenger.controller;

import hms.spm.messenger.connector.Connector;
import hms.spm.messenger.connector.SpmMessageProcessor;
import hms.spm.orm.model.MessageContext;
import hms.spm.orm.model.MoMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Map;

/**
 * (C) Copyright 2015 hSenid Mobile Solutions (Pvt) Limited.
 * All Rights Reserved.
 * <p/>
 * These materials are unpublished, proprietary, confidential source code of
 * hSenid Mobile Solutions (Pvt) Limited and constitute a TRADE SECRET
 * of hSenid Mobile Solutions (Pvt) Limited.
 * <p/>
 * hSenid Mobile Solutions (Pvt) Limited retains all title to and intellectual
 * property rights in these materials.
 *
 * @author Sadupa Wijeratne
 * @since 9/4/15 4:10 PM
 */

@Controller
public class MoController {
    @Autowired
    SpmMessageProcessor spmMessageProcessor;

    private Connector connector;

    private static final String SUCCESS_RESPONSE = "success";

    private static final Logger logger = LoggerFactory.getLogger(MoController.class);

    @RequestMapping(value = "/mo-receiver", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<?> receiveMo(@RequestBody Map<String, String> request) {

        logger.info("Mo message received: [{}]", request);

        try {
            MoMessage moMessage = connector.extractMessage(request);
            MDC.put("correlationId", request.get(moMessage.getCorrelationId()));
            MessageContext messageContext = new MessageContext(moMessage, MessageContext.PENDING,
                    MessageContext.SMS_GATEWAY);

            spmMessageProcessor.startCampaignProcessor(messageContext, connector);
            logger.info("Mo message queued for processing [{}]", moMessage);
            return new ResponseEntity<>(SUCCESS_RESPONSE, HttpStatus.OK);

        } catch (IllegalStateException ie) {
            logger.info("Error while processing the request: {}", ie.getMessage());
            return new ResponseEntity<>(ie.getMessage(), HttpStatus.OK);

        } catch (Exception e) {
            logger.error("Unexpected error while receiving MoMessage", e);
            return new ResponseEntity<>(e.getMessage(), HttpStatus.OK);
        }
    }

    public void setConnector(Connector connector) {
        this.connector = connector;
    }


}
