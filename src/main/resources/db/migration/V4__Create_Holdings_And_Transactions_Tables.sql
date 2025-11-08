-- Create user_holdings table
CREATE TABLE user_holdings (
    holding_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id BIGINT NOT NULL,
    fund_id UUID NOT NULL,
    current_units DECIMAL(19, 4) NOT NULL DEFAULT 0,
    avg_purchase_nav DECIMAL(19, 4) NOT NULL DEFAULT 0,
    realized_profit_loss DECIMAL(19, 4) NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(255) NOT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by VARCHAR(255) NOT NULL,
    CONSTRAINT fk_user_holdings_user FOREIGN KEY (user_id) REFERENCES mfm_user(id),
    CONSTRAINT fk_user_holdings_fund FOREIGN KEY (fund_id) REFERENCES mutual_fund(fund_id),
    CONSTRAINT uk_user_fund UNIQUE (user_id, fund_id)
);

-- Create transactions table
CREATE TABLE transactions (
    transaction_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id BIGINT NOT NULL,
    fund_id UUID NOT NULL,
    transaction_type VARCHAR(10) NOT NULL CHECK (transaction_type IN ('BUY', 'SELL')),
    units DECIMAL(19, 4) NOT NULL,
    nav_value DECIMAL(19, 4) NOT NULL,
    total_amount DECIMAL(19, 4) NOT NULL,
    transaction_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(255) NOT NULL,
    CONSTRAINT fk_transactions_user FOREIGN KEY (user_id) REFERENCES mfm_user(id),
    CONSTRAINT fk_transactions_fund FOREIGN KEY (fund_id) REFERENCES mutual_fund(fund_id),
    CONSTRAINT chk_units_positive CHECK (units > 0),
    CONSTRAINT chk_nav_positive CHECK (nav_value > 0),
    CONSTRAINT chk_amount_positive CHECK (total_amount > 0)
);

-- Create indexes for better query performance
CREATE INDEX idx_user_holdings_user_id ON user_holdings(user_id) WHERE is_active = TRUE;
CREATE INDEX idx_user_holdings_fund_id ON user_holdings(fund_id) WHERE is_active = TRUE;
CREATE INDEX idx_transactions_user_id ON transactions(user_id);
CREATE INDEX idx_transactions_fund_id ON transactions(fund_id);
CREATE INDEX idx_transactions_date ON transactions(transaction_date DESC);
CREATE INDEX idx_transactions_user_fund ON transactions(user_id, fund_id);
