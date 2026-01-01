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
 * @Since 3/4/17 5:38 PM
 */

package hms.spm.util;

import java.text.DateFormatSymbols;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.concurrent.TimeUnit;

public class CommonConverterUtils {

    public static String calenderToMonthString(Calendar calendar) {
        return new DateFormatSymbols().getMonths()[calendar.get(Calendar.MONTH)].substring(0, 3).toUpperCase();
    }

    public static String dateToMonthString(Date date) {
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(date);
        return calenderToMonthString(calendar);
    }

    public static String dateToTimeElapsed(Date time) {
        Date now = new Date();
        long diff =  now.getTime() - time.getTime();

        if (diff < 0) {
            throw new IllegalArgumentException("Cannot be minus value");
        }

        if (TimeUnit.MINUTES.toMillis(1) > diff) {
            return TimeUnit.MILLISECONDS.toSeconds(diff) + " seconds ago";
        } else if (TimeUnit.HOURS.toMillis(1) > diff) {
            return TimeUnit.MILLISECONDS.toMinutes(diff) + " minutes ago";
        } else if (TimeUnit.DAYS.toMillis(1) > diff) {
            return TimeUnit.MILLISECONDS.toHours(diff) + " hours ago";
        } else if (TimeUnit.DAYS.toMillis(1) * 30 > diff) {
            return TimeUnit.MILLISECONDS.toDays(diff) + " days ago";
        } else if (TimeUnit.DAYS.toMillis(1) * 365 > diff) {
            return ((int) TimeUnit.MILLISECONDS.toDays(diff) / 30) + " months ago";
        } else {
            return ((int) TimeUnit.MILLISECONDS.toDays(diff) / (30 * 12)) + " years ago";
        }
    }
}
