INSERT INTO auth.roles (name)
VALUES
    ('ADMIN'),
    ('DESIGNER'),
    ('VIEWER')
ON CONFLICT (name) DO NOTHING;