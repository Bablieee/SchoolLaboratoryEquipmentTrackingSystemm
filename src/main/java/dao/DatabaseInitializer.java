
package com.schoollaboratory.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

public class DatabaseInitializer {

    public boolean initialize() {

        String usersTable = """
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    username TEXT NOT NULL UNIQUE,
                    password TEXT NOT NULL,
                    roles TEXT NOT NULL,
                    status TEXT NOT NULL DEFAULT 'PENDING'
                )
                """;

        String equipmentTable = """
                CREATE TABLE IF NOT EXISTS equipment (
                    equipment_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    equipment_name TEXT NOT NULL,
                    category TEXT NOT NULL,
                    location TEXT NOT NULL,
                    condition_status TEXT NOT NULL
                )
                """;

        String activityLogsTable = """
                CREATE TABLE IF NOT EXISTS activity_logs (
                    log_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    equipment_id INTEGER,
                    action_type TEXT NOT NULL,
                    description TEXT NOT NULL,
                    timestamp TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,

                    FOREIGN KEY (user_id) REFERENCES users(id)
                        ON DELETE CASCADE,

                    FOREIGN KEY (equipment_id)
                        REFERENCES equipment(equipment_id)
                        ON DELETE SET NULL
                )
                """;

        String borrowingTransactionsTable = """
                CREATE TABLE IF NOT EXISTS borrowing_transactions (
                    transaction_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    equipment_id INTEGER NOT NULL,
                    user_id INTEGER NOT NULL,
                    borrower_name TEXT NOT NULL,
                    borrow_date TEXT NOT NULL,
                    due_date TEXT NOT NULL,
                    return_date TEXT,
                    status TEXT NOT NULL DEFAULT 'BORROWED',
                    condition_on_return TEXT,

                    FOREIGN KEY (equipment_id)
                        REFERENCES equipment(equipment_id)
                        ON DELETE RESTRICT,

                    FOREIGN KEY (user_id)
                        REFERENCES users(id)
                        ON DELETE RESTRICT
                )
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement()) {

            // Create the main tables first.
            statement.execute(usersTable);
            statement.execute(equipmentTable);
            statement.execute(activityLogsTable);

            // Check whether activity_logs already has equipment_id.
            boolean hasEquipmentId = false;

            try (ResultSet resultSet =
                         statement.executeQuery(
                                 "PRAGMA table_info(activity_logs)"
                         )) {

                while (resultSet.next()) {

                    if ("equipment_id".equalsIgnoreCase(
                            resultSet.getString("name"))) {

                        hasEquipmentId = true;
                        break;
                    }
                }
            }

            // Add equipment_id if it is missing.
            if (!hasEquipmentId) {

                statement.execute("""
                        ALTER TABLE activity_logs
                        ADD COLUMN equipment_id INTEGER
                        REFERENCES equipment(equipment_id)
                        ON DELETE SET NULL
                        """);
            }

            // Create borrowing transactions.
            statement.execute(borrowingTransactionsTable);

            System.out.println("Database initialized successfully!");

            return true;

        } catch (SQLException e) {

            System.out.println(
                    "Database initialization failed: " + e.getMessage()
            );

            return false;
        }
    }
}
