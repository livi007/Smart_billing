import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.sql.*;
import java.util.*;

public class WebServer {
    private static final String URL = "jdbc:mysql://localhost:3306/Smart Inventory & Billing System";
    private static final String USER = "root";
    private static final String PASSWORD = "Livi2005@";

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8085), 0);

        server.createContext("/", new StaticFileHandler());
        server.createContext("/api/products", new ApiHandler());

        server.setExecutor(null); 
        server.start();
        System.out.println("✅ Web server started on http://localhost:8085");
    }

    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            String path = t.getRequestURI().getPath();
            if (path.equals("/")) {
                path = "/index.html";
            }
            File file = new File("public" + path);
            if (!file.exists()) {
                String response = "404 (Not Found)\n";
                t.sendResponseHeaders(404, response.length());
                OutputStream os = t.getResponseBody();
                os.write(response.getBytes());
                os.close();
            } else {
                t.sendResponseHeaders(200, file.length());
                OutputStream os = t.getResponseBody();
                Files.copy(file.toPath(), os);
                os.close();
            }
        }
    }

    static class ApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            if ("GET".equals(t.getRequestMethod())) {
                handleGet(t);
            } else if ("POST".equals(t.getRequestMethod())) {
                handlePost(t);
            } else {
                t.sendResponseHeaders(405, -1);
            }
        }

        private void handleGet(HttpExchange t) throws IOException {
            StringBuilder json = new StringBuilder("[");
            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT * FROM Products")) {

                boolean first = true;
                while (rs.next()) {
                    if (!first) json.append(",");
                    json.append("{")
                        .append("\"id\":").append(rs.getInt("product_id")).append(",")
                        .append("\"sku\":\"").append(escape(rs.getString("sku"))).append("\",")
                        .append("\"name\":\"").append(escape(rs.getString("product_name"))).append("\",")
                        .append("\"category\":\"").append(escape(rs.getString("category"))).append("\",")
                        .append("\"price\":").append(rs.getDouble("unit_price")).append(",")
                        .append("\"reorder\":").append(rs.getInt("reorder_level"))
                        .append("}");
                    first = false;
                }
            } catch (Exception e) {
                e.printStackTrace();
                t.sendResponseHeaders(500, -1);
                return;
            }
            json.append("]");
            byte[] response = json.toString().getBytes("UTF-8");
            t.getResponseHeaders().set("Content-Type", "application/json");
            t.sendResponseHeaders(200, response.length);
            OutputStream os = t.getResponseBody();
            os.write(response);
            os.close();
        }

        private void handlePost(HttpExchange t) throws IOException {
            InputStreamReader isr = new InputStreamReader(t.getRequestBody(), "utf-8");
            BufferedReader br = new BufferedReader(isr);
            String query = br.readLine();
            
            // simple url decoding parser
            Map<String, String> data = new HashMap<>();
            if (query != null) {
                for (String param : query.split("&")) {
                    String[] pair = param.split("=");
                    if (pair.length > 1) {
                        data.put(URLDecoder.decode(pair[0], "UTF-8"), URLDecoder.decode(pair[1], "UTF-8"));
                    }
                }
            }

            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                 PreparedStatement pstmt = conn.prepareStatement("INSERT INTO Products (sku, product_name, category, unit_price, reorder_level) VALUES (?, ?, ?, ?, ?)")) {
                
                pstmt.setString(1, data.get("sku"));
                pstmt.setString(2, data.get("name"));
                pstmt.setString(3, data.get("category"));
                pstmt.setDouble(4, Double.parseDouble(data.get("price")));
                pstmt.setInt(5, Integer.parseInt(data.get("reorder")));
                pstmt.executeUpdate();

            } catch (Exception e) {
                e.printStackTrace();
                String err = "Error: " + e.getMessage();
                t.sendResponseHeaders(500, err.length());
                OutputStream os = t.getResponseBody();
                os.write(err.getBytes());
                os.close();
                return;
            }
            
            String res = "{\"status\":\"success\"}";
            t.getResponseHeaders().set("Content-Type", "application/json");
            t.sendResponseHeaders(200, res.length());
            OutputStream os = t.getResponseBody();
            os.write(res.getBytes());
            os.close();
        }

        private String escape(String s) {
            if (s == null) return "";
            return s.replace("\"", "\\\"").replace("\n", "").replace("\r", "");
        }
    }
}
