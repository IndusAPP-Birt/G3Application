-- Carga manual de demostración para PostgreSQL. Ejecutar mediante psql.
-- Se requiere el esquema existente y únicamente la cuenta administradora de Ane.
\set ON_ERROR_STOP on
BEGIN;
SET LOCAL search_path TO pg_temp, public;
SET LOCAL TIME ZONE 'Europe/Madrid';

-- Bloquear escrituras concurrentes durante las comprobaciones y la carga.
LOCK TABLE public.users, public.machines, public.preventive_plans,
    public.preventive_plan_assignments, public.preventives, public.incidents,
    public.incident_actions IN SHARE ROW EXCLUSIVE MODE;

DO $$
BEGIN
    IF (SELECT count(*) FROM public.users) <> 1 OR NOT EXISTS (
        SELECT 1 FROM public.users
        WHERE email = 'ane.garcia@example.com' AND role = 'ROLE_ADMINISTRATOR' AND enabled
    ) THEN
        RAISE EXCEPTION 'La carga inicial requiere que Ane sea la única cuenta y esté habilitada como administradora.';
    END IF;
    IF EXISTS (SELECT 1 FROM public.machines)
        OR EXISTS (SELECT 1 FROM public.preventive_plans)
        OR EXISTS (SELECT 1 FROM public.preventive_plan_assignments)
        OR EXISTS (SELECT 1 FROM public.preventives)
        OR EXISTS (SELECT 1 FROM public.incidents)
        OR EXISTS (SELECT 1 FROM public.incident_actions) THEN
        RAISE EXCEPTION 'Existen datos de mantenimiento. Se cancela la carga inicial.';
    END IF;
END;
$$;

CREATE TEMPORARY TABLE seed_clock AS
SELECT today, today::timestamp AT TIME ZONE 'Europe/Madrid' AS cutoff,
       (today - 450)::timestamp AT TIME ZONE 'Europe/Madrid' AS registered_at
FROM (SELECT (CURRENT_TIMESTAMP AT TIME ZONE 'Europe/Madrid')::date AS today) AS clock;

-- Cada cuenta nueva tiene un hash BCrypt independiente de una clave aleatoria descartada.
-- Ane podrá asignar contraseñas individuales desde la aplicación tras la carga.
CREATE TEMPORARY TABLE seed_users (
    display_order INTEGER, user_code VARCHAR(10), name VARCHAR(100), last_name VARCHAR(100),
    email VARCHAR(254), role VARCHAR(255), initial_hash VARCHAR(60)
);
INSERT INTO seed_users VALUES
    (1, 'USR4263808', 'Ane', 'García', 'ane.garcia@example.com', 'ROLE_ADMINISTRATOR', NULL),
    (2, 'USR0001013', 'Luis Arnaldo', 'Palma Toledo', 'lpalma@ikaslea.birt.eus', 'ROLE_ADMINISTRATOR', '$2y$10$8yJYfazWpYw3EHwS94qBFebe1e4Oxr9da9MHVieWRjVRrut0bIaEi'),
    (3, 'USR7040402', 'Koldobika Gorka', 'Marzana', 'kmarzana@ikaslea.birt.eus', 'ROLE_INSPECTOR', '$2y$10$CT3YHzcAG3y9.ZAM8fTjneibYnJG2MtQMve8GiZJ47rGpFpZpHema'),
    (4, 'USR0001006', 'Leire', 'Etxeberria', 'leire.etxeberria@example.com', 'ROLE_INSPECTOR', '$2y$10$Gf54giazdccx.0veK//4te5mtGTBhXGdGVGvxmilkxcHOjLajyAVe'),
    (5, 'USR0001012', 'Jesus Angel', 'Ruiz Gonzalez', 'jesuruiz@ikaslea.birt.eus', 'ROLE_MAINTENANCE_TECHNICIAN', '$2y$10$SF1izzq3/1l9OOJSNrwZbu3nEPbToE7rInexDqPQ9gJUhfrQ026u.'),
    (6, 'USR4583081', 'Alexander', 'San Jose', 'alsanjose@ikaslea.birt.eus', 'ROLE_MAINTENANCE_TECHNICIAN', '$2y$10$XoUueFqADM8B5f7pANKJ3.p9FqKkliF6lgN9pa8GvDTbcPTtjCSU6'),
    (7, 'USR0484148', 'Unai', 'Fernández', 'unai.fernandez@example.com', 'ROLE_MAINTENANCE_TECHNICIAN', '$2y$10$GGhiiNmLZ6jaj3TNR.Bt5Ov3Jq8xf2w8lhE.KLtJBnQWVSNisLiqG'),
    (8, 'USR8103308', 'Maialen', 'Sanz', 'maialen.sanz@example.com', 'ROLE_MAINTENANCE_TECHNICIAN', '$2y$10$TvqA.kVgI7.0jL2SlyxiZ.dXfBaOULmLpeb8bNcfN9nirOQS2CBvi'),
    (9, 'USR0001007', 'Iker', 'Lasa', 'iker.lasa@example.com', 'ROLE_MAINTENANCE_TECHNICIAN', '$2y$10$Nb6Ni68yh/TejVUnxL0Vy.Qy585bX.THubWJT3C4cZK/YLaEuorZ.'),
    (10, 'USR0001008', 'Nerea', 'Aguirre', 'nerea.aguirre@example.com', 'ROLE_MAINTENANCE_TECHNICIAN', '$2y$10$cqqPG8z/GZ5vWpBOFdxKdu79AGPPG4r2E345u54BUh4IfqF78icpS'),
    (11, 'USR0001009', 'Jon', 'Urrutia', 'jon.urrutia@example.com', 'ROLE_MAINTENANCE_TECHNICIAN', '$2y$10$gSvQvCVBQij4xfGYhFSmGedh7BWY5Xf1WKtH4odNQvZ1To0GPdsFK'),
    (12, 'USR0001010', 'Ainhoa', 'Ruiz', 'ainhoa.ruiz@example.com', 'ROLE_MAINTENANCE_TECHNICIAN', '$2y$10$LIv1/MxarBmgpHKL176L/ufyFTqI8OH6Ej.Gd8n81R6GVDcoor/Wa'),
    (13, 'USR0001011', 'Mikel', 'Arrieta', 'mikel.arrieta@example.com', 'ROLE_MAINTENANCE_TECHNICIAN', '$2y$10$1iCWF3rIG8EMlZOwfT.IMugiDeN3AwJYKLFby5KhWZsIG7wNv9Fna');

