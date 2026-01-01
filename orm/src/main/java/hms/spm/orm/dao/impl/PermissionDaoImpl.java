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

import hms.spm.orm.dao.PermissionDao;
import hms.spm.orm.model.Permission;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Created by kusala on 9/30/15.
 */
@Repository("permissionDao")
public class PermissionDaoImpl extends UniversalDaoImpl implements PermissionDao {

    @SuppressWarnings("unchecked")
    public List<Permission> findAllPermissions() {
        Session session = getCurrentSession();

        return session.createCriteria(Permission.class).list();
    }

    public Permission findPermissionById(long id) {
        Session session = getCurrentSession();

        return (Permission) session.createCriteria(Permission.class)
                .add(Restrictions.eq("id", id))
                .uniqueResult();

    }
}
