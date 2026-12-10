-- Module catalog: aggregate Product (+ ProductVariant, ProductImage) và aggregate StockItem (docs/erd.md).
--
-- ID là UUID v7 (erd.md quyết định 1): ứng dụng sinh qua repository.nextIdentity(). DEFAULT uuidv7() (PostgreSQL 18)
-- chỉ để SQL viết tay (dữ liệu mẫu, script vận hành) cũng ra v7, không rơi về v4 ngẫu nhiên.
ALTER TABLE categories ALTER COLUMN id SET DEFAULT uuidv7();

CREATE TABLE products (
    id          uuid         PRIMARY KEY DEFAULT uuidv7(),
    category_id uuid         NOT NULL REFERENCES categories (id),
    name        varchar(200) NOT NULL,
    slug        varchar(200) NOT NULL,
    description text         NOT NULL DEFAULT '',
    gender      varchar(10)  NOT NULL,
    status      varchar(10)  NOT NULL,
    version     bigint       NOT NULL DEFAULT 0,
    created_at  timestamptz  NOT NULL DEFAULT now(),
    updated_at  timestamptz  NOT NULL DEFAULT now(),
    CONSTRAINT products_slug_uk UNIQUE (slug),
    CONSTRAINT products_slug_format_ck CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$'),
    CONSTRAINT products_gender_ck CHECK (gender IN ('MEN', 'WOMEN', 'UNISEX', 'KIDS')),
    CONSTRAINT products_status_ck CHECK (status IN ('DRAFT', 'ACTIVE', 'HIDDEN'))
);

-- Danh sách theo danh mục, chỉ sản phẩm đang bán (US-01)
CREATE INDEX products_category_status_idx ON products (category_id, status);

CREATE TABLE product_images (
    id         bigint       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    product_id uuid         NOT NULL REFERENCES products (id),
    url        varchar(500) NOT NULL,
    color      varchar(30),
    sort_order int          NOT NULL DEFAULT 0
);

CREATE INDEX product_images_product_id_idx ON product_images (product_id);

CREATE TABLE product_variants (
    id         uuid        PRIMARY KEY DEFAULT uuidv7(),
    product_id uuid        NOT NULL REFERENCES products (id),
    sku        varchar(50) NOT NULL,
    size       varchar(10) NOT NULL,
    color      varchar(30) NOT NULL,
    price      bigint      NOT NULL,
    CONSTRAINT product_variants_sku_uk UNIQUE (sku),
    -- Một sản phẩm không có hai biến thể cùng size và màu. Index của ràng buộc này
    -- bắt đầu bằng product_id nên cũng phục vụ "lấy biến thể của sản phẩm" (erd.md, index dự kiến).
    CONSTRAINT product_variants_product_size_color_uk UNIQUE (product_id, size, color),
    CONSTRAINT product_variants_price_ck CHECK (price > 0),
    CONSTRAINT product_variants_color_format_ck CHECK (color ~ '^[a-z]+(-[a-z]+)*$')
);

CREATE TABLE stock_items (
    variant_id uuid        PRIMARY KEY REFERENCES product_variants (id),
    on_hand    int         NOT NULL,
    version    bigint      NOT NULL DEFAULT 0,
    updated_at timestamptz NOT NULL DEFAULT now(),
    -- Lưới an toàn cuối cùng chống bán vượt tồn kho (NFR-01, erd.md quyết định 4)
    CONSTRAINT stock_items_on_hand_ck CHECK (on_hand >= 0)
);
