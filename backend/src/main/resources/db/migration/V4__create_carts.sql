-- Module cart: aggregate Cart (+ CartItem) (docs/erd.md).
--
-- Mỗi người một giỏ nên user_id là khóa chính, không cần ID riêng. Không có khóa ngoại tới users và
-- product_variants: khác module (erd.md quyết định 2); ứng dụng kiểm biến thể qua CatalogApi.
-- Không có cột version: mọi lần ghi khóa dòng carts bằng SELECT ... FOR UPDATE (erd.md quyết định 6).
CREATE TABLE carts (
    user_id    uuid        PRIMARY KEY,
    updated_at timestamptz NOT NULL
);

CREATE TABLE cart_items (
    user_id    uuid        NOT NULL REFERENCES carts (user_id),
    variant_id uuid        NOT NULL,
    quantity   int         NOT NULL,
    added_at   timestamptz NOT NULL,
    -- Một biến thể một dòng; index của khóa chính bắt đầu bằng user_id nên cũng phục vụ "lấy dòng của giỏ"
    CONSTRAINT cart_items_pk PRIMARY KEY (user_id, variant_id),
    -- Cùng giới hạn với CartItem.MAX_QUANTITY
    CONSTRAINT cart_items_quantity_ck CHECK (quantity BETWEEN 1 AND 10)
);
