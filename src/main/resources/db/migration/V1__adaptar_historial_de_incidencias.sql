ALTER TABLE public.incident_actions
    RENAME COLUMN performed_by_technician_id TO recorded_by_id;

ALTER TABLE public.incident_actions
    ADD COLUMN action_type varchar(255);

UPDATE public.incident_actions
SET action_type = CASE left(incident_action_code, 3)
    WHEN 'ACT' THEN 'WORK_PERFORMED'
    WHEN 'REJ' THEN 'RESOLUTION_REJECTED'
END;

ALTER TABLE public.incident_actions
    ALTER COLUMN action_type SET NOT NULL,
    ADD CONSTRAINT incident_actions_action_type_check
        CHECK (action_type IN ('WORK_PERFORMED', 'RESOLUTION_REJECTED'));