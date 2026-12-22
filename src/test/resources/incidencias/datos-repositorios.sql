INSERT INTO users (id, user_code, name, email, password_hash, role, enabled, created_at, updated_at)
VALUES (101, 'USR0000101', 'Ane', 'ane@example.com', 'hash-de-prueba', 'ROLE_INSPECTOR', TRUE,
        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       (102, 'USR0000102', 'Leire', 'leire@example.com', 'hash-de-prueba', 'ROLE_INSPECTOR', TRUE,
        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       (201, 'USR0000201', 'Iker', 'iker@example.com', 'hash-de-prueba', 'ROLE_MAINTENANCE_TECHNICIAN', TRUE,
        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       (202, 'USR0000202', 'Unai', 'unai@example.com', 'hash-de-prueba', 'ROLE_MAINTENANCE_TECHNICIAN', TRUE,
        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO machines (id, asset_code, name, commissioned_at, status, created_at, updated_at)
VALUES (101, 'MAQ-BOMBA-01', 'Bomba', DATE '2020-01-01', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO preventive_plans (id, preventive_plan_code, name, active, created_at, updated_at)
VALUES (101, 'PLN0000101', 'Revisión de la bomba', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO preventive_plan_assignments (id, preventive_plan_assignment_code, preventive_plan_id, machine_id,
                                         interval_days, notice_days, next_due_date, active, created_at, updated_at)
VALUES (101, 'PPA0000101', 101, 101, 30, 5, DATE '2026-03-01', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO preventives (id, preventive_code, preventive_plan_assignment_id, plan_name, due_date, status,
                         created_at, updated_at)
VALUES (101, 'PRV0000101', 101, 'Revisión de la bomba', DATE '2026-01-01', 'PENDING',
        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       (102, 'PRV0000102', 101, 'Revisión de la bomba', DATE '2026-01-31', 'PENDING',
        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
