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
 *
 * @author Yasitha Thilakaratne
 */

package hms.spm.simulator.controller;

import hms.spm.simulator.Settings;
import hms.spm.simulator.client.SPMGMCClient;
import hms.spm.simulator.client.SPMSMPPClient;
import hms.spm.simulator.client.SPMUSSDClient;
import hms.spm.simulator.dto.ConfigDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.Map;

@Controller
public class TemplateController {

    private static Logger logger = LoggerFactory.getLogger(TemplateController.class);

    @RequestMapping("/")
    public String start(Map<String, Object> model) {
        model.put("refreshIntervals", AjaxController.uiRefreshIntervals);
        model.put("uiRefreshEnabled", AjaxController.uiRefreshEnabled);
        return "start";
    }

    @RequestMapping("/config")
    public String config(Map<String, Object> model) {
        ConfigDto configDto = new ConfigDto(AjaxController.uiRefreshIntervals, AjaxController.uiRefreshEnabled,
                SPMGMCClient.mtForwardUrl, SPMSMPPClient.mtForwardUrl, SPMSMPPClient.operator, SPMSMPPClient.nscType, SPMSMPPClient.encoding,
                SPMUSSDClient.mtForwardUrl, SPMUSSDClient.applicationId, SPMUSSDClient.password, SPMUSSDClient.encording, SPMUSSDClient.version);
        model.put("currentConfig", configDto);
        return "config";
    }

    @RequestMapping(value = "/config/save", method = RequestMethod.POST)
    public String saveConfig(@ModelAttribute ConfigDto configDto) {
        try {
            Settings.savePrefs(configDto);
            return "redirect:/";
        } catch (Exception e) {
            logger.error("Unexpected error occurred: ", e);
            return HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase();
        }
    }

    @RequestMapping("/help")
    public String help(Map<String, Object> model) {
        return "help";
    }
}