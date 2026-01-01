package hms.spm.orm.dao;

import hms.spm.orm.model.User;
import hms.spm.orm.model.UserCategory;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository("userDao")
public interface UserDao extends UniversalDao<User> {

    User findUserByName(String name);

    /**
     *
     * @param username username to be filtered. Can use %username% wildcard to filter. Set null to ignore
     * @param limit Set null to ignore
     * @param offset Set null to ignore
     * @param order Set null to ignore
     * @param orderField Set null to ignore
     * @return List of Users filtered by entered criteria
     */
    List<User> findAllUsers(String username, Integer limit, Integer offset, String order, String orderField);

    /**
     *
     * @param username username to be filtered. Can use %username% wildcard to filter. Set null to ignore
     * @return user count
     */
    long getUserCount(String username);

    User findUserById(long id, boolean proxy);

    List<User> findUsersByType(UserCategory userCategory);

    List<User> findNonAdminUsers(UserCategory userCategory);
}
