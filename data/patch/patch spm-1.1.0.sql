INSERT INTO permission (id, description, permission_name, depends_on_permission_id) VALUES (8, 'View Reports', 'ROLE_ViEW_REPORTS', 1);
INSERT INTO permission (id, description, permission_name, depends_on_permission_id) VALUES (9, 'View USSD Promos', 'ROLE_VIEW_USSD_PROMOS', 1);
INSERT INTO permission (id, description, permission_name, depends_on_permission_id) VALUES (10, 'Edit USSD Promos', 'ROLE_EDIT_USSD_PROMOS', 9);

INSERT INTO user_category_permission (user_category_id, permission_id) VALUES (1, 8);
INSERT INTO user_category_permission (user_category_id, permission_id) VALUES (1, 9);
INSERT INTO user_category_permission (user_category_id, permission_id) VALUES (1, 10);