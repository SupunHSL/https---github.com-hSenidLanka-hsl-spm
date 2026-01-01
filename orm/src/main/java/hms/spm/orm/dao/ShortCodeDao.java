/*
 *
 *  (C) Copyright 2015 hSenid Mobile Solutions (Pvt) Limited.
 *  All Rights Reserved.
 *
 * These materials are unpublished, proprietary, confidential source code of
 * hSenid Mobile Solutions (Pvt) Limited and constitute a TRADE SECRET
 * of hSenid Mobile Solutions (Pvt) Limited.
 * hSenid Mobile Solutions (Pvt) Limited retains all title to and intellectual
 * property rights in these materials.
 */

package hms.spm.orm.dao;

import hms.spm.orm.model.ShortCode;
import hms.spm.orm.model.User;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository("shortCodeDao")
public interface ShortCodeDao extends UniversalDao <ShortCode>{

    ShortCode findShortCodeByCode(String code);

    List<ShortCode> findAllShortCodes();

    List<ShortCode> findShortCodesOfUserByType(User user, ShortCode.ShortCodeType type);

    List<ShortCode> FindAllShortCodesOfUser(User user);

    /**
     *
     * @param type short code type to filter. Set null to ignore
     * @param user user of the short code
     * @param code code to be filtered. Can use %code% wildcard to filter. Set null to ignore
     * @param limit Set null to ignore
     * @param offset Set null to ignore
     * @param order Set null to ignore
     * @param orderField Set null to ignore
     * @return List of ShortCodes filtered by entered criteria
     */
    List<ShortCode> findShortCodes(ShortCode.ShortCodeType type, User user, String code, Integer limit, Integer offset, String order, String orderField);

    /**
     *
     * @param user user of the short code
     * @param type short code type to filter. Set null to ignore
     * @param code code to be filtered. Can use %code% wildcard to filter. Set null to ignore
     * @return ShortCode count
     */
    long findShortCodeCount(ShortCode.ShortCodeType type, User user, String code);

    ShortCode findShortCodeById(long id);
}
