
ALTER TABLE service_claim
ADD COLUMN plan_id BIGINT,
ADD COLUMN date_of_fault DATE;

ALTER TABLE service_claim
ADD CONSTRAINT fk_claim_plan
FOREIGN KEY (company_id, plan_id)
REFERENCES service_plan(company_id, plan_id);

ALTER TABLE service_claim
ADD CONSTRAINT chk_claim_plan_fault_date
CHECK (
    (plan_id IS NULL AND date_of_fault IS NULL)
    OR
    (plan_id IS NOT NULL AND date_of_fault IS NOT NULL)
);
