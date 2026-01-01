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

package hms.spm.core.service;

import hms.spm.orm.model.ShortCode;
import hms.spm.orm.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service("shortCodeService")
@Transactional
public interface ShortCodeService {

    List<ShortCode> getShortCodesOfUser(Long ownerId);

    List<ShortCode> getShortCodesOfUser(User user);

    ShortCode getShortCodeByCode(String code);

    List<ShortCode> getAllShortCodes();

    ShortCode getShortCodeById(long id);

    /**
     *
     * @param type short code type to filter. Set null to ignore
     * @param code code to be filtered. Can use %code% wildcard to filter. Set null to ignore
     * @param limit Set null to ignore
     * @param offset Set null to ignore
     * @param order Set null to ignore
     * @param orderField Set null to ignore
     * @return List of ShortCodes filtered by entered criteria
     */
    List<ShortCode> getShortCodes(ShortCode.ShortCodeType type, User user, String code, Integer limit, Integer offset, String order, String orderField);

    /**
     *
     * @param type short code type to filter. Set null to ignore
     * @param code code to be filtered. Can use %code% wildcard to filter. Set null to ignore
     * @return ShortCode count
     */
    long getShortCodeCount(ShortCode.ShortCodeType type, User user, String code);

    void update(ShortCode shortCode) throws ShortCodeManagementException;

    void createShortCode(String code, ShortCode.ShortCodeStatus status, ShortCode.ShortCodeType type, User user) throws ShortCodeManagementException;

    void shareShortCode(String code, long userId);

    void disableShortCode(ShortCode shortCode);

    void enableShortCode(ShortCode shortCode);
}
