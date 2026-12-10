-- Module users: aggregate User (docs/erd.md) và bộ đếm đăng nhập sai (ADR-0004).

CREATE TABLE users (
    id            uuid         PRIMARY KEY,
    email         varchar(254) NOT NULL,
    password_hash varchar(255) NOT NULL,
    full_name     varchar(100) NOT NULL,
    role          varchar(10)  NOT NULL,
    version       bigint       NOT NULL DEFAULT 0,
    created_at    timestamptz  NOT NULL DEFAULT now(),
    updated_at    timestamptz  NOT NULL DEFAULT now(),
    CONSTRAINT users_email_uk UNIQUE (email),
    -- Ứng dụng chuẩn hóa email về chữ thường; ràng buộc này chặn SQL viết tay lách quy ước đó
    CONSTRAINT users_email_lowercase_ck CHECK (email = lower(email)),
    CONSTRAINT users_role_ck CHECK (role IN ('CUSTOMER', 'ADMIN'))
);

-- Đăng nhập sai theo cặp (email, IP): sai 5 lần trong 15 phút thì cặp đó bị khóa 15 phút (ADR-0004).
-- Email lưu cả khi không có tài khoản: nếu chỉ đếm email có thật, phản hồi sẽ lộ email nào đã đăng ký.
CREATE TABLE login_attempts (
    email             varchar(254) NOT NULL,
    client_ip         varchar(45)  NOT NULL,
    failures          int          NOT NULL,
    window_started_at timestamptz  NOT NULL,
    locked_until      timestamptz,
    CONSTRAINT login_attempts_pk PRIMARY KEY (email, client_ip),
    CONSTRAINT login_attempts_failures_ck CHECK (failures >= 0)
);

-- Session đăng nhập (ADR-0003). Schema gốc của Spring Session JDBC 4.2 (schema-postgresql.sql), quản lý bằng Flyway
-- thay vì để thư viện tự tạo lúc khởi động: mọi thay đổi schema đi một đường.
CREATE TABLE spring_session (
    primary_id            char(36)     NOT NULL,
    session_id            char(36)     NOT NULL,
    creation_time         bigint       NOT NULL,
    last_access_time      bigint       NOT NULL,
    max_inactive_interval int          NOT NULL,
    expiry_time           bigint       NOT NULL,
    principal_name        varchar(100),
    CONSTRAINT spring_session_pk PRIMARY KEY (primary_id)
);

CREATE UNIQUE INDEX spring_session_ix1 ON spring_session (session_id);
CREATE INDEX spring_session_ix2 ON spring_session (expiry_time);
CREATE INDEX spring_session_ix3 ON spring_session (principal_name);

CREATE TABLE spring_session_attributes (
    session_primary_id char(36)     NOT NULL,
    attribute_name     varchar(200) NOT NULL,
    attribute_bytes    bytea        NOT NULL,
    CONSTRAINT spring_session_attributes_pk PRIMARY KEY (session_primary_id, attribute_name),
    CONSTRAINT spring_session_attributes_fk FOREIGN KEY (session_primary_id)
        REFERENCES spring_session (primary_id) ON DELETE CASCADE
);
