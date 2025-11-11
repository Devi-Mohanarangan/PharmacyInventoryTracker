CREATE DATABASE IF NOT EXISTS pharmacydb;
USE pharmacydb;

CREATE TABLE IF NOT EXISTS medicines (
    med_id INT AUTO_INCREMENT PRIMARY KEY,
    med_name VARCHAR(100) NOT NULL,
    quantity INT NOT NULL,
    expiry_date DATE NOT NULL,
    price DECIMAL(10,2) NOT NULL
);
SELECT * FROM medicines;

