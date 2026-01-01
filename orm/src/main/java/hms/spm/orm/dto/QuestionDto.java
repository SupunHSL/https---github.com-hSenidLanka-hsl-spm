package hms.spm.orm.dto;

public class QuestionDto {

    private long id;
    private String question;
    private String questionType;
    private String typeDisplayName;
    private String status;
    private long campaignId;
    private String duration;

    public QuestionDto(long id, String question, String questionType, String typeDisplayName, String status, long campaignId, String duration) {
        this.id = id;
        this.question = question;
        this.questionType = questionType;
        this.typeDisplayName = typeDisplayName;
        this.status = status;
        this.campaignId = campaignId;
        this.duration = duration;
    }

    public long getId() {
        return id;
    }

    public String getQuestion() {
        return question;
    }

    public String getQuestionType() {
        return questionType;
    }

    public String getTypeDisplayName() {
        return typeDisplayName;
    }

    public String getStatus() {
        return status;
    }

    public long getCampaignId() {
        return campaignId;
    }

    public String getDuration() {
        return duration;
    }
}
