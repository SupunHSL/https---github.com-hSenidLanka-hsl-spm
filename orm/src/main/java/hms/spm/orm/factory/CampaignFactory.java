
/*
 *  (C) Copyright 2015 hSenid Mobile Solutions (Pvt) Limited.
 *  All Rights Reserved.
 * <p/>
 * These materials are unpublished, proprietary, confidential source code of
 * hSenid Mobile Solutions (Pvt) Limited and constitute a TRADE SECRET
 * of hSenid Mobile Solutions (Pvt) Limited.
 * <p/>
 * hSenid Mobile Solutions (Pvt) Limited retains all title to and intellectual
 * property rights in these materials.
 *
 */

package hms.spm.orm.factory;

import hms.spm.orm.model.*;

public class CampaignFactory {

    public static <C extends Campaign> C createCampaign(CampaignType campaignType) throws IllegalArgumentException {
        Campaign campaign;

        if (campaignType == null) {
            throw new IllegalArgumentException("Campaign Type is null");
        }

        switch (campaignType) {
            case CODE_VERIFY:
                campaign = new CodeVerifyCampaign();
                break;

            case FEEDBACK:
                campaign = new FeedBackCampaign();
                break;

            case VOTE:
                campaign = new VoteCampaign();
                break;

            case QUIZ:
                campaign = new QuizCampaign();
                break;

            case MISSED_CALL:
                campaign = new MissedCallCampaign();
                break;

            default:
                throw new IllegalArgumentException("Campaign Type Not Supported");

        }
        return (C) campaign;
    }
}
