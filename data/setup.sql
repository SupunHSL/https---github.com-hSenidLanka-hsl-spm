INSERT INTO permission (id, description, permission_name, depends_on_permission_id) VALUES (1, 'Login', 'ROLE_LOGIN', null);
INSERT INTO permission (id, description, permission_name, depends_on_permission_id) VALUES (2, 'View campaigns', 'ROLE_VIEW_CAMPAIGNS', 1);
INSERT INTO permission (id, description, permission_name, depends_on_permission_id) VALUES (3, 'Edit campaigns', 'ROLE_EDIT_CAMPAIGNS', 2);
INSERT INTO permission (id, description, permission_name, depends_on_permission_id) VALUES (4, 'View Users', 'ROLE_VIEW_USERS', 1);
INSERT INTO permission (id, description, permission_name, depends_on_permission_id) VALUES (5, 'Edit users', 'ROLE_EDIT_USERS', 4);
INSERT INTO permission (id, description, permission_name, depends_on_permission_id) VALUES (6, 'View short-codes', 'ROLE_VIEW_SHORT_CODES', 1);
INSERT INTO permission (id, description, permission_name, depends_on_permission_id) VALUES (7, 'Edit short-codes', 'ROLE_EDIT_SHORT_CODES', 6);
INSERT INTO permission (id, description, permission_name, depends_on_permission_id) VALUES (8, 'View Reports', 'ROLE_ViEW_REPORTS', 1);
INSERT INTO permission (id, description, permission_name, depends_on_permission_id) VALUES (9, 'View USSD Promos', 'ROLE_VIEW_USSD_PROMOS', 1);
INSERT INTO permission (id, description, permission_name, depends_on_permission_id) VALUES (10, 'Edit USSD Promos', 'ROLE_EDIT_USSD_PROMOS', 9);

INSERT INTO user_category (id, name) VALUES (1, 'ADMIN');

INSERT INTO user_category_permission (user_category_id, permission_id) VALUES (1, 1);
INSERT INTO user_category_permission (user_category_id, permission_id) VALUES (1, 2);
INSERT INTO user_category_permission (user_category_id, permission_id) VALUES (1, 3);
INSERT INTO user_category_permission (user_category_id, permission_id) VALUES (1, 4);
INSERT INTO user_category_permission (user_category_id, permission_id) VALUES (1, 5);
INSERT INTO user_category_permission (user_category_id, permission_id) VALUES (1, 6);
INSERT INTO user_category_permission (user_category_id, permission_id) VALUES (1, 7);
INSERT INTO user_category_permission (user_category_id, permission_id) VALUES (1, 8);
INSERT INTO user_category_permission (user_category_id, permission_id) VALUES (1, 9);
INSERT INTO user_category_permission (user_category_id, permission_id) VALUES (1, 10);

INSERT INTO user_category (id, name) VALUES (2, 'VENDOR');

INSERT INTO user_category_permission (user_category_id, permission_id) VALUES (2, 1);
INSERT INTO user_category_permission (user_category_id, permission_id) VALUES (2, 2);
INSERT INTO user_category_permission (user_category_id, permission_id) VALUES (2, 3);
INSERT INTO user_category_permission (user_category_id, permission_id) VALUES (2, 6);
INSERT INTO user_category_permission (user_category_id, permission_id) VALUES (2, 9);
INSERT INTO user_category_permission (user_category_id, permission_id) VALUES (2, 10);


INSERT INTO user (id, enabled, email, username, password, status, user_category_id) VALUES (1, 1, 'admin@hmsspm.com', 'admin', '$2a$10$nSLDupAfFuPhNrtLfnNk4.xwGCeO3yCXdm1ckmp.FVqkl3VIO1l2m', 'ACTIVE', 1);