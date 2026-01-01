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

package hms.spm.controller;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import hms.spm.core.service.UserService;
import hms.spm.core.service.impl.security.SPMUser;
import hms.spm.orm.model.Permission;
import hms.spm.orm.model.UserCategory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

public abstract class BaseController {

    protected static final String CSS_DANGER = "danger";
    protected static final String CSS_SUCCESS = "success";

    protected static final String ERROR_403 = "403";
    protected static final String ERROR_404 = "404";
    protected static final String ERROR_500 = "500";

    protected static final String ERROR_FORBIDDEN = "forbidden";
    protected static final String ERROR_SERVER_PROCESS_FAILURE = "server_error";

    private final SimpleDateFormat defaultDateFormatter = new SimpleDateFormat("MM/dd/yyyy hh:mm a");

    private static final Logger logger = LoggerFactory.getLogger(BaseController.class);

    @Autowired
    protected UserService userService;
    @Autowired
    private MessageSource messageSource;

    @Autowired
    private SessionRegistry sessionRegistry;

    /**
     * checks whether the current user is authenticated.
     * @return true if logged in
     */
    protected boolean isAuthenticated() {
        return !(SecurityContextHolder.getContext().getAuthentication() instanceof AnonymousAuthenticationToken);
    }

    private SPMUser getSecurityContextHeldUserObject() {
        if (isAuthenticated()) {
            return (SPMUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        }
        return null;
    }

    /**
     * @return identifier of user current user. -1 if not logged in.
     */
    protected long getCurrentUserID() {
        SPMUser authUser = getSecurityContextHeldUserObject();
        if (authUser != null) {
            return authUser.getPersistenceEntityID();
        }
        return -1l;
    }

    /**
     * @return username of the current user
     */
    protected String getCurrentUserName() {
        SPMUser authUser = getSecurityContextHeldUserObject();
        if (authUser != null) {
            return authUser.getUsername();
        }
        return null;
    }

    /**
     * @return current user's persistence user entity. null if not logged in.
     */
    protected hms.spm.orm.model.User getCurrentUser() {
        SPMUser authUser = getSecurityContextHeldUserObject();
        if (authUser != null){
            return userService.getUserById(authUser.getPersistenceEntityID(), true);
        }
        return null;
    }

    /**
     * @return true if current logged in user is an admin
     */
    protected boolean isAdmin() {
        SPMUser authUser = getSecurityContextHeldUserObject();
        return authUser != null && authUser.isAdmin();
    }

    /**
     * @param user user to check
     * @return true if passed user is an admin user
     */
    protected boolean isAdmin(hms.spm.orm.model.User user) {
        return UserCategory.ADMIN.equals(user.getUserCategory().getName());
    }

    /**
     * Compares current logged in user with passed user object.
     * @param authorizedUser user to check
     * @return true if current user is admin user or passed user is current logged in user
     */
    protected boolean isAuthorizedUser(hms.spm.orm.model.User authorizedUser) {
        if (isAuthenticated()) {
            SPMUser authUser = getSecurityContextHeldUserObject();
            return isAdmin() || (authUser != null && authUser.getPersistenceEntityID() == authorizedUser.getId());
        }
        return false;
    }

    /**
     * Compares current logged in user's id with passed user id
     * @param id id to check
     * @return true if current user is admin user or passed user is current logged in user
     */
    protected boolean isAuthorizedUser(long id) {
        if (isAuthenticated()) {
            SPMUser authUser = getSecurityContextHeldUserObject();
            return isAdmin() || (authUser != null && authUser.getPersistenceEntityID() == id);
        }
        return false;
    }

    /**
     * Checks whether current user has passed permission
     * @param permission name
     * @return true if current logged in user has permission
     */
    protected boolean hasPermission(String permission) {
        if (isAuthenticated()) {
            SPMUser authUser = getSecurityContextHeldUserObject();
            Set<GrantedAuthority> authorities = (Set<GrantedAuthority>) authUser.getAuthorities();
            SimpleGrantedAuthority authToCheck = new SimpleGrantedAuthority(permission);
            return isAdmin() || authorities.contains(authToCheck);
        }
        return false;
    }

    /**
     * Ends active session of the user of passed username
     * @param username of the user to end session
     */
    @SuppressWarnings("unchecked")
    protected void endUserSession(String username) {
        List<User> loggedUsers = (List<User>) (List<?>) sessionRegistry.getAllPrincipals();

        User invalidatingUser = null;
        for (User u : loggedUsers) {
            if (username.equals(u.getUsername())) {
                invalidatingUser = u;
                break;
            }
        }

        if (invalidatingUser != null) {
            endUserSession(invalidatingUser);
        }
    }

    /**
     * End session of active user
     */
    protected void endCurrentUserSession() {
        User authUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        endUserSession(authUser);
    }

    /**
     * End session of passed user
     * @param user to end the session
     */
    protected void endUserSession(User user) {
        try {
            List<SessionInformation> sessions;
            do {
                sessions = sessionRegistry.getAllSessions(user, false);
                System.out.println(sessions.isEmpty());
                if (!sessions.isEmpty()) {
                    sessionRegistry.getSessionInformation(sessions.get(0).getSessionId()).expireNow();
                }
            } while (sessions.isEmpty());

        } catch (Exception e) {
            logger.error("Could not invalidate session of user: {}, Following Error  occurred:", user.getUsername(), e);
        }
    }

    /**
     * Converts object to json string, Uses gson for the perpose
     * @param obj to be converted
     * @return json string
     */
    protected String getJsonFormObj(Object obj) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        return gson.toJson(obj);
    }

