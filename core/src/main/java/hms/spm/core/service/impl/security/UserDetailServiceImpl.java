/*
 * (C) Copyright 2016 hSenid Mobile Solutions (Pvt) Limited.
 * All Rights Reserved.
 * <p/>
 * These materials are unpublished, proprietary, confidential source code of
 * hSenid Mobile Solutions (Pvt) Limited and constitute a TRADE SECRET
 * of hSenid Mobile Solutions (Pvt) Limited.
 * <p/>
 * hSenid Mobile Solutions (Pvt) Limited retains all title to and intellectual
 * property rights in these materials.
 *
 * @Author Yasitha Thilakaratne
 * @Since 3/6/17 1:16 PM
 */

package hms.spm.core.service.impl.security;

import hms.spm.orm.dao.UserDao;
import hms.spm.orm.model.Permission;
import hms.spm.orm.model.UserCategory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service("userDetailsService")
public class UserDetailServiceImpl implements UserDetailsService {

    @Autowired
    private UserDao userDao;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String s) throws UsernameNotFoundException {
        hms.spm.orm.model.User user = userDao.findUserByName(s);
        if (user == null) {
            throw new UsernameNotFoundException("User is not available");
        }
        return getSpringSecurityUserObj(user);
    }

    private SPMUser getSpringSecurityUserObj(hms.spm.orm.model.User user) {
        Set<GrantedAuthority> authorities = new HashSet<>();

        for (Permission permission : user.getUserCategory().getPermissionList()) {
            authorities.add(new SimpleGrantedAuthority(permission.getName()));
        }

        boolean isAdmin = UserCategory.ADMIN.equals(user.getUserCategory().getName());

        return new SPMUser(user.getName(), user.getPassword(), user.isEnabled(),
                true, true, true, authorities, isAdmin, user.getId());
    }
}
