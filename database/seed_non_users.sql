BEGIN;

-- Additional videos without touching users table.
INSERT INTO videos (title, description, video_url, thumbnail_url, duration_seconds, uploaded_by, created_at, is_public)
SELECT
    'Авіамоніторинг осередків займання',
    'Огляд роботи дронів та авіаційних груп під час моніторингу потенційно небезпечних ділянок.',
    'https://www.youtube.com/watch?v=example3',
    'https://img.youtube.com/vi/example3/hqdefault.jpg',
    287,
    u.id,
    NOW() - INTERVAL '4 days',
    TRUE
FROM users u
WHERE u.username = 'admin'
  AND NOT EXISTS (
      SELECT 1 FROM videos WHERE title = 'Авіамоніторинг осередків займання'
  );

INSERT INTO videos (title, description, video_url, thumbnail_url, duration_seconds, uploaded_by, created_at, is_public)
SELECT
    'Тактика локалізації степової пожежі',
    'Навчальний матеріал з координації наземних підрозділів під час локалізації вогню на відкритій території.',
    'https://www.youtube.com/watch?v=example4',
    'https://img.youtube.com/vi/example4/hqdefault.jpg',
    645,
    u.id,
    NOW() - INTERVAL '2 days',
    FALSE
FROM users u
WHERE u.username = 'admin'
  AND NOT EXISTS (
      SELECT 1 FROM videos WHERE title = 'Тактика локалізації степової пожежі'
  );

-- Demo role applications bound to existing users only.
INSERT INTO role_applications (
    user_id, requested_role_id, justification, document_path, status, created_at
)
SELECT
    u.id,
    r.id,
    'Працюю з аналітикою пожеж та хочу оперативно створювати й супроводжувати виїзди безпосередньо із системи.',
    'uploads/documents/sample-rescuer-request-pending.pdf',
    'PENDING',
    NOW() - INTERVAL '3 days'
FROM users u
JOIN roles r ON r.name = 'ROLE_RESCUER'
WHERE u.username = 'admin'
  AND NOT EXISTS (
      SELECT 1
      FROM role_applications ra
      WHERE ra.justification = 'Працюю з аналітикою пожеж та хочу оперативно створювати й супроводжувати виїзди безпосередньо із системи.'
  );

INSERT INTO role_applications (
    user_id, requested_role_id, justification, document_path, status, created_at, reviewed_at, reviewed_by, admin_comment
)
SELECT
    u.id,
    r.id,
    'Подаю повторну заявку після завершення внутрішнього навчання з координації польових бригад.',
    'uploads/documents/sample-rescuer-request-rejected.pdf',
    'REJECTED',
    NOW() - INTERVAL '12 days',
    NOW() - INTERVAL '11 days',
    admin_u.id,
    'Потрібно додати підтвердження проходження практичного тренування.'
FROM users u
JOIN roles r ON r.name = 'ROLE_RESCUER'
JOIN users admin_u ON admin_u.username = 'admin'
WHERE u.username = 'admin'
  AND NOT EXISTS (
      SELECT 1
      FROM role_applications ra
      WHERE ra.justification = 'Подаю повторну заявку після завершення внутрішнього навчання з координації польових бригад.'
  );

-- Demo incident requests using existing rescuer/admin accounts and current fire data.
INSERT INTO incident_requests (
    title, description, created_by, assigned_to, fire_data_id, status, priority, created_at, updated_at
)
SELECT
    'Перевірка осередку займання біля Києва',
    'Потрібно уточнити масштаби займання поблизу лісосмуги та оцінити ризик поширення на приватний сектор.',
    rescuer_u.id,
    NULL,
    fd.id,
    'NEW',
    'CRITICAL',
    NOW() - INTERVAL '5 hours',
    NOW() - INTERVAL '2 hours'
FROM users rescuer_u
JOIN LATERAL (
    SELECT id
    FROM fire_data
    ORDER BY acq_date DESC, acq_time DESC, id DESC
    OFFSET 0 LIMIT 1
) fd ON TRUE
WHERE rescuer_u.username = 'nazariii'
  AND NOT EXISTS (
      SELECT 1 FROM incident_requests ir WHERE ir.title = 'Перевірка осередку займання біля Києва'
  );

INSERT INTO incident_requests (
    title, description, created_by, assigned_to, fire_data_id, status, priority, created_at, updated_at, resolution_notes
)
SELECT
    'Координація виїзду до Харківської області',
    'Відкрити оперативний виїзд, перевірити під''їзні шляхи та організувати взаємодію з місцевими підрозділами.',
    rescuer_u.id,
    rescuer_u.id,
    fd.id,
    'IN_PROGRESS',
    'HIGH',
    NOW() - INTERVAL '1 day 3 hours',
    NOW() - INTERVAL '6 hours',
    'Екіпаж у дорозі, очікується оновлення обстановки після прибуття.'
FROM users rescuer_u
JOIN LATERAL (
    SELECT id
    FROM fire_data
    ORDER BY acq_date DESC, acq_time DESC, id DESC
    OFFSET 1 LIMIT 1
) fd ON TRUE
WHERE rescuer_u.username = 'nazariii'
  AND NOT EXISTS (
      SELECT 1 FROM incident_requests ir WHERE ir.title = 'Координація виїзду до Харківської області'
  );

