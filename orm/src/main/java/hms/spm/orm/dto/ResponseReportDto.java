package hms.spm.orm.dto;

import java.util.Date;

public class ResponseReportDto {

    private String msisdn;
    private String receivedMsg;
    private Date receivedTime;
    private String responseMsg;

    public ResponseReportDto(String msisdn, String receivedMsg, Date receivedTime, String responseMsg) {
        this.msisdn = msisdn;
        this.receivedMsg = receivedMsg;
        this.receivedTime = receivedTime;
        this.responseMsg = responseMsg;
    }

    public ResponseReportDto() {
    }

    public String getMsisdn() {
        return msisdn;
    }

    public String getReceivedMsg() {
        return receivedMsg;
    }

    public Date getReceivedTime() {
        return receivedTime;
    }

    public String getResponseMsg() {
        return responseMsg;
    }

    public void setMsisdn(String msisdn) {
        this.msisdn = msisdn;
    }

    public void setReceivedMsg(String receivedMsg) {
        this.receivedMsg = receivedMsg;
    }

    public void setReceivedTime(Date receivedTime) {
        this.receivedTime = receivedTime;
    }

    public void setResponseMsg(String responseMsg) {
        this.responseMsg = responseMsg;
    }
}
