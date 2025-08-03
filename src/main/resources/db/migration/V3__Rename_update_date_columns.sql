-- Rename update_date column in beer table
ALTER TABLE beer RENAME COLUMN update_date to updated_date;

-- Rename update_date column in beer_order table
ALTER TABLE beer_order RENAME COLUMN update_date to updated_date;

-- Rename update_date column in beer_order_line table
ALTER TABLE beer_order_line RENAME COLUMN update_date to updated_date;

-- Rename update_date column in customer table
ALTER TABLE customer RENAME COLUMN update_date to updated_date;
