ALTER TABLE service_plan
ADD COLUMN plan_type VARCHAR(20);

ALTER TABLE service_plan
ADD CONSTRAINT chk_service_plan_type
CHECK (
    plan_type IS NULL
    OR plan_type IN ('EW', 'ADLD', 'COMBO')
);