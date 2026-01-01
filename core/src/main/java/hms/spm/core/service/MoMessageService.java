package hms.spm.core.service;

import hms.spm.orm.model.MoMessage;

/**
 * (C) Copyright 2015 hSenid Mobile Solutions (Pvt) Limited.
 * All Rights Reserved.
 * <p/>
 * These materials are unpublished, proprietary, confidential source code of
 * hSenid Mobile Solutions (Pvt) Limited and constitute a TRADE SECRET
 * of hSenid Mobile Solutions (Pvt) Limited.
 * <p/>
 * hSenid Mobile Solutions (Pvt) Limited retains all title to and intellectual
 * property rights in these materials.
 *
 * @author Sadupa Wijeratne
 * @since 9/7/15 2:28 PM
 */
public interface MoMessageService {
    long saveMoMessage(MoMessage moMessage);
    void updateMoMessage(MoMessage moMessage);
}
