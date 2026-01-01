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
 * @Since 3/3/17 5:04 PM
 */

package hms.spm.orm.dto;


import java.util.List;

public class CampaignResponseDailyStatDto extends JsonResponseDto {

    private String[] dates;

    private List<CampaignStat> campaignStats;

    public CampaignResponseDailyStatDto(String[] dates, List<CampaignStat> campaignStats) {
        this.dates = dates;
        this.campaignStats = campaignStats;
    }

    public String[] getDates() {
        return dates;
    }

    public List<CampaignStat> getCampaignStats() {
        return campaignStats;
    }

    public static class CampaignStat {

        private String campaignName;

        private long[] responseCount;

        public CampaignStat(String campaignName, int responseCountArraySize) {
            this.campaignName = campaignName;
            responseCount = new long[responseCountArraySize];
        }

        public void setArrayValueAt(int position, long value) {
            responseCount[position] = value;
        }

        public String getCampaignName() {
            return campaignName;
        }

        public long[] getResponseCount() {
            return responseCount;
        }
    }
}
