CREATE TABLE orders
(
    id           UUID PRIMARY KEY,
    order_number VARCHAR(50)              NOT NULL,
    customer_id  UUID                     NOT NULL,
    status       VARCHAR(30)              NOT NULL,
    subtotal     NUMERIC(15, 2)           NOT NULL,
    tax          NUMERIC(15, 2)           NOT NULL,
    total        NUMERIC(15, 2)           NOT NULL,
    version      BIGINT                   NOT NULL DEFAULT 0,
    created_at   TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at   TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT uk_orders_order_number
        UNIQUE (order_number),

    CONSTRAINT ck_orders_subtotal_non_negative
        CHECK (subtotal >= 0),

    CONSTRAINT ck_orders_tax_non_negative
        CHECK (tax >= 0),

    CONSTRAINT ck_orders_total_non_negative
        CHECK (total >= 0)
);

CREATE TABLE order_items
(
    id           UUID PRIMARY KEY,
    order_id     UUID           NOT NULL,
    product_id   UUID           NOT NULL,
    product_sku  VARCHAR(50)    NOT NULL,
    product_name VARCHAR(150)   NOT NULL,
    unit_price   NUMERIC(15, 2) NOT NULL,
    quantity     INTEGER        NOT NULL,
    subtotal     NUMERIC(15, 2) NOT NULL,

    CONSTRAINT fk_order_items_order
        FOREIGN KEY (order_id)
            REFERENCES orders (id),

    CONSTRAINT fk_order_items_product
        FOREIGN KEY (product_id)
            REFERENCES products (id),

    CONSTRAINT ck_order_items_quantity_positive
        CHECK (quantity > 0),

    CONSTRAINT ck_order_items_price_non_negative
        CHECK (unit_price >= 0),

    CONSTRAINT ck_order_items_subtotal_non_negative
        CHECK (subtotal >= 0)
);

CREATE INDEX idx_orders_customer_id
    ON orders (customer_id);

CREATE INDEX idx_orders_status
    ON orders (status);

CREATE INDEX idx_order_items_order_id
    ON order_items (order_id);

CREATE INDEX idx_order_items_product_id
    ON order_items (product_id);