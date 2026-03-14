import java.sql.*;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        // Updated URL for your Inventory Database
        String url = "jdbc:mysql://localhost:3306/Smart Inventory & Billing System";
        String user = "root";
        String password = "Livi2005@";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Scanner scanner = new Scanner(System.in)) {

            while (true) {
                System.out.println("\n--- Smart Inventory Management ---");
                System.out.println("1. Add New Product");
                System.out.println("2. View Current Inventory");
                System.out.println("3. Exit");
                System.out.print("Select an option: ");
                int choice = scanner.nextInt();
                scanner.nextLine(); // Consume newline

                if (choice == 1) {
                    // ADD PRODUCT LOGIC
                    System.out.print("Enter SKU (e.g., NK-AM-10): ");
                    String sku = scanner.nextLine();
                    System.out.print("Enter Product Name: ");
                    String name = scanner.nextLine();
                    System.out.print("Enter Category: ");
                    String category = scanner.nextLine();
                    System.out.print("Enter Unit Price: ");
                    double price = scanner.nextDouble();
                    System.out.print("Enter Reorder Level: ");
                    int reorder = scanner.nextInt();
                    scanner.nextLine();

                    String insertSql = "INSERT INTO Products (sku, product_name, category, unit_price, reorder_level) VALUES (?, ?, ?, ?, ?)";
                    PreparedStatement pstmt = conn.prepareStatement(insertSql);
                    pstmt.setString(1, sku);
                    pstmt.setString(2, name);
                    pstmt.setString(3, category);
                    pstmt.setDouble(4, price);
                    pstmt.setInt(5, reorder);
                    
                    pstmt.executeUpdate();
                    System.out.println("✅ Product added to system!");

                } else if (choice == 2) {
                    // VIEW INVENTORY LOGIC
                    System.out.println("\n--- Master Product List ---");
                    System.out.printf("%-5s | %-12s | %-20s | %-10s | %-8s\n", "ID", "SKU", "Name", "Price", "Reorder");
                    System.out.println("-------------------------------------------------------------------------");
                    
                    Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery("SELECT * FROM Products");

                    while (rs.next()) {
                        System.out.printf("%-5d | %-12s | %-20s | $%-9.2f | %-8d\n", 
                            rs.getInt("product_id"), 
                            rs.getString("sku"), 
                            rs.getString("product_name"), 
                            rs.getDouble("unit_price"),
                            rs.getInt("reorder_level"));
                    }
                } else if (choice == 3) {
                    System.out.println("Exiting Inventory System. Goodbye!");
                    break;
                }
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}