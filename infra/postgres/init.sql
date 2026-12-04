-- Creates the app role and the one database per microservice that each
-- service's application.yml/yaml already expects (db_business, db_customer,
-- db_order, db_payment, db_user). Runs once, on first container init.

CREATE USER ecommerce_usr WITH PASSWORD 'qwerqwer';

CREATE DATABASE db_business OWNER ecommerce_usr;
CREATE DATABASE db_customer OWNER ecommerce_usr;
CREATE DATABASE db_order    OWNER ecommerce_usr;
CREATE DATABASE db_payment  OWNER ecommerce_usr;
CREATE DATABASE db_user     OWNER ecommerce_usr;
