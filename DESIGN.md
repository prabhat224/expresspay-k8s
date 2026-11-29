# ExpressPay: Design

## 1. Services

| Service | Port | Responsibility |
|---|---|---|
| merchant-service | 8081 | Onboard merchants, issue API keys, create encryption keys |
| order-service | 8082 | Create orders, report order status |
| payment-service | 8083 | Gateways, payment methods, merchant gateway accounts, payments, PG callbacks |
| notification-service | 8084 | Deliver webhooks to merchants, with retries |
| pg-service | 8085 | Dummy payment gateway with a checkout page |

Supporting pieces: MySQL, and a local KMS emulator.

Databases: `expresspay_v2` is shared by our four services. `pg_db` belongs to pg-service only, because it plays an outside company.

## 2. Table ownership

One service writes each table. Others may read it.

| Table | Owner (writes) | Also used by |
|---|---|---|
| merchant_account | merchant | order, payment, notification (read) |
| merchant_encryption_keys | merchant | payment (read) |
| merchant_keys | merchant | order, payment (read) |
| payment_gateway | payment | |
| payment_method_type | payment | |
| payment_method | payment | |
| gateway_payment_method | payment | |
| merchant_gateway_account | payment | |
| transaction_detail | payment | order (read) |
| tracking_info | payment | order (read) |
| merchant_orders | order | payment (read, and updates status and payment method) |
| notification_event | notification | payment (inserts new events) |
| pg_account, pg_payment | pg | |

## 3. How tables connect

```
merchant_encryption_keys ──1:1── merchant_account
merchant_account ──1:N── merchant_keys
merchant_account ──1:N── merchant_gateway_account ──N:1── payment_gateway
merchant_account ──1:N── merchant_orders ──1:N── transaction_detail

payment_method_type ──1:N── payment_method
payment_method ──1:N── gateway_payment_method ──N:1── payment_gateway
merchant_gateway_account.supported_payment_methods ··· gateway_payment_method.id (JSON list, no foreign key)

transaction_detail ──1:1── tracking_info
transaction_detail ──1:N── notification_event
```

## 4. Schema

Every table has these columns, so they are not repeated below:

| Column | Type | Use |
|---|---|---|
| created_at | DATETIME(3) | When the row was created (UTC) |
| updated_at | DATETIME(3) | When the row last changed (UTC) |

`id` is `BIGINT AUTO_INCREMENT PRIMARY KEY`. Configuration tables use `is_active`. Only orders, transactions, notifications and PG payments have a `status`, because they move through states.

### 4.1 Merchant tables

#### merchant_encryption_keys
One data key per merchant, used to encrypt that merchant's gateway credentials.

| Column | Type | Use |
|---|---|---|
| id | BIGINT PK | Referenced by merchant_account.encryption_key_id |
| kms_key_id | VARCHAR(255) | Which KMS master key protects the data key |
| encrypted_data_key | VARBINARY(512) | The data key, encrypted by KMS. The plain key is never stored |
| is_active | BOOLEAN | Whether the key may be used |

#### merchant_account
One row per merchant.

| Column | Type | Use |
|---|---|---|
| id | BIGINT PK | Internal reference used by other tables |
| merchant_id | VARCHAR(40) | Public merchant identifier |
| merchant_name | VARCHAR(150) | Business name |
| webhook_url | VARCHAR(500), optional | Where payment results are sent |
| encryption_key_id | BIGINT FK | The merchant's encryption key |
| is_active | BOOLEAN | Inactive merchants are rejected |

Indexes: unique `merchant_id`. No index is declared on `encryption_key_id`; MySQL adds a plain one automatically for the foreign key. merchant-service ensures each merchant gets its own key.

The link goes one way, from account to key. During onboarding the key is inserted first, then the account, in one database transaction.

#### merchant_keys
API keys. A merchant can have several.

| Column | Type | Use |
|---|---|---|
| id | BIGINT PK | Internal ID |
| merchant_account_id | BIGINT FK | Owner of the key |
| key_prefix | VARCHAR(20) | Non-secret key ID, sent as the Basic auth username, used to find the row |
| key_hash | BINARY(32) | SHA-256 of the secret (the Basic auth password). The secret itself is never stored |
| is_active | BOOLEAN | Set to false to revoke |

