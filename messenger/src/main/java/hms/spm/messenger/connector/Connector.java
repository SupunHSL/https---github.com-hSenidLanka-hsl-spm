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

package hms.spm.messenger.connector;

import hms.spm.orm.model.MoMessage;
import hms.spm.orm.model.MtMessage;

import java.util.Map;

/**
 * Created by kusala on 12/10/15.
 */
public abstract class Connector {

    protected String mtForwardUrl;

    public String getMtForwardUrl() {
        return mtForwardUrl;
    }

    public void setMtForwardUrl(String mtForwardUrl) {
        this.mtForwardUrl = mtForwardUrl;
    }

    public abstract MoMessage extractMessage(Map<String, String> request);

    public abstract boolean sendMtMessage(MtMessage mtMessage);
}
