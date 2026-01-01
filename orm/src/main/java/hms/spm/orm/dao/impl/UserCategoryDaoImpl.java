package hms.spm.orm.dao.impl;

import hms.spm.orm.dao.UserCategoryDao;
import hms.spm.orm.model.UserCategory;
import org.hibernate.Criteria;
import org.hibernate.FetchMode;
import org.hibernate.Session;
import org.hibernate.criterion.*;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository("userCategoryDao")
public class UserCategoryDaoImpl extends UniversalDaoImpl<UserCategory> implements UserCategoryDao {

    @SuppressWarnings("unchecked")
    public List<UserCategory> findUserCategories(String name, Integer limit, Integer offset) {
        Session session = getCurrentSession();

        Criteria criteria = session.createCriteria(UserCategory.class);

        if (name != null && !name.isEmpty()) {
            criteria.add(Restrictions.like("name", name, MatchMode.ANYWHERE));
        }

        if (limit != null) {
            criteria.setMaxResults(limit);
        }

        if (offset != null) {
            criteria.setFirstResult(offset);
        }

        return criteria.list();
    }

    public long findUserCategoryCount(String name) {
        Session session = getCurrentSession();

        Criteria criteria = session.createCriteria(UserCategory.class)
                .setResultTransformer(CriteriaSpecification.DISTINCT_ROOT_ENTITY)
                .setFetchMode("permissionList", FetchMode.JOIN).setProjection(Projections.rowCount());

        if (name != null && !name.isEmpty()) {
            criteria.add(Restrictions.like("name", name, MatchMode.ANYWHERE));
        }

        return (Long) criteria.uniqueResult();
    }

    public UserCategory findUserCategoryById(long id) {
        Session session = getCurrentSession();

        return (UserCategory) session.createCriteria(UserCategory.class)
                .add(Restrictions.eq("id", id)).uniqueResult();
    }

    public UserCategory findUserCategoryByName(String name) {
        Session session = getCurrentSession();

        return (UserCategory) session.createCriteria(UserCategory.class)
                .add(Restrictions.eq("name", name)).uniqueResult();
    }
}