    protected void setUImessageRedirectAttributeValues(RedirectAttributes redirectAttributes, String css,
                                                       String message) {

        redirectAttributes.addFlashAttribute("css", css);
        redirectAttributes.addFlashAttribute("msg", message);
    }

    protected void setModelMapParametersForErrorCodes(ModelMap modelMap, String errorCode) {
        modelMap.put("errorCode", errorCode);
        modelMap.put("errorMessage", getErrorMessageFromErrorCode(errorCode));
    }

    /**
     * reads messages.properties file and returns string value.
     * @param key key to string
     * @return value, "" if not configured.
     */
    protected String readResourceBundle(String key) {
        try {
            return messageSource.getMessage(key, null, null);
        } catch (NoSuchMessageException e) {
            return "";
        }
    }

    private String getErrorMessageFromErrorCode(String errorCode) {
        String errorMessage = "";

        switch (errorCode) {
            case "403":
                errorMessage = "Access is denied";
                break;
            case "404":
                errorMessage = "Page not found";
                break;
            default:
                errorMessage = "Unexpected error occurred";
        }
        return errorMessage;
    }

    /**
     * Coverts string with date value to java.util.Date object
     * @param dateString string with date value
     * @return Date object. null if parse exception thrown.
     */
    protected Date convertStringToDate(String dateString) {
        try {
            return defaultDateFormatter.parse(dateString);
        } catch (ParseException e) {
            return null;
        }
    }

    /**
     * Converts string with two dates to java.util.Date object array.
     * @param dateRange String that contains two dates separated by '-'
     * @return array of java.util.Date.
     * @throws IllegalArgumentException if string does not contain two date strings
     */
    protected Date[] extractDatesFromRange(String dateRange) {
        String [] dateStrings = dateRange.split("-", 2);
        if (dateStrings.length != 2) {
            throw new IllegalArgumentException("Not a valid date range String parameter: " + dateRange);
        }
        Date [] dates  = new Date[2];
        dates[0] = convertStringToDate(dateStrings[0].trim());
        dates[1] = convertStringToDate(dateStrings[1].trim());

        return dates;
    }

    /**
     * Converts two java.util.Date objects to string that contains date values
     * @param start Date object one
     * @param end Date object two
     * @return String that contains date values separated by '-'
     */
    protected String prepareDateRangeString(Date start, Date end) {
        String s = "";
        if (start != null) {
            s += defaultDateFormatter.format(start);
        }
        if (end != null) {
            if (!s.isEmpty()) {
                s += " - ";
            }
            s += defaultDateFormatter.format(end);
        }
        return s;
    }
}