INSERT INTO users (user_code, name, last_name, email, password_hash, role, enabled, created_at, updated_at)
SELECT roster.user_code, roster.name, roster.last_name, roster.email, roster.initial_hash,
       roster.role, TRUE, seed_clock.registered_at, seed_clock.registered_at
FROM seed_users roster
CROSS JOIN seed_clock
WHERE NOT EXISTS (SELECT 1 FROM public.users u WHERE u.email = roster.email)
ORDER BY roster.display_order;

-- El centro de trabajo se representa en la ubicación de cada máquina.
CREATE TEMPORARY TABLE seed_centers (
    center_no INTEGER, center_name VARCHAR(80), town VARCHAR(40)
);
INSERT INTO seed_centers VALUES
    ( 1, 'Mecanizados Izar', 'Basauri'),
    ( 2, 'Talleres Oria', 'Tolosa'),
    ( 3, 'Componentes Lur', 'Galdakao'),
    ( 4, 'Montajes Ardatz', 'Durango'),
    ( 5, 'Calderería Itsas', 'Pasaia'),
    ( 6, 'Embalajes Ibaia', 'Amorebieta-Etxano'),
    ( 7, 'Troqueles Aretz', 'Elgoibar'),
    ( 8, 'Suministros Industriales Oleta', 'Gernika-Lumo'),
    ( 9, 'Rectificados Erreka', 'Eibar'),
    (10, 'Transformados Pagoa', 'Laudio'),
    (11, 'Perfiles Mendialde', 'Abadiño'),
    (12, 'Materiales Orbela', 'Vitoria-Gasteiz'),
    (13, 'Talleres Izei', 'Bergara'),
    (14, 'Ensamblajes Ola', 'Arrasate'),
    (15, 'Transmisiones Ulia', 'Donostia'),
    (16, 'Fundición Baso', 'Legutio'),
    (17, 'Sistemas Olea', 'Beasain'),
    (18, 'Equipos Lantegi', 'Zamudio'),
    (19, 'Útiles Ametz', 'Markina-Xemein'),
    (20, 'Acabados Lizar', 'Oiartzun'),
    (21, 'Metálicas Gorbeia', 'Agurain'),
    (22, 'Montajes Zubi', 'Irun'),
    (23, 'Recambios Astepe', 'Igorre'),
    (24, 'Estructuras Egur', 'Azpeitia'),
    (25, 'Mecanizados Ugarte', 'Trapagaran');

