# Database scripts

Run them in number order against MySQL 8:

| File | What it does | Owner |
|---|---|---|
| `00_setup.sql` | Creates the `babylon` database and the `babylon_app` login. Run as root, once per machine. | An |
| `01_schema.sql` | `CREATE TABLE` statements: PKs, FKs, `NOT NULL` on every column. Proposal name: `create_schema.sql`. | Justin, Sashvatha (due Nov 15) |
| `02_seed.sql` | Fictional sample data: at least 15 rows in every table. Proposal name: `initialize_data.sql`. | Justin, Sashvatha (due Nov 15) |
| `03_queries.sql` | Search, update, delete, and reporting queries. Writes roll back. | Justin, Sashvatha (due Nov 22) |

```bash
mysql -u root -p < db/00_setup.sql
mysql -u babylon_app -pbabylon_dev_pw babylon < db/01_schema.sql
mysql -u babylon_app -pbabylon_dev_pw babylon < db/02_seed.sql
mysql -u babylon_app -pbabylon_dev_pw babylon < db/03_queries.sql
```

`01_schema.sql` starts with `DROP TABLE IF EXISTS ...` (children first) so it can be rerun. `02_seed.sql` clears the tables and reloads them. `03_queries.sql` only needs to be run when you want to see the query results.

A first draft of `01_schema.sql`, `02_seed.sql`, and `03_queries.sql` is in this folder so the DAO and service layer can be written against a real schema. Justin and Sashvatha still own those files. If they change a table or column, the Java layer changes with it.

## Course rules for the schema

- At least 6 tables (we are a group of three); we have 10.
- At least 15 rows in each table.
- **No NULL values in any column.** Declare every column `NOT NULL`.
- Every relation in BCNF.

## Choices in the current draft

These match the proposal except where a course rule required a decision:

- The order table is `Orders`, as in the latest proposal. `ORDER` is a reserved word.
- The member table is `User`, as in the proposal. `USER` is a non-reserved keyword, so statements quote it.
- `arrival_date` is the expected delivery date saved when the order is placed. When the order becomes `Delivered`, that column is updated to the actual date. It stays `NOT NULL`.
- Order status is `Placed`, `En route`, `Delivered`, or `Cancelled`. A member can cancel only while the status is `Placed`.
- The stock column on `InventoryRecord` is `inventory_quantity`.
- `InventoryRecord.book_id` and `Payment.order_id` are `UNIQUE`, which is what makes those relationships 1:1.
- `OrderItem (order_id, book_id)`, `CartItem (user_id, book_id)`, and `Review (user_id, book_id)` are `UNIQUE`, so those determinants are candidate keys (BCNF).
- Every seed password is `bookstore1`, stored as a BCrypt hash. Book 1's current price is 18.00; older orders stored 16.50 in `price_at_purchase`.
