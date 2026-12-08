-- Search, update, delete, and reporting queries for Babylon.
--
--   mysql -u babylon_app -pbabylon_dev_pw babylon < db/sample_queries.sql
--
-- SELECT statements use session variables where the DAO will bind a
-- PreparedStatement placeholder (?). The write section is one transaction
-- that ends in ROLLBACK, so running this file does not change the seed.
--
-- Login does not compare passwords in SQL. The DAO loads password_hash and
-- the service calls BCrypt.checkpw.
--
-- A review is allowed only for a book on one of that member's Delivered
-- orders. Cancelling an order is allowed only while status is still 'Placed'.
-- Placing an order writes Orders, OrderItem, and Payment, then decrements
-- InventoryRecord.inventory_quantity and clears that member's CartItem,
-- in one transaction. Marking an order Delivered also writes the actual
-- date into arrival_date.

USE babylon;

SET @title_query = 'Orchard';
SET @author_query = 'Cho';
SET @genre = 'Fantasy';
SET @book_id = 1;
SET @user_id = 1;
SET @email = 'ava.nguyen@example.com';
SET @password_hash = '$2a$10$I3P3o2Jnsb6UBuSi93lHNeXfOhaQGhwKaTwt23X9.QiVBbG2zPqm.';

-- ---------------------------------------------------------------------------
-- Search
-- ---------------------------------------------------------------------------

SELECT 'search books by title' AS query_name;
SELECT b.book_id, b.title, b.genre, i.price, i.inventory_quantity
FROM Book b
JOIN InventoryRecord i ON i.book_id = b.book_id
WHERE b.title LIKE CONCAT('%', @title_query, '%')
ORDER BY b.title;

SELECT 'search books by author' AS query_name;
SELECT DISTINCT b.book_id, b.title, b.genre, a.author_name, i.price, i.inventory_quantity
FROM Book b
JOIN InventoryRecord i ON i.book_id = b.book_id
JOIN BookAuthor ba ON ba.book_id = b.book_id
JOIN Author a ON a.author_id = ba.author_id
WHERE a.author_name LIKE CONCAT('%', @author_query, '%')
ORDER BY b.title;

SELECT 'search books by genre' AS query_name;
SELECT b.book_id, b.title, b.release_date, i.price, i.inventory_quantity
FROM Book b
JOIN InventoryRecord i ON i.book_id = b.book_id
WHERE b.genre = @genre
ORDER BY b.title;

SELECT 'book details' AS query_name;
SELECT b.book_id,
       b.title,
       b.genre,
       b.release_date,
       i.price,
       i.inventory_quantity,
       (SELECT GROUP_CONCAT(a.author_name ORDER BY a.author_name SEPARATOR ', ')
          FROM BookAuthor ba
          JOIN Author a ON a.author_id = ba.author_id
         WHERE ba.book_id = b.book_id) AS authors,
       (SELECT ROUND(AVG(r.rating), 2)
          FROM Review r
         WHERE r.book_id = b.book_id) AS avg_rating,
       (SELECT COUNT(*)
          FROM Review r
         WHERE r.book_id = b.book_id) AS review_count
FROM Book b
JOIN InventoryRecord i ON i.book_id = b.book_id
WHERE b.book_id = @book_id;

SELECT 'login lookup by email' AS query_name;
SELECT user_id, first_name, last_name, email_address, password_hash
FROM `User`
WHERE email_address = @email;

SELECT 'cart for a member' AS query_name;
SELECT c.cart_item_id,
       b.book_id,
       b.title,
       c.quantity,
       i.price,
       c.quantity * i.price AS line_total
FROM CartItem c
JOIN Book b ON b.book_id = c.book_id
JOIN InventoryRecord i ON i.book_id = b.book_id
WHERE c.user_id = @user_id
ORDER BY b.title;

SELECT 'order history' AS query_name;
SELECT o.order_id, o.order_date, o.arrival_date, o.status,
       p.payment_method, p.payment_status, p.amount
