CREATE TABLE mutual_fund (
    fund_id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    nav_value DECIMAL(19, 4) NOT NULL,
    nav_updated_date DATE,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    is_active BOOLEAN DEFAULT TRUE
);

CREATE INDEX idx_mutual_fund_is_active ON mutual_fund(is_active);
CREATE INDEX idx_mutual_fund_name ON mutual_fund(name);
