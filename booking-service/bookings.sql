CREATE TABLE bookings (
    id SERIAL PRIMARY KEY,
    customer_id INT NOT NULL,
    professional_id INT NOT NULL,
    service_category VARCHAR(50) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    service_date DATE NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);