INSERT INTO role (role_id, role_name)
SELECT '1', 'STUDENT'
    WHERE NOT EXISTS (SELECT 1 FROM role WHERE role_name = 'STUDENT');

INSERT INTO role (role_id, role_name)
SELECT '2', 'ADMIN'
    WHERE NOT EXISTS (SELECT 1 FROM role WHERE role_name = 'ADMIN');

INSERT INTO role (role_id, role_name)
SELECT '3', 'PARENT'
    WHERE NOT EXISTS (SELECT 1 FROM role WHERE role_name = 'PARENT');
