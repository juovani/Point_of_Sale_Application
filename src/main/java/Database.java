import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {

    private static final String URL = "jdbc:sqlite:database/pos.db";

    // Connect to database
    public static Connection connect() throws SQLException {
        new java.io.File("database").mkdirs();
        return DriverManager.getConnection(URL);
    }

    // Create tables if they don't exist
    public static void initialize() {
        String createProducts = """
            CREATE TABLE IF NOT EXISTS products (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                barcode TEXT UNIQUE,
                quantity INTEGER NOT NULL,
                price REAL NOT NULL,
                taxable INTEGER NOT NULL
            );
        """;

        String createOrders = """
            CREATE TABLE IF NOT EXISTS orders (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                total REAL NOT NULL,
                tax REAL NOT NULL,
                payment_method TEXT,
                amount_paid REAL,
                change_given REAL,
                date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            );
        """;

        String createOrderItems = """
            CREATE TABLE  IF NOT EXISTS order_items (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            order_id INTEGER NOT NULL,
            product_name TEXT NOT NULL,
            quantity INTEGER NOT NULL,
            price REAL NOT NULL,
            FOREIGN KEY (order_id) REFERENCES orders(id)
            );
        """;

        String createLoginInfo = """
            CREATE TABLE If NOT EXISTS login_info (
            username TEXT NOT NULL,
            password TEXT NOT NULL
            );
        """;


        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {

            stmt.execute(createProducts);
            stmt.execute(createOrders);
            stmt.execute(createOrderItems);
            stmt.execute(createLoginInfo);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static int saveOrder(double total, double tax, String paymentMethod, double amountPaid, double changeGiven){
        String sql = "INSERT INTO orders (total, tax, payment_method, amount_paid, change_given) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = connect();
             var pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setDouble(1, total);
            pstmt.setDouble(2, tax);
            pstmt.setString(3, paymentMethod);
            pstmt.setDouble(4, amountPaid);
            pstmt.setDouble(5, changeGiven);

            pstmt.executeUpdate();

            var rs = pstmt.getGeneratedKeys();
            if(rs.next()){
                return rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    public static void saveOrderItem(int orderId, String name, int qty, double price) {
        String sql = "INSERT INTO order_items (order_id, product_name, quantity, price) VALUES (?, ?, ?, ?)";

        try (Connection conn = connect();
             var pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, orderId);
            pstmt.setString(2, name);
            pstmt.setInt(3, qty);
            pstmt.setDouble(4, price);

            pstmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
