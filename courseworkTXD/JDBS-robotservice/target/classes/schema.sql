CREATE SCHEMA IF NOT EXISTS detroit;
DROP TABLE IF EXISTS detroit.service CASCADE;
DROP TABLE IF EXISTS detroit.robot CASCADE;
DROP TABLE IF EXISTS detroit.owner CASCADE;
DROP TABLE IF EXISTS detroit.malfunction CASCADE;
DROP TABLE IF EXISTS detroit.technician CASCADE;
DROP TABLE IF EXISTS detroit.part CASCADE;

CREATE TABLE detroit.owner (
    id_owner INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    passport VARCHAR(20) NOT NULL UNIQUE,
    last_name VARCHAR(50) NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    middle_name VARCHAR(50)
);

CREATE TABLE detroit.robot (
    id_robot INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_owner INT NOT NULL,
    model VARCHAR(100) NOT NULL,
    serial_number VARCHAR(50) NOT NULL UNIQUE,
    firmware_version VARCHAR(50) NOT NULL,
    manufacturer VARCHAR(100) NOT NULL,
    FOREIGN KEY (id_owner) REFERENCES detroit.owner(id_owner)
);

CREATE TABLE detroit.malfunction (
    id_malfunction INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    description TEXT NOT NULL,
    type TEXT
);

CREATE TABLE detroit.technician (
    id_technician INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    specialization VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    middle_name VARCHAR(50)
);

CREATE TABLE detroit.part (
    id_part INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    price NUMERIC(10,2) NOT NULL CHECK (price >= 0),
    quantity INT NOT NULL CHECK (quantity >= 0)
);

CREATE TABLE detroit.service (
    id_service INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_robot INT NOT NULL,
    id_malfunction INT NOT NULL,
    id_technician INT NOT NULL,
    id_part INT NOT NULL,
    failure_reason TEXT,
    total_cost NUMERIC(10,2) NOT NULL CHECK (total_cost >= 0),
    warranty_end_date DATE NOT NULL,
    FOREIGN KEY (id_robot) REFERENCES detroit.robot(id_robot),
    FOREIGN KEY (id_malfunction) REFERENCES detroit.malfunction(id_malfunction),
    FOREIGN KEY (id_technician) REFERENCES detroit.technician(id_technician),
    FOREIGN KEY (id_part) REFERENCES detroit.part(id_part)
);