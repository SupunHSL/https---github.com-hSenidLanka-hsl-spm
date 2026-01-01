package hms.spm.core.service.impl;

import hms.spm.core.service.MtMessageService;
import hms.spm.orm.dao.MtMessageDao;
import hms.spm.orm.model.MtMessage;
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
 * @since 9/10/15 9:31 AM
 */

@Service("mtMessageService")
@Transactional
public class MtMessageServiceImpl implements MtMessageService {
    @Autowired
    private MtMessageDao mtMessageDao;

    public void saveMtMessage(MtMessage mtMessage) {
        mtMessageDao.save(mtMessage);
    }
}
