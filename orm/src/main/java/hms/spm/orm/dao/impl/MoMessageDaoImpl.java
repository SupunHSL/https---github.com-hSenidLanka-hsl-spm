package hms.spm.orm.dao.impl;

import hms.spm.orm.dao.MoMessageDao;
import hms.spm.orm.model.MoMessage;
import org.springframework.stereotype.Repository;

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
 * @since 9/7/15 2:25 PM
 */

@Repository("moMessageDao")
public class MoMessageDaoImpl extends UniversalDaoImpl<MoMessage> implements MoMessageDao {
}
