-- SellerOps schema. Only Flyway changes the database; Hibernate only checks it.

CREATE TABLE app_user (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  email         VARCHAR(120) NOT NULL,
  password_hash VARCHAR(200) NOT NULL,
  full_name     VARCHAR(100) NOT NULL,
  role          VARCHAR(20)  NOT NULL,
  active        BOOLEAN      NOT NULL,
  CONSTRAINT uk_app_user_email UNIQUE (email),
  CONSTRAINT ck_app_user_role CHECK (role IN ('ADMIN','PURCHASING','WAREHOUSE','FINANCE'))
);

CREATE TABLE audit_log (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  actor_id    BIGINT       NULL,
  action      VARCHAR(50)  NOT NULL,
  entity_type VARCHAR(50)  NOT NULL,
  entity_id   BIGINT       NULL,
  detail      VARCHAR(500) NOT NULL,
  created_at  DATETIME(6)  NOT NULL,
  CONSTRAINT fk_audit_actor FOREIGN KEY (actor_id) REFERENCES app_user (id),
  INDEX ix_audit_created (created_at)
);

CREATE TABLE warehouse (
  id     BIGINT AUTO_INCREMENT PRIMARY KEY,
  code   VARCHAR(20)  NOT NULL,
  name   VARCHAR(100) NOT NULL,
  active BOOLEAN      NOT NULL,
  CONSTRAINT uk_warehouse_code UNIQUE (code)
);

CREATE TABLE product (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  sku           VARCHAR(40)   NOT NULL,
  name          VARCHAR(150)  NOT NULL,
  selling_price DECIMAL(12,2) NOT NULL,
  reorder_level INT           NOT NULL,
  active        BOOLEAN       NOT NULL,
  version       BIGINT        NOT NULL,
  CONSTRAINT uk_product_sku UNIQUE (sku),
  CONSTRAINT ck_product_price CHECK (selling_price > 0),
  CONSTRAINT ck_product_reorder CHECK (reorder_level >= 0),
  INDEX ix_product_name (name)
);

CREATE TABLE supplier (
  id     BIGINT AUTO_INCREMENT PRIMARY KEY,
  name   VARCHAR(120) NOT NULL,
  email  VARCHAR(120) NULL,
  phone  VARCHAR(20)  NULL,
  active BOOLEAN      NOT NULL
);

CREATE TABLE purchase_order (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  po_no        VARCHAR(40) NOT NULL,
  supplier_id  BIGINT      NOT NULL,
  warehouse_id BIGINT      NOT NULL,
  status       VARCHAR(20) NOT NULL,
  created_by   BIGINT      NOT NULL,
  created_at   DATETIME(6) NOT NULL,
  version      BIGINT      NOT NULL,
  CONSTRAINT uk_purchase_order_no UNIQUE (po_no),
  CONSTRAINT fk_po_supplier FOREIGN KEY (supplier_id) REFERENCES supplier (id),
  CONSTRAINT fk_po_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouse (id),
  CONSTRAINT fk_po_user FOREIGN KEY (created_by) REFERENCES app_user (id),
  CONSTRAINT ck_po_status CHECK (status IN ('DRAFT','APPROVED','PARTIALLY_RECEIVED','RECEIVED','CANCELLED'))
);

CREATE TABLE purchase_order_line (
  id                BIGINT AUTO_INCREMENT PRIMARY KEY,
  purchase_order_id BIGINT        NOT NULL,
  product_id        BIGINT        NOT NULL,
  ordered_qty       INT           NOT NULL,
  received_qty      INT           NOT NULL,
  unit_cost         DECIMAL(12,2) NOT NULL,
  CONSTRAINT uk_po_line UNIQUE (purchase_order_id, product_id),
  CONSTRAINT fk_po_line_order FOREIGN KEY (purchase_order_id) REFERENCES purchase_order (id),
  CONSTRAINT fk_po_line_product FOREIGN KEY (product_id) REFERENCES product (id),
  CONSTRAINT ck_po_line_ordered CHECK (ordered_qty > 0),
  CONSTRAINT ck_po_line_received CHECK (received_qty BETWEEN 0 AND ordered_qty),
  CONSTRAINT ck_po_line_cost CHECK (unit_cost >= 0)
);

-- One row per product and warehouse. It stores no quantity: it is only locked.
CREATE TABLE stock_level (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  product_id   BIGINT NOT NULL,
  warehouse_id BIGINT NOT NULL,
  CONSTRAINT uk_stock_level UNIQUE (product_id, warehouse_id),
  CONSTRAINT fk_stock_level_product FOREIGN KEY (product_id) REFERENCES product (id),
  CONSTRAINT fk_stock_level_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouse (id)
);

