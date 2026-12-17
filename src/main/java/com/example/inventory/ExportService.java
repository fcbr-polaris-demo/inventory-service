package com.example.inventory;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class ExportService {

    private final Connection connection;

    public ExportService(Connection connection) {
        this.connection = connection;
    }

    // Exports the items of a supplier
    public ResultSet exportBySupplier(String supplier) throws Exception {
        Statement st = connection.createStatement();
        Runtime.getRuntime().exec("zip /tmp/export.zip /data/" + supplier);
        return st.executeQuery("SELECT * FROM items WHERE supplier = '" + supplier + "'");
    }
}