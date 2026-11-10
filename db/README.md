# Database scripts

Run them in number order against MySQL 8:

| File | What it does | Owner |
|---|---|---|
| `00_setup.sql` | Creates the `babylon` database and the `babylon_app` login. Run as root, once per machine. | An |
| `01_schema.sql` | `CREATE TABLE` statements: PKs, FKs, `NOT NULL` on every column. | Justin, Sashvatha (due Nov 15) |
| `02_seed.sql` | Fictional sample data: at least 15 rows in every table. | Justin, Sashvatha (due Nov 15) |

```bash
mysql -u root -p < db/00_setup.sql
mysql -u babylon_app -pbabylon_dev_pw babylon < db/01_schema.sql
mysql -u babylon_app -pbabylon_dev_pw babylon < db/02_seed.sql
```

Make `01_schema.sql` start with `DROP TABLE IF EXISTS ...` (children first) so it can be rerun at any time.

## Course rules for the schema

- At least 6 tables (we are a group of three); we have 10.
- At least 15 rows in each table.
- **No NULL values in any column.** Declare every column `NOT NULL`.
- Every relation in BCNF.

## Naming notes before writing `01_schema.sql`

- `ORDER` is a reserved word in MySQL, so `CREATE TABLE Order` fails unless you quote it with backticks everywhere. Name the table `Orders`, or `CustomerOrder`.
- `USER` is a keyword too. It works as a table name, but `Member` avoids the problem and matches the proposal ("members-only storefront").
- `Order.arrival_date` has no real value until an order ships, and the course forbids NULLs. Either store an estimated arrival date that is set when the order is placed, or move shipping into its own table.
- `InventoryRecord.book_id` should be `UNIQUE`; that is what enforces the 1:1 with `Book`.
