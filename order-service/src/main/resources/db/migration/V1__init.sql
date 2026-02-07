CREATE TABLE orders(
       id BIGINT(20) NOT NULL AUTO_INCREMENT,
       order_number VARCHAR(255) NOT NULL,
       sku_code VARCHAR(255) NOT NULL,
       price DECIMAL(10, 2) NOT NULL,
       quantity INT(255) NOT NULL,
       PRIMARY KEY (id)
)