FROM Orders o
JOIN Payment p ON p.order_id = o.order_id
WHERE o.user_id = @user_id
ORDER BY o.order_date DESC, o.order_id DESC;

SELECT 'order line items' AS query_name;
SELECT o.order_id, b.title, oi.quantity, oi.price_at_purchase,
       oi.quantity * oi.price_at_purchase AS line_total
FROM Orders o
JOIN OrderItem oi ON oi.order_id = o.order_id
JOIN Book b ON b.book_id = oi.book_id
WHERE o.user_id = @user_id
ORDER BY o.order_id, b.title;

SELECT 'books this member may still review' AS query_name;
SELECT DISTINCT b.book_id, b.title
FROM OrderItem oi
JOIN Orders o ON o.order_id = oi.order_id
JOIN Book b ON b.book_id = oi.book_id
WHERE o.user_id = @user_id
  AND o.status = 'Delivered'
  AND NOT EXISTS (
    SELECT 1
    FROM Review r
    WHERE r.user_id = o.user_id
      AND r.book_id = oi.book_id
  )
ORDER BY b.title;

-- ---------------------------------------------------------------------------
-- Reporting
-- ---------------------------------------------------------------------------

SELECT 'revenue and copies by genre, excluding Cancelled orders' AS query_name;
SELECT b.genre,
       SUM(oi.quantity) AS copies_sold,
       SUM(oi.quantity * oi.price_at_purchase) AS revenue
FROM OrderItem oi
JOIN Orders o ON o.order_id = oi.order_id
JOIN Book b ON b.book_id = oi.book_id
WHERE o.status <> 'Cancelled'
GROUP BY b.genre
ORDER BY revenue DESC, b.genre;

SELECT 'best selling books' AS query_name;
SELECT b.book_id,
       b.title,
       SUM(oi.quantity) AS copies_sold,
       SUM(oi.quantity * oi.price_at_purchase) AS revenue
FROM OrderItem oi
JOIN Orders o ON o.order_id = oi.order_id
JOIN Book b ON b.book_id = oi.book_id
WHERE o.status <> 'Cancelled'
GROUP BY b.book_id, b.title
ORDER BY copies_sold DESC, b.title;

SELECT 'average rating by book' AS query_name;
SELECT b.book_id,
       b.title,
       ROUND(AVG(r.rating), 2) AS avg_rating,
       COUNT(*) AS review_count
FROM Review r
JOIN Book b ON b.book_id = r.book_id
GROUP BY b.book_id, b.title
ORDER BY avg_rating DESC, review_count DESC, b.title;

SELECT 'low stock' AS query_name;
SELECT b.book_id, b.title, i.inventory_quantity, i.price
FROM InventoryRecord i
JOIN Book b ON b.book_id = i.book_id
WHERE i.inventory_quantity <= 5
ORDER BY i.inventory_quantity, b.title;

SELECT 'paid revenue by month' AS query_name;
SELECT DATE_FORMAT(o.order_date, '%Y-%m') AS order_month,
       COUNT(*) AS paid_orders,
       SUM(p.amount) AS paid_total
FROM Payment p
JOIN Orders o ON o.order_id = p.order_id
WHERE p.payment_status = 'paid'
GROUP BY DATE_FORMAT(o.order_date, '%Y-%m')
ORDER BY order_month;

-- ---------------------------------------------------------------------------
-- Update, delete, and the inserts those features need.
-- Rolled back at the end of this section.
-- ---------------------------------------------------------------------------

START TRANSACTION;

SELECT 'update profile' AS query_name;
UPDATE `User`
SET first_name = 'Ava',
    last_name = 'Nguyen',
    address = '500 Demo Ave, San Jose, CA 95112'
WHERE user_id = @user_id;

SELECT 'update cart quantity' AS query_name;
UPDATE CartItem
SET quantity = 3
WHERE cart_item_id = 1
  AND user_id = 14;

