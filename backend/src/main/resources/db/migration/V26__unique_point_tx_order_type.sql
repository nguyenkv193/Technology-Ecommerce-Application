-- =========================================================
-- FLYWAY MIGRATION V26: UNIQUE POINT TRANSACTION PER ORDER & TYPE
-- Prevent concurrent double-earn or double-refund for the same order.
-- =========================================================

CREATE UNIQUE INDEX IF NOT EXISTS uq_point_tx_order_type
    ON point_transactions(order_id, type)
    WHERE order_id IS NOT NULL;
