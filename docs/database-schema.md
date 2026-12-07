# FoodHub database schema (implementation specification)

> Audit note: This is the requested schema design, not a schema currently installed in a running database. The repository presently contains no JPA entity classes or database migrations.

Store currency as integer minor units (cents). Use InnoDB, UTF-8 (`utf8mb4`), UTC timestamps, foreign keys and indexes as shown. Credentials are BCrypt hashes only; do not store plaintext passwords or payment-card data.

| Table | Main columns and constraints |
|---|---|
| `users` | `id` PK; `email` unique/not null; `password_hash`; `full_name`; `phone`; `role` enum CUSTOMER/RESTAURANT_OWNER/DELIVERY_PARTNER/ADMIN; `enabled`; timestamps |
| `restaurants` | `id` PK; `owner_id` FK users; name, cuisine, address, description, image_url, active, delivery_minutes, delivery_fee_cents; index active/name/cuisine |
| `food_categories` | `id` PK; `restaurant_id` FK; name; unique (`restaurant_id`,`name`) |
| `menu_items` | `id` PK; `category_id` FK; name, description, price_cents, image_url, vegetarian, available; index category/available/name |
| `customer_orders` | `id` PK; `customer_id` FK users; `restaurant_id` FK; delivery_address; status; subtotal/delivery_fee/total cents; created_at; indexes customer+created_at, restaurant+status |
| `order_lines` | `id` PK; `order_id` FK; `menu_item_id` FK; immutable `item_name_snapshot`, `unit_price_cents`, quantity; index order_id |
| `payments` | `id` PK; `order_id` unique FK; provider; status; transaction_reference; amount_cents; created_at; mock provider only in this release |
| `delivery_assignments` | `id` PK; `order_id` unique FK; `partner_id` FK users; status; assigned_at, delivered_at; index partner+status |
| `reviews` | `id` PK; `customer_id` FK; `restaurant_id` FK; `order_id` unique FK; rating CHECK 1–5; comment; created_at; unique customer+restaurant (or revise if repeat-order reviews are supported) |

## Relationship overview

One owner may manage many restaurants. One restaurant has many categories, menu items (through categories), orders, and reviews. One customer places many orders and may submit reviews. Each order belongs to exactly one restaurant and customer and contains one or more order lines. Each line references the menu item and retains name/price snapshots. An order has at most one payment and one delivery assignment. Each delivery assignment has one partner. User roles are stored once on users; avoid duplicating role-specific user tables until role-specific attributes require them.

## Required transaction rules

Create an order and its order lines in one transaction; compute all amounts from current menu prices on the server, never from client totals. Payment creation/settlement is idempotent by order. A delivery assignment can only be created after the owner marks an order ready for pickup. Reviews require a delivered order owned by the authenticated customer. Enforce valid state transitions in application logic and audit them. Add indexes for every FK and common status/date filters.
