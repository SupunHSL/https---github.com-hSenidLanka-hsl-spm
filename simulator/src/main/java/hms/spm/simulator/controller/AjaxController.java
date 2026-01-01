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

/**
 * @author Yasitha Thilakaratne
 */

package hms.spm.simulator.controller;


import hms.spm.simulator.client.SPMClient;
import hms.spm.simulator.client.SPMGMCClient;
import hms.spm.simulator.client.SPMSMPPClient;
import hms.spm.simulator.client.SPMUSSDClient;
import hms.spm.simulator.context.USSDOperation;
import hms.spm.simulator.context.UserPromoContext;
import hms.spm.simulator.dto.RequestDialDto;
import hms.spm.simulator.dto.RequestMessageDto;
import hms.spm.simulator.dto.ResponseDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.PostConstruct;
import javax.validation.Valid;
import java.util.HashSet;

@RestController
public class AjaxController {

    Logger logger = LoggerFactory.getLogger(AjaxController.class);

    public static int uiRefreshIntervals = 5;

    public static boolean uiRefreshEnabled = true;

    @Autowired
    private SPMGMCClient spmgmcClient;

    @Autowired
    private SPMSMPPClient spmsmppClient;

    @Autowired
    private SPMUSSDClient spmussdClient;

    HashSet<UserPromoContext> ussdSessions;

    @PostConstruct
    private void init() {
        ussdSessions = new HashSet();
    }

    @PostMapping("/message/send")
    public ResponseEntity<?> sendSMS(@Valid @RequestBody RequestMessageDto request, Errors errors) {

        try {
            if (errors.hasErrors()) {
                StringBuilder errorBuilder = new StringBuilder();
                for (ObjectError error : errors.getAllErrors()) {
                    errorBuilder.append(error.getDefaultMessage());
                }
                String errorMsg = errors.getErrorCount() + " Errors occurred, " + errorBuilder.toString();
                return ResponseEntity.badRequest().body(ResponseDto.getFailResponse(errorMsg));
            }

            SPMClient.SendStatus sendStatus = null;
            switch (request.getRequestType()) {
                case GMC:
                    sendStatus = spmgmcClient.sendMessage(request.getMessage(), request.getSender(), request.getShortCode());
                    break;
                case SMPP:
                    sendStatus = spmsmppClient.sendMessage(request.getMessage(), request.getSender(), request.getShortCode());
                    break;
                case ID_USSD:
                    UserPromoContext userPromoContext = new UserPromoContext(request.getSender(), request.getShortCode());
                    if (!ussdSessions.contains(userPromoContext)) {
                        return ResponseEntity.ok(ResponseDto.getFailResponse("DIAL_FIRST"));
                    }
                    sendStatus = spmussdClient.sendMessage(request.getMessage(), USSDOperation.CONT_OPERATION, request.getSender(), 0);
                    break;
            }

            if (SPMClient.SendStatus.SENT.equals(sendStatus)) {
                return ResponseEntity.ok(ResponseDto.getSuccessResponse(sendStatus.name()));
            } else {
                return ResponseEntity.ok(ResponseDto.getFailResponse(sendStatus.name()));
            }
        } catch (Exception e) {
            logger.error("Unexpected error occurred: ", e);
            return new ResponseEntity<String>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/ussd/dial")
    public ResponseEntity<?> ussdDial(@Valid @RequestBody RequestDialDto request, Errors errors) {
        try {
            if (errors.hasErrors()) {
                StringBuilder errorBuilder = new StringBuilder();
                for (ObjectError error : errors.getAllErrors()) {
                    errorBuilder.append(error.getDefaultMessage());
                }
                String errorMsg = errors.getErrorCount() + " Errors occurred, " + errorBuilder.toString();
                return ResponseEntity.badRequest().body(ResponseDto.getFailResponse(errorMsg));
            }
            SPMClient.SendStatus sendStatus = spmussdClient.sendMessage(request.getServiceCode(), USSDOperation.INIT_OPERATION, request.getSender(), 0);

            ussdSessions.add(new UserPromoContext(request.getSender(), request.getServiceCode()));

            if (SPMClient.SendStatus.SENT.equals(sendStatus)) {
                return ResponseEntity.ok(ResponseDto.getSuccessResponse(sendStatus.name()));
            } else {
                return ResponseEntity.ok(ResponseDto.getFailResponse(sendStatus.name()));
            }
        }catch (Exception e) {
            logger.error("Unexpected error occurred: ", e);
            return new ResponseEntity<String>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/get/sms")
    public ResponseEntity<String> getSMS() {
        try {
            return ResponseEntity.ok(AsyncResponseReceiver.getSMSMessage());
        }catch (Exception e) {
            logger.error("Unexpected error occurred: ", e);
            return new ResponseEntity<String>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/get/ussd")
    public ResponseEntity<String> getUSSD() {
        try {
            return ResponseEntity.ok(AsyncResponseReceiver.getUSSDMessage());
        }catch (Exception e) {
            logger.error("Unexpected error occurred: ", e);
            return new ResponseEntity<String>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}