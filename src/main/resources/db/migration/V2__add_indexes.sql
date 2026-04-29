-- products
DROP INDEX IF EXISTS idx_products_category ON products;
CREATE INDEX idx_products_category ON products(category_id);

DROP INDEX IF EXISTS idx_products_active ON products;
CREATE INDEX idx_products_active ON products(active);

DROP INDEX IF EXISTS idx_products_price ON products;
CREATE INDEX idx_products_price ON products(price);

-- orders
DROP INDEX IF EXISTS idx_orders_user ON orders;
CREATE INDEX idx_orders_user ON orders(user_id);

DROP INDEX IF EXISTS idx_orders_status ON orders;
CREATE INDEX idx_orders_status ON orders(status);

DROP INDEX IF EXISTS idx_orders_date ON orders;
CREATE INDEX idx_orders_date ON orders(order_date);

-- order_details
DROP INDEX IF EXISTS idx_order_details_order ON order_details;
CREATE INDEX idx_order_details_order ON order_details(order_id);

DROP INDEX IF EXISTS idx_order_details_product ON order_details;
CREATE INDEX idx_order_details_product ON order_details(product_id);