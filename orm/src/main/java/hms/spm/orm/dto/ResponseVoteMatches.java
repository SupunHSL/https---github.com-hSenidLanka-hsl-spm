package hms.spm.orm.dto;

import java.util.List;

public class ResponseVoteMatches {
    private long responseId;
    private String responseMsg;
    private List<VoteOptionDto> voteOptions;
    private String msisdn;

    public ResponseVoteMatches(long responseId, String responseMsg, String msisdn, List<VoteOptionDto> voteOptions) {
        this.responseId = responseId;
        this.responseMsg = responseMsg;
        this.msisdn = msisdn;
        this.voteOptions = voteOptions;
    }

    public long getResponseId() {
        return responseId;
    }

    public void setResponseId(long responseId) {
        this.responseId = responseId;
    }

    public String getResponseMsg() {
        return responseMsg;
    }

    public void setResponseMsg(String responseMsg) {
        this.responseMsg = responseMsg;
    }

    public List<VoteOptionDto> getVoteOptions() {
        return voteOptions;
    }

    public void setVoteOptions(List<VoteOptionDto> voteOptions) {
        this.voteOptions = voteOptions;
    }

    public String getMsisdn() {
        return msisdn;
    }

    public void setMsisdn(String msisdn) {
        this.msisdn = msisdn;
    }
}
