-- Fictional sample data for Babylon (MySQL 8).
-- Proposal deliverable: initialize_data.sql.
--
--   mysql -u babylon_app -pbabylon_dev_pw babylon < db/initialize_data.sql
--
-- Run after db/create_schema.sql. Every table ends with at least 20 rows and
-- no NULL values. Safe to run again: it clears the ten tables first.
--
-- Every member password is bookstore1, stored as a BCrypt hash ($2a$,
-- 60 characters). The application checks it with BCrypt.checkpw. The plain
-- password is not stored.
--
-- arrival_date is the expected delivery date on a Placed or En route order.
-- On a Delivered order it has been updated to the actual delivery date.
-- price_at_purchase is the price charged on that line. Book 1 is now 18.00
-- and was 16.50 on earlier orders, which is why the snapshot column exists.
-- Reviews below are only for books that member bought on a Delivered order.
-- inventory_quantity is the current on-hand count.

USE babylon;

SET @password_hash = '$2a$10$I3P3o2Jnsb6UBuSi93lHNeXfOhaQGhwKaTwt23X9.QiVBbG2zPqm.';

DELETE FROM Review;
DELETE FROM CartItem;
DELETE FROM Payment;
DELETE FROM OrderItem;
DELETE FROM Orders;
DELETE FROM InventoryRecord;
DELETE FROM BookAuthor;
DELETE FROM Book;
DELETE FROM Author;
DELETE FROM `User`;

ALTER TABLE Review AUTO_INCREMENT = 1;
ALTER TABLE CartItem AUTO_INCREMENT = 1;
ALTER TABLE Payment AUTO_INCREMENT = 1;
ALTER TABLE OrderItem AUTO_INCREMENT = 1;
ALTER TABLE Orders AUTO_INCREMENT = 1;
ALTER TABLE InventoryRecord AUTO_INCREMENT = 1;
ALTER TABLE Book AUTO_INCREMENT = 1;
ALTER TABLE Author AUTO_INCREMENT = 1;
ALTER TABLE `User` AUTO_INCREMENT = 1;

INSERT INTO `User` (user_id, first_name, last_name, address, email_address, password_hash) VALUES
  (1,  'Ava',    'Nguyen',  '120 Maple St, San Jose, CA 95112',    'ava.nguyen@example.com',    @password_hash),
  (2,  'Ben',    'Carter',  '88 Oak Ave, San Jose, CA 95126',      'ben.carter@example.com',    @password_hash),
  (3,  'Chloe',  'Singh',   '415 Elm St, Santa Clara, CA 95050',   'chloe.singh@example.com',   @password_hash),
  (4,  'Diego',  'Morales', '19 Cedar Ln, Sunnyvale, CA 94086',    'diego.morales@example.com', @password_hash),
  (5,  'Elena',  'Rossi',   '640 Birch Rd, San Jose, CA 95123',    'elena.rossi@example.com',   @password_hash),
  (6,  'Farah',  'Rahman',  '27 Willow Ct, Campbell, CA 95008',    'farah.rahman@example.com',  @password_hash),
  (7,  'George', 'Kim',     '903 Pine St, San Jose, CA 95110',     'george.kim@example.com',    @password_hash),
  (8,  'Hannah', 'Brooks',  '56 Ash Dr, Milpitas, CA 95035',       'hannah.brooks@example.com', @password_hash),
  (9,  'Ivan',   'Petrov',  '300 Vine Ave, San Jose, CA 95125',    'ivan.petrov@example.com',   @password_hash),
  (10, 'Julia',  'Santos',  '14 Harbor Way, Santa Clara, CA 95051','julia.santos@example.com',  @password_hash),
  (11, 'Kai',    'Nakamura','781 Spring St, San Jose, CA 95112',   'kai.nakamura@example.com',  @password_hash),
  (12, 'Lila',   'Cohen',   '42 Market St, San Jose, CA 95113',    'lila.cohen@example.com',    @password_hash),
  (13, 'Mateo',  'Alvarez', '155 Park Ave, Sunnyvale, CA 94087',   'mateo.alvarez@example.com', @password_hash),
  (14, 'Nora',   'Jensen',  '8 Laurel St, Campbell, CA 95008',     'nora.jensen@example.com',   @password_hash),
  (15, 'Omar',   'Haddad',  '670 First St, San Jose, CA 95112',    'omar.haddad@example.com',   @password_hash),
  (16, 'Priya',  'Shah',    '231 Second St, San Jose, CA 95113',   'priya.shah@example.com',    @password_hash),
  (17, 'Riley',  'Stone',   '74 Garden Ave, San Jose, CA 95126',   'riley.stone@example.com',   @password_hash),
  (18, 'Samira', 'Cole',    '18 River St, Santa Clara, CA 95051',   'samira.cole@example.com',  @password_hash),
  (19, 'Thomas', 'Wu',      '402 Sunset Blvd, San Jose, CA 95116',  'thomas.wu@example.com',    @password_hash),
  (20, 'Uma',    'Reyes',   '91 Forest Rd, Sunnyvale, CA 94087',    'uma.reyes@example.com',    @password_hash);