CREATE TEMPORARY TABLE seed_equipment (
    family_no INTEGER, variant_no INTEGER, machine_name VARCHAR(80), manufacturer VARCHAR(60),
    model VARCHAR(60), area VARCHAR(40), finding VARCHAR(200), repair VARCHAR(200)
);
INSERT INTO seed_equipment VALUES
    (1, 0, 'Torno CNC', 'Mazak', 'Quick Turn 250', 'Mecanizado',
     'El enclavamiento del resguardo falla de forma intermitente.', 'Se ajustó el enclavamiento y se verificó la parada al abrir el resguardo.'),
    (1, 1, 'Centro de mecanizado', 'Haas', 'VF-2', 'Mecanizado',
     'Se detecta un caudal insuficiente en el circuito de refrigerante.', 'Se limpió el filtro del circuito y se comprobó el caudal en carga.'),
    (1, 2, 'Sierra de cinta', 'Danobat', 'CP-320', 'Corte',
     'La guía de la cinta presenta holgura y desvía el corte.', 'Se ajustó la guía y se verificó la perpendicularidad con un corte de prueba.'),
    (2, 0, 'Compresor de tornillo', 'Atlas Copco', 'GA 15', 'Sala de compresores',
     'Se aprecia una fuga en la conexión de salida de aire.', 'Se sustituyó la junta y se verificó la estanqueidad a presión de servicio.'),
    (2, 1, 'Compresor de tornillo', 'Kaeser', 'SM 12', 'Sala de compresores',
     'El purgador automático no descarga el condensado.', 'Se limpió el purgador y se verificó el ciclo de descarga.'),
    (2, 2, 'Secador frigorífico', 'Ingersoll Rand', 'D42IN', 'Sala de compresores',
     'El secador entrega aire con humedad por encima del valor habitual.', 'Se limpió el condensador y se comprobó el punto de rocío.'),
    (3, 0, 'Carretilla eléctrica', 'Toyota', 'Traigo 48', 'Expedición',
     'El avisador acústico de marcha atrás funciona de forma intermitente.', 'Se reparó la conexión del avisador y se comprobó su funcionamiento.'),
    (3, 1, 'Apilador eléctrico', 'Linde', 'L16', 'Almacén',
     'El descenso de las horquillas es irregular en el tramo final.', 'Se revisó la válvula de descenso y se comprobó el movimiento con carga.'),
    (3, 2, 'Transpaleta eléctrica', 'Jungheinrich', 'ERE 225', 'Recepción',
     'El pulsador de marcha del timón se queda retenido.', 'Se sustituyó el pulsador y se comprobó su retorno y parada.'),
    (4, 0, 'Extractor localizado', 'Nederman', 'FilterBox 10A', 'Soldadura',
     'La aspiración es insuficiente en el puesto de soldadura.', 'Se sustituyó el filtro saturado y se midió el caudal de aspiración.'),
    (4, 1, 'Colector de polvo', 'Donaldson', 'DFPRO 4', 'Acabados',
     'El diferencial de presión del filtro supera el valor de referencia.', 'Se revisó la limpieza por pulsos y se sustituyó el cartucho dañado.'),
    (4, 2, 'Ventilador de extracción', 'Soler & Palau', 'CHGT', 'Ventilación',
     'El ventilador presenta vibración anómala al alcanzar el régimen nominal.', 'Se limpiaron los álabes y se reapretaron las fijaciones del ventilador.'),
    (5, 0, 'Puente grúa', 'GH Cranes', 'GHB 3.2 t', 'Nave principal',
     'El final de carrera superior no actúa en el punto previsto.', 'Se ajustó el final de carrera y se verificó la parada en varias maniobras.'),
    (5, 1, 'Polipasto eléctrico', 'Demag', 'DC-Pro 5', 'Montaje',
     'El pestillo de seguridad del gancho no recupera su posición.', 'Se sustituyó el muelle del pestillo y se comprobó el cierre del gancho.'),
    (5, 2, 'Grúa pluma', 'Konecranes', 'CXT 2 t', 'Manipulación',
     'El mando de traslación presenta un contacto intermitente.', 'Se sustituyó el contacto del mando y se verificaron ambos sentidos de marcha.');

