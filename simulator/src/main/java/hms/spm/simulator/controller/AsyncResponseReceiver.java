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

package hms.spm.simulator.controller;

import hms.spm.simulator.client.SPMGMCClient;
import hms.spm.simulator.client.SPMSMPPClient;
import hms.spm.simulator.client.SPMUSSDClient;
import hms.spm.simulator.util.TransactionRateCalculator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@RequestMapping("receive")
public class AsyncResponseReceiver {

    Logger logger = LoggerFactory.getLogger(AsyncResponseReceiver.class);

    private static final String SUCCESS_RESPONSE = "success";

    public static boolean logReceived = true;

    private static String SMSMessage = "";
    private static String USSDMessage = "";

    @RequestMapping(value = "gmc", method = RequestMethod.POST)
    @ResponseBody
    public ResponseEntity<?> getGMCResponse(@RequestBody Map<String, String> request) {
        try {
            if (logReceived) {
                logger.debug("GMC message received", request);
            }

            if (AjaxController.uiRefreshEnabled) {
                SMSMessage = request.get(SPMGMCClient.MESSAGE);
            } else {
                TransactionRateCalculator.incrementCounters();
            }

            return new ResponseEntity<String>(SUCCESS_RESPONSE, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<String>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);

        }
    }

    @RequestMapping(value = "smpp", method = RequestMethod.POST)
    @ResponseBody
    public ResponseEntity<?> getSMPPResponse(@RequestParam Map<String, String> request) {
        try {
            if (logReceived) {
                logger.debug("SMPP message received", request);
            }

            if (AjaxController.uiRefreshEnabled) {
                SMSMessage = request.get(SPMSMPPClient.MESSAGE);
            } else {
                TransactionRateCalculator.incrementCounters();
            }

            return new ResponseEntity<String>(SUCCESS_RESPONSE, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<String>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);

        }
    }

    @RequestMapping(value = "ussd", method = RequestMethod.POST)
    @ResponseBody
    public ResponseEntity<?> getUSSDResponse(@RequestBody Map<String, String> request) {
        try {
            if (logReceived) {
                logger.debug("USSD message received", request);
            }

            if (AjaxController.uiRefreshEnabled) {
                USSDMessage = request.get(SPMUSSDClient.MESSAGE);
            } else {
                TransactionRateCalculator.incrementCounters();
            }

            return new ResponseEntity<String>(SUCCESS_RESPONSE, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<String>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);

        }
    }

    public static String getSMSMessage() {
        return SMSMessage;
    }

    public static String getUSSDMessage() {
        return USSDMessage;
    }
}