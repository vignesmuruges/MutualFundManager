CREATE TABLE mutual_fund_nav_history (
    id BIGSERIAL PRIMARY KEY,
    fund_id UUID NOT NULL,
    nav_value DECIMAL(19, 4) NOT NULL,
    nav_date DATE NOT NULL,
    created_at TIMESTAMP,
    created_by VARCHAR(255),
    CONSTRAINT fk_mutual_fund_nav_history_fund
        FOREIGN KEY (fund_id)
        REFERENCES mutual_fund(fund_id)
        ON DELETE CASCADE
);

CREATE INDEX idx_nav_history_fund_id ON mutual_fund_nav_history(fund_id);
CREATE INDEX idx_nav_history_nav_date ON mutual_fund_nav_history(nav_date);
CREATE INDEX idx_nav_history_fund_date ON mutual_fund_nav_history(fund_id, nav_date DESC);
