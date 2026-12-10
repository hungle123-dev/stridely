-- Dữ liệu mẫu cho dev (chỉ profile dev nạp thư mục này). Repeatable: chạy lại khi file đổi, nên phải idempotent.
INSERT INTO categories (id, parent_id, name, slug) VALUES
    ('0193a6b0-0000-7000-8000-000000000001', NULL, 'Giày', 'shoes'),
    ('0193a6b0-0000-7000-8000-000000000002', NULL, 'Quần áo', 'apparel'),
    ('0193a6b0-0000-7000-8000-000000000003', NULL, 'Phụ kiện', 'accessories')
ON CONFLICT (slug) DO NOTHING;

INSERT INTO categories (id, parent_id, name, slug) VALUES
    ('0193a6b0-0000-7000-8000-000000000011', '0193a6b0-0000-7000-8000-000000000001', 'Giày chạy bộ', 'running'),
    ('0193a6b0-0000-7000-8000-000000000012', '0193a6b0-0000-7000-8000-000000000001', 'Giày bóng rổ', 'basketball'),
    ('0193a6b0-0000-7000-8000-000000000013', '0193a6b0-0000-7000-8000-000000000001', 'Giày lifestyle', 'lifestyle'),
    ('0193a6b0-0000-7000-8000-000000000021', '0193a6b0-0000-7000-8000-000000000002', 'Áo thun', 't-shirts'),
    ('0193a6b0-0000-7000-8000-000000000022', '0193a6b0-0000-7000-8000-000000000002', 'Quần short', 'shorts')
ON CONFLICT (slug) DO NOTHING;
