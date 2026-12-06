import com.babylon.dao.AuthorDao;
import com.babylon.dao.BookAuthorDao;
import com.babylon.dao.BookDao;
import com.babylon.dao.CartItemDao;
import com.babylon.dao.InventoryRecordDao;
import com.babylon.dao.OrderDao;
import com.babylon.dao.OrderItemDao;
import com.babylon.dao.PaymentDao;
import com.babylon.dao.ReviewDao;
import com.babylon.dao.UserDao;
import com.babylon.db.Db;
import com.babylon.model.CartLine;
import com.babylon.model.CatalogBook;
import com.babylon.model.Order;
import com.babylon.model.User;
import com.babylon.service.AccountService;
import com.babylon.service.CartService;
import com.babylon.service.CatalogService;
import com.babylon.service.OrderService;
import com.babylon.service.ReviewService;
import com.babylon.service.ServiceException;
// lotta imports lol holy moly

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Checks the DAO and service classes against babylon_sql_test.
 *
 * From the repo root:
 *
 *   BABYLON_DB_URL='jdbc:mysql://localhost:3306/babylon_sql_test?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true' \
 *   BABYLON_DB_USER=babylon_app BABYLON_DB_PASSWORD=babylon_dev_pw \
 *   mvn -q test-compile exec:java -Dexec.mainClass=DaoTests
 *
 * The URL is required for the service checks. Those classes open their own
 * connection through Db. The DAO checks use the connection opened here.
 */
public class DaoTests {

    private static final String PASSWORD_HASH = "$2a$10$I3P3o2Jnsb6UBuSi93lHNeXfOhaQGhwKaTwt23X9.QiVBbG2zPqm.";

    private static int passed;
    private static int failed;

