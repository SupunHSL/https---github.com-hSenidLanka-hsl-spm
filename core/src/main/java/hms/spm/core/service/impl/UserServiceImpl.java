package hms.spm.core.service.impl;

import hms.spm.core.service.error.handling.ErrorCode;
import hms.spm.core.service.UserManagementException;
import hms.spm.core.service.UserService;
import hms.spm.orm.dao.UserCategoryDao;
import hms.spm.orm.dao.UserDao;
import hms.spm.orm.model.User;
import hms.spm.orm.model.UserCategory;
import hms.spm.orm.model.UserStatus;
import org.apache.commons.validator.routines.EmailValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service("userService")
@Transactional
public class UserServiceImpl implements UserService {
    @Autowired
    private UserDao userDao;

    @Autowired
    private UserCategoryDao userCategoryDao;

    public long createUser(String userName, String email, String password, String confirmPassword, long userCategoryId)
            throws UserManagementException {

        if (userName == null || password == null || confirmPassword == null || userName.isEmpty()
            || password.isEmpty() || confirmPassword.isEmpty()) {
            throw new UserManagementException(ErrorCode.EMPTY_REQUIRED_PARAMETERS);
        }

        validateEmail(email);

        if (password.length() < 5 || password.length() > 30){
            throw new UserManagementException(ErrorCode.INVALID_PASSWORD_FORMAT);
        }

        if (!password.equals(confirmPassword)) {
            throw new UserManagementException(ErrorCode.INVALID_CONFIRM_PASSWORD);
        }

        User anotherUser = userDao.findUserByName(userName);
        if (anotherUser != null) {
            throw new UserManagementException(ErrorCode.DUPLICATE_USERNAME);
        }

        UserCategory userCategory = userCategoryDao.findUserCategoryById(userCategoryId);
        if (userCategory == null) {
            throw new UserManagementException(ErrorCode.INVALID_USER_CATEGORY);
        }

        User user = new User(userName);
        user.setEmail(email);
        user.setPassword(password);
        user.setUserCategory(userCategory);
        user.setStatus(UserStatus.INACTIVE);
        user.setEnabled(false);

        long newUserId = 0L;
        newUserId = userDao.save(user);
        return newUserId;
    }

    public void updateUser(long id, String userName, String email, long userCategoryId) throws UserManagementException {
        if (userName == null || userName.isEmpty() || email == null || email.isEmpty()) {
            throw new UserManagementException(ErrorCode.EMPTY_REQUIRED_PARAMETERS);
        }

        validateEmail(email);

        User anotherUser = userDao.findUserByName(userName);
        if (anotherUser != null && anotherUser.getId() != id) {
            throw new UserManagementException(ErrorCode.DUPLICATE_USERNAME);
        }

        User user = userDao.findUserById(id, false);
        if (user == null) {
            throw new UserManagementException(ErrorCode.INVALID_USER);
        }

        UserCategory userCategory = userCategoryDao.findUserCategoryById(userCategoryId);
        if (userCategory == null) {
            throw new UserManagementException(ErrorCode.INVALID_USER_CATEGORY);
        }

        user.setName(userName);
        user.setUserCategory(userCategory);
        user.setEmail(email);

        userDao.update(user);
    }

    private void validateEmail(String email) throws UserManagementException{
        boolean valid = EmailValidator.getInstance().isValid(email);

        if(!valid){
            throw new UserManagementException(ErrorCode.INVALID_EMAIL);
        }
    }

    public void updateUser(User user) {
        userDao.update(user);
    }

    public void changePassword(long userId, String oldPassword, String newPassword, String confirmPassword)
            throws UserManagementException {
        if(newPassword.length() < 5 || newPassword.length() > 30){
            throw new UserManagementException(ErrorCode.INVALID_PASSWORD_FORMAT);
        }
        if (!newPassword.isEmpty() && !newPassword.equals(confirmPassword)) {
            throw new UserManagementException(ErrorCode.INVALID_CONFIRM_PASSWORD);
        }

        User user = userDao.findUserById(userId, false);

        if (user == null) {
            throw new UserManagementException(ErrorCode.INVALID_USER);
        }

        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        boolean matches = passwordEncoder.matches(oldPassword, user.getPassword());
        if (!matches) {
            throw new UserManagementException(ErrorCode.INVALID_OLD_PASSWORD);
        }

        user.setPassword(newPassword); // this method encode the password using BCrypt
        userDao.update(user);
    }

    public void changePassword(long userId, String newPassword, String confirmPassword)
            throws UserManagementException {
        if (newPassword.length() < 5 || newPassword.length() > 30){
            throw new UserManagementException(ErrorCode.INVALID_PASSWORD_FORMAT);
        }
        if (!newPassword.isEmpty() && !newPassword.equals(confirmPassword)) {
            throw new UserManagementException(ErrorCode.INVALID_CONFIRM_PASSWORD);
        }

        User user = userDao.findUserById(userId, false);

        if (user == null) {
            throw new UserManagementException(ErrorCode.INVALID_USER);
        }

        user.setPassword(newPassword); // this method encode the password using BCrypt
        userDao.update(user);
    }

    public void activateUser(User user) throws UserManagementException {

        if (user == null) {
            throw new UserManagementException(ErrorCode.INVALID_USER);
        }

        if (UserStatus.ACTIVE.equals(user.getStatus())) {
            throw new UserManagementException(ErrorCode.INVALID_USER_STATE);
        }

        user.setStatus(UserStatus.ACTIVE);
        user.setEnabled(true);

        updateUser(user);
    }

    public void deactivateUser(User user) throws UserManagementException {

        if (user == null) {
            throw new UserManagementException(ErrorCode.INVALID_USER);
        }

        if (UserStatus.INACTIVE.equals(user.getStatus())) {
            throw new UserManagementException(ErrorCode.INVALID_USER_STATE);
        }

        user.setStatus(UserStatus.INACTIVE);
        user.setEnabled(false);

        updateUser(user);
    }

    public User getUserById(long id, boolean proxy) {
        return userDao.findUserById(id, proxy);
    }

    public List<User> getUsers(String username, Integer limit, Integer offset, String order, String orderField) {
        return userDao.findAllUsers(username, limit, offset, order, orderField);
    }

    public long getUserCount(String username) {
        return userDao.getUserCount(username);
    }

    public List<User> getAllNonAdminUsers() {

        UserCategory adminCategory = userCategoryDao.findUserCategoryByName(UserCategory.ADMIN);
        return userDao.findNonAdminUsers(adminCategory);
    }

    public User getUserByName(String name) {
        return userDao.findUserByName(name);
    }
}
