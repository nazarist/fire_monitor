-- ===== Initial Roles =====
INSERT INTO roles (name, description) VALUES
    ('ROLE_USER', 'Зареєстрований користувач')
ON CONFLICT (name) DO NOTHING;

INSERT INTO roles (name, description) VALUES
    ('ROLE_RESCUER', 'Рятувальник')
ON CONFLICT (name) DO NOTHING;

INSERT INTO roles (name, description) VALUES
    ('ROLE_ADMIN', 'Адміністратор')
ON CONFLICT (name) DO NOTHING;

-- ===== Admin User (password: admin123) =====
-- BCrypt hash for 'admin123'
INSERT INTO users (username, password_hash, email, full_name, created_at, is_active)
SELECT 'admin', '$2a$10$N9qo8uLOickgx2ZMRZoMy.MqrqQAj.t1VV/6j/4kYMJo7qJhANKZ2', 'admin@firemonitor.ua', 'Системний адміністратор', NOW(), true
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

-- Assign ADMIN role to admin user
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.username = 'admin' AND r.name = 'ROLE_ADMIN'
AND NOT EXISTS (
    SELECT 1 FROM user_roles ur
    WHERE ur.user_id = u.id AND ur.role_id = r.id
);

-- Also assign USER role to admin
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.username = 'admin' AND r.name = 'ROLE_USER'
AND NOT EXISTS (
    SELECT 1 FROM user_roles ur
    WHERE ur.user_id = u.id AND ur.role_id = r.id
);

-- ===== Sample Videos =====
INSERT INTO videos (title, description, video_url, is_public, created_at)
SELECT 'Робота рятувальників ДСНС', 'Відео про повсякденну роботу рятувальників Державної служби з надзвичайних ситуацій України', 'https://www.youtube.com/watch?v=example1', true, NOW()
WHERE NOT EXISTS (SELECT 1 FROM videos WHERE title = 'Робота рятувальників ДСНС');

INSERT INTO videos (title, description, video_url, is_public, created_at)
SELECT 'Гасіння лісової пожежі', 'Відео рятувальної операції з гасіння лісової пожежі', 'https://www.youtube.com/watch?v=example2', true, NOW()
WHERE NOT EXISTS (SELECT 1 FROM videos WHERE title = 'Гасіння лісової пожежі');
