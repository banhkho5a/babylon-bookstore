import com.babylon.dao.InventoryRecordDao;
import com.babylon.dao.OrderDao;
import com.babylon.dao.PaymentDao;
import com.babylon.dao.ReviewDao;
import com.babylon.db.Db;
import com.babylon.model.CartLine;
import com.babylon.model.Order;
import com.babylon.model.Payment;
import com.babylon.model.Review;
import com.babylon.model.User;
import com.babylon.service.AccountService;
import com.babylon.service.CartService;
import com.babylon.service.OrderService;
import com.babylon.service.ReviewService;
import com.babylon.service.ServiceException;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.Map;
import java.util.Properties;

/**
 * Checks the service classes against babylon_sql_test.
 *
 * From the repo root, with no database env vars:
 *
 *   mvn -q test-compile exec:java -Dexec.mainClass=ServiceTests
 *
 * Services call Db.getConnection(). Db's default URL is the app database
 * babylon, so this program points Db at babylon_sql_test first, using the
 * same login SqlTests uses. Writes are committed by the services, and the
 * seed is loaded again afterward.
 */
public class ServiceTests {

    private static Connection conn;
    private static int passed;
    private static int failed;

    public static void main(String[] args) throws Exception {
        try {
            pointAtTestDatabase();
            boolean testDb = Db.url().contains("/babylon_sql_test?");
            check("Db is pointed at babylon_sql_test", testDb);
            if (!testDb) {
                System.out.println("      " + Db.url());
            } else {
                conn = SqlTests.openSeededDatabase();
                checkServices();
            }
        }
        catch (Exception e) {
            failed++;
            System.out.println("FAIL  unexpected error");
            e.printStackTrace(System.out);
        }
        finally {
            reload();
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        }

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void checkServices() throws Exception {
        CartService carts = new CartService();
        expectMessage("CartService rejects a quantity below 1", "Quantity must be at least 1.", () -> carts.add(1, 1, 0));
        carts.add(1, 6, 1);
        CartLine paper = line(carts, 6);
        check("CartService adds onto Ava's Paper Saints line", paper != null && paper.getCartItemId() == 7 && paper.getQuantity() == 2 && carts.list(1).size() == 1);
        reload();

        AccountService accounts = new AccountService();
        expectMessage("AccountService rejects Ava's email", "An account with that email already exists.", () -> accounts.register("Ann", "Lee", "1 Test St", "ava.nguyen@example.com", "bookstore1"));
        User created = accounts.register("Service", "Tester", "1 Test St", "service.test@example.com", "bookstore1");
        User loggedIn = accounts.login("service.test@example.com", "bookstore1");
        check("AccountService registers a user and logs them in", created.getUserId() > 0 && created.getPasswordHash().isEmpty() && loggedIn.getUserId() == created.getUserId());

        ReviewService reviews = new ReviewService();
        expectMessage("ReviewService rejects an edit of another member's review", "That review does not exist.", () -> reviews.edit(2, 1, 1, "Not Ava's review."));
        reviews.edit(1, 1, 2, "Worth a second read.");
        Review edited = new ReviewDao().findById(conn, 1);
        check("ReviewService edits Ava's rating and text", edited != null && edited.getRating() == 2 && "Worth a second read.".equals(edited.getBodyText()));

        OrderService orders = new OrderService();
        OrderDao orderRows = new OrderDao();
        PaymentDao payments = new PaymentDao();
        InventoryRecordDao inventory = new InventoryRecordDao();
        LocalDate arrival = LocalDate.now().plusDays(7);
        expectMessage("OrderService rejects a payment method other than card or paypal", "Payment method must be card or paypal.", () -> orders.placeOrder(1, "cash", arrival));
        int orderId = orders.placeOrder(1, "card", arrival);
        Order placed = orderRows.findById(conn, orderId);
        Payment payment = payments.findByOrder(conn, orderId);
        check("OrderService places Ava's cart as a paid card order", placed != null && "Placed".equals(placed.getStatus()) && payment != null && money(payment.getAmount(), "16.00") && inventory.findByBookId(conn, 6).getInventoryQuantity() == 29 && carts.list(1).isEmpty());

        expectMessage("OrderService does not cancel an En route order", "Only a placed order can be cancelled.", () -> orders.cancel(1, 3));
        orders.cancel(1, orderId);
        check("OrderService cancel refunds the new order and puts the copy back", "Cancelled".equals(orderRows.findById(conn, orderId).getStatus()) && "refunded".equals(payments.findByOrder(conn, orderId).getPaymentStatus()) && inventory.findByBookId(conn, 6).getInventoryQuantity() == 30);
    }

    private static CartLine line(CartService carts, int bookId) throws ServiceException {
        for (CartLine row : carts.list(1)) {
            if (row.getBookId() == bookId) {
                return row;
            }
        }
        return null;
    }

    /**
     * Services open Db.getConnection(). Db reads the environment once, when the
     * class loads, and the default URL names the app database babylon.
     * SqlTests ignores that URL: it logs in from db.properties (or the example
     * file) and uses babylon_sql_test. Put that same URL and login into the
     * environment before Db loads, so a plain launch does not open babylon.
     */
    private static void pointAtTestDatabase() throws Exception {
        Properties login = readLogin();
        String host = login.getProperty("db.host", "localhost");
        String url = "jdbc:mysql://" + host + ":3306/babylon_sql_test"
                + "?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true";
        setEnv("BABYLON_DB_URL", url);
        setEnv("BABYLON_DB_USER", login.getProperty("db.user"));
        setEnv("BABYLON_DB_PASSWORD", login.getProperty("db.password"));
    }

    private static Properties readLogin() throws Exception {
        Properties file = new Properties();
        Path root = repoRoot();
        Path local = root.resolve("src/main/resources/db.properties");
        Path source = Files.exists(local) ? local : root.resolve("src/main/resources/db.properties.example");
        try (InputStream in = Files.newInputStream(source)) {
            file.load(in);
        }
        String user = System.getenv("BABYLON_DB_USER");
        String password = System.getenv("BABYLON_DB_PASSWORD");
        String host = System.getenv("BABYLON_DB_HOST");
        if (user != null && !user.isBlank()) {
            file.setProperty("db.user", user);
        }
        if (password != null && !password.isBlank()) {
            file.setProperty("db.password", password);
        }
        if (host != null && !host.isBlank()) {
            file.setProperty("db.host", host);
        }
        return file;
    }

    private static Path repoRoot() {
        Path dir = Path.of("").toAbsolutePath();
        while (dir != null) {
            if (Files.exists(dir.resolve("db/01_schema.sql"))) {
                return dir;
            }
            dir = dir.getParent();
        }
        throw new IllegalStateException("Run ServiceTests from the babylon-bookstore repo.");
    }

    /** Db has not been loaded yet. System.getenv is the map its static init will read. */
    @SuppressWarnings("unchecked")
    private static void setEnv(String key, String value) throws Exception {
        if (value == null || value.isBlank()) {
            return;
        }
        Map<String, String> view = System.getenv();
        Field inner = view.getClass().getDeclaredField("m");
        Field theUnsafe = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
        theUnsafe.setAccessible(true);
        Object unsafe = theUnsafe.get(null);
        Class<?> unsafeClass = unsafe.getClass();
        long offset = (long) unsafeClass.getMethod("objectFieldOffset", Field.class).invoke(unsafe, inner);
        Map<String, String> env = (Map<String, String>) unsafeClass
                .getMethod("getObject", Object.class, long.class)
                .invoke(unsafe, view, offset);
        env.put(key, value);
    }

    /** Drops and reloads babylon_sql_test. Service commits are undone by this, not by rollback. */
    private static void reload() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
            conn = SqlTests.openSeededDatabase();
        }
        catch (Exception e) {
            failed++;
            System.out.println("FAIL  could not reload the seed");
            e.printStackTrace(System.out);
            conn = null;
        }
    }

    private static boolean money(BigDecimal amount, String expected) {
        return amount != null && amount.compareTo(new BigDecimal(expected)) == 0;
    }

    private static void expectMessage(String name, String message, Attempt attempt) {
        try {
            attempt.run();
            check(name, false);
        }
        catch (ServiceException e) {
            boolean ok = message.equals(e.getMessage());
            check(name, ok);
            if (!ok) {
                System.out.println("      " + e.getMessage());
            }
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