INSERT INTO Author (author_id, author_name) VALUES
  (1,  'Mira Ellison'),
  (2,  'Jonah Peck'),
  (3,  'Adele Voss'),
  (4,  'Chris Adeyemi'),
  (5,  'Lena Cho'),
  (6,  'Harun Patel'),
  (7,  'Sofia Marchetti'),
  (8,  'Owen Briggs'),
  (9,  'Naomi Okonkwo'),
  (10, 'Elliot Graves'),
  (11, 'Priya Raman'),
  (12, 'Hugo Bennett'),
  (13, 'Camille Nguyen'),
  (14, 'Rosa Alvarez'),
  (15, 'Theo March'),
  (16, 'Imani Brooks'),
  (17, 'Mina Patel'),
  (18, 'Darius Cole'),
  (19, 'Nia Wallace'),
  (20, 'Victor Lin');

INSERT INTO Book (book_id, title, genre, release_date) VALUES
  (1,  'The Lantern Archive',          'Fantasy',         '2018-03-12'),
  (2,  'Salt and Copper',               'Mystery',         '2019-07-02'),
  (3,  'Glass Orchard',                 'Literary',        '2020-01-19'),
  (4,  'The Ninth Platform',            'Science Fiction', '2021-11-05'),
  (5,  'Harbor Math',                   'Nonfiction',      '2017-05-22'),
  (6,  'Paper Saints',                  'Historical',      '2016-09-14'),
  (7,  'Quiet Voltage',                 'Science Fiction', '2022-04-08'),
  (8,  'The Baker Theorem',             'Mystery',         '2015-12-01'),
  (9,  'Red Kiln',                      'Fantasy',         '2014-06-18'),
  (10, 'North of Ordinary',             'Literary',        '2023-02-27'),
  (11, 'Field Notes from Aisle Nine',   'Nonfiction',      '2013-08-30'),
  (12, 'Winter Invoice',                'Thriller',        '2021-10-11'),
  (13, 'The Coral Defendant',           'Mystery',         '2019-03-03'),
  (14, 'Small Engines of Joy',          'Essays',          '2018-11-21'),
  (15, 'Map of Unsent Letters',         'Romance',         '2020-07-07'),
  (16, 'Clockwork Orchard',             'Fantasy',         '2024-01-15'),
  (17, 'The Paper Compass',             'Adventure',       '2025-09-09'),
  (18, 'River of Blue Glass',           'Historical',      '2022-06-14'),
  (19, 'The Last Green Signal',         'Thriller',        '2023-09-18'),
  (20, 'Letters from the Rooftop',     'Romance',         '2021-02-11');

INSERT INTO BookAuthor (book_id, author_id) VALUES
  (1,  1),
  (2,  2),
  (3,  3),
  (3,  4),
  (4,  5),
  (5,  6),
  (6,  7),
  (7,  5),
  (7,  8),
  (8,  2),
  (9,  1),
  (9,  9),
  (10, 3),
  (11, 10),
  (12, 11),
  (12, 16),
  (13, 12),
  (14, 6),
  (14, 13),
  (15, 14),
  (16, 9),
  (16, 15),
  (17, 17),
  (18, 18),
  (19, 19),
  (20, 20);

