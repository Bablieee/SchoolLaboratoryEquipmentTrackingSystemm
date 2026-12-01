
package com.schoollaboratory.dao;

import com.schoollaboratory.model.Equipment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class EquipmentDao {

    // Records an activity log using the same database connection.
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

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setInt(2, equipmentId);
            statement.setString(3, actionType);
            statement.setString(4, description);
            statement.executeUpdate();
        }
    }

    // Add equipment and record the transaction.
    public boolean addEquipment(
            String equipmentName,
            String category,
            String location,
            String conditionStatus,
            int userId) {

        String sql = """
                INSERT INTO equipment
                (equipment_name, category, location, condition_status)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                int equipmentId;

                try (PreparedStatement statement = connection.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {

                    statement.setString(1, equipmentName);
                    statement.setString(2, category);
                    statement.setString(3, location);
                    statement.setString(4, conditionStatus);
                    statement.executeUpdate();

                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Failed to retrieve equipment ID.");
                        }
                        equipmentId = keys.getInt(1);
                    }
                }

                insertActivityLog(
                        connection,
                        userId,
                        equipmentId,
                        "EQUIPMENT_ADDED",
                        "User [ID " + userId + "] added equipment: " + equipmentName
                );

                connection.commit();
                return true;

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Failed to add equipment: " + e.getMessage());
            return false;
        }
    }

    // Update equipment and record the transaction.
    public boolean updateEquipment(
            int equipmentId,
            String equipmentName,
            String category,
            String location,
            String conditionStatus,
            int userId) {

        String sql = """
                UPDATE equipment
                SET equipment_name = ?,
                    category = ?,
                    location = ?,
                    condition_status = ?
                WHERE equipment_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, equipmentName);
                    statement.setString(2, category);
                    statement.setString(3, location);
                    statement.setString(4, conditionStatus);
                    statement.setInt(5, equipmentId);

                    int rowsUpdated = statement.executeUpdate();

                    if (rowsUpdated == 0) {
                        throw new SQLException("Equipment ID not found.");
                    }
                }

                insertActivityLog(
                        connection,
                        userId,
                        equipmentId,
                        "EQUIPMENT_UPDATED",
                        "User [ID " + userId + "] updated equipment: " + equipmentName
                );

                connection.commit();
                return true;

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Failed to update equipment: " + e.getMessage());
            return false;
        }
    }

    // Delete equipment and record the transaction.
    public boolean deleteEquipment(int equipmentId, int userId) {

        String sql = """
                DELETE FROM equipment
                WHERE equipment_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                String equipmentName;

                try (PreparedStatement findStatement = connection.prepareStatement(
                        "SELECT equipment_name FROM equipment WHERE equipment_id = ?")) {

                    findStatement.setInt(1, equipmentId);

                    try (ResultSet resultSet = findStatement.executeQuery()) {
                        if (!resultSet.next()) {
                            throw new SQLException("Equipment ID not found.");
                        }

                        equipmentName = resultSet.getString("equipment_name");
                    }
                }

                // Log before deleting the equipment.
                insertActivityLog(
                        connection,
                        userId,
                        equipmentId,
                        "EQUIPMENT_DELETED",
                        "User [ID " + userId + "] deleted equipment: " + equipmentName
                );

                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setInt(1, equipmentId);

                    if (statement.executeUpdate() == 0) {
                        throw new SQLException("Equipment could not be deleted.");
                    }
                }

                connection.commit();
                return true;

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Failed to delete equipment: " + e.getMessage());
            return false;
        }
    }

    // Retrieve all equipment records.
    public List<Equipment> getAllEquipment() {

        List<Equipment> equipmentList = new ArrayList<>();

        String sql = """
                SELECT * FROM equipment
                ORDER BY equipment_id ASC
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                equipmentList.add(new Equipment(
                        resultSet.getInt("equipment_id"),
                        resultSet.getString("equipment_name"),
                        resultSet.getString("category"),
                        resultSet.getString("location"),
                        resultSet.getString("condition_status")
                ));
            }

        } catch (SQLException e) {
            System.out.println("Failed to retrieve equipment: " + e.getMessage());
        }

        return equipmentList;
    }
}
