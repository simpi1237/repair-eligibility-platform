
CREATE TABLE claim_sequence_counter (
    company_id BIGINT NOT NULL,
    branch_id BIGINT NOT NULL,
    financial_year VARCHAR(20) NOT NULL,
    last_sequence BIGINT NOT NULL DEFAULT 0,

    CONSTRAINT pk_claim_sequence_counter
        PRIMARY KEY (company_id, branch_id, financial_year),

    CONSTRAINT fk_counter_branch
        FOREIGN KEY (company_id, branch_id)
        REFERENCES branch(company_id, branch_id),

    CONSTRAINT chk_counter_sequence
        CHECK (last_sequence >= 0)
);
