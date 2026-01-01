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

package hms.spm.orm.dao.impl;

import hms.spm.orm.dao.VoteOptionDao;
import hms.spm.orm.model.VoteOption;
import org.hibernate.Query;
import org.hibernate.Session;
import org.springframework.stereotype.Repository;

@Repository("voteOptionDao")
public class VoteOptionDaoImpl extends UniversalDaoImpl<VoteOption> implements VoteOptionDao {

    public VoteOption findVoteOptionById(long id) {
        Session session = getCurrentSession();

        Query query = session.createQuery("from VoteOption where id =:id");
        query.setParameter("id", id);

        return (VoteOption) query.uniqueResult();
    }
}