INSERT INTO InventoryRecord (inventory_record_id, book_id, price, inventory_quantity) VALUES
  (1,  1,  18.00, 12),
  (2,  2,  14.50, 20),
  (3,  3,  22.00,  7),
  (4,  4,  19.75,  4),
  (5,  5,  24.00, 15),
  (6,  6,  16.00, 30),
  (7,  7,  21.50,  3),
  (8,  8,  13.25, 18),
  (9,  9,  27.00,  9),
  (10, 10, 15.00, 25),
  (11, 11, 18.40,  2),
  (12, 12, 26.00, 11),
  (13, 13, 17.60, 14),
  (14, 14, 12.99, 40),
  (15, 15, 11.50, 22),
  (16, 16, 23.00,  6),
  (17, 17, 19.50, 13),
  (18, 18, 21.00,  8),
  (19, 19, 18.75, 16),
  (20, 20, 15.99, 21);

INSERT INTO Orders (order_id, user_id, order_date, arrival_date, status) VALUES
  (1,  1,  '2026-11-01', '2026-11-08', 'Placed'),
  (2,  2,  '2026-11-02', '2026-11-09', 'Placed'),
  (3,  1,  '2026-10-20', '2026-10-27', 'En route'),
  (4,  1,  '2026-09-01', '2026-09-08', 'Delivered'),
  (5,  3,  '2026-08-15', '2026-08-22', 'Delivered'),
  (6,  4,  '2026-07-11', '2026-07-18', 'Delivered'),
  (7,  5,  '2026-11-03', '2026-11-10', 'Cancelled'),
  (8,  6,  '2026-06-02', '2026-06-09', 'Delivered'),
  (9,  7,  '2026-11-10', '2026-11-17', 'Placed'),
  (10, 8,  '2026-11-05', '2026-11-12', 'En route'),
  (11, 9,  '2026-05-19', '2026-05-26', 'Delivered'),
  (12, 10, '2026-04-04', '2026-04-11', 'Delivered'),
  (13, 2,  '2026-03-22', '2026-03-29', 'Delivered'),
  (14, 11, '2026-02-14', '2026-02-21', 'Delivered'),
  (15, 12, '2026-01-09', '2026-01-16', 'Delivered'),
  (16, 13, '2025-12-12', '2025-12-19', 'Delivered'),
  (17, 17, '2025-10-01', '2025-10-08', 'Delivered'),
  (18, 18, '2026-11-12', '2026-11-19', 'Placed'),
  (19, 19, '2026-10-15', '2026-10-22', 'En route'),
  (20, 20, '2025-11-03', '2025-11-10', 'Delivered');

INSERT INTO OrderItem (order_item_id, book_id, order_id, quantity, price_at_purchase) VALUES
  (1,  2,  1, 1, 14.50),
  (2,  5,  2, 1, 24.00),
  (3,  3,  3, 1, 22.00),
  (4,  1,  4, 1, 16.50),
  (5,  4,  4, 1, 19.75),
  (6,  10, 4, 1, 15.00),
  (7,  6,  4, 1, 16.00),
  (8,  6,  5, 1, 16.00),
  (9,  2,  5, 1, 14.50),
  (10, 7,  6, 1, 21.50),
  (11, 5,  6, 1, 24.00),
  (12, 8,  7, 1, 13.25),
  (13, 9,  8, 1, 27.00),
  (14, 3,  8, 1, 22.00),
  (15, 10, 9, 1, 15.00),
  (16, 11, 10, 2, 18.40),
  (17, 12, 11, 1, 26.00),
  (18, 13, 12, 1, 17.60),
  (19, 14, 12, 1, 12.99),
  (20, 15, 13, 1, 11.50),
  (21, 16, 14, 1, 23.00),
  (22, 1,  15, 2, 16.50),
  (23, 8,  16, 1, 13.25),
  (24, 17, 17, 1, 19.50),
  (25, 18, 18, 1, 21.00),
  (26, 19, 19, 1, 18.75),
  (27, 20, 20, 1, 15.99),
  (28, 18, 20, 1, 21.00);

INSERT INTO Payment (payment_id, order_id, payment_method, amount, payment_status) VALUES
  (1,  1,  'card',   14.50, 'paid'),
  (2,  2,  'paypal', 24.00, 'paid'),
  (3,  3,  'card',   22.00, 'paid'),
  (4,  4,  'card',   67.25, 'paid'),
  (5,  5,  'paypal', 30.50, 'paid'),
  (6,  6,  'card',   45.50, 'paid'),
  (7,  7,  'card',   13.25, 'refunded'),
  (8,  8,  'paypal', 49.00, 'paid'),
  (9,  9,  'card',   15.00, 'paid'),
  (10, 10, 'card',   36.80, 'paid'),
  (11, 11, 'paypal', 26.00, 'paid'),
  (12, 12, 'card',   30.59, 'paid'),
  (13, 13, 'card',   11.50, 'paid'),
  (14, 14, 'paypal', 23.00, 'paid'),
  (15, 15, 'card',   33.00, 'paid'),
  (16, 16, 'card',   13.25, 'paid'),
  (17, 17, 'card',   19.50, 'paid'),
  (18, 18, 'paypal', 21.00, 'paid'),
  (19, 19, 'card',   18.75, 'paid'),
  (20, 20, 'card',   36.99, 'paid');

