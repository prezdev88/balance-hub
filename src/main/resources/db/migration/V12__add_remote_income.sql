CREATE TABLE remote_income_payments (
    id VARCHAR(64) PRIMARY KEY,
    user_id VARCHAR(64) NOT NULL REFERENCES auth_users(id) ON DELETE CASCADE,
    receipt_number VARCHAR(100) NOT NULL CHECK (receipt_number ~ '^[0-9]+$'),
    payment_date DATE NOT NULL,
    amount_usd NUMERIC(20, 4) NOT NULL CHECK (amount_usd > 0),
    exchange_rate_clp NUMERIC(20, 4) NOT NULL CHECK (exchange_rate_clp > 0),
    amount_clp NUMERIC(20, 0) NOT NULL CHECK (amount_clp > 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    applied_rate_percent NUMERIC(5, 2) NOT NULL
        CHECK (applied_rate_percent BETWEEN 0 AND 100),
    tax_clp NUMERIC(20, 0) NOT NULL
        CHECK (tax_clp >= 0 AND tax_clp <= amount_clp)
);

CREATE INDEX ix_remote_income_payments_user_date
    ON remote_income_payments(user_id, payment_date DESC, created_at DESC);

CREATE TABLE remote_income_tax_rates (
    id VARCHAR(64) PRIMARY KEY,
    user_id VARCHAR(64) NOT NULL REFERENCES auth_users(id) ON DELETE CASCADE,
    effective_month DATE NOT NULL CHECK (EXTRACT(DAY FROM effective_month) = 1),
    rate_percent NUMERIC(5, 2) NOT NULL CHECK (rate_percent >= 0 AND rate_percent <= 100),
    CONSTRAINT ux_remote_income_tax_rates_user_month UNIQUE (user_id, effective_month)
);

CREATE INDEX ix_remote_income_tax_rates_user_month
    ON remote_income_tax_rates(user_id, effective_month DESC);
