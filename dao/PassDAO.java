package dao;
import DBconnector.DatabaseConnector;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * PassDAO - Data Access Object for Passes table
 * Passes are linked to Participants via participant_id foreign key
 */
public class PassDAO {
    
    /**
     * CREATE - Add a new pass linked to a participant
     */
    public boolean addPass(String passId, String passType, Date issueDate, 
                          String barcodeData, int totalSold, int totalPrinted, 
                          String checkinStatus, String participantId) {
        String sql = "INSERT INTO passes (pass_id, pass_type, issue_date, barcode_data, " +
                    "total_sold, total_printed, checkin_status, participant_id) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, passId);
            pstmt.setString(2, passType);
            pstmt.setDate(3, issueDate);
            pstmt.setString(4, barcodeData);
            pstmt.setInt(5, totalSold);
            pstmt.setInt(6, totalPrinted);
            pstmt.setString(7, checkinStatus);
            pstmt.setString(8, participantId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error adding pass: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * READ - Get all passes with their associated participant info
     */
    public Object[][] getAllPassesData() {
        String sql = "SELECT p.pass_id, p.pass_type, p.issue_date, p.barcode_data, " +
                    "p.total_sold, p.total_printed, p.checkin_status, p.participant_id " +
                    "FROM passes p ORDER BY p.pass_id";
        List<Object[]> dataList = new ArrayList<>();
        
        try (Connection conn = DatabaseConnector.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Object[] row = {
                    rs.getString("pass_id"),
                    rs.getString("pass_type"),
                    rs.getDate("issue_date"),
                    rs.getString("barcode_data"),
                    rs.getInt("total_sold"),
                    rs.getInt("total_printed"),
                    rs.getString("checkin_status"),
                    rs.getString("participant_id")
                };
                dataList.add(row);
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching pass data: " + e.getMessage());
        }
        
        return dataList.toArray(new Object[0][]);
    }
    
    /**
     * DELETE - Remove a pass by ID
     */
    public boolean deletePass(String passId) {
        String sql = "DELETE FROM passes WHERE pass_id = ?";
        
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, passId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting pass: " + e.getMessage());
            return false;
        }
    }
}
