-- Usuario de aplicación
CREATE USER banking_user WITH PASSWORD 'banking_pass';

-- Bases de datos por microservicio
CREATE DATABASE banking_clients OWNER banking_user;
CREATE DATABASE banking_accounts OWNER banking_user;

-- Permisos
GRANT ALL PRIVILEGES ON DATABASE banking_clients TO banking_user;
GRANT ALL PRIVILEGES ON DATABASE banking_accounts TO banking_user;