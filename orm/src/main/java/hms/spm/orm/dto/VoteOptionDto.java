package hms.spm.orm.dto;

public class VoteOptionDto {
    private long id;
    private String voteOption;
    private String displayValue;
    private String description;

    public VoteOptionDto(long id, String voteOption, String displayValue, String description) {
        this.id = id;
        this.voteOption = voteOption;
        this.displayValue = displayValue;
        this.description = description;
    }

    public long getId() {
        return id;
    }

    public String getVoteOption() {
        return voteOption;
    }

    public String getDisplayValue() {
        return displayValue;
    }

    public String getDescription() {
        return description;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setVoteOption(String voteOption) {
        this.voteOption = voteOption;
    }

    public void setDisplayValue(String displayValue) {
        this.displayValue = displayValue;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
