-- Create Beer table
CREATE TABLE beer (
    id INTEGER NOT NULL AUTO_INCREMENT,
    version INTEGER,
    beer_name VARCHAR(255),
    beer_style VARCHAR(255),
    upc VARCHAR(255),
    quantity_on_hand INTEGER,
    price DECIMAL(19,2),
    created_date TIMESTAMP,
    update_date TIMESTAMP,
    PRIMARY KEY (id)
);

-- Create Beer Order table
CREATE TABLE beer_order (
    id INTEGER NOT NULL AUTO_INCREMENT,
    version INTEGER,
    customer_ref VARCHAR(255) NOT NULL,
    payment_amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(255) NOT NULL,
    created_date TIMESTAMP,
    update_date TIMESTAMP,
    PRIMARY KEY (id)
);

-- Create Beer Order Line table
CREATE TABLE beer_order_line (
    id INTEGER NOT NULL AUTO_INCREMENT,
    version INTEGER,
    beer_order_id INTEGER NOT NULL,
    beer_id INTEGER NOT NULL,
    order_quantity INTEGER NOT NULL,
    quantity_allocated INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(255) NOT NULL,
    created_date TIMESTAMP,
    update_date TIMESTAMP,
    PRIMARY KEY (id),
    FOREIGN KEY (beer_order_id) REFERENCES beer_order(id),
    FOREIGN KEY (beer_id) REFERENCES beer(id)
);