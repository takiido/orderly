CREATE table orders (
    id UUID PRIMARY KEY,
    customer_id UUID NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('PENDING', 'CONFIRMED', 'CANCELLED') ),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE table order_items (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    product_id UUID NOT NULL,
    quantity INTEGER NOT NULL CHECK ( quantity > 0 ),
    unit_price_amount NUMERIC(19, 4) NOT NULL CHECK ( unit_price_amount >= 0 ),
    unit_price_currency CHAR(3) NOT NULL,
    order_id UUID NOT NULL REFERENCES orders(id)
);

CREATE INDEX idx_orders_status ON orders (status);

CREATE INDEX idx_order_items_order_id ON order_items (order_id)