SELECT 'remove a cart line' AS query_name;
DELETE FROM CartItem
WHERE cart_item_id = 2
  AND user_id = 14;

SELECT 'edit a review' AS query_name;
UPDATE Review
SET rating = 2,
    body_text = 'Revised after a second reading.',
    post_date = '2026-11-16'
WHERE review_id = 1
  AND user_id = @user_id;

SELECT 'delete a review' AS query_name;
DELETE FROM Review
WHERE review_id = 2
  AND user_id = @user_id;

SELECT 'cancel a Placed order and refund its payment' AS query_name;
UPDATE Orders o
JOIN Payment p ON p.order_id = o.order_id
SET o.status = 'Cancelled',
    p.payment_status = 'refunded'
WHERE o.order_id = 1
  AND o.user_id = @user_id
  AND o.status = 'Placed';

SELECT 'En route order is left alone by the same cancel' AS query_name;
UPDATE Orders o
JOIN Payment p ON p.order_id = o.order_id
SET o.status = 'Cancelled',
    p.payment_status = 'refunded'
WHERE o.order_id = 3
  AND o.user_id = @user_id
  AND o.status = 'Placed';

SELECT 'record delivery and replace arrival_date with the actual date' AS query_name;
UPDATE Orders
SET status = 'Delivered',
    arrival_date = '2026-10-28'
WHERE order_id = 3
  AND user_id = @user_id
  AND status = 'En route';

SELECT 'register a member' AS query_name;
INSERT INTO `User` (first_name, last_name, address, email_address, password_hash)
VALUES ('Quinn', 'Adler', '9 Pine Ct, San Jose, CA 95126',
        'quinn.adler@example.com', @password_hash);

SELECT 'add a book to a cart' AS query_name;
INSERT INTO CartItem (book_id, user_id, quantity)
VALUES (1, 16, 1);

SELECT 'write a review for a Delivered purchase' AS query_name;
INSERT INTO Review (book_id, user_id, rating, body_text, post_date)
VALUES (4, @user_id, 4, 'Eligible because the copy was delivered.', '2026-11-16');

SELECT 'place an order from the cart' AS query_name;
INSERT INTO Orders (user_id, order_date, arrival_date, status)
VALUES (15, '2026-11-16', '2026-11-23', 'Placed');
SET @new_order_id = LAST_INSERT_ID();

INSERT INTO OrderItem (book_id, order_id, quantity, price_at_purchase)
SELECT c.book_id, @new_order_id, c.quantity, i.price
FROM CartItem c
JOIN InventoryRecord i ON i.book_id = c.book_id
WHERE c.user_id = 15;

INSERT INTO Payment (order_id, payment_method, amount, payment_status)
SELECT @new_order_id, 'card', SUM(c.quantity * i.price), 'paid'
FROM CartItem c
JOIN InventoryRecord i ON i.book_id = c.book_id
WHERE c.user_id = 15;

UPDATE InventoryRecord i
JOIN CartItem c ON c.book_id = i.book_id
SET i.inventory_quantity = i.inventory_quantity - c.quantity
WHERE c.user_id = 15
  AND i.inventory_quantity >= c.quantity;

DELETE FROM CartItem
WHERE user_id = 15;

SELECT order_id, user_id, status, arrival_date FROM Orders WHERE order_id IN (1, 3, @new_order_id);
SELECT payment_id, order_id, amount, payment_status FROM Payment WHERE order_id IN (1, 3, @new_order_id);
SELECT book_id, inventory_quantity FROM InventoryRecord WHERE book_id IN (7, 9);
SELECT COUNT(*) AS cart_lines_left_for_user_15 FROM CartItem WHERE user_id = 15;

ROLLBACK;

SELECT 'seed unchanged after rollback' AS query_name;
SELECT status FROM Orders WHERE order_id = 1;
SELECT COUNT(*) AS user_count FROM `User`;
SELECT COUNT(*) AS cart_lines_for_user_15 FROM CartItem WHERE user_id = 15;
