package hms.spm.core.service;

import hms.spm.orm.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface UserService {

    long createUser(String userName, String email, String password, String confirmPassword, long userCategoryId) throws
            UserManagementException;

    void updateUser(long id, String name, String email, long userCategoryId) throws UserManagementException;

    void updateUser(User user);

    void changePassword(long userId, String oldPassword, String newPassword, String confirmPassword) throws
            UserManagementException;

    void changePassword(long userId, String newPassword, String confirmPassword) throws
            UserManagementException;


    void activateUser(User user) throws UserManagementException;

    void deactivateUser(User user) throws UserManagementException;

    /**
     *
     * @param username username to be filtered. Can use %username% wildcard to filter. Set null to ignore
     * @param limit Set null to ignore
     * @param offset Set null to ignore
     * @param order Set null to ignore
     * @param orderField Set null to ignore
     * @return List of Users filtered by entered criteria
     */
    List<User> getUsers(String username, Integer limit, Integer offset, String order, String orderField);

    /**
     *
     * @param username username to be filtered. Can use %username% wildcard to filter. Set null to ignore
     * @return user count
     */
    long getUserCount(String username);

    List<User> getAllNonAdminUsers();

    User getUserByName(String name);

    User getUserById(long id, boolean proxy);
}