CREATE TABLE stock_batch (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  product_id   BIGINT        NOT NULL,
  warehouse_id BIGINT        NOT NULL,
  batch_no     VARCHAR(40)   NOT NULL,
  expiry_date  DATE          NOT NULL,
  unit_cost    DECIMAL(12,2) NOT NULL,
  on_hand      INT           NOT NULL,
  reserved     INT           NOT NULL,
  CONSTRAINT uk_stock_batch UNIQUE (product_id, warehouse_id, batch_no),
  CONSTRAINT fk_batch_product FOREIGN KEY (product_id) REFERENCES product (id),
  CONSTRAINT fk_batch_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouse (id),
  CONSTRAINT ck_batch_on_hand CHECK (on_hand >= 0),
  CONSTRAINT ck_batch_reserved CHECK (reserved >= 0 AND reserved <= on_hand),
  INDEX ix_batch_expiry (product_id, warehouse_id, expiry_date)
);

CREATE TABLE goods_receipt (
  id                BIGINT AUTO_INCREMENT PRIMARY KEY,
  purchase_order_id BIGINT      NOT NULL,
  received_by       BIGINT      NOT NULL,
  received_at       DATETIME(6) NOT NULL,
  CONSTRAINT fk_receipt_order FOREIGN KEY (purchase_order_id) REFERENCES purchase_order (id),
  CONSTRAINT fk_receipt_user FOREIGN KEY (received_by) REFERENCES app_user (id)
);

CREATE TABLE goods_receipt_line (
  id                     BIGINT AUTO_INCREMENT PRIMARY KEY,
  goods_receipt_id       BIGINT NOT NULL,
  purchase_order_line_id BIGINT NOT NULL,
  batch_id               BIGINT NOT NULL,
  quantity               INT    NOT NULL,
  CONSTRAINT fk_receipt_line_receipt FOREIGN KEY (goods_receipt_id) REFERENCES goods_receipt (id),
  CONSTRAINT fk_receipt_line_po_line FOREIGN KEY (purchase_order_line_id) REFERENCES purchase_order_line (id),
  CONSTRAINT fk_receipt_line_batch FOREIGN KEY (batch_id) REFERENCES stock_batch (id),
  CONSTRAINT ck_receipt_line_qty CHECK (quantity > 0)
);

-- Every physical change of on_hand. Rows are only added, never changed.
CREATE TABLE stock_movement (
  id             BIGINT AUTO_INCREMENT PRIMARY KEY,
  batch_id       BIGINT       NOT NULL,
  movement_type  VARCHAR(20)  NOT NULL,
  quantity       INT          NOT NULL,
  reference_type VARCHAR(30)  NOT NULL,
  reference_id   BIGINT       NULL,
  reason         VARCHAR(250) NULL,
  actor_id       BIGINT       NOT NULL,
  created_at     DATETIME(6)  NOT NULL,
  CONSTRAINT fk_movement_batch FOREIGN KEY (batch_id) REFERENCES stock_batch (id),
  CONSTRAINT fk_movement_actor FOREIGN KEY (actor_id) REFERENCES app_user (id),
  CONSTRAINT ck_movement_type CHECK (movement_type IN ('RECEIPT','SALE','RETURN','WRITE_OFF','ADJUSTMENT')),
  CONSTRAINT ck_movement_qty CHECK (quantity <> 0),
  INDEX ix_movement_type_created (movement_type, created_at),
  INDEX ix_movement_created (created_at)
);

CREATE TABLE sales_order (
  id                BIGINT AUTO_INCREMENT PRIMARY KEY,
  channel           VARCHAR(20) NOT NULL,
  external_order_no VARCHAR(50) NOT NULL,
  warehouse_id      BIGINT      NOT NULL,
  status            VARCHAR(20) NOT NULL,
  placed_at         DATETIME(6) NOT NULL,
  shipped_at        DATETIME(6) NULL,
  delivered_at      DATETIME(6) NULL,
  version           BIGINT      NOT NULL,
  CONSTRAINT uk_sales_order UNIQUE (channel, external_order_no),
  CONSTRAINT fk_order_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouse (id),
  CONSTRAINT ck_order_channel CHECK (channel IN ('BLINKIT','ZEPTO','INSTAMART','OTHER')),
  CONSTRAINT ck_order_status CHECK (status IN ('RESERVED','PACKED','SHIPPED','DELIVERED','CANCELLED')),
  INDEX ix_order_status_placed (status, placed_at),
  INDEX ix_order_delivered (delivered_at)
);

CREATE TABLE sales_order_line (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id   BIGINT        NOT NULL,
  product_id BIGINT        NOT NULL,
  quantity   INT           NOT NULL,
  unit_price DECIMAL(12,2) NOT NULL,
  CONSTRAINT uk_order_line UNIQUE (order_id, product_id),
  CONSTRAINT fk_order_line_order FOREIGN KEY (order_id) REFERENCES sales_order (id),
  CONSTRAINT fk_order_line_product FOREIGN KEY (product_id) REFERENCES product (id),
  CONSTRAINT ck_order_line_qty CHECK (quantity > 0)
);