INSERT INTO incident_requests (
    title, description, created_by, assigned_to, fire_data_id, status, priority, created_at, updated_at, closed_at, resolution_notes
)
SELECT
    'Локалізація загоряння в Одеській області',
    'Запит закрито після локалізації вогню та контрольного огляду території.',
    rescuer_u.id,
    rescuer_u.id,
    fd.id,
    'COMPLETED',
    'MEDIUM',
    NOW() - INTERVAL '4 days',
    NOW() - INTERVAL '3 days 2 hours',
    NOW() - INTERVAL '3 days',
    'Осередок ліквідовано, повторного загоряння не виявлено.'
FROM users rescuer_u
JOIN LATERAL (
    SELECT id
    FROM fire_data
    ORDER BY acq_date DESC, acq_time DESC, id DESC
    OFFSET 2 LIMIT 1
) fd ON TRUE
WHERE rescuer_u.username = 'nazariii'
  AND NOT EXISTS (
      SELECT 1 FROM incident_requests ir WHERE ir.title = 'Локалізація загоряння в Одеській області'
  );

INSERT INTO incident_requests (
    title, description, created_by, assigned_to, fire_data_id, status, priority, created_at, updated_at, closed_at, resolution_notes
)
SELECT
    'Перевірка повідомлення про дим у Полтавській області',
    'Після уточнення координат підтвердження активного займання не отримано.',
    admin_u.id,
    NULL,
    fd.id,
    'REJECTED',
    'LOW',
    NOW() - INTERVAL '6 days',
    NOW() - INTERVAL '5 days 4 hours',
    NOW() - INTERVAL '5 days',
    'Супутниковий сигнал виявився хибним спрацюванням через промислове джерело тепла.'
FROM users admin_u
JOIN LATERAL (
    SELECT id
    FROM fire_data
    ORDER BY acq_date DESC, acq_time DESC, id DESC
    OFFSET 3 LIMIT 1
) fd ON TRUE
WHERE admin_u.username = 'admin'
  AND NOT EXISTS (
      SELECT 1 FROM incident_requests ir WHERE ir.title = 'Перевірка повідомлення про дим у Полтавській області'
  );

-- Demo audit records for analytics screen.
INSERT INTO audit_logs (user_id, action, entity_type, entity_id, details, ip_address, created_at)
SELECT
    u.id,
    'USER_LOGIN',
    'User',
    u.id,
    'Адміністратор увійшов до системи',
    '127.0.0.1',
    NOW() - INTERVAL '2 days 1 hour'
FROM users u
WHERE u.username = 'admin'
  AND NOT EXISTS (
      SELECT 1 FROM audit_logs al
      WHERE al.action = 'USER_LOGIN'
        AND al.details = 'Адміністратор увійшов до системи'
  );

INSERT INTO audit_logs (user_id, action, entity_type, entity_id, details, ip_address, created_at)
SELECT
    u.id,
    'APPLICATION_REVIEWED',
    'RoleApplication',
    ra.id,
    'Опрацьовано демонстраційну заявку на роль рятувальника',
    '127.0.0.1',
    NOW() - INTERVAL '1 day 6 hours'
FROM users u
JOIN role_applications ra
  ON ra.justification = 'Подаю повторну заявку після завершення внутрішнього навчання з координації польових бригад.'
WHERE u.username = 'admin'
  AND NOT EXISTS (
      SELECT 1 FROM audit_logs al
      WHERE al.action = 'APPLICATION_REVIEWED'
        AND al.details = 'Опрацьовано демонстраційну заявку на роль рятувальника'
  );

INSERT INTO audit_logs (user_id, action, entity_type, entity_id, details, ip_address, created_at)
SELECT
    u.id,
    'REQUEST_STATUS_CHANGED',
    'IncidentRequest',
    ir.id,
    'Статус тестового інциденту оновлено під час первинного наповнення даних',
    '127.0.0.1',
    NOW() - INTERVAL '12 hours'
FROM users u
JOIN incident_requests ir
  ON ir.title = 'Координація виїзду до Харківської області'
WHERE u.username = 'admin'
  AND NOT EXISTS (
      SELECT 1 FROM audit_logs al
      WHERE al.action = 'REQUEST_STATUS_CHANGED'
        AND al.details = 'Статус тестового інциденту оновлено під час первинного наповнення даних'
  );

INSERT INTO audit_logs (user_id, action, entity_type, entity_id, details, ip_address, created_at)
SELECT
    u.id,
    'VIDEO_PUBLISHED',
    'Video',
    v.id,
    'Додано навчальне відео до бібліотеки',
    '127.0.0.1',
    NOW() - INTERVAL '4 hours'
FROM users u
JOIN videos v
  ON v.title = 'Авіамоніторинг осередків займання'
WHERE u.username = 'admin'
  AND NOT EXISTS (
      SELECT 1 FROM audit_logs al
      WHERE al.action = 'VIDEO_PUBLISHED'
        AND al.details = 'Додано навчальне відео до бібліотеки'
  );

COMMIT;
