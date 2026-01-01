package hms.spm.orm.model;

import org.hibernate.annotations.Index;

import javax.persistence.Entity;
import javax.persistence.Table;
import java.io.Serializable;

@Entity
@Table(name = "missed_call_campaign")
@org.hibernate.annotations.Table(
        appliesTo = "missed_call_campaign",
        indexes = {
                @Index(name="keyword_short_code_id_index", columnNames = {"keyword", "short_code_id"}),
                @Index(name="status_index", columnNames = {"status"})
        }
)
public class MissedCallCampaign extends Campaign implements Serializable {
    private static final long serialVersionUID = 6412558877695083239L;

    public MissedCallCampaign() {
        super(CampaignType.MISSED_CALL);
    }
}
