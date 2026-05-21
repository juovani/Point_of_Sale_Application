import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class Item {
    private String barCode;
    private String name;
    private int quantity;
    private double price;
    private boolean taxable;

    public Item(String barCode, String name, int quantity, double price, boolean taxable){
        this.barCode = barCode;
        this.name = name;
        this.quantity = quantity;
        this.price = price;
        this.taxable = taxable;
    }
    public String getBarCode(){return barCode;}
    public String getName(){return name;}
    public int getQuantity(){return quantity;}
    public double getPrice(){return price;}
    public boolean isTaxable(){return taxable;}

    public double getTotalPrice(){return price * quantity;}
    public void setQuantity(int quantity){this.quantity = quantity;}
    public static void storeItem(Item item){
        String sql = "INSERT INTO products(barcode, name, quantity, price, taxable) VALUES(?,?,?,?,?)";

        try (Connection conn = Database.connect();
             var pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, item.getBarCode());
            pstmt.setString(2, item.getName());
            pstmt.setInt(3, item.getQuantity());
            pstmt.setDouble(4, item.getPrice());
            pstmt.setBoolean(5, item.isTaxable());

            pstmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static void deleteItem(String barcode){
        String sql = "DELETE FROM products WHERE barcode = ?";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, barcode);

            int rows = pstmt.executeUpdate();

            if (rows > 0) {
                System.out.println("Item deleted successfully");
            } else {
                System.out.println("Item not found");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static boolean updateItem(String barCode, String name, int quantity, double price, boolean taxable) {
        if (barCode == null || barCode.isBlank()) {
            throw new IllegalArgumentException("barCode must not be null or blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be null or blank");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("quantity must not be negative");
        }
        if (price < 0.0) {
            throw new IllegalArgumentException("price must not be negative");
        }

        String sql = "UPDATE products SET barcode=?, name=?, quantity=?, price=?, taxable=? WHERE barcode=?";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, barCode);
            pstmt.setString(2, name);
            pstmt.setInt(3, quantity);
            pstmt.setDouble(4, price);
            pstmt.setBoolean(5, taxable);
            pstmt.setString(6, barCode);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (Exception e) {
            throw new RuntimeException("Failed to update item with barcode: " + barCode, e);
        }
    }
    public static Item findByBarcode(String barcode) {
        try (Connection conn = Database.connect()) {
            String sql = "SELECT * FROM products WHERE barcode = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, barcode);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Item(
                        rs.getString("barcode"),
                        rs.getString("name"),
                        rs.getInt("quantity"),
                        rs.getDouble("price"),
                        rs.getBoolean("taxable")
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
