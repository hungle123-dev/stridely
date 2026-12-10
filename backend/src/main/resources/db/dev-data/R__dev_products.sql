-- Dữ liệu mẫu cho dev (chỉ profile dev nạp thư mục này). Repeatable: chạy lại khi file đổi, nên phải idempotent.
-- ID lấy từ DEFAULT uuidv7(); chạy lại không nhân đôi nhờ ON CONFLICT trên slug, SKU. Tên sản phẩm tự đặt, không dùng thương hiệu khác.
CREATE TEMP TABLE dev_products (
    category   text, name text, slug text, sku_prefix text, gender text, status text,
    price      bigint, colors text, age_days int
) ON COMMIT DROP;

INSERT INTO dev_products VALUES
    ('running',    'Aero Run 3',          'aero-run-3',          'AR3', 'MEN',    'ACTIVE', 1890000, 'black,white',      1),
    ('running',    'Aero Run 3 Nữ',       'aero-run-3-women',    'AW3', 'WOMEN',  'ACTIVE', 1890000, 'pink,white',       2),
    ('running',    'Tempo Glide',         'tempo-glide',         'TGL', 'UNISEX', 'ACTIVE', 2450000, 'blue,black',       3),
    ('running',    'Tempo Glide Trail',   'tempo-glide-trail',   'TGT', 'MEN',    'ACTIVE', 2690000, 'green,black',      5),
    ('running',    'Pace One',            'pace-one',            'PC1', 'UNISEX', 'ACTIVE', 1290000, 'white,grey',       8),
    ('running',    'Pace One Kids',       'pace-one-kids',       'PCK', 'KIDS',   'ACTIVE',  890000, 'blue,red',         9),
    ('running',    'Volt Racer',          'volt-racer',          'VRC', 'MEN',    'ACTIVE', 3290000, 'orange,black',    12),
    ('running',    'Cloud Step',          'cloud-step',          'CLS', 'WOMEN',  'ACTIVE', 2190000, 'white,purple',    14),
    ('basketball', 'Hangtime Pro',        'hangtime-pro',        'HTP', 'MEN',    'ACTIVE', 2990000, 'black,red',        4),
    ('basketball', 'Hangtime Low',        'hangtime-low',        'HTL', 'UNISEX', 'ACTIVE', 2390000, 'white,blue',       6),
    ('basketball', 'Courtside 2',         'courtside-2',         'CS2', 'MEN',    'ACTIVE', 1990000, 'grey,black',      10),
    ('basketball', 'Rim Rocket',          'rim-rocket',          'RRK', 'KIDS',   'ACTIVE', 1190000, 'yellow,black',    15),
    ('lifestyle',  'Street Classic',      'street-classic',      'STC', 'UNISEX', 'ACTIVE', 1590000, 'white,black',      7),
    ('lifestyle',  'Street Classic High', 'street-classic-high', 'STH', 'UNISEX', 'ACTIVE', 1790000, 'black,beige',     11),
    ('lifestyle',  'Retro 86',            'retro-86',            'R86', 'MEN',    'ACTIVE', 2090000, 'white,green',     13),
    ('lifestyle',  'Canvas Daily',        'canvas-daily',        'CVD', 'WOMEN',  'ACTIVE',  990000, 'beige,white',     16),
    ('lifestyle',  'Sold Out Sample',     'sold-out-sample',     'SOS', 'UNISEX', 'ACTIVE', 1490000, 'black',           17),
    ('lifestyle',  'Hidden Prototype',    'hidden-prototype',    'HDP', 'UNISEX', 'HIDDEN', 1990000, 'black',           18),
    ('t-shirts',   'Áo thun Dri Tech',    'dri-tech-tee',        'DTT', 'MEN',    'ACTIVE',  490000, 'black,white,blue', 2),
    ('t-shirts',   'Áo thun Dri Tech Nữ', 'dri-tech-tee-women',  'DTW', 'WOMEN',  'ACTIVE',  490000, 'pink,black',       4),
    ('t-shirts',   'Áo thun Logo Basic',  'logo-basic-tee',      'LBT', 'UNISEX', 'ACTIVE',  350000, 'white,grey',       9),
    ('t-shirts',   'Áo tank Run Light',   'run-light-tank',      'RLT', 'MEN',    'ACTIVE',  420000, 'orange,black',    12),
    ('shorts',     'Quần short Stride 5"', 'stride-5-shorts',    'SS5', 'MEN',    'ACTIVE',  550000, 'black,navy',       3),
    ('shorts',     'Quần short Stride Nữ', 'stride-shorts-women', 'SSW', 'WOMEN', 'ACTIVE',  550000, 'black,pink',       6),
    ('shorts',     'Quần short Court',    'court-shorts',        'CTS', 'UNISEX', 'ACTIVE',  620000, 'white,black',     10),
    ('accessories','Tất chạy bộ Cushion', 'cushion-run-socks',   'CRS', 'UNISEX', 'ACTIVE',  150000, 'white,black',      5),
    ('accessories','Mũ lưỡi trai Stride', 'stride-cap',          'SCP', 'UNISEX', 'ACTIVE',  290000, 'black,beige',      8),
    ('accessories','Balo Daypack 20L',    'daypack-20l',         'DP2', 'UNISEX', 'ACTIVE',  890000, 'black,grey',      11);

INSERT INTO products (category_id, name, slug, description, gender, status, created_at, updated_at)
SELECT c.id, d.name, d.slug,
       d.name || ': sản phẩm mẫu cho môi trường dev.', d.gender, d.status,
       now() - make_interval(days => d.age_days), now() - make_interval(days => d.age_days)
FROM dev_products d
JOIN categories c ON c.slug = d.category
ON CONFLICT (slug) DO NOTHING;

-- Giày: size 39..44; quần áo: S..XL; phụ kiện: một cỡ (F)
INSERT INTO product_variants (product_id, sku, size, color, price)
SELECT p.id, k.sku, s.size, col.color, d.price
FROM dev_products d
JOIN products p ON p.slug = d.slug
CROSS JOIN LATERAL unnest(string_to_array(d.colors, ',')) AS col (color)
CROSS JOIN LATERAL unnest(CASE
    WHEN d.category IN ('t-shirts', 'shorts') THEN ARRAY['S', 'M', 'L', 'XL']
    WHEN d.category = 'accessories' THEN ARRAY['F']
    ELSE ARRAY['39', '40', '41', '42', '43', '44'] END) AS s (size)
CROSS JOIN LATERAL (SELECT upper(d.sku_prefix || '-' || left(col.color, 3) || '-' || s.size) AS sku) k
ON CONFLICT (sku) DO NOTHING;

-- Khoảng 1/4 biến thể hết hàng, để thấy được bộ lọc "size còn hàng". "sold-out-sample" hết sạch.
INSERT INTO stock_items (variant_id, on_hand)
SELECT v.id,
       CASE WHEN p.slug = 'sold-out-sample' THEN 0 ELSE greatest(0, abs(hashtext(v.sku)) % 16 - 4) END
FROM product_variants v
JOIN products p ON p.id = v.product_id
ON CONFLICT (variant_id) DO NOTHING;