Indexes: unique `key_prefix` (searched on every merchant request); `merchant_account_id`.

### 4.2 Payment configuration tables

#### payment_gateway

| Column | Type | Use |
|---|---|---|
| id | BIGINT PK | Internal ID |
| gateway_code | VARCHAR(30) | Stable code, e.g. MOCKPG |
| gateway_name | VARCHAR(100) | Display name |
| is_active | BOOLEAN | Turns the gateway on or off |

Indexes: unique `gateway_code`.

Gateway URLs are not stored in the database. payment-service reads them from configuration, keyed by `gateway_code`, so each environment can use its own (a Kubernetes ConfigMap later):

```yaml
gateways:
  MOCKPG:
    base-url: ${MOCKPG_BASE_URL:http://localhost:8085}
    create-path: /pg/v1/payments
    status-path: /pg/v1/payments/{pgPaymentId}
    capture-path: /pg/v1/payments/{pgPaymentId}/capture
```

#### payment_method_type (level 1)

| Column | Type | Use |
|---|---|---|
| id | BIGINT PK | Internal ID |
| type_code | VARCHAR(30) | CARD, WALLET |
| type_name | VARCHAR(100) | Display name |
| is_active | BOOLEAN | Turns the whole type on or off |

Indexes: unique `type_code`.

#### payment_method (level 2)
A row here is what allows a method under a type.

| Column | Type | Use |
|---|---|---|
| id | BIGINT PK | Internal ID |
| payment_method_type_id | BIGINT FK | The type it belongs to |
| method_code | VARCHAR(30) | VISA, MASTERCARD, RUPAY, DINERS, APPLE_PAY, GOOGLE_PAY, SAMSUNG_PAY |
| method_name | VARCHAR(100) | Display name |
| is_active | BOOLEAN | Turns the method on or off |

Indexes: unique `method_code`; `payment_method_type_id`.

#### gateway_payment_method (level 3)
Which methods each gateway supports.

| Column | Type | Use |
|---|---|---|
| id | BIGINT PK | Internal ID |
| payment_gateway_id | BIGINT FK | Gateway |
| payment_method_id | BIGINT FK | Supported method |
| is_active | BOOLEAN | Turns this support on or off |

Indexes: unique `(payment_gateway_id, payment_method_id)`; `payment_method_id`.

#### merchant_gateway_account (MGA)

| Column | Type | Use |
|---|---|---|
| id | BIGINT PK | Internal ID |
| mga_id | VARCHAR(40) | Public identifier |
| merchant_account_id | BIGINT FK | Merchant |
| payment_gateway_id | BIGINT FK | Gateway |
| account_name | VARCHAR(150) | Merchant's label for the account |
| encrypted_credentials | VARBINARY(2048) | IV plus AES-256-GCM encrypted credentials |
| supported_payment_methods | JSON | Enabled gateway_payment_method IDs, e.g. `[1, 2, 5]` |
| is_active | BOOLEAN | Turns the account on or off |

Indexes: unique `mga_id`; unique `(merchant_account_id, payment_gateway_id, account_name)`; `payment_gateway_id`.

The database cannot enforce foreign keys inside JSON, so payment-service must check `supported_payment_methods`:
- when saving: every ID exists, is active and belongs to this MGA's gateway
- when paying: the chosen method is in the list and still active

To disable a method for an account, remove its ID from the list.

#### When is a method usable?
Only when **every level** is active. Disabling a parent never changes child rows or MGA lists; the check happens at read time, so enabling the parent again restores them.

```sql
SELECT mga.id AS mga_pk, pmt.type_code, pm.method_code
FROM merchant_gateway_account mga
JOIN payment_gateway pg         ON pg.id = mga.payment_gateway_id
JOIN gateway_payment_method gpm ON gpm.payment_gateway_id = pg.id
  AND JSON_CONTAINS(mga.supported_payment_methods, CAST(gpm.id AS JSON))
JOIN payment_method pm          ON pm.id = gpm.payment_method_id
JOIN payment_method_type pmt    ON pmt.id = pm.payment_method_type_id
WHERE mga.merchant_account_id = ?
  AND mga.is_active AND pg.is_active AND gpm.is_active
  AND pm.is_active  AND pmt.is_active
ORDER BY mga.id;
```

