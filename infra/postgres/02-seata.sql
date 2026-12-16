-- Creates the Seata server (TC) store tables in db_order, owned by ecommerce_usr.
-- Runs once, on first container init, after 01-init.sql has created the role and DB.
-- The schema itself lives in infra/seata/seata-server/db/postgresql.sql.
\connect db_order
SET ROLE ecommerce_usr;
\i /seata-db/postgresql.sql
