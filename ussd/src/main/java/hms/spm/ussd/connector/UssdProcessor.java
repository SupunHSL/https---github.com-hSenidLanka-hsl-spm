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

package hms.spm.ussd.connector;

import hms.spm.core.service.UssdPromoService;
import hms.spm.messenger.connector.SpmMessageProcessor;
import hms.spm.ussd.menu.service.UssdScreenService;
import hms.spm.ussd.session.RequestHistory;
import hms.spm.ussd.session.UssdContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.regex.Pattern;

@Component
public class UssdProcessor {

    @Autowired
    private UssdScreenService ussdScreenService;
    @Autowired
    private UssdPromoService ussdPromoService;
    @Autowired
    private ThreadPoolTaskExecutor ussdMoExecutor;
    @Autowired
    private UssdMtSender ussdMtSender;
    @Autowired
    private RequestHistory requestHistory;
    @Autowired
    private SpmMessageProcessor spmMessageProcessor;

    private Pattern numericCodePattern = Pattern.compile("\\d+");

    @PostConstruct
    void prepareScreens() {
        ussdScreenService.loadUssdScreens();
    }

    public void processUssdRequest(UssdContext ussdContext) {
        UssdVoteMoRunner moRunner = new UssdVoteMoRunner(ussdContext, ussdScreenService, ussdPromoService, ussdMtSender,
                requestHistory, spmMessageProcessor, numericCodePattern);
        ussdMoExecutor.execute(moRunner);
    }

}
