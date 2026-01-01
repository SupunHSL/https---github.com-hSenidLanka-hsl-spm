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
 * @Since 1/24/17 12:26 PM
 */

package hms.spm.core.service.utils;

import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class CommonUtils {

    /**
     * Common Strings
     */
    //add here

    /**
     * Common Regex patterns
     */
    private static Pattern productStatusRegex;
    private static Pattern expireDateRegex;
    private static Pattern keywordRegex;

    static {
        String statusParamRegex = "\\{ *status\\ *}";
        String expireDateParamRegex = "\\{ *expire-date\\ *}";
        String keywordParamRegex = "^[a-zA-Z0-9]*$";
        try {
            productStatusRegex = Pattern.compile(statusParamRegex);
            expireDateRegex = Pattern.compile(expireDateParamRegex);
            keywordRegex = Pattern.compile(keywordParamRegex);
        } catch (PatternSyntaxException pse) {
            pse.printStackTrace();
        }
    }

    /**
     * @return response message format pattern for product status
     */
    public static Pattern getProductStatusRegex() {
        return productStatusRegex;
    }

    /**
     * @return response message format pattern for product expire date
     */
    public static Pattern getExpireDateRegex() {
        return expireDateRegex;
    }

    /**
     * @return campaign keyword validation pattern
     */
    public static Pattern getKeywordRegex() {
        return keywordRegex;
    }
}
