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

package hms.spm.core.service.impl;

import hms.spm.core.service.VoteOptionService;
import hms.spm.orm.dao.VoteOptionDao;
import hms.spm.orm.model.VoteOption;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("voteOptionService")
@Transactional
public class VoteOptionServiceImpl implements VoteOptionService {

    @Autowired
    private VoteOptionDao voteOptionDao;

    public VoteOption getVoteOptionById(long id){
        return voteOptionDao.findVoteOptionById(id);
    }

}
