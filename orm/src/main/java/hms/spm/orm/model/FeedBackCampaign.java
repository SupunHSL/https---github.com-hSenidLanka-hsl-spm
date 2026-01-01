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

package hms.spm.orm.model;

import org.hibernate.annotations.Index;

import javax.persistence.Entity;
import javax.persistence.Table;
import java.io.Serializable;

/**
 * Created by kusala on 11/23/15.
 */
@Entity
@Table(name = "feedback_campaign")
@org.hibernate.annotations.Table(
        appliesTo = "feedback_campaign",
        indexes = {
                @Index(name="keyword_short_code_id_index", columnNames = {"keyword", "short_code_id"}),
                @Index(name="status_index", columnNames = {"status"})
        }
)
public class FeedBackCampaign extends Campaign implements Serializable{

    private static final long serialVersionUID = 6412558879435083239L;

    public FeedBackCampaign() {
        super(CampaignType.FEEDBACK);
    }
}