Both `GET /api/v1/payment-options` and `POST /api/v1/payments` use this same query (the latter also filters by the chosen method).

### 4.3 Order table

#### merchant_orders

| Column | Type | Use |
|---|---|---|
| id | BIGINT PK | Internal ID |
| order_id | VARCHAR(100) | The merchant's order ID, sent by the merchant. Unique per merchant |
| merchant_account_id | BIGINT FK | Merchant |
| amount | DECIMAL(15,2) | Amount to pay |
| currency | VARCHAR(3) | e.g. INR |
| status | VARCHAR(30) | See section 5 |
| payment_method_type | VARCHAR(30), optional | Type code used in the latest attempt, e.g. CARD |
| payment_method | VARCHAR(30), optional | Method code used in the latest attempt, e.g. VISA |
| return_url | VARCHAR(1000) | Where the browser goes after payment |
| metadata | JSON, optional | Billing address, shipping address, customer details |
| version | BIGINT | Detects two updates happening at once |

Indexes: unique `(merchant_account_id, order_id)` (no duplicate orders; two merchants may use the same ID); `(merchant_account_id, created_at)`.

#### order_id is the only order identifier
Every order operation uses the merchant's `order_id`: routes, payments, status checks, transaction links and webhooks.
- All lookups filter by **both** `merchant_account_id` and `order_id`. The merchant comes from authentication, never from the request body.
- Admin routes have no merchant login, so they pass `merchantId` with `orderId`.
- `order_id` appears in URLs, so only letters, digits, `-` and `_` are accepted.
- The internal `id` is never exposed or used to reference an order.

### 4.4 Transaction table

#### transaction_detail
One row per payment attempt. Retrying keeps the same `order_id` and creates a new row.

| Column | Type | Use |
|---|---|---|
| transaction_id | BIGINT AUTO_INCREMENT PK | External transaction ID, used in APIs and sent to the PG |
| transaction_uuid | VARCHAR(36) | Unique per attempt, also returned in API responses |
| order_id | VARCHAR(100) FK | With merchant_account_id, references the order |
| merchant_account_id | BIGINT FK | Merchant who made the payment |
| payment_method_type | VARCHAR(30) | Type code used, e.g. CARD |
| payment_method | VARCHAR(30) | Method code used, e.g. VISA |
| amount | DECIMAL(15,2) | Amount of this attempt |
| currency | VARCHAR(3) | Currency |
| status | VARCHAR(30) | See section 5 |
| gateway_transaction_id | VARCHAR(150), optional | PG's ID for this payment |
| failure_code | VARCHAR(50), optional | Machine-readable reason |
| failure_message | VARCHAR(255), optional | Readable reason |
| redirect_url | VARCHAR(1000), optional | PG checkout page |
| idempotency_key | VARCHAR(100) | A repeated request returns the same attempt |
| expires_at | DATETIME(3) | When an unfinished attempt is abandoned |
| version | BIGINT | Detects two updates happening at once |

Indexes:
- unique `transaction_uuid`
- unique `(merchant_account_id, idempotency_key)`
- `(merchant_account_id, order_id)` to list an order's attempts
- `gateway_transaction_id`
- `(status, expires_at)` to find abandoned attempts

#### tracking_info
Extra details about a transaction, one row per transaction.

| Column | Type | Use |
|---|---|---|
| id | BIGINT PK | Internal ID |
| transaction_id | BIGINT FK | The transaction |
| metadata | JSON | MGA used, card last 4, card brand and other payment details |

```json
{ "merchantGatewayAccountId": 12, "cardLast4": "1111", "cardBrand": "VISA" }
```

Indexes: unique `transaction_id`.

The row is created with the transaction, because capture and status checks need the MGA. Card details are added when the PG callback arrives. Full card numbers and CVVs are never stored.

#### One active attempt per order
Enforced by payment-service in one database transaction (READ COMMITTED isolation):
1. Lock the order: `SELECT status FROM merchant_orders WHERE merchant_account_id = ? AND order_id = ? FOR UPDATE`
2. Reject if the order is AUTHORIZED or CHARGED
3. Reject if any attempt for the order is PENDING
4. Insert the transaction and tracking_info, set the order to NEW, commit

