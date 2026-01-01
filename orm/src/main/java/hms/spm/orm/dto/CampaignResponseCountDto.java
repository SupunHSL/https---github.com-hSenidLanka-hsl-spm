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
 * @Since 6/10/17 10:45 AM
 */

package hms.spm.orm.dto;

import java.util.Comparator;

public class CampaignResponseCountDto {

    long id;
    String name;
    long responseCount;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getResponseCount() {
        return responseCount;
    }

    public void setResponseCount(long responseCount) {
        this.responseCount = responseCount;
    }

    public static Comparator<CampaignResponseCountDto> countComparator = new Comparator<CampaignResponseCountDto>() {

        public int compare(CampaignResponseCountDto o1, CampaignResponseCountDto o2) {

            if (o1 == null) {
                return -1;
            } else if (o2 == null) {
                return 1;
            } else {
                return Long.compare(o1.getResponseCount(), o2.getResponseCount());
            }
        }
    };
}
