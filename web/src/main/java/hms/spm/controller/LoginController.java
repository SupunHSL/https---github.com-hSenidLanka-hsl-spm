package hms.spm.controller;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import hms.spm.core.service.UserManagementException;
import hms.spm.orm.dto.JsonResponseDto;
import hms.spm.orm.dto.ResponseEntityDto;
import hms.spm.orm.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.enterprise.inject.Model;
import javax.servlet.http.HttpSession;

@Controller
public class LoginController extends BaseController {

    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);

    @RequestMapping(value = {"login", "/"})
    public String login() {

        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (!(auth instanceof AnonymousAuthenticationToken)) {
                return "home";
            }
            return "login";
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/error/500";
        }
    }

    @RequestMapping(value = "/lock")
    public String lockScreen(ModelMap modelMap, HttpSession session) {
        try {
            User currentUser = getCurrentUser();
            session.invalidate();
            modelMap.put("currentUser", currentUser);
            return "lockScreen";
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/error/500";
        }
    }

    @RequestMapping(value = "/home")
    public String home() {
        return "home";
    }

    @RequestMapping(value = "/profile", method = RequestMethod.GET)
    public String viewProfile(ModelMap modelMap) {

        try {
            if (!isAuthenticated()) {
                return "redirect:login";
            }

            User currentUser = getCurrentUser();

            modelMap.put("currentUser", currentUser);

            return "profile/userProfile";
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/error/500";
        }
    }

    @RequestMapping(value = "/changePasswordModal", method = RequestMethod.GET)
    public String getChangePasswordModal(ModelMap modelMap) {

        try {
            User currentUser = getCurrentUser();

            modelMap.put("currentUser", currentUser);

            return "profile/changePasswordModal";
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return ERROR_SERVER_PROCESS_FAILURE;
        }
    }

    @RequestMapping(value = "/change/password")
    @ResponseBody
    public JsonResponseDto changeUserPassword2(@RequestParam("oldPassword") String oldPassword,
                                      @RequestParam("newPassword") String newPassword,
                                      @RequestParam("confirmPassword") String confirmPassword) {

        try {
            logger.debug("Change User password");

            User currentUser = getCurrentUser();

            ResponseEntityDto responseEntityDto;
            try {
                userService.changePassword(currentUser.getId(), oldPassword, newPassword, confirmPassword);
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS,
                        readResourceBundle("user.controller.password.update.success"));

            } catch (NumberFormatException e) {
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.ERROR,
                        readResourceBundle("user.controller.password.update.fail"));

            } catch (UserManagementException ume) {
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.ERROR,
                        readResourceBundle(ume.getErrorCode().getErrorMessageKey()));
            }
            return responseEntityDto;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/f0fa1d3", method = RequestMethod.GET)
    @ResponseBody
    public String endSession(HttpSession session) {
        session.invalidate();
        return "success";
    }

}