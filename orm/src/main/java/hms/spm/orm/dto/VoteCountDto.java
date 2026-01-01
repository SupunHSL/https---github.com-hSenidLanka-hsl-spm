package hms.spm.orm.dto;

import hms.spm.orm.model.VoteOption;

public class VoteCountDto {

    private VoteOption voteOption;

    private long count;

    public long getCount() {
        return count;
    }

    public VoteOption getVoteOption() {
        return voteOption;
    }

    public void setVoteOption(VoteOption voteOption) {

        this.voteOption = voteOption;
    }

    public void setCount(long count) {
        this.count = count;
    }

}
