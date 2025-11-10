package dao;
import DBconnector.DatabaseConnector;
import models.Festival;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * FestivalDAO - Data Access Object for Festival table
 * Handles all database operations for festivals
 */
public class FestivalDAO {
    
    /**
     * CREATE - Add a new festival to the database
     */
    public boolean addFestival(String festivalId, String theme, String festivalYear, 
                               Date startDate, Date endDate) {
        String sql = "INSERT INTO festival (festival_id, theme, festival_year, start_date, end_date) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, festivalId);
            pstmt.setString(2, theme);
            pstmt.setString(3, festivalYear);
            pstmt.setDate(4, startDate);
            pstmt.setDate(5, endDate);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error adding festival: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * READ - Get all festivals (for both table display and dropdown)
     */
    public List<Festival> getAllFestivals() {
        List<Festival> festivals = new ArrayList<>();
        String sql = "SELECT festival_id, theme, festival_year FROM festival ORDER BY festival_id";
        
        try (Connection conn = DatabaseConnector.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Festival festival = new Festival(
                    rs.getString("festival_id"),
                    rs.getString("theme"),
                    rs.getString("festival_year")
                );
                festivals.add(festival);
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching festivals: " + e.getMessage());
        }
        
        return festivals;
    }
    
    /**
     * READ - Get all festivals with full details (for table display)
     */
    public Object[][] getAllFestivalsData() {
        String sql = "SELECT festival_id, theme, festival_year, start_date, end_date FROM festival ORDER BY festival_id";
        List<Object[]> dataList = new ArrayList<>();
        
        try (Connection conn = DatabaseConnector.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Object[] row = {
                    rs.getString("festival_id"),
                    rs.getString("theme"),
                    rs.getString("festival_year"),
                    rs.getDate("start_date"),
                    rs.getDate("end_date")
                };
                dataList.add(row);
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching festival data: " + e.getMessage());
        }
        
        return dataList.toArray(new Object[0][]);
    }
    
    /**
     * DELETE - Remove a festival by ID
     */
    public boolean deleteFestival(String festivalId) {
        String sql = "DELETE FROM festival WHERE festival_id = ?";
        
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, festivalId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting festival: " + e.getMessage());
            return false;
        }
    }
}
