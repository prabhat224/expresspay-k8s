-- Users and permissions, one user per service.
-- 'change_me' is a placeholder. Never save real passwords in this file.
-- IF NOT EXISTS keeps the password of a user that already exists.

CREATE USER IF NOT EXISTS 'merchant_svc'@'%'     IDENTIFIED BY 'change_me';
CREATE USER IF NOT EXISTS 'order_svc'@'%'        IDENTIFIED BY 'change_me';
CREATE USER IF NOT EXISTS 'payment_svc'@'%'      IDENTIFIED BY 'change_me';
CREATE USER IF NOT EXISTS 'notification_svc'@'%' IDENTIFIED BY 'change_me';
CREATE USER IF NOT EXISTS 'pg_svc'@'%'           IDENTIFIED BY 'change_me';

-- merchant-service
GRANT SELECT, INSERT, UPDATE ON expresspay_v2.merchant_account         TO 'merchant_svc'@'%';
GRANT SELECT, INSERT, UPDATE ON expresspay_v2.merchant_keys            TO 'merchant_svc'@'%';
GRANT SELECT, INSERT, UPDATE ON expresspay_v2.merchant_encryption_keys TO 'merchant_svc'@'%';

-- order-service
GRANT SELECT ON expresspay_v2.merchant_account   TO 'order_svc'@'%';
GRANT SELECT ON expresspay_v2.merchant_keys      TO 'order_svc'@'%';
GRANT SELECT ON expresspay_v2.transaction_detail TO 'order_svc'@'%';
GRANT SELECT ON expresspay_v2.tracking_info      TO 'order_svc'@'%';
GRANT SELECT, INSERT, UPDATE ON expresspay_v2.merchant_orders TO 'order_svc'@'%';

-- payment-service
GRANT SELECT ON expresspay_v2.merchant_account         TO 'payment_svc'@'%';
GRANT SELECT ON expresspay_v2.merchant_keys            TO 'payment_svc'@'%';
GRANT SELECT ON expresspay_v2.merchant_encryption_keys TO 'payment_svc'@'%';
GRANT SELECT, INSERT, UPDATE ON expresspay_v2.payment_gateway          TO 'payment_svc'@'%';
GRANT SELECT, INSERT, UPDATE ON expresspay_v2.payment_method_type      TO 'payment_svc'@'%';
GRANT SELECT, INSERT, UPDATE ON expresspay_v2.payment_method           TO 'payment_svc'@'%';
GRANT SELECT, INSERT, UPDATE ON expresspay_v2.gateway_payment_method   TO 'payment_svc'@'%';
GRANT SELECT, INSERT, UPDATE ON expresspay_v2.merchant_gateway_account TO 'payment_svc'@'%';
GRANT SELECT, INSERT, UPDATE ON expresspay_v2.transaction_detail       TO 'payment_svc'@'%';
GRANT SELECT, INSERT, UPDATE ON expresspay_v2.tracking_info            TO 'payment_svc'@'%';
GRANT SELECT, UPDATE (status, payment_method_type, payment_method, version, updated_at)
  ON expresspay_v2.merchant_orders TO 'payment_svc'@'%';
GRANT INSERT ON expresspay_v2.notification_event TO 'payment_svc'@'%';

-- notification-service
GRANT SELECT ON expresspay_v2.merchant_account TO 'notification_svc'@'%';
GRANT SELECT, UPDATE ON expresspay_v2.notification_event TO 'notification_svc'@'%';

-- pg-service
GRANT SELECT, INSERT, UPDATE ON pg_db.* TO 'pg_svc'@'%';
