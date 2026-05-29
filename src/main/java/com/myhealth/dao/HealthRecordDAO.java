package com.myhealth.dao;

import com.myhealth.model.HealthRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for health record database operations.
 */
public class HealthRecordDAO {

    private final Connection connection;

    public HealthRecordDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    /**
     * Inserts a new health record for a user.
     *
     * @param record the HealthRecord to save
     * @return true if successful
     */
    public boolean addRecord(HealthRecord record) {
        String sql = """
                INSERT INTO health_records
                    (user_id, weight, temperature, blood_pressure, note, timestamp)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, record.getUserId());
            setDoubleOrNull(stmt, 2, record.getWeight());
            setDoubleOrNull(stmt, 3, record.getTemperature());
            stmt.setString(4, record.getBloodPressure());
            stmt.setString(5, record.getNote());
            stmt.setString(6, LocalDate.now().toString());
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Add record error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Retrieves all health records for a specific user,
     * ordered by most recent first.
     *
     * @param userId the user's ID
     * @return list of HealthRecord objects
     */
    public List<HealthRecord> getRecordsByUser(int userId) {
        String sql = """
                SELECT * FROM health_records
                WHERE user_id = ?
                ORDER BY timestamp DESC, id DESC
                """;

        List<HealthRecord> records = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                records.add(new HealthRecord(
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    getDoubleOrNull(rs, "weight"),
                    getDoubleOrNull(rs, "temperature"),
                    rs.getString("blood_pressure"),
                    rs.getString("note"),
                    rs.getString("timestamp")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Fetch records error: " + e.getMessage());
        }

        return records;
    }

    /**
     * Updates an existing health record.
     *
     * @param record the updated HealthRecord
     * @return true if successful
     */
    public boolean updateRecord(HealthRecord record) {
        String sql = """
                UPDATE health_records
                SET weight = ?, temperature = ?, blood_pressure = ?, note = ?
                WHERE id = ? AND user_id = ?
                """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            setDoubleOrNull(stmt, 1, record.getWeight());
            setDoubleOrNull(stmt, 2, record.getTemperature());
            stmt.setString(3, record.getBloodPressure());
            stmt.setString(4, record.getNote());
            stmt.setInt(5, record.getId());
            stmt.setInt(6, record.getUserId());
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Update record error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Deletes a health record by ID.
     *
     * @param recordId the record's ID
     * @param userId the owner's user ID (safety check)
     * @return true if successful
     */
    public boolean deleteRecord(int recordId, int userId) {
        String sql = "DELETE FROM health_records WHERE id = ? AND user_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, recordId);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Delete record error: " + e.getMessage());
            return false;
        }
    }

    // Helpers 

    private void setDoubleOrNull(PreparedStatement stmt, int index, Double value)
            throws SQLException {
        if (value != null) {
            stmt.setDouble(index, value);
        } else {
            stmt.setNull(index, java.sql.Types.REAL);
        }
    }

    private Double getDoubleOrNull(ResultSet rs, String column) throws SQLException {
        double value = rs.getDouble(column);
        return rs.wasNull() ? null : value;
    }
}