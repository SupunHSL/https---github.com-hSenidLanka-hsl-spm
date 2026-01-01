package hms.spm.orm.model;

public enum CampaignType {

    FEEDBACK("Feedback", "blue", FeedBackCampaign.class, FeedBackCampaignResponse.class),
    CODE_VERIFY("Code Verify", "green", CodeVerifyCampaign.class, CodeVerifyCampaignResponse.class),
    VOTE("Voting", "red", VoteCampaign.class, VoteCampaignResponse.class),
    QUIZ("Quiz", "yellow", QuizCampaign.class, QuizCampaignResponse.class),
    MISSED_CALL("Missed Call", "red-pink", MissedCallCampaign.class, MissedCallCampaignResponse.class);

    String displayValue;

    String displayColorClass;

    String descriptionKey;

    Class<? extends Campaign> campainClass;

    Class<? extends CampaignResponse> responseClass;

    CampaignType(String displayValue, String displayColorClass, Class<? extends Campaign> campainClass, Class<? extends CampaignResponse> responseClass) {
        this.displayValue = displayValue;
        this.displayColorClass = displayColorClass;
        this.descriptionKey = "campaign.type.description." + this.name().replace('_', '.').toLowerCase();
        this.campainClass = campainClass;
        this.responseClass = responseClass;
    }

    public String getDisplayValue() {
        return displayValue;
    }

    public String getDescriptionKey() {
        return descriptionKey;
    }

    public String getDisplayColorClass() {
        return displayColorClass;
    }

    public Class<? extends Campaign> getCampainClass() {
        return campainClass;
    }

    public Class<? extends CampaignResponse> getResponseClass() {
        return responseClass;
    }

    public String getName(){
        return this.name();
    }
}
