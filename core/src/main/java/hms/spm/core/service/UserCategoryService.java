package hms.spm.core.service;

import hms.spm.orm.model.UserCategory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Transactional
@Service("UserCategoryService")
public interface UserCategoryService {

    /**
     * @param name   name to be filtered. Can use %name% wildcard to filter. Set null to ignore
     * @param limit  Set null to ignore
     * @param offset Set null to ignore
     * @return list of categories
     */
    List<UserCategory> getUserCategories(String name, Integer limit, Integer offset);

    /**
     * @param name name to be filtered. Can use %name% wildcard to filter. Set null to ignore
     * @return user category count
     */
    long getUserCategoryCount(String name);

    UserCategory getUserCategoryById(long id);

    UserCategory getUserCategoryByname(String name);

    void updateUserCategory(UserCategory userCategory) throws UserManagementException;

    long createUserCategory(UserCategory userCategory) throws UserManagementException;

    void delete(Long aLong);

}
