-- Create Customer table
CREATE TABLE customer (
    id INTEGER NOT NULL AUTO_INCREMENT,
    version INTEGER,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    phone_number VARCHAR(255),
    address_line_1 VARCHAR(255) NOT NULL,
    address_line_2 VARCHAR(255),
    city VARCHAR(255) NOT NULL,
    state VARCHAR(255) NOT NULL,
    postal_code VARCHAR(255) NOT NULL,
    created_date TIMESTAMP,
    update_date TIMESTAMP,
    PRIMARY KEY (id)
);

-- Add customer_id column to beer_order table
ALTER TABLE beer_order ADD COLUMN customer_id INTEGER;

-- Add foreign key constraint from beer_order to customer
ALTER TABLE beer_order ADD FOREIGN KEY (customer_id) REFERENCES customer(id);