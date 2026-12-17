package com.example.inventory;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ItemRepository {

    private static final Logger LOG = LogManager.getLogger(ItemRepository.class);

    // Hardcoded credentials
    private static final String DB_URL = "jdbc:h2:mem:inventory";
    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "Inv3ntory!2024";

    private Connection conn;

    public void init() throws SQLException {
        conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        try (Statement st = conn.createStatement()) {
            st.execute("CREATE TABLE items(id INT PRIMARY KEY, name VARCHAR(100), qty INT)");
            st.execute("INSERT INTO items VALUES (1, 'keyboard', 10), (2, 'monitor', 4)");
        }
    }

    public String search(String name) {
        // User input logged as-is (log injection / Log4Shell with log4j 2.14.1)
        LOG.info("Searching items by name: " + name);
        StringBuilder html = new StringBuilder("<h1>Results for " + name + "</h1><ul>");
        try (Statement st = conn.createStatement();
             // SQL injection: query built by string concatenation
             ResultSet rs = st.executeQuery("SELECT name, qty FROM items WHERE name LIKE '%" + name + "%'")) {
            while (rs.next()) {
                html.append("<li>").append(rs.getString(1)).append(" (").append(rs.getInt(2)).append(")</li>");
            }
        } catch (SQLException e) {
            // Information exposure through error message
            return "Database error: " + e.getMessage();
        }
        return html.append("</ul>").toString();
    }
}
