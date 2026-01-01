package hms.spm.core.service.impl;

import hms.spm.core.service.MoMessageService;
import hms.spm.orm.dao.MoMessageDao;
import hms.spm.orm.model.MoMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
 * @since 9/7/15 2:30 PM
 */

@Service("moMessageService")
@Transactional
public class MoMessageServiceImpl implements MoMessageService {
    @Autowired
    MoMessageDao moMessageDao;

    @Override
    public long saveMoMessage(MoMessage moMessage) {
        return moMessageDao.save(moMessage);
    }

    @Override
    public void updateMoMessage(MoMessage moMessage) {
        moMessageDao.update(moMessage);
    }
}
