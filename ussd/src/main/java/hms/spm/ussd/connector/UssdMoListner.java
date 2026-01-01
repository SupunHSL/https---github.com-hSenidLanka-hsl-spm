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

import hms.spm.ussd.session.UssdContext;
import hms.spm.ussd.session.UssdMoMessage;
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

@Controller
public class UssdMoListner {
    @Autowired
    private UssdProcessor ussdProcessor;

    private AbstractUssdConnector ussdConnector;

    private static final Logger logger = LoggerFactory.getLogger(UssdMoListner.class);

    private static final String SUCCESS_RESPONSE = "{\"statusCode\": \"S2000\"," + "  \"statusDetail\": \"Success\"}";

    @RequestMapping(value = "/mo-listener", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<?> receiveMo(@RequestBody Map<String, String> request) {
        try {
            UssdContext ussdContext = new UssdContext();
            UssdMoMessage ussdMoMessage = ussdConnector.extractUssdMoMessage(request);

            MDC.put("correlationId", ussdMoMessage.getSessionId());
            logger.debug("MO request received {}", request);

            ussdContext.setMoMessage(ussdMoMessage);
            ussdContext.setMsisdn(ussdMoMessage.getSourceAddress());
            ussdContext.setCoreRelationId(ussdMoMessage.getSessionId());

            ussdProcessor.processUssdRequest(ussdContext);

            return new ResponseEntity<>(SUCCESS_RESPONSE, HttpStatus.OK);

        } catch (IllegalStateException ie) {
            logger.debug("MO Exception occured {}", ie);
            return new ResponseEntity<>(ie.getMessage(), HttpStatus.BAD_REQUEST);

        } catch (Exception e) {
            logger.debug("MO Exception occured {}", e);
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public AbstractUssdConnector getUssdConnector() {
        return ussdConnector;
    }

    public void setUssdConnector(AbstractUssdConnector ussdConnector) {
        this.ussdConnector = ussdConnector;
    }
}
