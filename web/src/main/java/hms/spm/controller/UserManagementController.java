package hms.spm.controller;

import hms.spm.core.service.*;
import hms.spm.core.service.error.handling.ErrorCode;
import hms.spm.orm.dto.*;
import hms.spm.orm.model.Permission;
import hms.spm.orm.model.User;
import hms.spm.orm.model.UserCategory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("users-manager")
public class UserManagementController extends BaseController {

    private static final Logger logger = LoggerFactory.getLogger(UserManagementController.class);

    @Autowired
    private UserCategoryService userCategoryService;
    @Autowired
    private UserService userService;
    @Autowired
    private PermissionService permissionService;

    @RequestMapping(value = "/users/", method = RequestMethod.GET)
    public String viewUsers(ModelMap modelMap) {

        try {
            modelMap.put("currentUser", getCurrentUser());
            modelMap.put("userCategories", userCategoryService.getUserCategories(null, null, null));

            return "user/usersManager";
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/error/500";
        }
    }

    @RequestMapping(value = "/users/get-all/json-data", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public JsonResponseDto getAllUsersJsonData(@RequestParam(required = false, value = "search") String search,
                                      @RequestParam(required = false, value = "order") String order,
                                      @RequestParam(required = false, value = "sort") String sortField,
                                      @RequestParam("limit") int limit, @RequestParam("offset") int offset) {
        try {

            List<User> users = userService.getUsers(search, limit, offset, order, sortField);

            List<UserDto> userDtos = new ArrayList<>();
            for (User user : users) {
                userDtos.add(new UserDto(user.getId(), user.getName(), user.getEmail(), user.getStatus(), user.getUserCategory()));
            }

            return new ObjectListWrapperDto(userService.getUserCount(search), userDtos);
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/users/create/user", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_USERS_CHECK)
    @ResponseBody
    public JsonResponseDto addUser(@RequestParam("user_name") String userName,
                          @RequestParam("email") String email,
                          @RequestParam("password") String password,
                          @RequestParam("confirm_password") String confirmPassword,
                          @RequestParam("user_category") long userCategoryId) {

        try {
            ResponseEntityDto responseEntityDto;
            try {
                userService.createUser(userName, email, password, confirmPassword, userCategoryId);
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS, readResourceBundle("user.controller.user.create.success"));

            } catch (UserManagementException e) {
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.ERROR, readResourceBundle("user.controller.user.create.fail") +
                        " " + readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }

            return responseEntityDto;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/users/update/user", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_USERS_CHECK)
    @ResponseBody
    public JsonResponseDto updateUser(@RequestParam("user_id") long id, @RequestParam("user_name") String name,
                             @RequestParam("e_mail") String email, @RequestParam("user_category") long userCategoryId) {

        try {
            User existingUserObj = userService.getUserById(id, false);
            boolean isUpdatingCurrentUser = existingUserObj.getId() == getCurrentUserID();
            String existingUsername = existingUserObj.getName();

            ResponseEntityDto responseEntityDto;
            try {
                userService.updateUser(id, name, email, userCategoryId);
                if (!isUpdatingCurrentUser) {
                    endUserSession(existingUsername);
                }
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS, readResourceBundle("user.controller.user.update.success"));

            } catch (UserManagementException e) {
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.ERROR, readResourceBundle("user.controller.user.update.fail") + " " + readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }

            return responseEntityDto;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/users/change/password", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_USERS_CHECK)
    @ResponseBody
    public JsonResponseDto changeUserPassword(@RequestParam("currentUserId") long userId,
                                     @RequestParam("newPassword") String newPassword,
                                     @RequestParam("confirmPassword") String confirmPassword) {

        try {
            logger.debug("Change User password");

            ResponseEntityDto responseEntityDto;
            try {
                userService.changePassword(userId, newPassword, confirmPassword);
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS,
                        readResourceBundle("user.controller.admin.password.update.success"));
            } catch (UserManagementException ume) {
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.ERROR,
                        readResourceBundle("user.controller.admin.password.update.fail") +
                                " " + readResourceBundle(ume.getErrorCode().getErrorMessageKey()));
            }
            return responseEntityDto;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/users/activate/user/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_USERS_CHECK)
    @ResponseBody
    public JsonResponseDto activateUser(@PathVariable("id") long userId) {
        try {
            ResponseEntityDto responseEntityDto;
            try {
                User selectedUser = userService.getUserById(userId, false);
                userService.activateUser(selectedUser);

                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS,
                        readResourceBundle("user.controller.admin.user.activate.success"));
            } catch (UserManagementException e) {
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.ERROR,
                        readResourceBundle("user.controller.admin.user.activate.fail") +
                                readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }

            return responseEntityDto;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/users/deactivate/user/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_USERS_CHECK)
    @ResponseBody
    public JsonResponseDto deactivateUser(@PathVariable("id") long userId) {
        try {
            User existingUserObj = userService.getUserById(userId, false);
            boolean isUpdatingCurrentUser = existingUserObj.getId() == getCurrentUserID();
            String existingUsername = existingUserObj.getName();

            ResponseEntityDto responseEntityDto;
            try {
                if (!isUpdatingCurrentUser) {
                    userService.deactivateUser(existingUserObj);
                    endUserSession(existingUsername);
                }
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS,
                        readResourceBundle("user.controller.admin.user.deactivate.success"));

            } catch (UserManagementException e) {
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.ERROR,
                        readResourceBundle("user.controller.admin.user.deactivate.fail") +
                                " " + readResourceBundle(e.getErrorCode().getErrorMessageKey()));
            }

            return responseEntityDto;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/categories/", method = RequestMethod.GET)
    public String viewUserCategories(@ModelAttribute UserCategory currentCategory, ModelMap modelMap) {

        try {
            modelMap.put("currentCategory", currentCategory);

            List<Permission> permissionList = permissionService.getAllPermissions();
            modelMap.put("permissions", permissionList);

            Long permissionId = null;
            for (Permission p: permissionList) {
                if (Permission.ROLE_LOGIN.equals(p.getName())) {
                    permissionId = p.getId();
                    break;
                }
            }
            modelMap.put("loginPermissionId", permissionId);
            return "user/userTypesManager";
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return "redirect:/error/500";
        }
    }

    @RequestMapping(value = "/categories/get-all/json-data", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public JsonResponseDto viewUserCategoriesJsonData(@RequestParam(required = false, value = "search") String search,
                                                @RequestParam(required = false, value = "order") String order,
                                                @RequestParam(required = false, value = "sort") String sortField,
                                                @RequestParam("limit") int limit, @RequestParam("offset") int offset) {

        try {
            List<UserCategory> userCategories = userCategoryService.getUserCategories(search, limit, offset);

            List<UserCategoryDto> userCategoryDtos = new ArrayList<>();
            for (UserCategory userCategory : userCategories) {
                userCategoryDtos.add(new UserCategoryDto(userCategory.getId(), userCategory.getName(), userCategory.getPermissionList()));
            }

            return new ObjectListWrapperDto(userCategoryService.getUserCategoryCount(search), userCategoryDtos);
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/categories/update/category", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize(Permission.ROLE_EDIT_USERS_CHECK)
    @ResponseBody
    public JsonResponseDto updateUserCategory(@ModelAttribute("currentCategory") UserCategory currentCategory) {

        try {
            logger.debug("Update User category");

            String errorPrefix = "";

            ResponseEntityDto responseEntityDto;
            try {
                List<Permission> permissions = currentCategory.getPermissionList();
                if (permissions != null) {
                    for (Permission permission : permissions) {
                        if (permission.getDependsOn() != null) {
                            if (!permissions.contains(permission.getDependsOn())) {
                                String errorMessage =
                                        String.format("%s permission depends on %s permission",
                                                permission.getDescription(),
                                                permission.getDependsOn().getDescription().toLowerCase());
                                return new ResponseEntityDto(ResponseEntityDto.Status.ERROR, errorMessage);
                            }
                        }
                    }
                }

                if (currentCategory.getId() > 0) {
                    errorPrefix = readResourceBundle("user.controller.user.type.update.fail");
                    userCategoryService.updateUserCategory(currentCategory);
                    responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS,
                            readResourceBundle("user.controller.user.type.update.success"));

                } else {
                    errorPrefix = readResourceBundle("user.controller.user.type.create.fail");
                    userCategoryService.createUserCategory(currentCategory);
                    responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS,
                            readResourceBundle("user.controller.user.type.create.success"));
                }

            } catch (UserManagementException e) {
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.ERROR,
                        errorPrefix + readResourceBundle(e.getErrorCode().getErrorMessageKey()));

            } catch (DataIntegrityViolationException e) {
                responseEntityDto = new ResponseEntityDto(ResponseEntityDto.Status.ERROR, errorPrefix +
                        readResourceBundle(ErrorCode.DUPLICATE_USER_CATEGORY_NAME.getErrorMessageKey()));
            }

            return responseEntityDto;
        } catch (Exception e) {
            logger.error("Unrecognized error occurred ", e);
            return new JsonResponseDto.ErrorResponseDto(ERROR_SERVER_PROCESS_FAILURE);
        }
    }

    @RequestMapping(value = "/categories/delete/category")
    @ResponseBody
    public JsonResponseDto deleteCategory(@RequestParam("category-id") Long categoryId) {

        try {
            userCategoryService.delete(categoryId);
            return new ResponseEntityDto(ResponseEntityDto.Status.SUCCESS,
                    readResourceBundle(readResourceBundle("user.controller.user.type.delete.success")));

        } catch (NumberFormatException e) {
            return new ResponseEntityDto(ResponseEntityDto.Status.ERROR,
                    readResourceBundle(readResourceBundle("user.controller.user.type.delete.fail.invalid.user")));
        }
    }
}
