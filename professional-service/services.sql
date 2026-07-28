CREATE TABLE service_offers (
    id SERIAL PRIMARY KEY,
    professional_id INT NOT NULL, 
    price DECIMAL(10, 2) NOT NULL,
    available_date DATE NOT NULL,
    category VARCHAR(50) NOT NULL,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    description TEXT
);

CREATE TABLE categories (
    id SERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL
);

CREATE TABLE service_requests (
    id SERIAL PRIMARY KEY,
    customer_id INT NOT NULL,
    service_category VARCHAR(50) NOT NULL,
    required_price DECIMAL(10, 2) NOT NULL,
    required_date DATE NOT NULL,
    status VARCHAR(20) DEFAULT 'OPEN',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
