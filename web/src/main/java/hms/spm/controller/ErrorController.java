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
 * @Since 11/21/16 3:14 PM
 */

package hms.spm.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@Controller
@RequestMapping("error")
public class ErrorController extends BaseController {

    @RequestMapping(value = "/403", method = RequestMethod.GET)
    public String accessDenied(ModelMap model) {
        model.addAttribute("error", "Error " + ERROR_403);
        model.addAttribute("errorMessage", "You do not have permission to access this page.");
        return "error";

    }

    @RequestMapping(value = "/500", method = RequestMethod.GET)
    public String serverError(ModelMap model) {
        model.addAttribute("error", "Error " + ERROR_500);
        model.addAttribute("errorMessage", "Server processing error.");
        return "error";
    }

    @RequestMapping(value = "/sessionExpired", method = RequestMethod.GET)
    public String sessionExpired(ModelMap model) {
        model.addAttribute("error", "Session Expired");
        model.addAttribute("errorMessage",
                "Your session has been expired. This may due to exceeding max number of active user sessions, user detail updating, user deactivation or etc.");
        model.addAttribute("showHomeLink", "Back to login screen");
        return "error";
    }
}
