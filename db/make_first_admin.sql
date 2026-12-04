-- Makes ONE verified account the first system admin. Edit the email, then run.
-- Does nothing if an active system admin already exists.
SET @email = 'you@example.com';

INSERT INTO role_assignments (user_id, role, scope_type, scope_id)
SELECT u.id, 'system_admin', 'platform', NULL
FROM users u
WHERE u.email = @email AND u.active AND u.email_verified_at IS NOT NULL
  AND NOT EXISTS (
      SELECT * FROM (
          SELECT ra.id FROM role_assignments ra JOIN users x ON x.id = ra.user_id
          WHERE ra.role = 'system_admin' AND ra.revoked_at IS NULL AND x.active
      ) AS existing
  );

SELECT u.email, ra.role FROM role_assignments ra JOIN users u ON u.id = ra.user_id
WHERE ra.role = 'system_admin' AND ra.revoked_at IS NULL;
