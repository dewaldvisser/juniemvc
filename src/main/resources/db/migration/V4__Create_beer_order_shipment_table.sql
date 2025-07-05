-- Create beer_order_shipment table
CREATE TABLE beer_order_shipment (
    id INTEGER NOT NULL AUTO_INCREMENT,
    version INTEGER,
    created_date TIMESTAMP,
    updated_date TIMESTAMP,
    shipment_date TIMESTAMP NOT NULL,
    carrier VARCHAR(255) NOT NULL,
    tracking_number VARCHAR(255) NOT NULL,
    beer_order_id INTEGER NOT NULL,
    PRIMARY KEY (id)
);

-- Add foreign key constraint to beer_order table
ALTER TABLE beer_order_shipment 
ADD CONSTRAINT fk_beer_order_shipment_beer_order 
FOREIGN KEY (beer_order_id) REFERENCES beer_order(id);