CREATE TABLE products (
  id UUID PRIMARY KEY,
  sku VARCHAR(50) NOT NULL,
  name VARCHAR(150) NOT NULL,
  description VARCHAR(500),
  price NUMERIC(15, 2) NOT NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  version BIGINT NOT NULL DEFAULT 0,
  created_at TIMESTAMP WITH TIME ZONE NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE NOT NULL,

  CONSTRAINT uk_products_sku UNIQUE (sku),
  CONSTRAINT ck_products_price_non_negative CHECK (price >= 0)
);

CREATE INDEX idx_products_name
    ON products (name);

CREATE INDEX idx_products_active
    ON products (active);