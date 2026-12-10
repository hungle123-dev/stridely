-- Module catalog: aggregate Category (docs/erd.md).
CREATE TABLE categories (
    id        uuid         PRIMARY KEY,
    parent_id uuid         REFERENCES categories (id),
    name      varchar(100) NOT NULL,
    slug      varchar(100) NOT NULL,
    version   bigint       NOT NULL DEFAULT 0,
    CONSTRAINT categories_slug_uk UNIQUE (slug),
    CONSTRAINT categories_slug_format_ck CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$'),
    CONSTRAINT categories_not_own_parent_ck CHECK (parent_id IS NULL OR parent_id <> id)
);

CREATE INDEX categories_parent_id_idx ON categories (parent_id);
