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
 * @Since 3/7/17 3:54 PM
 */

package hms.spm.core.service.impl.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

public class SPMUser extends User {

    private static final long serialVersionUID = 6015436184340578433L;

    private final long persistenceEntityID;

    private final boolean isAdmin;

    public SPMUser(String username, String password, Collection<? extends GrantedAuthority> authorities, boolean isAdmin, long persistenceEntityID) {
        super(username, password, authorities);
        this.isAdmin = isAdmin;
        this.persistenceEntityID = persistenceEntityID;
    }

    public SPMUser(String username, String password, boolean enabled, boolean accountNonExpired, boolean credentialsNonExpired, boolean accountNonLocked, Collection<? extends GrantedAuthority> authorities, boolean isAdmin, long persistenceEntityID) {
        super(username, password, enabled, accountNonExpired, credentialsNonExpired, accountNonLocked, authorities);
        this.isAdmin = isAdmin;
        this.persistenceEntityID = persistenceEntityID;
    }

    public boolean isAdmin() {
        return isAdmin;
    }

    public long getPersistenceEntityID() {
        return persistenceEntityID;
    }
}
