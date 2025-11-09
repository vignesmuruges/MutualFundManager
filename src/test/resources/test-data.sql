-- Test Users (password is 'password' - BCrypt hash)
INSERT INTO mfm_user (id, username, password, first_name, last_name, email, is_admin, is_active)
VALUES 
(1, 'testuser', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Test', 'User', 'test@test.com', false, true),
(2, 'adminuser', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Admin', 'User', 'admin@test.com', true, true),
(3, 'holdinguser', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Holding', 'User', 'holding@test.com', false, true);

-- Reset the user ID sequence to start after our test data
ALTER TABLE mfm_user ALTER COLUMN id RESTART WITH 100;

-- Test Mutual Funds
INSERT INTO mutual_fund (fund_id, name, nav_value, nav_updated_date, created_by, updated_by, is_active)
VALUES 
('11111111-1111-1111-1111-111111111111', 'Test Fund 1', 100.00, CURRENT_DATE, 'adminuser', 'adminuser', true),
('22222222-2222-2222-2222-222222222222', 'Test Fund 2', 200.00, CURRENT_DATE, 'adminuser', 'adminuser', true);