    public static void main(String[] args) throws Exception {
        Connection conn = SqlTests.openSeededDatabase();
        try {
            checkClasses();
            checkDaos(conn);
            if (Db.url().contains("babylon_sql_test")) {
                checkServices();
            } else {
                System.out.println("SKIP service checks. Db is pointed at " + Db.url());
            }
        } finally {
            conn.close();
        }

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void checkClasses() {
        CartLine line = new CartLine();
        line.setPrice(new BigDecimal("16.00"));
        line.setQuantity(2);
        check("cart line total is price times quantity", line.getLineTotal().compareTo(new BigDecimal("32.00")) == 0);
    }

    private static void checkDaos(Connection conn) throws SQLException {
        UserDao users = new UserDao();
        AuthorDao authors = new AuthorDao();
        BookDao books = new BookDao();
        BookAuthorDao bookAuthors = new BookAuthorDao();
        InventoryRecordDao inventory = new InventoryRecordDao();
        OrderDao orders = new OrderDao();
        OrderItemDao orderItems = new OrderItemDao();
        PaymentDao payments = new PaymentDao();
        CartItemDao carts = new CartItemDao();
        ReviewDao reviews = new ReviewDao();

        check("UserDao.findAll returns 20 users", users.findAll(conn).size() == 20);
       
        User ava = users.findByEmail(conn, "ava.nguyen@example.com");
        check("UserDao finds Ava by email", ava != null && ava.getUserId() == 1);

        check("AuthorDao.findAll returns 20 authors", authors.findAll(conn).size() == 20);

        check("AuthorDao finds Lena Cho", "Lena Cho".equals(authors.findById(conn, 5).getAuthorName()));

        check("BookDao.findAll returns 20 books", books.findAll(conn).size() == 20);

        check("BookDao title search for Orchard returns 2 books", books.searchByTitle(conn, "Orchard").size() == 2);
        
        CatalogBook book = books.findCatalogBook(conn, 1);
        check("BookDao book 1 is The Lantern Archive", book != null && "The Lantern Archive".equals(book.getTitle()));

        check("BookAuthorDao.findAll returns 26 links", bookAuthors.findAll(conn).size() == 26);

        check("BookAuthorDao book 1 has one author", bookAuthors.findByBook(conn, 1).size() == 1);

        check("InventoryRecordDao.findAll returns 20 rows", inventory.findAll(conn).size() == 20);

        check("InventoryRecordDao book 1 costs 18.00", inventory.findByBookId(conn, 1).getPrice().compareTo(new BigDecimal("18.00")) == 0);

        check("OrderDao.findAll returns 20 orders", orders.findAll(conn).size() == 20);

        check("OrderDao order 1 is Placed", "Placed".equals(orders.findById(conn, 1).getStatus()));

        check("OrderItemDao order 4 has 4 lines", orderItems.findByOrder(conn, 4).size() == 4);

        check("OrderItemDao.findAll returns 28 lines", orderItems.findAll(conn).size() == 28);

        check("PaymentDao.findAll returns 20 payments", payments.findAll(conn).size() == 20);

        check("PaymentDao order 1 is paid", "paid".equals(payments.findByOrder(conn, 1).getPaymentStatus()));

        check("CartItemDao.findAll returns 20 cart rows", carts.findAll(conn).size() == 20);

        List<CartLine> avaCart = carts.findLinesByUser(conn, 1);
        check("CartItemDao Ava has one copy of Paper Saints", avaCart.size() == 1 && "Paper Saints".equals(avaCart.get(0).getTitle()));

        check("ReviewDao.findAll returns 20 reviews", reviews.findAll(conn).size() == 20);

        check("ReviewDao book 1 has 2 reviews", reviews.findByBook(conn, 1).size() == 2);

        check("ReviewDao Ava received book 1", reviews.hasDeliveredPurchase(conn, 1, 1));

        check("ReviewDao Ava has not received book 2", !reviews.hasDeliveredPurchase(conn, 1, 2));

        conn.setAutoCommit(false);
        try {
            User newbie = new User();
            newbie.setFirstName("Test");
            newbie.setLastName("User");
            newbie.setAddress("1 Test St");
            newbie.setEmailAddress("test.user@example.com");
            newbie.setPasswordHash(PASSWORD_HASH);
            int id = users.insert(conn, newbie);
            User stored = users.findById(conn, id);
            check("UserDao insert then find returns the new user", stored != null && "test.user@example.com".equals(stored.getEmailAddress()));

            check("OrderDao does not cancel another member's Placed order", orders.cancelIfPlaced(conn, 1, 2) == 0 && "Placed".equals(orders.findById(conn, 1).getStatus()));

            check("OrderDao cancels a Placed order", orders.cancelIfPlaced(conn, 1, 1) == 1);
            Order cancelled = orders.findById(conn, 1);
            check("OrderDao order 1 is Cancelled after cancelIfPlaced", "Cancelled".equals(cancelled.getStatus()));
            check("OrderDao does not cancel an En route order", orders.cancelIfPlaced(conn, 3, 1) == 0);

            check("InventoryRecordDao refuses to drop book 11 below zero", !inventory.addQuantity(conn, 11, -3) && inventory.findByBookId(conn, 11).getInventoryQuantity() == 2);
        } 
        finally {
            conn.rollback();
            conn.setAutoCommit(true);
        }
        check("UserDao rollback removed the new user", users.findByEmail(conn, "test.user@example.com") == null);
        check("OrderDao rollback put order 1 back to Placed", "Placed".equals(orders.findById(conn, 1).getStatus()));
    }

    private static void checkServices() throws ServiceException {

        AccountService accounts = new AccountService();
        User ava = accounts.login("ava.nguyen@example.com", "bookstore1");
        check("AccountService logs Ava in", ava.getUserId() == 1);

        check("AccountService does not return the password hash", ava.getPasswordHash().isEmpty());
        expectFail("AccountService rejects a wrong password", () -> accounts.login("ava.nguyen@example.com", "nope1234"));
        expectFail("AccountService rejects a short password", () -> accounts.register("Ann", "Lee", "1 Test St", "ann.lee@example.com", "short"));

        CatalogService catalog = new CatalogService();
        check("CatalogService title search for Orchard returns 2 books", catalog.searchByTitle("Orchard").size() == 2);
        
        check("CatalogService book 1 is The Lantern Archive", "The Lantern Archive".equals(catalog.bookDetails(1).getTitle()));

        CartService carts = new CartService();
        check("CartService lists Ava's one cart line", carts.list(1).size() == 1);
        expectFail("CartService rejects a quantity below 1", () -> carts.add(1, 1, 0));

        OrderService orderService = new OrderService();
        check("OrderService history for Ava has 3 orders", orderService.history(1).size() == 3);

        ReviewService reviewService = new ReviewService();
        check("ReviewService lists 2 reviews for book 1", reviewService.forBook(1).size() == 2);
        expectFail("ReviewService rejects a review before delivery", () -> reviewService.write(1, 2, 5, "Not delivered yet."));
        try {
            reviewService.write(1, 1, 5, "Read it twice.");
            check("ReviewService rejects a second review of a delivered book", false);
        }
        catch (ServiceException e) {
            check("ReviewService rejects a second review of a delivered book", "You have already reviewed this book.".equals(e.getMessage()));
        }
        catch (Exception e) {
            check("ReviewService rejects a second review of a delivered book", false);
            System.out.println("      " + e.getMessage());
        }
    }

    private static void expectFail(String name, Attempt attempt) {
        try {
            attempt.run();
            check(name, false);
        }
        catch (ServiceException e) {
            check(name, true);
        }
        catch (Exception e) {
            check(name, false);
            System.out.println("      " + e.getMessage());
        }
    }

    private interface Attempt {
        void run() throws Exception;
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }
}
