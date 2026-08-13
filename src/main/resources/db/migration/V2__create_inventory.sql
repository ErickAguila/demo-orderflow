CREATE TABLE inventory (
   id UUID PRIMARY KEY,
   product_id UUID NOT NULL,
   available_quantity INTEGER NOT NULL DEFAULT 0,
   reserved_quantity INTEGER NOT NULL DEFAULT 0,
   version BIGINT NOT NULL DEFAULT 0,
   created_at TIMESTAMP WITH TIME ZONE NOT NULL,
   updated_at TIMESTAMP WITH TIME ZONE NOT NULL,

   CONSTRAINT fk_inventory_product
       FOREIGN KEY (product_id)
           REFERENCES products(id),

   CONSTRAINT uk_inventory_product
       UNIQUE (product_id),

   CONSTRAINT ck_inventory_available_non_negative
       CHECK (available_quantity >= 0),

   CONSTRAINT ck_inventory_reserved_non_negative
       CHECK (reserved_quantity >= 0)
);

CREATE INDEX idx_inventory_product_id
    ON inventory(product_id);