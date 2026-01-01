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

import hms.spm.core.service.error.handling.ErrorCode;
import hms.spm.core.service.ShortCodeManagementException;
import hms.spm.core.service.ShortCodeService;
import hms.spm.core.service.UserService;
import hms.spm.orm.dao.ShortCodeDao;
import hms.spm.orm.model.ShortCode;
import hms.spm.orm.model.User;
import hms.spm.orm.model.UserStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Created by kusala on 9/18/15.
 */

@Service("ShortCodeService")
@Transactional
public class ShortCodeServiceImpl implements ShortCodeService {

    @Autowired
    private UserService userService;

    @Autowired
    private ShortCodeDao shortCodeDao;

    public void createShortCode(String code, ShortCode.ShortCodeStatus status, ShortCode.ShortCodeType type, User user)
            throws ShortCodeManagementException {

        if (code == null || code.isEmpty()) {
            throw new ShortCodeManagementException(ErrorCode.EMPTY_REQUIRED_PARAMETERS);
        }

        validateCode(code);

        if (ShortCode.ShortCodeType.PRIVATE.equals(type) && user == null) {
            throw new ShortCodeManagementException(ErrorCode.PRIVATE_SHORT_CODE_OWNER_CAN_NOT_BE_NULL);
        }

        if (shortCodeDao.findShortCodeByCode(code.trim()) != null) {
            throw new ShortCodeManagementException(ErrorCode.DUPLICATE_SHORT_CODE);
        }

        ShortCode shortCode = new ShortCode(code, status, type, user);

        shortCodeDao.save(shortCode);

        if (ShortCode.ShortCodeType.PRIVATE.equals(type)) {
            user.addPrivateShortCode(shortCode);
            userService.updateUser(user);
        }
    }

    public void update(ShortCode shortCode) {

        shortCodeDao.update(shortCode);
    }

    private void validateCode(String strNum) throws ShortCodeManagementException{

        /*try {
            Double.parseDouble(strNum);
        }catch (NumberFormatException e) {
            throw new ShortCodeManagementException(ErrorCode.INVALID_SHORT_CODE);
        }*/
        if (!strNum.matches("[A-Za-z0-9.\\-_]*")) {
            throw new ShortCodeManagementException(ErrorCode.INVALID_SHORT_CODE);
        }
    }

    public void shareShortCode(String code, long userId) {

        User user = userService.getUserById(userId, false);

        if (user == null) {
            throw new ShortCodeManagementException(ErrorCode.INVALID_USER);
        }

        ShortCode shortCode = getShortCodeByCode(code);

        if (shortCode == null) {
            throw new ShortCodeManagementException(ErrorCode.INVALID_SHORT_CODE);
        }

        if(user.getStatus().equals(UserStatus.INACTIVE)) {
            throw new ShortCodeManagementException(ErrorCode.USER_IS_DISABLED);
        }

        user.addSharedShortCode(shortCode);
        userService.updateUser(user);

    }

    public void disableShortCode(ShortCode shortCode) {

        if (shortCode == null) {
            throw new ShortCodeManagementException(ErrorCode.INVALID_SHORT_CODE);
        }

        if (ShortCode.ShortCodeStatus.DISABLED.equals(shortCode.getStatus())) {
            throw new ShortCodeManagementException(ErrorCode.INVALID_SHORT_CODE_STATUS);
        }

        shortCode.setStatus(ShortCode.ShortCodeStatus.DISABLED);

        update(shortCode);
    }

    public void enableShortCode(ShortCode shortCode) {

        if (shortCode == null) {
            throw new ShortCodeManagementException(ErrorCode.INVALID_SHORT_CODE);
        }

        if (ShortCode.ShortCodeStatus.ENABLED.equals(shortCode.getStatus())) {
            throw new ShortCodeManagementException(ErrorCode.INVALID_SHORT_CODE_STATUS);
        }

        shortCode.setStatus(ShortCode.ShortCodeStatus.ENABLED);

        update(shortCode);
    }

    public List<ShortCode> getShortCodesOfUser(User user) {
        return shortCodeDao.FindAllShortCodesOfUser(user);
    }

    public ShortCode getShortCodeByCode(String code) {
        return shortCodeDao.findShortCodeByCode(code);
    }

    public List<ShortCode> getAllShortCodes() {
        return shortCodeDao.findAllShortCodes();
    }

    public List<ShortCode> getShortCodes(ShortCode.ShortCodeType type, User user, String code, Integer limit, Integer offset, String order, String orderField) {
        return shortCodeDao.findShortCodes(type, user, code, limit, offset, order, orderField);
    }

    public long getShortCodeCount(ShortCode.ShortCodeType type, User user, String code) {
        return shortCodeDao.findShortCodeCount(type, user, code);
    }

    public ShortCode getShortCodeById(long id) {
        return shortCodeDao.findShortCodeById(id);
    }

    public List<ShortCode> getShortCodesOfUser(Long ownerId) {

        User owner = userService.getUserById(ownerId, true);
        return getShortCodesOfUser(owner);
    }
}
