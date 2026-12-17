CREATE DATABASE revora_db;
USE revora_db;

CREATE TABLE owner (
    owner_id VARCHAR(10) PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone_number VARCHAR(15) UNIQUE NOT NULL,
    city VARCHAR(50) NOT NULL,
    pin_code VARCHAR(10) NOT NULL,
    password VARCHAR(255) NOT NULL,
    active BOOLEAN DEFAULT TRUE
);

CREATE TABLE vehicle (
    vehicle_id VARCHAR(10) PRIMARY KEY,
    owner_id VARCHAR(10) NOT NULL,
    registration_number VARCHAR(20) UNIQUE NOT NULL,
    vehicle_type VARCHAR(20) NOT NULL,
    brand VARCHAR(50) NOT NULL,
    model VARCHAR(50) NOT NULL,
    manufacturing_year INT NOT NULL,
    fuel_type VARCHAR(20) NOT NULL,
    current_odometer INT DEFAULT 0,

    FOREIGN KEY (owner_id)
        REFERENCES owner(owner_id)
);


CREATE TABLE mechanic (
    mechanic_id VARCHAR(10) PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone_number VARCHAR(15) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    specialization VARCHAR(100) NOT NULL,
    active BOOLEAN DEFAULT TRUE
);

CREATE TABLE service_request (
    request_id VARCHAR(10) PRIMARY KEY,
    owner_id VARCHAR(10) NOT NULL,
    vehicle_id VARCHAR(10) NOT NULL,
    service_category VARCHAR(50) NOT NULL,
    description VARCHAR(250) NOT NULL,
    preferred_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,

    FOREIGN KEY (owner_id)
        REFERENCES owner(owner_id),

    FOREIGN KEY (vehicle_id)
        REFERENCES vehicle(vehicle_id)
);


CREATE TABLE odometer_record (
    record_id VARCHAR(10) PRIMARY KEY,
    vehicle_id VARCHAR(10) NOT NULL,
    reading_date DATE NOT NULL,
    odometer_reading DOUBLE NOT NULL,

    FOREIGN KEY (vehicle_id)
        REFERENCES vehicle(vehicle_id)
);


CREATE TABLE fuel_record (
    record_id VARCHAR(10) PRIMARY KEY,
    vehicle_id VARCHAR(10) NOT NULL,
    refill_date DATE NOT NULL,
    odometer_reading DOUBLE NOT NULL,
    fuel_quantity DOUBLE NOT NULL,
    price_per_litre DOUBLE NOT NULL,

    FOREIGN KEY (vehicle_id)
        REFERENCES vehicle(vehicle_id)
);


ALTER TABLE service_request
ADD COLUMN mechanic_id VARCHAR(10) NULL,
ADD CONSTRAINT fk_service_request_mechanic
FOREIGN KEY (mechanic_id)
REFERENCES mechanic(mechanic_id);