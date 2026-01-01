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

package hms.spm.simulator;

import hms.spm.simulator.client.SPMGMCClient;
import hms.spm.simulator.client.SPMSMPPClient;
import hms.spm.simulator.client.SPMUSSDClient;
import hms.spm.simulator.controller.AjaxController;
import hms.spm.simulator.dto.ConfigDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.prefs.Preferences;

@Component
public class Settings {

    private static Logger logger = LoggerFactory.getLogger(Settings.class);

    private static Preferences prefs = Preferences.userNodeForPackage(Settings.class);

    private final static String UI_REFRESH_INT_PREF = "UI_REFRESH_INT_PREF";
    private final static String UI_REFRESH_ENABLED_PREF = "UI_REFRESH_ENABLED_PREF";

    private final static String GMC_URL_PREF = "GMC_URL_PREF";

    private final static String SMPP_URL_PREF = "SMPP_URL_PREF";
    private final static String SMPP_OPERATOR_PREF = "SMPP_OPERATOR_PREF";
    private final static String SMPP_NSC_TYPE_PREF = "SMPP_NSC_TYPE_PREF";
    private final static String SMPP_ENCODING_PREF = "SMPP_ENCODING_PREF";

    private final static String IDEAMART_USSD_URL_PREF = "IDEAMART_USSD_URL_PREF";
    private final static String IDEAMART_USSD_APPLICATION_ID_PREF = "IDEAMART_USSD_APPLICATION_ID_PREF";
    private final static String IDEAMART_USSD_PASSWORD_PREF = "IDEAMART_USSD_PASSWORD_PREF";
    private final static String IDEAMART_USSD_ENCORDING_PREF = "IDEAMART_USSD_ENCORDING_PREF";
    private final static String IDEAMART_USSD_VERSION_PREF = "IDEAMART_USSD_VERSION_PREF";

    @PostConstruct
    private void init() {
        try {
            logger.info("Loading existing simulator settings...");

            AjaxController.uiRefreshIntervals = getUiRefreshIntPref();
            AjaxController.uiRefreshEnabled = getUiRefreshEnabledPref();

            SPMGMCClient.mtForwardUrl = getGmcUrlPref();

            SPMSMPPClient.mtForwardUrl = getSmppUrlPref();
            SPMSMPPClient.operator = getSmppOperatorPref();
            SPMSMPPClient.nscType = getSmppNscTypePref();
            SPMSMPPClient.encoding = getSmppEncodingPref();

            SPMUSSDClient.mtForwardUrl = getIdeamartUssdUrlPref();
            SPMUSSDClient.applicationId = getIdeamartUssdApplicationIdPref();
            SPMUSSDClient.password = getIdeamartUssdPasswordPref();
            SPMUSSDClient.encording = getIdeamartUssdEncordingPref();
            SPMUSSDClient.version = getIdeamartUssdVersionPref();
        } catch (Exception e) {
            logger.error("Could not load preferences ", e);
        }

    }

    public static int getUiRefreshIntPref() {
        return prefs.getInt(UI_REFRESH_INT_PREF, AjaxController.uiRefreshIntervals);
    }

    public static boolean getUiRefreshEnabledPref() {
        return prefs.getBoolean(UI_REFRESH_INT_PREF, AjaxController.uiRefreshEnabled);
    }

    public static String getGmcUrlPref() {
        return prefs.get(GMC_URL_PREF, SPMGMCClient.mtForwardUrl);
    }

    public static String getSmppUrlPref() {
        return prefs.get(SMPP_URL_PREF, SPMSMPPClient.mtForwardUrl);
    }

    public static String getSmppOperatorPref() {
        return prefs.get(SMPP_OPERATOR_PREF, SPMSMPPClient.operator);
    }

    public static String getSmppNscTypePref() {
        return prefs.get(SMPP_NSC_TYPE_PREF, SPMSMPPClient.nscType);
    }

    public static int getSmppEncodingPref() {
        return prefs.getInt(SMPP_ENCODING_PREF, SPMSMPPClient.encoding);
    }

    public static String getIdeamartUssdUrlPref() {
        return prefs.get(IDEAMART_USSD_URL_PREF, SPMUSSDClient.mtForwardUrl);
    }

    public static String getIdeamartUssdApplicationIdPref() {
        return prefs.get(IDEAMART_USSD_APPLICATION_ID_PREF, SPMUSSDClient.applicationId);
    }

