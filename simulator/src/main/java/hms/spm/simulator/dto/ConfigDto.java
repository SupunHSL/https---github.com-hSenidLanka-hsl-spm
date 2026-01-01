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
 * @Since 2/14/17 9:55 AM
 */

package hms.spm.simulator.dto;

public class ConfigDto {

    private int uiRefreshIntervals;
    private boolean uiRefreshEnabled;

    private String gmcUrl;

    private String smppUrl;
    private String operator;
    private String nscType;
    private int spmmEncoding;

    private String ideamartUSSDUrl;
    private String applicationId;
    private String password;
    private String encoding;
    private String version;

    public ConfigDto() {
    }

    public ConfigDto(int uiRefreshIntervals, boolean uiRefreshEnabled, String gmcUrl, String smppUrl, String operator, String nscType, int spmmEncoding, String ideamartUSSDUrl, String applicationId, String password, String encoding, String version) {
        this.uiRefreshIntervals = uiRefreshIntervals;
        this.uiRefreshEnabled = uiRefreshEnabled;
        this.gmcUrl = gmcUrl;
        this.smppUrl = smppUrl;
        this.operator = operator;
        this.nscType = nscType;
        this.spmmEncoding = spmmEncoding;
        this.ideamartUSSDUrl = ideamartUSSDUrl;
        this.applicationId = applicationId;
        this.password = password;
        this.encoding = encoding;
        this.version = version;
    }

    public int getUiRefreshIntervals() {
        return uiRefreshIntervals;
    }

    public void setUiRefreshIntervals(int uiRefreshIntervals) {
        this.uiRefreshIntervals = uiRefreshIntervals;
    }

    public boolean isUiRefreshEnabled() {
        return uiRefreshEnabled;
    }

    public void setUiRefreshEnabled(boolean uiRefreshEnabled) {
        this.uiRefreshEnabled = uiRefreshEnabled;
    }

    public String getGmcUrl() {
        return gmcUrl;
    }

    public void setGmcUrl(String gmcUrl) {
        this.gmcUrl = gmcUrl;
    }

    public String getSmppUrl() {
        return smppUrl;
    }

    public void setSmppUrl(String smppUrl) {
        this.smppUrl = smppUrl;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public String getNscType() {
        return nscType;
    }

    public void setNscType(String nscType) {
        this.nscType = nscType;
    }

    public int getSpmmEncoding() {
        return spmmEncoding;
    }

    public void setSpmmEncoding(int spmmEncoding) {
        this.spmmEncoding = spmmEncoding;
    }

    public String getIdeamartUSSDUrl() {
        return ideamartUSSDUrl;
    }

    public void setIdeamartUSSDUrl(String ideamartUSSDUrl) {
        this.ideamartUSSDUrl = ideamartUSSDUrl;
    }

    public String getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(String applicationId) {
        this.applicationId = applicationId;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEncoding() {
        return encoding;
    }

    public void setEncoding(String encoding) {
        this.encoding = encoding;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }
}