CREATE TEMPORARY TABLE seed_assets AS
SELECT (center.center_no - 1) * 5 + equipment.family_no AS asset_no,
       CASE WHEN center.center_no = 1 AND equipment.family_no = 1 THEN 'MAQ-4337'
            ELSE 'IND-' || LPAD(CAST(center.center_no AS VARCHAR), 2, '0') || '-' || equipment.family_no END AS asset_code,
       equipment.machine_name || ' ' || equipment.family_no AS machine_name,
       equipment.manufacturer, equipment.model,
       'C' || LPAD(CAST(center.center_no AS VARCHAR), 2, '0') || ' · ' || center.center_name
           || ' · ' || center.town || ' · ' || equipment.area AS location,
       equipment.finding, equipment.repair
FROM seed_centers center
JOIN seed_equipment equipment ON equipment.variant_no = MOD(center.center_no + equipment.family_no + 1, 3);

INSERT INTO machines (asset_code, name, manufacturer, model, serial_number, location, commissioned_at,
                      status, created_at, updated_at)
SELECT asset.asset_code, asset.machine_name, asset.manufacturer, asset.model,
       CASE WHEN asset.asset_no = 1 THEN 'SN-MAQ-0001'
            ELSE 'SN-IND-' || LPAD(CAST(asset.asset_no AS VARCHAR), 5, '0') END, asset.location,
       CAST((seed_clock.today + (-520 - MOD(asset.asset_no * 53, 900))::integer) AS DATE),
       'ACTIVE', seed_clock.registered_at, seed_clock.registered_at
FROM seed_assets asset
CROSS JOIN seed_clock
ORDER BY asset.asset_no;

-- Cada grupo ocupa todos los días de su ciclo. La revisión de carretillas añade una ejecución en días alternos.
CREATE TEMPORARY TABLE seed_plans (
    plan_no INTEGER, plan_code VARCHAR(10), plan_name VARCHAR(150), description VARCHAR(1000),
    work_report VARCHAR(400), interval_days INTEGER, notice_days INTEGER
);
INSERT INTO seed_plans VALUES
    (1, 'PLN9252706', 'Revisión de seguridad operativa',
     'Comprobar resguardos, mandos de parada, señalización y estado general del activo.',
     'Se comprobaron los resguardos, las paradas de emergencia y la señalización. Se hizo una prueba funcional.',
     28, 4),
    (2, 'PLN0004102', 'Lubricación y revisión de órganos móviles',
     'Revisar niveles, puntos de engrase y holguras de los elementos móviles.',
     'Se revisaron niveles y holguras. Se lubricaron los puntos indicados y se comprobó el movimiento en vacío.',
     28, 6),
    (3, 'PLN0004103', 'Revisión de circuitos de aire y fluido',
     'Comprobar mangueras, uniones, estanqueidad y presión de servicio.',
     'Se inspeccionaron mangueras y conexiones. Se registró la presión y se verificó la estanqueidad del circuito.',
     28, 5),
    (4, 'PLN0004104', 'Inspección de mandos y conexiones eléctricas',
     'Revisar cuadro, conexiones accesibles, protecciones y funcionamiento de los mandos.',
     'Se revisaron conexiones, protecciones y mandos. Se comprobó el arranque y la parada en condiciones de servicio.',
     56, 7),
    (5, 'PLN0004105', 'Inspección de fijaciones y vibraciones',
     'Verificar anclajes, tornillería y vibraciones de los equipos durante una prueba de servicio.',
     'Se comprobaron anclajes y fijaciones. Se registraron las vibraciones durante la prueba de servicio.',
     84, 10),
    (6, 'PLN0004106', 'Revisión de equipos móviles de almacén',
     'Revisar ruedas, horquillas, frenos, avisadores y estado de la batería.',
     'Se revisaron ruedas, frenos, horquillas y avisadores. Se comprobó el nivel de carga de la batería.',
     28, 3);

INSERT INTO preventive_plans (preventive_plan_code, name, description, active, created_at, updated_at)
SELECT plan.plan_code, plan.plan_name, plan.description, TRUE, seed_clock.registered_at, seed_clock.registered_at
FROM seed_plans plan
CROSS JOIN seed_clock
ORDER BY plan.plan_no;

