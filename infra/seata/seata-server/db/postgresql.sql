-- Seata server (TC) store tables for store.mode=db, PostgreSQL.
-- Matches apache/seata script/server/db/postgresql.sql for 2.x.
-- Applied to db_order (see seata-server/resources/application.yml). Safe to re-run.
--
--   docker exec -i ecommerce-postgres psql -U ecommerce_usr -d db_order < infra/seata/seata-server/db/postgresql.sql

-- the table to store GlobalSession data
CREATE TABLE IF NOT EXISTS public.global_table
(
    xid                       VARCHAR(128) NOT NULL,
    transaction_id            BIGINT,
    status                    SMALLINT     NOT NULL,
    application_id            VARCHAR(32),
    transaction_service_group VARCHAR(32),
    transaction_name          VARCHAR(128),
    timeout                   INT,
    begin_time                BIGINT,
    application_data          VARCHAR(2000),
    gmt_create                TIMESTAMP(0),
    gmt_modified              TIMESTAMP(0),
    CONSTRAINT pk_global_table PRIMARY KEY (xid)
);

CREATE INDEX IF NOT EXISTS idx_status_gmt_modified ON public.global_table (status, gmt_modified);
CREATE INDEX IF NOT EXISTS idx_transaction_id ON public.global_table (transaction_id);

-- the table to store BranchSession data
CREATE TABLE IF NOT EXISTS public.branch_table
(
    branch_id         BIGINT       NOT NULL,
    xid               VARCHAR(128) NOT NULL,
    transaction_id    BIGINT,
    resource_group_id VARCHAR(32),
    resource_id       VARCHAR(256),
    branch_type       VARCHAR(8),
    status            SMALLINT,
    client_id         VARCHAR(64),
    application_data  VARCHAR(2000),
    gmt_create        TIMESTAMP(6),
    gmt_modified      TIMESTAMP(6),
    CONSTRAINT pk_branch_table PRIMARY KEY (branch_id)
);

CREATE INDEX IF NOT EXISTS idx_xid ON public.branch_table (xid);

-- the table to store lock data
CREATE TABLE IF NOT EXISTS public.lock_table
(
    row_key        VARCHAR(128) NOT NULL,
    xid            VARCHAR(128),
    transaction_id BIGINT,
    branch_id      BIGINT       NOT NULL,
    resource_id    VARCHAR(256),
    table_name     VARCHAR(32),
    pk             VARCHAR(36),
    status         SMALLINT     NOT NULL DEFAULT 0,
    gmt_create     TIMESTAMP(0),
    gmt_modified   TIMESTAMP(0),
    CONSTRAINT pk_lock_table PRIMARY KEY (row_key)
);

COMMENT ON COLUMN public.lock_table.status IS '0:locked ,1:rollbacking';
CREATE INDEX IF NOT EXISTS idx_lock_table_branch_id ON public.lock_table (branch_id);
CREATE INDEX IF NOT EXISTS idx_lock_table_xid ON public.lock_table (xid);
CREATE INDEX IF NOT EXISTS idx_lock_table_status ON public.lock_table (status);

-- the table the TC uses to elect which node runs each background job
CREATE TABLE IF NOT EXISTS public.distributed_lock
(
    lock_key   VARCHAR(20) NOT NULL,
    lock_value VARCHAR(20) NOT NULL,
    expire     BIGINT      NOT NULL,
    CONSTRAINT pk_distributed_lock_table PRIMARY KEY (lock_key)
);

INSERT INTO public.distributed_lock (lock_key, lock_value, expire) VALUES
    ('AsyncCommitting', ' ', 0),
    ('RetryCommitting', ' ', 0),
    ('RetryRollbacking', ' ', 0),
    ('TxTimeoutCheck', ' ', 0)
ON CONFLICT (lock_key) DO NOTHING;

-- vgroup -> cluster mapping, used with the Seata naming server
CREATE TABLE IF NOT EXISTS public.vgroup_table
(
    vGroup    VARCHAR(255) NOT NULL,
    namespace VARCHAR(255),
    cluster   VARCHAR(255),
    CONSTRAINT pk_vgroup_table PRIMARY KEY (vGroup)
);
