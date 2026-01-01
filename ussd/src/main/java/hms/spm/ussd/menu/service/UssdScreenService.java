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

package hms.spm.ussd.menu.service;

import hms.spm.ussd.menu.model.UssdScreen;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service("ussdScreenService")
public interface UssdScreenService {

    Map<Long,UssdScreen> loadUssdScreens();

    UssdScreen getUssdScreenById(long id);
}
