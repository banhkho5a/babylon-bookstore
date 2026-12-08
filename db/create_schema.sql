-- Babylon relational schema (MySQL 8).
-- Proposal deliverable: create_schema.sql.
--
--   mysql -u babylon_app -pbabylon_dev_pw babylon < db/create_schema.sql
--
-- Draft so the DAO and service layer can be written against a real schema.
-- Justin and Sashvatha own this file and should revise it. If a name or
-- constraint changes, the Java layer follows.
--
-- Course rules applied here:
--   * 10 tables (minimum 6), every column NOT NULL, InnoDB, PK and FK.
--   * BCNF: every determinant below is a candidate key.
--       User.email_address is UNIQUE, so it is a candidate key.
--       InventoryRecord.book_id is UNIQUE (1:1 with Book), so price and
--       inventory_quantity depend on a candidate key, not only on
--       inventory_record_id.
--       Payment.order_id is UNIQUE (1:1 with Orders).
--       OrderItem (order_id, book_id), CartItem (user_id, book_id), and
--       Review (user_id, book_id) are UNIQUE for the same reason: quantity,
--       price_at_purchase, and the review text depend on that pair.
--   * Orders is the order table. ORDER is a reserved word; the proposal
--     already uses Orders.
--   * The table name User matches the proposal. USER is a non-reserved
--     keyword, so the name is written in backticks.
--   * arrival_date is the expected delivery date stored when the order is
--     placed. When the order becomes Delivered, the column is updated to
--     the actual delivery date. It is never null.
--   * status is Placed, En route, Delivered, or Cancelled. A member can
--     cancel only while the status is Placed. Cancel also refunds Payment.

USE babylon;

DROP TABLE IF EXISTS Review;
DROP TABLE IF EXISTS CartItem;
DROP TABLE IF EXISTS Payment;
DROP TABLE IF EXISTS OrderItem;
DROP TABLE IF EXISTS Orders;
DROP TABLE IF EXISTS InventoryRecord;
DROP TABLE IF EXISTS BookAuthor;
DROP TABLE IF EXISTS Book;
DROP TABLE IF EXISTS Author;
DROP TABLE IF EXISTS `User`;

CREATE TABLE `User` (
  user_id        INT          NOT NULL AUTO_INCREMENT,
  first_name     VARCHAR(60)  NOT NULL,
  last_name      VARCHAR(60)  NOT NULL,
  address        VARCHAR(255) NOT NULL,
  email_address  VARCHAR(255) NOT NULL,
  password_hash  CHAR(60)     NOT NULL,
  PRIMARY KEY (user_id),
  UNIQUE KEY uq_user_email (email_address)
) ENGINE=InnoDB;

CREATE TABLE Author (
  author_id    INT          NOT NULL AUTO_INCREMENT,
  author_name  VARCHAR(120) NOT NULL,
  PRIMARY KEY (author_id),
  KEY idx_author_name (author_name)
) ENGINE=InnoDB;

CREATE TABLE Book (
  book_id       INT          NOT NULL AUTO_INCREMENT,
  title         VARCHAR(200) NOT NULL,
  genre         VARCHAR(40)  NOT NULL,
  release_date  DATE         NOT NULL,
  PRIMARY KEY (book_id),
  KEY idx_book_title (title),
  KEY idx_book_genre (genre)
) ENGINE=InnoDB;

CREATE TABLE BookAuthor (
  book_id    INT NOT NULL,
  author_id  INT NOT NULL,
  PRIMARY KEY (book_id, author_id),
  KEY idx_bookauthor_author (author_id),
  CONSTRAINT fk_bookauthor_book
    FOREIGN KEY (book_id) REFERENCES Book (book_id),
  CONSTRAINT fk_bookauthor_author
    FOREIGN KEY (author_id) REFERENCES Author (author_id)
) ENGINE=InnoDB;

CREATE TABLE InventoryRecord (
  inventory_record_id  INT           NOT NULL AUTO_INCREMENT,
  book_id              INT           NOT NULL,
  price                DECIMAL(8,2)  NOT NULL,
  inventory_quantity   INT           NOT NULL,
  PRIMARY KEY (inventory_record_id),
  UNIQUE KEY uq_inventory_book (book_id),
  CONSTRAINT fk_inventory_book
    FOREIGN KEY (book_id) REFERENCES Book (book_id),
  CONSTRAINT chk_inventory_price CHECK (price >= 0),
  CONSTRAINT chk_inventory_qty CHECK (inventory_quantity >= 0)
) ENGINE=InnoDB;

