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

package hms.spm.converter;

import hms.spm.core.service.ShortCodeService;
import hms.spm.orm.model.ShortCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.convert.converter.Converter;

/**
 * Created by kusala on 10/6/15.
 */
public class StringToshortcodeConverter implements Converter<String, ShortCode> {

    @Autowired
    ShortCodeService shortCodeService;

    @Override
    public ShortCode convert(String shortCode) {
        return shortCodeService.getShortCodeByCode(shortCode);
    }
}
