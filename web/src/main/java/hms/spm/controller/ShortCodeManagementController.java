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
 * @Author Kusala
 */

package hms.spm.controller;

import hms.spm.core.service.ShortCodeManagementException;
import hms.spm.core.service.ShortCodeService;
import hms.spm.core.service.UserService;
import hms.spm.orm.dto.*;
import hms.spm.orm.model.Permission;
import hms.spm.orm.model.ShortCode;
import hms.spm.orm.model.User;
import hms.spm.orm.model.UserCategory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@RequestMapping("shortcode-manager")
public class ShortCodeManagementController extends BaseController {

    Logger logger = LoggerFactory.getLogger(ShortCodeManagementController.class);

    @Autowired
    private ShortCodeService shortCodeService;
    @Autowired
    private UserService userService;

    @RequestMapping(value = "/shared")
    public String viewSharedShortCodes(ModelMap modelMap) {

        try {
            if (isAdmin()) {
                modelMap.put("users", userService.getAllNonAdminUsers());
                modelMap.put("adminView", true);
            }

            return "ShortCode/sharedShortCodeManager";
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/error/500";
        }
    }

    @RequestMapping(value = "/shared/get-all/json-data", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public JsonResponseDto getAllSharedShortCodeJsonData(@RequestParam(required = false, value = "search") String search,
                                                @RequestParam(required = false, value = "order") String order,
                                                @RequestParam(required = false, value = "sort") String sortField,
                                                @RequestParam("limit") int limit, @RequestParam("offset") int offset) {
        try {
            User currentUser = getCurrentUser();

            List<ShortCode> sharedShortCodes = shortCodeService.getShortCodes(ShortCode.ShortCodeType.SHARED,
                    isAdmin() ? null : currentUser, search, limit, offset, order, sortField);

            List<ShortCodeDto> shortCodeDtos = new ArrayList<>();
            for (ShortCode shortCode : sharedShortCodes) {
                shortCodeDtos.add(new ShortCodeDto(shortCode.getId(), shortCode.getCode(), shortCode.getStatus().name(),
                        shortCode.getType().name(), null, null));
            }

            return new ObjectListWrapperDto(shortCodeService.getShortCodeCount(
                    ShortCode.ShortCodeType.SHARED, isAdmin() ? null : currentUser, search), shortCodeDtos);
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/private")
    public String viewPrivateShortCodes(ModelMap modelMap) {

        try {
            if (isAdmin()) {
                modelMap.put("users", userService.getAllNonAdminUsers());
                modelMap.put("adminView", true);
            }
            return "ShortCode/privateShortCodeManager";
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/error/500";
        }
    }

    @RequestMapping(value = "/private/get-all/json-data", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public JsonResponseDto getAllPrivateShortCodeJsonData(@RequestParam(required = false, value = "search") String search,
                                                 @RequestParam(required = false, value = "order") String order,
                                                 @RequestParam(required = false, value = "sort") String sortField,
                                                 @RequestParam("limit") int limit, @RequestParam("offset") int offset) {
        try {
            User currentUser = getCurrentUser();

            List<ShortCode> sharedShortCodes = shortCodeService.getShortCodes(ShortCode.ShortCodeType.PRIVATE,
                    isAdmin() ? null : currentUser, search, limit, offset, order, sortField);

            List<ShortCodeDto> shortCodeDtos = new ArrayList<>();
            for (ShortCode shortCode : sharedShortCodes) {
                shortCodeDtos.add(new ShortCodeDto(shortCode.getId(), shortCode.getCode(), shortCode.getStatus().name(),
                        shortCode.getType().name(), shortCode.getUser().getId(), shortCode.getUser().getName()));
            }

            return new ObjectListWrapperDto(shortCodeService.getShortCodeCount(ShortCode.ShortCodeType.PRIVATE,
                    isAdmin() ? null : currentUser, search), shortCodeDtos);
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/view/shortCodes/{id}")
    public String viewPrivateShortCodes(@PathVariable("id") long id, ModelMap modelMap) {

        try {
            User user = userService.getUserById(id, true);
            modelMap.put("owner", user);

            if (isAdmin(user)) {
                modelMap.put("shortCodes", shortCodeService.getAllShortCodes());
            } else {
                modelMap.put("shortCodes", shortCodeService.getShortCodesOfUser(user));
            }

            return "ShortCode/privateShortCodeManager";
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/error/500";
        }
    }

    @RequestMapping(value = "add/short-code/private", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_SHORT_CODES_CHECK)
    @ResponseBody
    public JsonResponseDto addPrivateShortCode(@RequestParam(value = "owner", required = false) Long ownerId,
                                      @RequestParam("code") String code,
                                      @RequestParam(value = "status", defaultValue = "DISABLED") String status) {
        try {
            User owner = userService.getUserById(ownerId, false);

            ShortCode.ShortCodeStatus shortCodeStatus = ShortCode.ShortCodeStatus.valueOf(status);

            ResponseEntityDto response;
            try {
                shortCodeService.createShortCode(code, shortCodeStatus, ShortCode.ShortCodeType.PRIVATE, owner);
                response = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS,
                        readResourceBundle("shortcode.controller.shortcode.create.success"));
            } catch (ShortCodeManagementException e) {
                response = new ResponseEntityDto(ResponseEntityDto.Status.ERROR,
                        readResourceBundle("shortcode.controller.shortcode.create.fail") +
                                " " + readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }
            return response;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "add/short-code/shared")
    @PreAuthorize(Permission.ROLE_EDIT_SHORT_CODES_CHECK)
    @ResponseBody
    public JsonResponseDto addShortCode(@RequestParam("code") String code,
                               @RequestParam(value = "status", defaultValue = "DISABLED") String status) {
        try {
            ShortCode.ShortCodeStatus shortCodeStatus = ShortCode.ShortCodeStatus.valueOf(status);

            ResponseEntityDto response;
            try {
                shortCodeService.createShortCode(code, shortCodeStatus, ShortCode.ShortCodeType.SHARED, null);
                response = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS,
                        readResourceBundle("shortcode.controller.shortcode.create.success"));
            } catch (ShortCodeManagementException e) {
                response = new ResponseEntityDto(ResponseEntityDto.Status.ERROR,
                        readResourceBundle("shortcode.controller.shortcode.create.fail") +
                                " " + readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }

            return response;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "disable/short-code/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_SHORT_CODES_CHECK)
    @ResponseBody
    public JsonResponseDto disableShortCode(@PathVariable("id") long id) {
        try {
            ShortCode shortCode = shortCodeService.getShortCodeById(id);

            if (!isAuthorizedUser(shortCode.getUser()))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            ResponseEntityDto response;
            try {
                shortCodeService.disableShortCode(shortCode);
                response = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS,
                        readResourceBundle("shortcode.controller.shortcode.disable.success"));
            } catch (ShortCodeManagementException e) {
                response = new ResponseEntityDto(ResponseEntityDto.Status.ERROR,
                        readResourceBundle("shortcode.controller.shortcode.disable.fail") +
                                " " + readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }

            return response;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "enable/short-code/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_SHORT_CODES_CHECK)
    @ResponseBody
    public JsonResponseDto enableShortCode(@PathVariable("id") long id) {

        try {
            ShortCode shortCode = shortCodeService.getShortCodeById(id);

            if (!isAuthorizedUser(shortCode.getUser()))
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            ResponseEntityDto response;
            try {
                shortCodeService.enableShortCode(shortCode);
                response = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS,
                        readResourceBundle("shortcode.controller.shortcode.enable.success"));
            } catch (ShortCodeManagementException e) {
                response = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS,
                        readResourceBundle("shortcode.controller.shortcode.enable.fail") +
                                " " + readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }

            return response;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/share", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_SHORT_CODES_CHECK)
    @ResponseBody
    public JsonResponseDto shareSharedShortCode(@RequestParam("inputCode") String code,
                                       @RequestParam("inputUser") long userId) {

        try {
            if (!isAdmin())
                return new JsonResponseDto.ErrorResponseDto(ERROR_FORBIDDEN);

            ResponseEntityDto response;
            try {
                shortCodeService.shareShortCode(code, userId);
                response = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS,
                        readResourceBundle("shortcode.controller.shortcode.share.success"));
            } catch (ShortCodeManagementException e) {
                response = new ResponseEntityDto(ResponseEntityDto.Status.ERROR,
                        readResourceBundle("shortcode.controller.shortcode.share.fail") +
                                " " + readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }

            return response;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/view-users/{id}")
    public String viewUsersOfShortCodeModal(@PathVariable("id") String id, ModelMap modelMap) {

        try {
            if (!isAdmin())
                return ERROR_FORBIDDEN;

            modelMap.put("shortCodeId", id);

            return "ShortCode/sharedShortCodeDetailModal";
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/error/500";
        }
    }

    @RequestMapping(value = "/view-users/json-data/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public List<UserNameDto> viewUsersOfShortCodeJsonData(@PathVariable("id") String id) {

        try {
            ShortCode shortCode = shortCodeService.getShortCodeById(new Long(id));
            List<User> sharedShortCodeUsers = new ArrayList<User>(shortCode.getUsers());

            List<UserNameDto> userDtos = new ArrayList<>();

            for (User user : sharedShortCodeUsers) {
                UserNameDto userDto = new UserNameDto(user.getId(), user.getName());
                userDtos.add(userDto);
            }

            return userDtos;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return Collections.emptyList();
        }
    }

    @RequestMapping(value = "/view-users/remove/", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_SHORT_CODES_CHECK)
    @ResponseBody
    public JsonResponseDto removeUserFromShortCode(@RequestParam("shortCodeId") long shortCodeId,
                                          @RequestParam("userId") long userId) {
        try {
            ShortCode sharedShortCode = shortCodeService.getShortCodeById(shortCodeId);

            Set<User> users = sharedShortCode.getUsers();

            for (User user: users) {
                if (userId == user.getId()) {
                    users.remove(user);
                    break;
                }
            }

            ResponseEntityDto responseEntityDto;
            try {
                shortCodeService.update(sharedShortCode);
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS,
                        readResourceBundle("shortcode.controller.shortcode.user.remove.success"));
            } catch (Exception e) {
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.ERROR,
                        readResourceBundle("shortcode.controller.shortcode.user.remove.fail"));
            }
            return responseEntityDto;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/shared/get-unassigned-users/", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_SHORT_CODES_CHECK)
    @ResponseBody
    public List<UserNameDto> getUnassignedUsersJson(@RequestParam("shortCode") String shortCode) {
        try {
            ShortCode sharedShortCode = shortCodeService.getShortCodeByCode(shortCode);

            Set<User> existingUsers = sharedShortCode.getUsers();

            Set<User> users = new HashSet<>(userService.getAllNonAdminUsers());

            users.removeAll(existingUsers);

            List<UserNameDto> userDtos = new ArrayList<>();

            for (User user : users) {
                UserNameDto userDto = new UserNameDto(user.getId(), user.getName());
                userDtos.add(userDto);
            }

            return userDtos;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return Collections.emptyList();
        }
    }
}
