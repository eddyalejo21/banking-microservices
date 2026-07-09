-- ============================================================
-- BaseDatos.sql
-- Script de creación de bases, usuario y esquema inicial
-- ============================================================

DO
$$
    BEGIN
        IF NOT EXISTS (
            SELECT FROM pg_catalog.pg_roles WHERE rolname = 'banking_user'
        ) THEN
            CREATE USER banking_user WITH PASSWORD 'banking_pass';
        END IF;
    END
$$;

CREATE DATABASE banking_clients OWNER banking_user;
CREATE DATABASE banking_accounts OWNER banking_user;

GRANT ALL PRIVILEGES ON DATABASE banking_clients TO banking_user;
GRANT ALL PRIVILEGES ON DATABASE banking_accounts TO banking_user;

-- ============================================================
-- Esquema ms-client-person
-- ============================================================

\connect banking_clients;

CREATE TABLE IF NOT EXISTS clients (
                                       client_id UUID PRIMARY KEY,
                                       name VARCHAR(120) NOT NULL,
                                       gender VARCHAR(20),
                                       age INTEGER,
                                       identification VARCHAR(30) NOT NULL UNIQUE,
                                       address VARCHAR(180) NOT NULL,
                                       phone VARCHAR(30) NOT NULL,
                                       password VARCHAR(255) NOT NULL,
                                       active BOOLEAN NOT NULL
);

ALTER TABLE clients OWNER TO banking_user;

-- ============================================================
-- Esquema ms-account-movement
-- ============================================================

\connect banking_accounts;

CREATE TABLE IF NOT EXISTS client_projections (
                                                  client_id UUID PRIMARY KEY,
                                                  name VARCHAR(120) NOT NULL,
                                                  identification VARCHAR(30) NOT NULL,
                                                  active BOOLEAN NOT NULL
);

CREATE TABLE IF NOT EXISTS accounts (
                                        account_id UUID PRIMARY KEY,
                                        account_number VARCHAR(30) NOT NULL,
                                        account_type VARCHAR(30) NOT NULL,
                                        initial_balance NUMERIC(19, 2) NOT NULL,
                                        current_balance NUMERIC(19, 2) NOT NULL,
                                        active BOOLEAN NOT NULL,
                                        client_id UUID NOT NULL,
                                        client_name VARCHAR(120) NOT NULL,
                                        CONSTRAINT uk_accounts_account_number UNIQUE (account_number)
);

CREATE TABLE IF NOT EXISTS movements (
                                         movement_id UUID PRIMARY KEY,
                                         movement_date TIMESTAMP NOT NULL,
                                         movement_type VARCHAR(30) NOT NULL,
                                         value NUMERIC(19, 2) NOT NULL,
                                         balance NUMERIC(19, 2) NOT NULL,
                                         created_at TIMESTAMP NOT NULL,
                                         account_id UUID NOT NULL,
                                         CONSTRAINT fk_movements_accounts
                                             FOREIGN KEY (account_id)
                                                 REFERENCES accounts(account_id)
);

CREATE INDEX IF NOT EXISTS idx_accounts_client_id
    ON accounts(client_id);

CREATE INDEX IF NOT EXISTS idx_movements_account_id
    ON movements(account_id);

CREATE INDEX IF NOT EXISTS idx_movements_movement_date
    ON movements(movement_date);

ALTER TABLE client_projections OWNER TO banking_user;
ALTER TABLE accounts OWNER TO banking_user;
ALTER TABLE movements OWNER TO banking_user;