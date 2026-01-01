package hms.spm.orm.dao;

import hms.spm.orm.model.UserCategory;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository("userCategoryDao")
public interface UserCategoryDao extends UniversalDao<UserCategory> {

    /**
     * @param name   name to be filtered. Can use %name% wildcard to filter. Set null to ignore
     * @param limit  Set null to ignore
     * @param offset Set null to ignore
     * @return list of categories
     */
    List<UserCategory> findUserCategories(String name, Integer limit, Integer offset);

    /**
     * @param name name to be filtered. Can use %name% wildcard to filter. Set null to ignore
     * @return user category count
     */
    long findUserCategoryCount(String name);

    UserCategory findUserCategoryById(long id);

    UserCategory findUserCategoryByName(String name);
}