INSERT INTO CartItem (cart_item_id, book_id, user_id, quantity) VALUES
  (1,  1,  14, 1),
  (2,  4,  14, 2),
  (3,  7,  15, 1),
  (4,  9,  15, 1),
  (5,  12, 16, 1),
  (6,  16, 16, 2),
  (7,  6,  1,  1),
  (8,  8,  2,  1),
  (9,  11, 5,  1),
  (10, 13, 7,  1),
  (11, 14, 8,  1),
  (12, 15, 9,  1),
  (13, 2,  10, 1),
  (14, 3,  11, 1),
  (15, 5,  12, 2),
  (16, 6,  13, 1),
  (17, 4,  17, 1),
  (18, 18, 18, 1),
  (19, 19, 19, 1),
  (20, 20, 20, 1);

INSERT INTO Review (review_id, book_id, user_id, rating, body_text, post_date) VALUES
  (1,  1,  1,  5, 'The archive sections are dense and worth a second read.', '2026-09-20'),
  (2,  4,  1,  4, 'Platform politics stayed interesting through the last chapter.', '2026-09-21'),
  (3,  10, 1,  3, 'Quiet book. Strong ending, slow middle.', '2026-09-22'),
  (4,  6,  3,  5, 'Historical detail never crowded out the story.', '2026-08-30'),
  (5,  2,  3,  4, 'The harbor mystery pays off.', '2026-08-31'),
  (6,  7,  4,  5, 'Best of the voltage series so far.', '2026-07-25'),
  (7,  5,  4,  2, 'Clear explanations, but the examples repeat.', '2026-07-26'),
  (8,  9,  6,  4, 'Kiln lore is original and the duel scenes move.', '2026-06-18'),
  (9,  3,  6,  5, 'Two authors, one voice. I will read it again.', '2026-06-19'),
  (10, 12, 9,  4, 'The invoice twist landed. I did not see the courier coming.', '2026-05-28'),
  (11, 13, 10, 5, 'Courtroom scenes are sharp.', '2026-04-20'),
  (12, 14, 10, 3, 'Short essays. A few of them stayed with me.', '2026-04-21'),
  (13, 15, 2,  4, 'The letter structure works. The last map is lovely.', '2026-04-02'),
  (14, 16, 11, 5, 'The orchard clock puzzle is fair and satisfying.', '2026-03-01'),
  (15, 1,  12, 4, 'Bought an older printing. The story still holds up.', '2026-01-28'),
  (16, 8,  13, 3, 'The theorem clue is clever. Side characters are thin.', '2026-01-05'),
  (17, 17, 17, 5, 'A quick adventure with a satisfying ending.', '2025-10-12'),
  (18, 18, 20, 4, 'The historical setting feels vivid and carefully researched.', '2025-11-15'),
  (19, 20, 20, 5, 'A warm and thoughtful romance with memorable characters.', '2025-11-16'),
  (20, 6,  1,  4, 'The historical detail supports the story well.', '2026-11-18');

SELECT table_name, row_count
FROM (
  SELECT 'User' AS table_name, COUNT(*) AS row_count FROM `User`
  UNION ALL SELECT 'Author', COUNT(*) FROM Author
  UNION ALL SELECT 'Book', COUNT(*) FROM Book
  UNION ALL SELECT 'BookAuthor', COUNT(*) FROM BookAuthor
  UNION ALL SELECT 'InventoryRecord', COUNT(*) FROM InventoryRecord
  UNION ALL SELECT 'Orders', COUNT(*) FROM Orders
  UNION ALL SELECT 'OrderItem', COUNT(*) FROM OrderItem
  UNION ALL SELECT 'Payment', COUNT(*) FROM Payment
  UNION ALL SELECT 'CartItem', COUNT(*) FROM CartItem
  UNION ALL SELECT 'Review', COUNT(*) FROM Review
) counts
ORDER BY table_name;