CREATE TEMPORARY TABLE seed_schedule AS
SELECT plan.plan_no * 100 + phase.X AS schedule_no, plan.plan_code, plan.interval_days, plan.notice_days,
       plan.work_report,
       CASE plan.plan_no
           WHEN 1 THEN MOD(phase.X, 25) * 5 + CASE WHEN phase.X < 25 THEN 1 ELSE 3 END
           WHEN 2 THEN MOD(phase.X, 25) * 5 + CASE WHEN phase.X < 25 THEN 1 ELSE 5 END
           WHEN 3 THEN MOD(phase.X, 25) * 5 + CASE WHEN phase.X < 25 THEN 2 ELSE 3 END
           WHEN 4 THEN 1 + phase.X
           WHEN 5 THEN 42 + phase.X
           WHEN 6 THEN phase.X * 5 + 3
       END AS asset_no,
       CAST((seed_clock.today + (CASE WHEN plan.plan_no = 6 THEN phase.X * 2 ELSE phase.X END)::integer) AS DATE)
           AS next_eligible_date
FROM seed_plans plan
CROSS JOIN seed_clock
CROSS JOIN generate_series(0, 83) AS phase(x)
WHERE phase.X < CASE WHEN plan.plan_no = 6 THEN 14 ELSE plan.interval_days END;

INSERT INTO preventive_plan_assignments (preventive_plan_assignment_code, preventive_plan_id, machine_id,
                                         interval_days, notice_days, next_due_date, active, created_at, updated_at)
SELECT 'PPA' || LPAD(CAST(schedule.schedule_no AS VARCHAR), 7, '0'), plan.id, machine.id,
       schedule.interval_days, schedule.notice_days,
       (schedule.next_eligible_date + (schedule.notice_days)::integer), TRUE,
       seed_clock.registered_at,
       CAST(CAST((schedule.next_eligible_date + (-schedule.interval_days)::integer) AS VARCHAR)
           || ' 06:00:00 Europe/Madrid' AS TIMESTAMP WITH TIME ZONE)
FROM seed_schedule schedule
JOIN seed_assets asset ON asset.asset_no = schedule.asset_no
JOIN machines machine ON machine.asset_code = asset.asset_code
JOIN preventive_plans plan ON plan.preventive_plan_code = schedule.plan_code
CROSS JOIN seed_clock
ORDER BY schedule.schedule_no;

-- Historial de 400 días. Cada fila pertenece a un ciclo anterior al próximo vencimiento de su asignación.
CREATE TEMPORARY TABLE seed_preventive_history AS
WITH cycles AS (
    SELECT schedule.*, cycle.X AS cycle_no, seed_clock.today, seed_clock.cutoff,
           schedule.schedule_no * 100 + cycle.X AS history_no,
           (schedule.next_eligible_date + (-schedule.interval_days * cycle.X)::integer) AS generated_on,
           MOD(schedule.schedule_no * 37 + cycle.X * 61 + schedule.schedule_no * cycle.X * 17, 100) AS variation
    FROM seed_schedule schedule
    CROSS JOIN seed_clock
    CROSS JOIN generate_series(1, 15) AS cycle(x)
), calendar AS (
    SELECT cycles.*,
           (generated_on + (notice_days)::integer) AS due_date,
           (generated_on + (MOD(variation, 3))::integer) AS assigned_on
    FROM cycles
    WHERE generated_on >= (today + (-400)::integer)
), progress AS (
    SELECT calendar.*, (assigned_on + (1 + MOD(variation, 2))::integer) AS started_on
    FROM calendar
), completion AS (
    SELECT progress.*,
           GREATEST(started_on, (due_date + (CASE WHEN variation < 11 THEN 1 + MOD(variation, 5)
                    ELSE -MOD(variation, notice_days - 1) END)::integer)) AS completed_on
    FROM progress
)
SELECT history_no, schedule_no, cycle_no, asset_no, work_report, variation, due_date,
       CAST(CAST(generated_on AS VARCHAR) || ' 06:00:00 Europe/Madrid' AS TIMESTAMP WITH TIME ZONE) AS created_at,
       CASE WHEN assigned_on < today
            THEN CAST(CAST(assigned_on AS VARCHAR) || ' 08:00:00 Europe/Madrid' AS TIMESTAMP WITH TIME ZONE)
       END AS assigned_at,
       CASE WHEN started_on < today
            THEN CAST(CAST(started_on AS VARCHAR) || ' 09:00:00 Europe/Madrid' AS TIMESTAMP WITH TIME ZONE)
       END AS started_at,
       CASE WHEN completed_on < today
                 AND (variation NOT IN (89, 97) OR due_date < (today + (-60)::integer))
            THEN CAST(CAST(completed_on AS VARCHAR) || ' 16:00:00 Europe/Madrid' AS TIMESTAMP WITH TIME ZONE)
       END AS completed_at
