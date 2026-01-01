/*
 * (C) Copyright 2016 hSenid Mobile Solutions (Pvt) Limited.
 * All Rights Reserved.
 * <p/>
 * These materials are unpublished, proprietary, confidential source code of
 * hSenid Mobile Solutions (Pvt) Limited and constitute a TRADE SECRET
 * of hSenid Mobile Solutions (Pvt) Limited.
 * <p/>
 * hSenid Mobile Solutions (Pvt) Limited retains all title to and intellectual
 * property rights in these materials.
 *
 * @Author Yasitha Thilakaratne
 * @Since 2/22/17 10:29 AM
 */

package hms.spm.simulator.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Timer;
import java.util.TimerTask;

@Component
public class TransactionRateCalculator {

    private static Logger logger = LoggerFactory.getLogger(TransactionRateCalculator.class);

    private static long totalCount;
    private static int perSecondCount;

    private static int lastSecondsCount;

    private static int idleTimeInSeconds;

    private static Timer timerTps;

    private static void startStatCollector() {
        timerTps = new Timer();
        timerTps.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                lastSecondsCount = perSecondCount;
                resetPerSecondCount();
                printTps();

                if (lastSecondsCount == 0) {
                    idleTimeInSeconds++;

                    if (idleTimeInSeconds == 5) {
                        pauseTimer();
                    }
                } else {
                    idleTimeInSeconds = 0;
                }
            }
        }, 1000, 1000);
    }

    private static void pauseTimer() {
        timerTps.cancel();
        timerTps.purge();
        timerTps = null;
    }

    public synchronized static void incrementCounters() {
        if (timerTps == null) {
            startStatCollector();
        }
        totalCount++;
        perSecondCount++;
    }

    private synchronized static void resetPerSecondCount() {
        perSecondCount = 0;
    }

    private static void printTps() {
        logger.info("Recorded tps now : {}, Total received : {}", lastSecondsCount, totalCount);
    }
}