The order stays NEW while an attempt is pending, so its status alone cannot block a second attempt. The lock makes a second request wait, and it then finds the PENDING attempt.

### 4.5 Notification table

#### notification_event

| Column | Type | Use |
|---|---|---|
| id | BIGINT PK | Internal ID |
| event_uuid | VARCHAR(36) | Lets the merchant ignore repeats |
| merchant_account_id | BIGINT FK | Receiver |
| transaction_id | BIGINT FK | Transaction that changed |
| event_status | VARCHAR(30) | Transaction status being reported |
| webhook_url | VARCHAR(500) | Destination at the time of the event |
| payload | JSON | Body to send |
| status | VARCHAR(20) | PENDING, DELIVERED, FAILED |
| attempts | INT | Tries so far |
| next_attempt_at | DATETIME(3) | When to try next |
| last_response_code | INT, optional | Merchant's last HTTP reply |

Indexes: unique `event_uuid`; unique `(transaction_id, event_status)`; `(status, next_attempt_at)`.

payment-service inserts the event in the same database transaction as the status change. notification-service picks due rows using `FOR UPDATE SKIP LOCKED`, so several copies can work without taking the same row.

### 4.6 PG tables (`pg_db`)

#### pg_account

| Column | Type | Use |
|---|---|---|
| id | BIGINT PK | Internal ID |
| api_key | VARCHAR(64) | Identifies the caller |
| secret_hash | BINARY(32) | Verifies the caller's secret |
| webhook_secret | VARCHAR(128) | Signs callbacks. Plain text is acceptable only because this PG is a dummy |
| is_active | BOOLEAN | Turns the account on or off |

Indexes: unique `api_key`.

#### pg_payment

| Column | Type | Use |
|---|---|---|
| id | BIGINT PK | Internal ID |
| pg_payment_id | VARCHAR(40) | PG's public ID |
| pg_account_id | BIGINT FK | Account |
| reference_id | BIGINT | Our transaction_id |
| amount | DECIMAL(15,2) | Amount shown on the page |
| currency | VARCHAR(3) | Currency |
| order_snapshot | JSON | Order details shown on the page |
| status | VARCHAR(30) | Outcome chosen in the dropdown |
| card_last4 | VARCHAR(4), optional | From the test card entered |
| card_brand | VARCHAR(30), optional | From the test card entered |
| callback_url | VARCHAR(1000) | Server-to-server result |
| return_url | VARCHAR(1000) | Browser redirect |

Indexes: unique `pg_payment_id`; unique `(pg_account_id, reference_id)`.

## 5. States

| State | Transaction | Order | Meaning |
|---|---|---|---|
| NEW | | yes | No result yet: no attempt, or one is pending |
| PENDING | yes | | Waiting for the PG result |
| AUTHORIZED | yes | yes | Money reserved, not yet taken |
| CHARGED | yes | yes | Money taken. Final |
| DECLINED | yes | yes | PG refused |
| AUTHENTICATION_FAILED | yes | yes | Customer could not be verified |
| AUTHORIZATION_FAILED | yes | yes | Bank did not approve |
| EXPIRED | yes | yes | Customer never finished |

```
Transaction:  PENDING → AUTHORIZED → CHARGED
              PENDING → CHARGED | DECLINED | AUTHENTICATION_FAILED | AUTHORIZATION_FAILED | EXPIRED

Order:        NEW → same result as the latest attempt
              failed or expired → NEW (retry, new transaction row)
```

## 6. Routes

Auth is HTTP Basic (`Authorization: Basic base64(username:password)`):
- **Merchant:** username = `key_prefix`, password = the key's secret
- **Admin:** username and password supplied through configuration
- **PG key and secret:** username = PG `api_key`, password = PG secret

Every service also exposes `/actuator/health/liveness` and `/actuator/health/readiness` for Kubernetes.

### merchant-service

