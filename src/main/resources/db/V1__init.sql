-- V1: 초기 스키마
-- 기존에 JPA ddl-auto: update가 생성해오던 스키마를 그대로 옮긴 버전.
-- 이 시점부터는 엔티티 변경 시 새 마이그레이션 파일(V2, V3...)을 추가하는 방식으로 관리한다.

CREATE TABLE users (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    created_at  DATETIME(6)  NOT NULL,
    updated_at  DATETIME(6)  NOT NULL,
    email       VARCHAR(50)  NOT NULL,
    name        VARCHAR(30)  NOT NULL,
    password    VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT idx_user_email UNIQUE (email)
) ENGINE = InnoDB;

CREATE TABLE products (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    created_at  DATETIME(6)  NOT NULL,
    updated_at  DATETIME(6)  NOT NULL,
    category    VARCHAR(50)  NOT NULL,
    name        VARCHAR(100) NOT NULL,
    price       BIGINT       NOT NULL,
    status      VARCHAR(20)  NOT NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB;

CREATE INDEX idx_product_category_status ON products (category, status);

CREATE TABLE stock (
    id          BIGINT  NOT NULL AUTO_INCREMENT,
    product_id  BIGINT  NOT NULL,
    quantity    INT     NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT UKkhabtqwr86p7x9mt2krib98tx UNIQUE (product_id)
) ENGINE = InnoDB;

CREATE TABLE orders (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    created_at  DATETIME(6)  NOT NULL,
    updated_at  DATETIME(6)  NOT NULL,
    status      VARCHAR(20)  NOT NULL,
    total_price BIGINT       NOT NULL,
    user_id     BIGINT       NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT FK32ql8ubntj5uh44ph9659tiih FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE = InnoDB;

CREATE INDEX idx_orders_user_created ON orders (user_id, created_at DESC);

CREATE TABLE order_items (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    created_at  DATETIME(6) NOT NULL,
    updated_at  DATETIME(6) NOT NULL,
    count       INT         NOT NULL,
    order_price BIGINT      NOT NULL,
    order_id    BIGINT      NOT NULL,
    product_id  BIGINT      NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT FKbioxgbv59vetrxe0ejfubep1w FOREIGN KEY (order_id) REFERENCES orders (id),
    CONSTRAINT FKocimc7dtr037rh4ls4l95nlfi FOREIGN KEY (product_id) REFERENCES products (id)
) ENGINE = InnoDB;

CREATE INDEX idx_order_item_order_id ON order_items (order_id);
