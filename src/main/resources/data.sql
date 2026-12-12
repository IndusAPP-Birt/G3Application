INSERT INTO users (user_code, name, last_name, email, password_hash, role, enabled, created_at, updated_at)
VALUES
    ('USR4263808', 'Ane', 'García', 'ane.garcia@example.com', '$2a$10$r2Ns2KtAA9IfDmuMkXT4fuE4BLUHAhJVjhC2xju4gxH3sKMDdu6yK', 'ROLE_ADMINISTRATOR', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('USR4583081', 'Alexander', 'San Jose', 'alsanjose@ikaslea.birt.eus', '$2a$10$r2Ns2KtAA9IfDmuMkXT4fuE4BLUHAhJVjhC2xju4gxH3sKMDdu6yK', 'ROLE_INSPECTOR', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('USR7040402', 'Koldobika Gorka', 'Marzana', 'kmarzana@ikaslea.birt.eus', '$2a$10$r2Ns2KtAA9IfDmuMkXT4fuE4BLUHAhJVjhC2xju4gxH3sKMDdu6yK', 'ROLE_INSPECTOR', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('USR0484148', 'Unai', 'Fernández', 'unai.fernandez@example.com', '$2a$10$r2Ns2KtAA9IfDmuMkXT4fuE4BLUHAhJVjhC2xju4gxH3sKMDdu6yK', 'ROLE_MAINTENANCE_TECHNICIAN', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('USR8103308', 'Maialen', 'Sanz', 'maialen.sanz@example.com', '$2a$10$r2Ns2KtAA9IfDmuMkXT4fuE4BLUHAhJVjhC2xju4gxH3sKMDdu6yK', 'ROLE_MAINTENANCE_TECHNICIAN', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO machines (
    asset_code, name, manufacturer, model, serial_number, location, commissioned_at, status, created_at, updated_at
)
VALUES
    ('MAQ-4337', 'Torno CNC 1', 'Fagor Automation', 'Modelo-001', 'SN-MAQ-0001', 'Planta 1 - Nave 1',
     DATE '2024-12-02', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO preventive_plans (preventive_plan_code, name, description, active, created_at, updated_at)
VALUES
    ('PLN9252706', 'Revisión de seguridad operativa', 'Comprobar resguardos, mandos de parada, señalización y estado general del activo.', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