FROM completion;

CREATE TEMPORARY TABLE seed_workers AS
SELECT u.id, u.role,
       ROW_NUMBER() OVER (PARTITION BY u.role ORDER BY roster.display_order) - 1 AS worker_no,
       COUNT(*) OVER (PARTITION BY u.role) AS worker_count
FROM seed_users roster
JOIN users u ON u.email = roster.email
WHERE u.enabled;

INSERT INTO preventives (preventive_code, preventive_plan_assignment_id, plan_name, plan_description, due_date,
                         assigned_by_administrator_id, assigned_inspector_id, status, work_performed,
                         assigned_at, started_at, completed_at, created_at, updated_at)
SELECT 'PRV' || LPAD(CAST(history.history_no AS VARCHAR), 7, '0'), assignment.id, plan.name, plan.description, history.due_date,
       CASE WHEN history.assigned_at IS NOT NULL THEN administrator.id END,
       CASE WHEN history.assigned_at IS NOT NULL THEN inspector.id END,
       CASE WHEN history.completed_at IS NOT NULL THEN 'COMPLETED'
            WHEN history.started_at IS NOT NULL THEN 'IN_PROGRESS'
            WHEN history.assigned_at IS NOT NULL THEN 'ASSIGNED'
            ELSE 'PENDING' END,
       CASE WHEN history.completed_at IS NOT NULL THEN history.work_report
            WHEN history.started_at IS NOT NULL AND MOD(history.variation, 3) = 0
            THEN 'Inspección inicial realizada. Pendiente completar las comprobaciones del plan.' END,
       history.assigned_at, history.started_at, history.completed_at, history.created_at,
       COALESCE(history.completed_at, history.started_at, history.assigned_at, history.created_at)
FROM seed_preventive_history history
JOIN preventive_plan_assignments assignment
    ON assignment.preventive_plan_assignment_code = 'PPA' || LPAD(CAST(history.schedule_no AS VARCHAR), 7, '0')
JOIN preventive_plans plan ON plan.id = assignment.preventive_plan_id
JOIN seed_workers administrator ON administrator.role = 'ROLE_ADMINISTRATOR'
    AND administrator.worker_no = MOD(history.asset_no + history.cycle_no, administrator.worker_count)
JOIN seed_workers inspector ON inspector.role = 'ROLE_INSPECTOR'
    AND inspector.worker_no = MOD(history.asset_no + history.cycle_no, inspector.worker_count)
ORDER BY history.created_at, history.history_no;

