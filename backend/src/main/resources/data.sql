-- Initial Data for PortfoyTakip Application
-- This file runs automatically on application startup

-- Insert 3 sample investors
INSERT INTO investors (name, email, phone, initial_capital, notes, created_at, updated_at) VALUES
('Ahmet Yılmaz', 'ahmet@example.com', '0532 123 4567', 100000.00, 'Ana yatırımcı', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Mehmet Kaya', 'mehmet@example.com', '0533 234 5678', 75000.00, 'Orta vadeli yatırımcı', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Fatma Demir', 'fatma@example.com', '0534 345 6789', 50000.00, 'Uzun vadeli yatırımcı', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert sample cash flows
INSERT INTO cash_flows (investor_id, amount, flow_type, transaction_date, description, created_at) VALUES
(1, 100000.00, 'DEPOSIT', '2024-01-15', 'İlk sermaye girişi', CURRENT_TIMESTAMP),
(1, 50000.00, 'DEPOSIT', '2024-06-01', 'Ek sermaye', CURRENT_TIMESTAMP),
(2, 75000.00, 'DEPOSIT', '2024-02-01', 'İlk sermaye girişi', CURRENT_TIMESTAMP),
(2, 25000.00, 'DEPOSIT', '2024-08-01', 'Ek sermaye', CURRENT_TIMESTAMP),
(3, 50000.00, 'DEPOSIT', '2024-03-01', 'İlk sermaye girişi', CURRENT_TIMESTAMP);

-- Insert sample investments
INSERT INTO investments (investor_id, asset_type, asset_code, asset_name, quantity, purchase_price, purchase_price_currency, purchase_exchange_rate, purchase_date, notes, is_active, created_at, updated_at) VALUES
-- Ahmet's investments
(1, 'STOCK', 'THYAO', 'Türk Hava Yolları', 100, 250.00, 'TRY', 32.00, '2024-01-20', 'Uzun vadeli yatırım', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(1, 'STOCK', 'GARAN', 'Garanti Bankası', 200, 95.00, 'TRY', 32.00, '2024-02-15', 'Temettü odaklı', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(1, 'GOLD', 'XAU', 'Gram Altın', 50, 2500.00, 'TRY', 32.50, '2024-03-01', 'Güvenli liman', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(1, 'CURRENCY', 'USD', 'Amerikan Doları', 1000, 32.00, 'TRY', 32.00, '2024-01-25', 'Döviz rezervi', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

-- Mehmet's investments
(2, 'STOCK', 'AKBNK', 'Akbank', 150, 48.00, 'TRY', 31.50, '2024-02-10', 'Banka hissesi', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'STOCK', 'EREGL', 'Ereğli Demir Çelik', 100, 45.00, 'TRY', 31.50, '2024-03-05', 'Sanayi hissesi', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'GOLD', 'XAU', 'Gram Altın', 30, 2600.00, 'TRY', 33.00, '2024-04-15', 'Altın yatırımı', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'SILVER', 'XAG', 'Gram Gümüş', 100, 30.00, 'TRY', 33.00, '2024-05-01', 'Gümüş yatırımı', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

-- Fatma's investments
(3, 'STOCK', 'KCHOL', 'Koç Holding', 50, 165.00, 'TRY', 32.00, '2024-03-10', 'Holding yatırımı', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'GOLD', 'XAU', 'Gram Altın', 20, 2700.00, 'TRY', 33.50, '2024-05-20', 'Altın birikimi', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'CURRENCY', 'EUR', 'Euro', 500, 35.00, 'TRY', 33.00, '2024-04-01', 'Euro rezervi', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert some inflation data (sample TÜFE data)
INSERT INTO inflation_data (year_month, monthly_rate, yearly_rate, tufe_index, created_at) VALUES
('2024-01', 6.70, 64.86, 1850.50, CURRENT_TIMESTAMP),
('2024-02', 4.53, 67.07, 1934.34, CURRENT_TIMESTAMP),
('2024-03', 3.16, 68.50, 1995.46, CURRENT_TIMESTAMP),
('2024-04', 3.18, 69.80, 2058.93, CURRENT_TIMESTAMP),
('2024-05', 3.37, 75.45, 2128.31, CURRENT_TIMESTAMP),
('2024-06', 1.64, 71.60, 2163.23, CURRENT_TIMESTAMP),
('2024-07', 3.23, 61.78, 2233.07, CURRENT_TIMESTAMP),
('2024-08', 2.47, 51.97, 2288.22, CURRENT_TIMESTAMP),
('2024-09', 2.97, 49.38, 2356.18, CURRENT_TIMESTAMP),
('2024-10', 2.88, 48.58, 2424.04, CURRENT_TIMESTAMP),
('2024-11', 2.24, 47.09, 2478.34, CURRENT_TIMESTAMP),
('2024-12', 1.03, 44.38, 2503.86, CURRENT_TIMESTAMP);