CREATE TABLE Orders (
  order_id       INT          NOT NULL AUTO_INCREMENT,
  user_id        INT          NOT NULL,
  order_date     DATE         NOT NULL,
  arrival_date   DATE         NOT NULL,
  status         VARCHAR(20)  NOT NULL,
  PRIMARY KEY (order_id),
  KEY idx_orders_user (user_id),
  KEY idx_orders_status (status),
  CONSTRAINT fk_orders_user
    FOREIGN KEY (user_id) REFERENCES `User` (user_id),
  CONSTRAINT chk_order_status CHECK (
    status IN ('Placed', 'En route', 'Delivered', 'Cancelled')
  ),
  CONSTRAINT chk_arrival_after_order CHECK (arrival_date >= order_date)
) ENGINE=InnoDB;

CREATE TABLE OrderItem (
  order_item_id      INT           NOT NULL AUTO_INCREMENT,
  book_id            INT           NOT NULL,
  order_id           INT           NOT NULL,
  quantity           INT           NOT NULL,
  price_at_purchase  DECIMAL(8,2)  NOT NULL,
  PRIMARY KEY (order_item_id),
  UNIQUE KEY uq_orderitem_order_book (order_id, book_id),
  KEY idx_orderitem_book (book_id),
  CONSTRAINT fk_orderitem_book
    FOREIGN KEY (book_id) REFERENCES Book (book_id),
  CONSTRAINT fk_orderitem_order
    FOREIGN KEY (order_id) REFERENCES Orders (order_id),
  CONSTRAINT chk_orderitem_qty CHECK (quantity > 0),
  CONSTRAINT chk_orderitem_price CHECK (price_at_purchase >= 0)
) ENGINE=InnoDB;

CREATE TABLE Payment (
  payment_id      INT           NOT NULL AUTO_INCREMENT,
  order_id        INT           NOT NULL,
  payment_method  VARCHAR(20)   NOT NULL,
  amount          DECIMAL(10,2) NOT NULL,
  payment_status  VARCHAR(20)   NOT NULL,
  PRIMARY KEY (payment_id),
  UNIQUE KEY uq_payment_order (order_id),
  CONSTRAINT fk_payment_order
    FOREIGN KEY (order_id) REFERENCES Orders (order_id),
  CONSTRAINT chk_payment_method CHECK (payment_method IN ('card', 'paypal')),
  CONSTRAINT chk_payment_amount CHECK (amount >= 0),
  CONSTRAINT chk_payment_status CHECK (payment_status IN ('paid', 'refunded'))
) ENGINE=InnoDB;

CREATE TABLE CartItem (
  cart_item_id  INT NOT NULL AUTO_INCREMENT,
  book_id       INT NOT NULL,
  user_id       INT NOT NULL,
  quantity      INT NOT NULL,
  PRIMARY KEY (cart_item_id),
  UNIQUE KEY uq_cart_user_book (user_id, book_id),
  KEY idx_cart_book (book_id),
  CONSTRAINT fk_cart_book
    FOREIGN KEY (book_id) REFERENCES Book (book_id),
  CONSTRAINT fk_cart_user
    FOREIGN KEY (user_id) REFERENCES `User` (user_id),
  CONSTRAINT chk_cart_qty CHECK (quantity > 0)
) ENGINE=InnoDB;

CREATE TABLE Review (
  review_id   INT           NOT NULL AUTO_INCREMENT,
  book_id     INT           NOT NULL,
  user_id     INT           NOT NULL,
  rating      TINYINT       NOT NULL,
  body_text   VARCHAR(2000) NOT NULL,
  post_date   DATE          NOT NULL,
  PRIMARY KEY (review_id),
  UNIQUE KEY uq_review_user_book (user_id, book_id),
  KEY idx_review_book (book_id),
  CONSTRAINT fk_review_book
    FOREIGN KEY (book_id) REFERENCES Book (book_id),
  CONSTRAINT fk_review_user
    FOREIGN KEY (user_id) REFERENCES `User` (user_id),
  CONSTRAINT chk_review_rating CHECK (rating BETWEEN 1 AND 5)
) ENGINE=InnoDB;
