INSERT INTO roles(code) VALUES
  ('SUPER_ADMIN'),('SCHEDULER'),('FACULTY'),('HOD'),('STUDENT');

INSERT INTO users(email, password_hash, full_name)
VALUES ('${admin.email}', '${admin.password.hash}', 'Super Admin');

INSERT INTO user_roles(user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE u.email = '${admin.email}' AND r.code = 'SUPER_ADMIN';