CREATE TABLE stock_allocation (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_line_id BIGINT NOT NULL,
  batch_id      BIGINT NOT NULL,
  quantity      INT    NOT NULL,
  CONSTRAINT uk_allocation UNIQUE (order_line_id, batch_id),
  CONSTRAINT fk_allocation_line FOREIGN KEY (order_line_id) REFERENCES sales_order_line (id),
  CONSTRAINT fk_allocation_batch FOREIGN KEY (batch_id) REFERENCES stock_batch (id),
  CONSTRAINT ck_allocation_qty CHECK (quantity > 0)
);

CREATE TABLE return_request (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  return_no    VARCHAR(40)  NOT NULL,
  order_id     BIGINT       NOT NULL,
  status       VARCHAR(20)  NOT NULL,
  reason       VARCHAR(250) NOT NULL,
  created_at   DATETIME(6)  NOT NULL,
  completed_at DATETIME(6)  NULL,
  version      BIGINT       NOT NULL,
  CONSTRAINT uk_return_no UNIQUE (return_no),
  CONSTRAINT fk_return_order FOREIGN KEY (order_id) REFERENCES sales_order (id),
  CONSTRAINT ck_return_status CHECK (status IN ('REQUESTED','RECEIVED','COMPLETED','REJECTED')),
  INDEX ix_return_completed (completed_at)
);

CREATE TABLE return_line (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  return_id     BIGINT        NOT NULL,
  allocation_id BIGINT        NOT NULL,
  quantity      INT           NOT NULL,
  disposition   VARCHAR(20)   NULL,
  refund_amount DECIMAL(12,2) NOT NULL,
  CONSTRAINT fk_return_line_return FOREIGN KEY (return_id) REFERENCES return_request (id),
  CONSTRAINT fk_return_line_allocation FOREIGN KEY (allocation_id) REFERENCES stock_allocation (id),
  CONSTRAINT ck_return_line_qty CHECK (quantity > 0),
  CONSTRAINT ck_return_disposition CHECK (disposition IN ('RESTOCK','DAMAGED'))
);

CREATE TABLE fee_rule (
  id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
  channel            VARCHAR(20)   NOT NULL,
  commission_percent DECIMAL(5,2)  NOT NULL,
  fixed_fee          DECIMAL(12,2) NOT NULL,
  valid_from         DATE          NOT NULL,
  valid_to           DATE          NULL,
  CONSTRAINT ck_fee_channel CHECK (channel IN ('BLINKIT','ZEPTO','INSTAMART','OTHER')),
  CONSTRAINT ck_fee_percent CHECK (commission_percent BETWEEN 0 AND 100),
  CONSTRAINT ck_fee_fixed CHECK (fixed_fee >= 0),
  CONSTRAINT ck_fee_dates CHECK (valid_to IS NULL OR valid_to >= valid_from),
  INDEX ix_fee_channel (channel, valid_from)
);

CREATE TABLE settlement_file (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  channel     VARCHAR(20)  NOT NULL,
  file_name   VARCHAR(200) NOT NULL,
  sha256      VARCHAR(64)  NOT NULL,
  imported_by BIGINT       NOT NULL,
  created_at  DATETIME(6)  NOT NULL,
  CONSTRAINT uk_settlement_sha UNIQUE (sha256),
  CONSTRAINT fk_settlement_user FOREIGN KEY (imported_by) REFERENCES app_user (id),
  CONSTRAINT ck_settlement_channel CHECK (channel IN ('BLINKIT','ZEPTO','INSTAMART','OTHER'))
);

CREATE TABLE settlement_line (
  id                BIGINT AUTO_INCREMENT PRIMARY KEY,
  file_id           BIGINT        NOT NULL,
  line_no           INT           NOT NULL,
  external_order_no VARCHAR(50)   NOT NULL,
  return_no         VARCHAR(40)   NULL,
  line_type         VARCHAR(20)   NOT NULL,
  gross             DECIMAL(12,2) NOT NULL,
  fees              DECIMAL(12,2) NOT NULL,
  net               DECIMAL(12,2) NOT NULL,
  expected_net      DECIMAL(12,2) NULL,
  difference        DECIMAL(12,2) NULL,
  match_status      VARCHAR(20)   NOT NULL,
  resolved_by       BIGINT        NULL,
  resolved_at       DATETIME(6)   NULL,
  resolution_note   VARCHAR(250)  NULL,
  CONSTRAINT uk_settlement_line UNIQUE (file_id, line_no),
  CONSTRAINT fk_settlement_line_file FOREIGN KEY (file_id) REFERENCES settlement_file (id),
  CONSTRAINT fk_settlement_line_user FOREIGN KEY (resolved_by) REFERENCES app_user (id),
  CONSTRAINT ck_settlement_type CHECK (line_type IN ('SALE','REFUND')),
  CONSTRAINT ck_settlement_match CHECK (match_status IN ('MATCHED','WRONG_AMOUNT','UNKNOWN_ORDER','DUPLICATE','NO_FEE_RULE')),
  INDEX ix_settlement_line_order (external_order_no)
);
