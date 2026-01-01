package hms.spm.orm.dto;

public class VoteStatisticDto {

    private String voteOption;
    private String displayValue;
    private String voteDescription;
    private long votes;

    public VoteStatisticDto(String voteOption, String displayValue, String voteDescription, long votes) {
        this.voteOption = voteOption;
        this.displayValue = displayValue;
        this.voteDescription = voteDescription;
        this.votes = votes;
    }

    public String getVoteOption() {
        return voteOption;
    }

    public String getDisplayValue() {
        return displayValue;
    }

    public String getVoteDescription() {
        return voteDescription;
    }

    public long getVotes() {
        return votes;
    }
}