-- Los hallazgos se comunican durante la ejecución. Se reservan casos recientes en cada fase para las pruebas.
CREATE TEMPORARY TABLE seed_incident_history AS
WITH candidates AS (
    SELECT history.history_no, history.schedule_no, history.cycle_no, history.variation, asset.finding, asset.repair,
           preventive.id AS preventive_id, preventive.assigned_inspector_id AS inspector_id, technician.id AS technician_id,
           technician.worker_no, (history.started_at + (1) * INTERVAL '1 hour') AS reported_at, seed_clock.cutoff,
           ROW_NUMBER() OVER (PARTITION BY technician.id ORDER BY history.started_at DESC, history.history_no) AS recent_rank
    FROM seed_preventive_history history
    JOIN seed_assets asset ON asset.asset_no = history.asset_no
    JOIN preventives preventive ON preventive.preventive_code = 'PRV' || LPAD(CAST(history.history_no AS VARCHAR), 7, '0')
    JOIN seed_workers technician ON technician.role = 'ROLE_MAINTENANCE_TECHNICIAN'
        AND technician.worker_no = MOD(history.asset_no + history.cycle_no * 3, technician.worker_count)
    CROSS JOIN seed_clock
    WHERE history.started_at IS NOT NULL
), queued AS (
    SELECT candidates.*,
           CASE WHEN reported_at >= (cutoff + (-14) * INTERVAL '1 day') THEN
               CASE WHEN recent_rank = 1 THEN 'ASSIGNED'
                    WHEN recent_rank = 2 THEN 'IN_PROGRESS'
                    WHEN recent_rank = 3 AND worker_no < 3 THEN 'OPEN'
                    WHEN recent_rank = 4 THEN 'RESOLVED'
                    WHEN recent_rank = 3 AND worker_no = 5
                         AND reported_at < (cutoff + (-30) * INTERVAL '1 hour') THEN 'REJECTED' END
           END AS queue_stage
    FROM candidates
), findings AS (
    SELECT queued.*,
           CASE WHEN queue_stage = 'OPEN' THEN 'MEDIUM'
                WHEN queue_stage = 'IN_PROGRESS' AND worker_no = 1 THEN 'CRITICAL'
                WHEN queue_stage = 'REJECTED' THEN 'HIGH'
                WHEN variation < 4 THEN 'CRITICAL'
                WHEN variation < 24 THEN 'HIGH'
                WHEN variation < 67 THEN 'MEDIUM'
                ELSE 'LOW' END AS severity
    FROM queued
    WHERE queue_stage IS NOT NULL
       OR MOD(schedule_no * 11 + cycle_no * 17 + schedule_no * cycle_no * 3, 100) < 23
), dispatch AS (
    SELECT findings.*,
           CASE WHEN queue_stage = 'OPEN' THEN (cutoff + (9) * INTERVAL '1 hour')
                WHEN queue_stage IS NOT NULL THEN (reported_at + (2) * INTERVAL '1 hour')
                WHEN severity = 'CRITICAL' THEN (reported_at + (1) * INTERVAL '1 hour')
                ELSE (reported_at + (3 + MOD(variation * 7, 42)) * INTERVAL '1 hour') END AS assigned_at
    FROM findings
), repair_schedule AS (
    SELECT dispatch.*,
           CASE WHEN queue_stage = 'ASSIGNED' THEN (cutoff + (10) * INTERVAL '1 hour')
                WHEN queue_stage IS NOT NULL THEN (assigned_at + (6) * INTERVAL '1 hour')
                WHEN severity = 'CRITICAL' THEN (assigned_at + (2) * INTERVAL '1 hour')
                ELSE (assigned_at + (8 + MOD(variation * 13, 36)) * INTERVAL '1 hour') END AS started_at
    FROM dispatch
), resolution AS (
    SELECT repair_schedule.*,
           (started_at + (2) * INTERVAL '1 hour') AS diagnosis_at,
           CASE WHEN queue_stage = 'IN_PROGRESS' THEN (cutoff + (5) * INTERVAL '1 hour')
                WHEN queue_stage = 'RESOLVED' THEN (started_at + (3) * INTERVAL '1 hour')
                WHEN queue_stage = 'REJECTED' THEN (started_at + (7) * INTERVAL '1 hour')
                ELSE (started_at + (9 + MOD(variation * 7, 44)) * INTERVAL '1 hour') END AS first_repair_at
    FROM repair_schedule
), review AS (
    SELECT resolution.*, (first_repair_at + (2) * INTERVAL '1 hour') AS first_resolution_at,
           CASE WHEN queue_stage = 'REJECTED' THEN (first_repair_at + (8) * INTERVAL '1 hour')
                WHEN queue_stage IS NULL AND MOD(variation, 11) = 0
                THEN (first_repair_at + (20) * INTERVAL '1 hour') END AS rejected_at
    FROM resolution
), follow_up AS (
    SELECT review.*,
           CASE WHEN rejected_at IS NOT NULL
                THEN 'La comprobación final reprodujo el fallo. Se solicita una segunda intervención.' END AS rejected_reason,
           CASE WHEN queue_stage = 'REJECTED' THEN (cutoff + (12) * INTERVAL '1 hour')
                ELSE (rejected_at + (28 + MOD(variation * 3, 40)) * INTERVAL '1 hour') END AS second_repair_at
    FROM review
), closure AS (
    SELECT follow_up.*, COALESCE((second_repair_at + (3) * INTERVAL '1 hour'), first_resolution_at) AS final_resolution_at
    FROM follow_up
)
SELECT closure.*,
       CASE WHEN queue_stage = 'RESOLVED' THEN (cutoff + (9) * INTERVAL '1 hour')
            ELSE (final_resolution_at + (18 + MOD(variation * 5, 50)) * INTERVAL '1 hour') END AS closed_at
FROM closure;

INSERT INTO incidents (incident_code, preventive_id, description, severity, status, reported_by_inspector_id,
                       responsible_inspector_id, assigned_technician_id, assigned_at, started_at, resolved_at,
                       resolution_rejected_reason, resolution_rejected_at, closed_at, created_at, updated_at)
