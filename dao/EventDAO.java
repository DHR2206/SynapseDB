package dao;

import java.sql.*;
import DBconnector.DatabaseConnector;

/**
 * EventDAO - Data Access Object for Event table
 * Events are linked to Festivals via festival_id foreign key
 */
public class EventDAO {
    
    /**
     * CREATE - Add a new event linked to a festival
     */
    public boolean addEvent(String eventId, String eventName, String eventType, 
                           String eventLocation, Date eventDate, Time eventTime,
                           int capacity, int registrationFees, String festivalId) {
        String sql = "INSERT INTO event (event_id, event_name, event_type, event_location, " +
                    "event_date, event_time, capacity, registration_fees, festival_id) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, eventId);
            pstmt.setString(2, eventName);
            pstmt.setString(3, eventType);
            pstmt.setString(4, eventLocation);
            pstmt.setDate(5, eventDate);
            pstmt.setTime(6, eventTime);
            pstmt.setInt(7, capacity);
            pstmt.setInt(8, registrationFees);
            pstmt.setString(9, festivalId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error adding event: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * READ - Get all events with their associated festival info
     */
    public Object[][] getAllEventsData() {
        String sql = "SELECT e.event_id, e.event_name, e.event_type, e.event_location, " +
                    "e.event_date, e.event_time, e.capacity, e.registration_fees, e.festival_id " +
                    "FROM event e ORDER BY e.event_id";
        List<Object[]> dataList = new ArrayList<>();
        
        try (Connection conn = DatabaseConnector.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Object[] row = {
                    rs.getString("event_id"),
                    rs.getString("event_name"),
                    rs.getString("event_type"),
                    rs.getString("event_location"),
                    rs.getDate("event_date"),
                    rs.getTime("event_time"),
                    rs.getInt("capacity"),
                    rs.getInt("registration_fees"),
                    rs.getString("festival_id")
                };
                dataList.add(row);
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching event data: " + e.getMessage());
        }
        
        return dataList.toArray(new Object[0][]);
    }
    
    /**
     * DELETE - Remove an event by ID
     */
    public boolean deleteEvent(String eventId) {
        String sql = "DELETE FROM event WHERE event_id = ?";
        
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, eventId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting event: " + e.getMessage());
            return false;
        }
    }
}
