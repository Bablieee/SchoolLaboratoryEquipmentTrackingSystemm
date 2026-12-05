
package com.schoollaboratory.dao;

import com.schoollaboratory.model.BorrowingTransaction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class BorrowingTransactionDao {

    // Insert an activity log using the same transaction connection.
    private void insertActivityLog(
            Connection connection,
            int userId,
            int equipmentId,
            String actionType,
            String description
    ) throws SQLException {

        String sql = """
                INSERT INTO activity_logs
                (user_id, equipment_id, action_type, description)
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setInt(2, equipmentId);
            statement.setString(3, actionType);
            statement.setString(4, description);

            statement.executeUpdate();
        }
    }

    // Borrow equipment.
    public boolean borrowEquipment(
            int equipmentId,
            String borrowerName,
            String borrowDate,
            String dueDate,
            int userId
    ) {

        // Validate borrowing dates.
        try {
            LocalDate borrow = LocalDate.parse(borrowDate);
            LocalDate due = LocalDate.parse(dueDate);

            if (due.isBefore(borrow)) {
                System.out.println(
                        "Due date cannot be before borrow date."
                );
                return false;
            }

        } catch (DateTimeParseException | NullPointerException e) {
            System.out.println(
                    "Invalid date. Use YYYY-MM-DD format."
            );
            return false;
        }

        if (borrowerName == null || borrowerName.isBlank()) {
            System.out.println("Borrower name cannot be empty.");
            return false;
        }

        String checkEquipmentSql = """
                SELECT equipment_name, condition_status
                FROM equipment
                WHERE equipment_id = ?
                """;

        String checkBorrowingSql = """
                SELECT transaction_id
                FROM borrowing_transactions
                WHERE equipment_id = ?
                AND status IN ('BORROWED', 'OVERDUE')
                """;

        String insertSql = """
                INSERT INTO borrowing_transactions
                (equipment_id, user_id, borrower_name,
                 borrow_date, due_date, status)
                VALUES (?, ?, ?, ?, ?, 'BORROWED')
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                String equipmentName;
                String conditionStatus;

                // Check whether equipment exists and is in good condition.
                try (PreparedStatement statement =
                             connection.prepareStatement(checkEquipmentSql)) {

                    statement.setInt(1, equipmentId);

                    try (ResultSet resultSet = statement.executeQuery()) {

                        if (!resultSet.next()) {
                            throw new SQLException(
                                    "Equipment ID not found."
                            );
                        }

                        equipmentName =
                                resultSet.getString("equipment_name");

                        conditionStatus =
                                resultSet.getString("condition_status");
                    }
                }

                // Only GOOD equipment can be borrowed.
                if (conditionStatus == null
                        || !conditionStatus.trim().equalsIgnoreCase("GOOD")) {

                    throw new SQLException(
                            "Damaged equipment cannot be borrowed."
                    );
                }

                // Prevent borrowing equipment that is already borrowed.
                try (PreparedStatement statement =
                             connection.prepareStatement(checkBorrowingSql)) {

                    statement.setInt(1, equipmentId);

                    try (ResultSet resultSet = statement.executeQuery()) {

                        if (resultSet.next()) {
                            throw new SQLException(
                                    "Equipment is currently borrowed or overdue."
                            );
                        }
                    }
                }

                // Insert borrowing transaction.
                try (PreparedStatement statement =
                             connection.prepareStatement(insertSql)) {

                    statement.setInt(1, equipmentId);
                    statement.setInt(2, userId);
                    statement.setString(3, borrowerName.trim());
                    statement.setString(4, borrowDate);
                    statement.setString(5, dueDate);

                    statement.executeUpdate();
                }

                // Record borrowing activity.
                insertActivityLog(
                        connection,
                        userId,
                        equipmentId,
                        "BORROWING_CREATED",
                        "User [ID " + userId + "] borrowed "
                                + equipmentName + " for "
                                + borrowerName
                );

                connection.commit();

                System.out.println("Equipment borrowed successfully!");
                return true;

            } catch (SQLException e) {

                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {

            System.out.println(
                    "Failed to borrow equipment: " + e.getMessage()
            );
            return false;
        }
    }

    // Return borrowed equipment.
    public boolean returnEquipment(
            int transactionId,
            String returnDate,
            String conditionOnReturn,
            int userId
    ) {

        try {
            LocalDate.parse(returnDate);

        } catch (DateTimeParseException | NullPointerException e) {

            System.out.println(
                    "Invalid date. Use YYYY-MM-DD format."
            );
            return false;
        }

        if (conditionOnReturn == null) {
            System.out.println("Return condition is required.");
            return false;
        }

        conditionOnReturn = conditionOnReturn.trim().toUpperCase();

        if (!conditionOnReturn.equals("GOOD")
                && !conditionOnReturn.equals("DAMAGED")) {

            System.out.println(
                    "Condition must be GOOD or DAMAGED."
            );
            return false;
        }

        String findTransactionSql = """
                SELECT equipment_id, borrower_name, borrow_date, status
                FROM borrowing_transactions
                WHERE transaction_id = ?
                """;

        String updateTransactionSql = """
                UPDATE borrowing_transactions
                SET return_date = ?,
                    status = 'RETURNED',
                    condition_on_return = ?
                WHERE transaction_id = ?
                AND status IN ('BORROWED', 'OVERDUE')
                """;

        String updateEquipmentSql = """
                UPDATE equipment
                SET condition_status = ?
                WHERE equipment_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                int equipmentId;
                String borrowerName;
                String borrowDate;
                String currentStatus;

                // Find the borrowing transaction.
                try (PreparedStatement statement =
                             connection.prepareStatement(findTransactionSql)) {

                    statement.setInt(1, transactionId);

                    try (ResultSet resultSet = statement.executeQuery()) {

                        if (!resultSet.next()) {
                            throw new SQLException(
                                    "Transaction ID not found."
                            );
                        }

                        equipmentId =
                                resultSet.getInt("equipment_id");

                        borrowerName =
                                resultSet.getString("borrower_name");

                        borrowDate =
                                resultSet.getString("borrow_date");

                        currentStatus =
                                resultSet.getString("status");
                    }
                }

                if (!"BORROWED".equals(currentStatus)
                        && !"OVERDUE".equals(currentStatus)) {

                    throw new SQLException(
                            "This transaction has already been returned."
                    );
                }

                if (LocalDate.parse(returnDate)
                        .isBefore(LocalDate.parse(borrowDate))) {

                    throw new SQLException(
                            "Return date cannot be before borrow date."
                    );
                }

                // Update borrowing transaction.
                try (PreparedStatement statement =
                             connection.prepareStatement(updateTransactionSql)) {

                    statement.setString(1, returnDate);
                    statement.setString(2, conditionOnReturn);
                    statement.setInt(3, transactionId);

                    if (statement.executeUpdate() == 0) {
                        throw new SQLException(
                                "Unable to update borrowing transaction."
                        );
                    }
                }

                // Update equipment condition.
                try (PreparedStatement statement =
                             connection.prepareStatement(updateEquipmentSql)) {

                    statement.setString(1, conditionOnReturn);
                    statement.setInt(2, equipmentId);

                    statement.executeUpdate();
                }

                // Record return activity.
                insertActivityLog(
                        connection,
                        userId,
                        equipmentId,
                        "EQUIPMENT_RETURNED",
                        "User [ID " + userId + "] returned equipment "
                                + "from Transaction ID " + transactionId
                                + ". Borrower: " + borrowerName
                                + ". Condition: " + conditionOnReturn
                );

                connection.commit();

                System.out.println("Equipment returned successfully!");
                return true;

            } catch (SQLException e) {

                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {

            System.out.println(
                    "Failed to return equipment: " + e.getMessage()
            );
            return false;
        }
    }

    // Retrieve all borrowing transactions.
    public List<BorrowingTransaction> getAllTransactions() {

        List<BorrowingTransaction> transactions =
                new ArrayList<>();

        String sql = """
                SELECT transaction_id, equipment_id, user_id,
                       borrower_name, borrow_date, due_date,
                       return_date, status, condition_on_return
                FROM borrowing_transactions
                ORDER BY transaction_id DESC
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                transactions.add(new BorrowingTransaction(
                        resultSet.getInt("transaction_id"),
                        resultSet.getInt("equipment_id"),
                        resultSet.getInt("user_id"),
                        resultSet.getString("borrower_name"),
                        resultSet.getString("borrow_date"),
                        resultSet.getString("due_date"),
                        resultSet.getString("return_date"),
                        resultSet.getString("status"),
                        resultSet.getString("condition_on_return")
                ));
            }

        } catch (SQLException e) {

            System.out.println(
                    "Failed to retrieve transactions: " + e.getMessage()
            );
        }

        return transactions;
    }

    // Automatically mark unreturned overdue transactions.
    public void refreshOverdueStatuses(int userId) {

        // Use the computer's current local date.
        LocalDate today = LocalDate.now();

        String findOverdueSql = """
                SELECT transaction_id, equipment_id, borrower_name
                FROM borrowing_transactions
                WHERE status = 'BORROWED'
                AND due_date < ?
                AND return_date IS NULL
                """;

        String updateSql = """
                UPDATE borrowing_transactions
                SET status = 'OVERDUE'
                WHERE transaction_id = ?
                AND status = 'BORROWED'
                AND return_date IS NULL
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                List<Integer> transactionIds = new ArrayList<>();
                List<Integer> equipmentIds = new ArrayList<>();
                List<String> borrowerNames = new ArrayList<>();

                // Find overdue transactions.
                try (PreparedStatement statement =
                             connection.prepareStatement(findOverdueSql)) {

                    statement.setString(1, today.toString());

                    try (ResultSet resultSet = statement.executeQuery()) {

                        while (resultSet.next()) {

                            transactionIds.add(
                                    resultSet.getInt("transaction_id")
                            );

                            equipmentIds.add(
                                    resultSet.getInt("equipment_id")
                            );

                            borrowerNames.add(
                                    resultSet.getString("borrower_name")
                            );
                        }
                    }
                }

                // Update status and record each overdue activity.
                try (PreparedStatement statement =
                             connection.prepareStatement(updateSql)) {

                    for (int i = 0; i < transactionIds.size(); i++) {

                        statement.setInt(1, transactionIds.get(i));

                        int updated = statement.executeUpdate();

                        if (updated > 0) {

                            insertActivityLog(
                                    connection,
                                    userId,
                                    equipmentIds.get(i),
                                    "BORROWING_OVERDUE",
                                    "Transaction ID "
                                            + transactionIds.get(i)
                                            + " is overdue. Borrower: "
                                            + borrowerNames.get(i)
                            );
                        }
                    }
                }

                connection.commit();

            } catch (SQLException e) {

                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {

            System.out.println(
                    "Failed to refresh overdue transactions: "
                            + e.getMessage()
            );
        }
    }
}
