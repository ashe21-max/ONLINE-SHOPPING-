package com.papantsh.onlineshop;

import java.sql.*;

public class DbInspector {
    
    public static void printDatabaseSchema() {
        System.out.println("=== CURRENT DATABASE SCHEMA ===");
        
        try (Connection conn = DBHandler.getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            
            // List all tables
            System.out.println("\n=== TABLES ===");
            ResultSet tables = meta.getTables(null, null, null, new String[]{"TABLE"});
            while (tables.next()) {
                String tableName = tables.getString("TABLE_NAME");
                System.out.println("\nTable: " + tableName);
                
                // List columns for this table
                ResultSet columns = meta.getColumns(null, null, tableName, null);
                System.out.println("Columns:");
                while (columns.next()) {
                    String colName = columns.getString("COLUMN_NAME");
                    String colType = columns.getString("TYPE_NAME");
                    int colSize = columns.getInt("COLUMN_SIZE");
                    System.out.println("  - " + colName + " (" + colType + "[" + colSize + "])");
                }
                columns.close();
            }
            tables.close();
            
            // Check foreign keys
            System.out.println("\n=== FOREIGN KEYS ===");
            ResultSet importedKeys = meta.getImportedKeys(null, null, "orders");
            while (importedKeys.next()) {
                System.out.println("Orders references: " + 
                    importedKeys.getString("PKTABLE_NAME") + "." + 
                    importedKeys.getString("PKCOLUMN_NAME"));
            }
            importedKeys.close();
            
        } catch (SQLException e) {
            System.err.println("Error inspecting database: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public static void main(String[] args) {
        printDatabaseSchema();
    }
}