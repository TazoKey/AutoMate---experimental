package com.automate.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class LocatorDatabase {
    private final String dbPath;

    public LocatorDatabase(String dbPath) {
        this.dbPath = dbPath;
        initSchema();
    }

    private void initSchema() {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
             Statement stmt = conn.createStatement()) {

            String sql = """
                    CREATE TABLE IF NOT EXISTS locators (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        page_name TEXT,
                        page_url TEXT,
                        element_name TEXT,
                        best_selector TEXT,
                        alt_selectors TEXT,
                        confidence REAL,
                        tag TEXT,
                        last_verified TEXT
                    );
                    """;
            stmt.execute(sql);
        } catch (Exception e) {
            throw new RuntimeException("Error initializing SQLite DB", e);
        }
    }

    public Connection connect() {
        try {
            return DriverManager.getConnection("jdbc:sqlite:" + dbPath);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
