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

import hms.spm.orm.model.User;
import hms.spm.orm.model.UssdPromo;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository("ussdPromoDao")
public interface UssdPromoDao extends UniversalDao<UssdPromo> {

    UssdPromo findUssdPromoById(long id);

    public List<UssdPromo> findAllActiveUssdPromosByName(String name, Integer offset, Integer limit, String order,
                                                   String orderField, boolean includeDeleted);

    long findAllActiveUssdPromoCountByName(String name, boolean includeDeleted);

    List<UssdPromo> findAllActiveUssdPromosByNameAndUser(String name, User user, Integer offset, Integer limit, String order,
                                                         String orderField, boolean includeDeleted);

    long findAllActiveUssdPromoCountByNameAndUser(String name, User user, boolean includeDeleted);

    UssdPromo findUssdPromoByServiceCode(String serviceCode);

    UssdPromo findActiveUssdPromoByServiceCode(String serviceCode);
}
