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
 * @author : Kusala
 *
 */

package hms.spm.converter;

import hms.spm.core.service.UserService;
import hms.spm.orm.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.convert.converter.Converter;

public class StringToUserConverter implements Converter <String, User> {
    @Autowired
    UserService userService;

    @Override
    public User convert(String userId) {
       return userService.getUserById(new Long(userId), false);
    }
}
