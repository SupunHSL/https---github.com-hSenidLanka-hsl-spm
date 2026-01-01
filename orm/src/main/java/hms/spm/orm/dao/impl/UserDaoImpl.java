package hms.spm.orm.dao.impl;

import hms.spm.orm.dao.UserDao;
import hms.spm.orm.model.User;
import hms.spm.orm.model.UserCategory;
import org.hibernate.Criteria;
import org.hibernate.FetchMode;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.criterion.*;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository("userDao")
public class UserDaoImpl extends UniversalDaoImpl<User> implements UserDao {

    public User findUserById(long id, boolean proxy) {
        Session session = getCurrentSession();
        return (User) (proxy ? session.get(User.class, id) : getCurrentSession().load(User.class, id));
    }

    public User findUserByName(String name) {
        Session session = getCurrentSession();

        return (User) session.createCriteria(User.class).add(Restrictions.eq("name", name)).uniqueResult();
    }

    @SuppressWarnings("unchecked")
    public List<User> findAllUsers(String username, Integer limit, Integer offset, String order, String orderField) {
        Session session = getCurrentSession();

        Criteria criteria = session.createCriteria(User.class).setResultTransformer(
                CriteriaSpecification.DISTINCT_ROOT_ENTITY).setFetchMode("UserCategory", FetchMode.JOIN);

        if (username != null && !username.isEmpty()) {
            criteria.add(Restrictions.like("name", username, MatchMode.ANYWHERE));
        }

        if (limit != null) {
            criteria.setMaxResults(limit);
        }

        if (offset != null) {
            criteria.setFirstResult(offset);
        }

        if (order != null && orderField != null) {
            if (order.equalsIgnoreCase("ASC")) {
                criteria.addOrder(Order.asc(orderField));
            } else if (order.equalsIgnoreCase("DESC")) {
                criteria.addOrder(Order.desc(orderField));
            }
        }

        return criteria.list();
    }

    public long getUserCount(String username) {
        Session session = getCurrentSession();

        Criteria criteria = session.createCriteria(User.class).setResultTransformer(
                CriteriaSpecification.DISTINCT_ROOT_ENTITY).setProjection(Projections.rowCount());

        if (username != null && !username.isEmpty()) {
            criteria.add(Restrictions.like("name", username, MatchMode.ANYWHERE));
        }

        return (Long) criteria.uniqueResult();
    }

    @SuppressWarnings("unchecked")
    public List<User> findUsersByType(UserCategory userCategory) {
        Session session = getCurrentSession();

        List<User> result = session.createCriteria(User.class).setResultTransformer(
                CriteriaSpecification.DISTINCT_ROOT_ENTITY).setFetchMode("UserCategory", FetchMode.JOIN).add(
                Restrictions.eq("userCategory", userCategory)).list();
        return result;
    }

    @SuppressWarnings("unchecked")
    public List<User> findNonAdminUsers(UserCategory userCategory) {
        Session session = getCurrentSession();

        Query query = session.createQuery("FROM User WHERE userCategory <>:admin AND status = 'ACTIVE'");
        query.setParameter("admin", userCategory);

        return query.list();
    }
}