| Route | Auth | Use |
|---|---|---|
| POST /api/v1/merchants | Admin | Onboard in one call: takes `merchantId`, `merchantName`, optional `webhookUrl`; creates data key, merchant and first API key; returns the secret once. Duplicate ID: 409 |
| GET /api/v1/merchants/{merchantId} | Admin | View a merchant |
| PATCH /api/v1/merchants/{merchantId} | Admin | Change name, webhook or is_active |
| POST /api/v1/merchants/{merchantId}/keys | Admin | Issue another API key |
| DELETE /api/v1/merchants/{merchantId}/keys/{prefix} | Admin | Revoke a key |

### payment-service

| Route | Auth | Use |
|---|---|---|
| POST, GET /api/v1/gateways | Admin | Add and list gateways |
| POST, GET /api/v1/payment-method-types | Admin | Add and list types |
| POST, GET /api/v1/payment-methods | Admin | Add and list methods under a type |
| POST, GET /api/v1/gateways/{code}/payment-methods | Admin | Set and list what a gateway supports |
| POST, GET /api/v1/gateway-accounts | Admin | Create (encrypts credentials) and list MGAs |
| PATCH /api/v1/gateway-accounts/{mgaId} | Admin | Update credentials or is_active |
| PUT /api/v1/gateway-accounts/{mgaId}/payment-methods | Admin | Replace the MGA's supported_payment_methods list |
| GET /api/v1/payment-options | Merchant | Methods this merchant can offer |
| POST /api/v1/payments | Merchant | Start an attempt for an order, return redirect URL. Needs `Idempotency-Key` |
| GET /api/v1/payments/{transactionId} | Merchant | View one attempt |
| POST /api/v1/payments/{transactionId}/capture | Merchant | Charge an authorized payment |
| POST /api/v1/callbacks/{gatewayCode} | HMAC signature | Receive the PG result |
| GET /api/v1/payments/{transactionId}/return | None | Browser comes back, forwarded to return_url. Never changes status |

### order-service

| Route | Auth | Use |
|---|---|---|
| POST /api/v1/orders | Merchant | Create an order |
| GET /api/v1/orders/{orderId}/status | Merchant | Order status and all its attempts |

A merchant can only see its own orders and payments.

### notification-service

| Route | Auth | Use |
|---|---|---|
| GET /api/v1/notifications?merchantId=&orderId= | Admin | Check webhook delivery |

### pg-service

| Route | Auth | Use |
|---|---|---|
| POST /pg/v1/accounts | Admin | Create dummy gateway credentials |
| POST /pg/v1/payments | PG key and secret | Create a payment, return checkout URL |
| GET /pg/v1/payments/{pgPaymentId} | PG key and secret | Ask for the status if a callback is missing |
| POST /pg/v1/payments/{pgPaymentId}/capture | PG key and secret | Charge an authorized payment |
| GET /pg/checkout/{pgPaymentId} | None | Page with order details and outcome dropdown |
| POST /pg/checkout/{pgPaymentId} | None | Save the outcome, send callback, redirect browser |

## 7. Flows

### Onboarding
1. merchant-service asks KMS for a new data key.
2. It saves the encrypted data key, then the merchant account, then the first API key hash.
3. An MGA is created through payment-service: it asks KMS to decrypt the data key, encrypts the credentials and saves them.

### Payment
1. Merchant creates an order. Status NEW.
2. Merchant starts a payment with a method.
3. payment-service picks the oldest usable MGA (lowest id) that supports it.
4. It locks the order, checks no attempt is active, saves the transaction (PENDING) and tracking_info, then commits. The order stays NEW.
5. It reads the merchant's encryption key, decrypts it with KMS, and decrypts the MGA credentials.
6. It calls the PG and returns the redirect URL. No database transaction is held open during this call.
7. Customer picks an outcome on the PG page.
8. PG sends a signed callback to payment-service.
9. payment-service verifies it, then updates the transaction, tracking_info, the order and the notification event together. A repeated callback changes nothing.
10. notification-service sends the webhook, retrying with increasing delays.

### Missed callback
payment-service periodically asks the PG about old PENDING attempts, and marks them EXPIRED if unfinished.

## 8. KMS locally

The master key lives in KMS and never leaves it. We store only encrypted data keys. Locally we use a KMS emulator that accepts AWS SDK calls, so moving to AWS KMS is mainly a configuration change. The emulator is chosen when we reach that step. payment-service may cache a decrypted key briefly in memory to limit KMS calls under load.