SELECT 'INC' || LPAD(CAST(history_no AS VARCHAR), 7, '0'), preventive_id, finding, severity,
       CASE WHEN closed_at < cutoff THEN 'CLOSED'
            WHEN final_resolution_at < cutoff THEN 'RESOLVED'
            WHEN rejected_at < cutoff THEN 'IN_PROGRESS'
            WHEN first_resolution_at < cutoff THEN 'RESOLVED'
            WHEN started_at < cutoff THEN 'IN_PROGRESS'
            WHEN assigned_at < cutoff THEN 'ASSIGNED'
            ELSE 'OPEN' END,
       inspector_id,
       -- Este caso se transfiere a Koldobika para comprobar el rechazo con su cuenta.
       CASE WHEN queue_stage = 'RESOLVED' AND worker_no = 0
            THEN (SELECT id FROM users WHERE user_code = 'USR7040402')
            ELSE inspector_id END,
       CASE WHEN assigned_at < cutoff THEN technician_id END,
       CASE WHEN assigned_at < cutoff THEN assigned_at END,
       CASE WHEN started_at < cutoff THEN started_at END,
       CASE WHEN final_resolution_at < cutoff THEN final_resolution_at
            WHEN first_resolution_at < cutoff AND (rejected_at IS NULL OR rejected_at >= cutoff) THEN first_resolution_at END,
       CASE WHEN rejected_at < cutoff AND final_resolution_at >= cutoff THEN rejected_reason END,
       CASE WHEN rejected_at < cutoff AND final_resolution_at >= cutoff THEN rejected_at END,
       CASE WHEN closed_at < cutoff THEN closed_at END,
       reported_at,
       CASE WHEN closed_at < cutoff THEN closed_at
            WHEN final_resolution_at < cutoff THEN final_resolution_at
            WHEN rejected_at < cutoff THEN rejected_at
            WHEN first_resolution_at < cutoff THEN first_resolution_at
            WHEN started_at < cutoff THEN started_at
            WHEN assigned_at < cutoff THEN assigned_at
            ELSE reported_at END
FROM seed_incident_history history
ORDER BY history.reported_at, history.history_no;

INSERT INTO incident_actions (
    incident_action_code, incident_id, action_type, work_performed, recorded_by_id, created_at
)
SELECT 'ACT' || LPAD(CAST(history.history_no * 10 + action.action_no AS VARCHAR), 7, '0'),
       incident.id,
       'WORK_PERFORMED',
       CASE action.action_no
           WHEN 1 THEN 'Se reprodujo el fallo y se identificó el componente afectado. Se preparó la intervención.'
           WHEN 2 THEN history.repair
           WHEN 3 THEN 'Se repitió la intervención tras el rechazo y se verificó el equipo en tres ciclos de trabajo.'
       END,
       history.technician_id,
       CASE action.action_no WHEN 1 THEN history.diagnosis_at
                             WHEN 2 THEN history.first_repair_at
                             WHEN 3 THEN history.second_repair_at END
FROM seed_incident_history history
JOIN incidents incident ON incident.incident_code = 'INC' || LPAD(CAST(history.history_no AS VARCHAR), 7, '0')
CROSS JOIN generate_series(1, 3) AS action(action_no)
WHERE CASE action.action_no WHEN 1 THEN history.diagnosis_at
                            WHEN 2 THEN history.first_repair_at
                            WHEN 3 THEN history.second_repair_at END < history.cutoff
ORDER BY history.history_no, action.action_no;

INSERT INTO incident_actions (
    incident_action_code, incident_id, action_type, work_performed, recorded_by_id, created_at
)
SELECT 'REJ' || LPAD(CAST(history.history_no AS VARCHAR), 7, '0'),
       incident.id,
       'RESOLUTION_REJECTED',
       history.rejected_reason,
       incident.responsible_inspector_id,
       history.rejected_at
FROM seed_incident_history history
JOIN incidents incident ON incident.incident_code = 'INC' || LPAD(CAST(history.history_no AS VARCHAR), 7, '0')
WHERE history.rejected_at < history.cutoff
ORDER BY history.history_no;

DROP TABLE seed_incident_history;
DROP TABLE seed_workers;
DROP TABLE seed_preventive_history;
DROP TABLE seed_schedule;
DROP TABLE seed_plans;
DROP TABLE seed_assets;
DROP TABLE seed_equipment;
DROP TABLE seed_centers;
DROP TABLE seed_users;
DROP TABLE seed_clock;

COMMIT;