    public static String getIdeamartUssdPasswordPref() {
        return prefs.get(IDEAMART_USSD_PASSWORD_PREF, SPMUSSDClient.password);
    }

    public static String getIdeamartUssdEncordingPref() {
        return prefs.get(IDEAMART_USSD_ENCORDING_PREF, SPMUSSDClient.encording);
    }

    public static String getIdeamartUssdVersionPref() {
        return prefs.get(IDEAMART_USSD_VERSION_PREF, SPMUSSDClient.version);
    }

    public static void setUiRefreshIntPref(int uiRefreshIntPref) {
        prefs.putInt(UI_REFRESH_INT_PREF, uiRefreshIntPref);
    }

    public static void setUiRefreshEnabledPref(boolean uiRefreshEnabledPref) {
        prefs.putBoolean(UI_REFRESH_ENABLED_PREF, uiRefreshEnabledPref);
    }

    public static void setGmcUrlPref(String gmcUrlPref) {
        prefs.put(GMC_URL_PREF, gmcUrlPref);
    }

    public static void setSmppUrlPref(String smppUrlPref) {
        prefs.put(SMPP_URL_PREF, smppUrlPref);
    }

    public static void setSmppOperatorPref(String smppOperatorPref) {
        prefs.put(SMPP_OPERATOR_PREF, smppOperatorPref);
    }

    public static void setSmppNscTypePref(String smppNscTypePref) {
        prefs.put(SMPP_NSC_TYPE_PREF, smppNscTypePref);
    }

    public static void setSmppEncodingPref(Integer smppEncodingPref) {
        prefs.putInt(SMPP_ENCODING_PREF, smppEncodingPref);
    }

    public static void setIdeamartUssdUrlPref(String ideamartUssdUrlPref) {
        prefs.put(IDEAMART_USSD_URL_PREF, ideamartUssdUrlPref);
    }

    public static void setIdeamartUssdApplicationIdPref(String ideamartUssdApplicationIdPref) {
        prefs.put(IDEAMART_USSD_APPLICATION_ID_PREF, ideamartUssdApplicationIdPref);
    }

    public static void setIdeamartUssdPasswordPref(String ideamartUssdPasswordPref) {
        prefs.put(IDEAMART_USSD_PASSWORD_PREF, ideamartUssdPasswordPref);
    }

    public static void setIdeamartUssdEncordingPref(String ideamartUssdEncordingPref) {
        prefs.put(IDEAMART_USSD_ENCORDING_PREF, ideamartUssdEncordingPref);
    }

    public static void setIdeamartUssdVersionPref(String ideamartUssdVersionPref) {
        prefs.put(IDEAMART_USSD_VERSION_PREF, ideamartUssdVersionPref);
    }

    public static void savePrefs(ConfigDto configs) {
        setUiRefreshIntPref(configs.getUiRefreshIntervals());
        setUiRefreshEnabledPref(configs.isUiRefreshEnabled());

        setGmcUrlPref(configs.getGmcUrl());

        setSmppUrlPref(configs.getSmppUrl());
        setSmppOperatorPref(configs.getOperator());
        setSmppNscTypePref(configs.getNscType());
        setSmppEncodingPref(configs.getSpmmEncoding());

        setIdeamartUssdUrlPref(configs.getIdeamartUSSDUrl());
        setIdeamartUssdApplicationIdPref(configs.getApplicationId());
        setIdeamartUssdPasswordPref(configs.getPassword());
        setIdeamartUssdEncordingPref(configs.getEncoding());
        setIdeamartUssdVersionPref(configs.getVersion());


        AjaxController.uiRefreshIntervals = configs.getUiRefreshIntervals();
        AjaxController.uiRefreshEnabled = configs.isUiRefreshEnabled();

        SPMGMCClient.mtForwardUrl = configs.getGmcUrl();

        SPMSMPPClient.mtForwardUrl = configs.getSmppUrl();
        SPMSMPPClient.operator = configs.getOperator();
        SPMSMPPClient.nscType = configs.getNscType();
        SPMSMPPClient.encoding = configs.getSpmmEncoding();

        SPMUSSDClient.mtForwardUrl = configs.getIdeamartUSSDUrl();
        SPMUSSDClient.applicationId = configs.getApplicationId();
        SPMUSSDClient.password = configs.getPassword();
        SPMUSSDClient.encording = configs.getEncoding();
        SPMUSSDClient.version = configs.getVersion();
    }
}