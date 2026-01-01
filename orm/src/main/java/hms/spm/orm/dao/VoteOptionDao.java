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

package hms.spm.orm.dao;

import hms.spm.orm.model.VoteOption;
import org.springframework.stereotype.Repository;

@Repository("voteOptiondao")
public interface VoteOptionDao extends UniversalDao<VoteOption>{
    VoteOption findVoteOptionById(long id);
}
