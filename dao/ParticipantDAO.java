package dao;

import DBconnector.DatabaseConnector;

import models.Participant;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ParticipantDAO - Data Access Object for Participants table
 * Participants are referenced by Passes table
 */
public class ParticipantDAO {
    
    /**
     * CREATE - Add a new participant
     */
    public boolean addParticipant(String participantId, String name, String gender, 
                                 String contactNumber, String collegeName, int yearOfStudy) {
        String sql = "INSERT INTO participants (participant_id, p_name, gender, contact_number, " +
                    "college_name, year_of_study) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, participantId);
            pstmt.setString(2, name);
            pstmt.setString(3, gender);
            pstmt.setString(4, contactNumber);
            pstmt.setString(5, collegeName);
            pstmt.setInt(6, yearOfStudy);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error adding participant: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * READ - Get all participants (for dropdown in PassPanel)
     */
    public List<Participant> getAllParticipants() {
        List<Participant> participants = new ArrayList<>();
        String sql = "SELECT participant_id, p_name, college_name FROM participants ORDER BY participant_id";
        
        try (Connection conn = DatabaseConnector.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Participant participant = new Participant(
                    rs.getString("participant_id"),
                    rs.getString("p_name"),
                    rs.getString("college_name")
                );
                participants.add(participant);
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching participants: " + e.getMessage());
        }
        
        return participants;
    }
    
    /**
     * READ - Get all participants with full details (for table display)
     */
    public Object[][] getAllParticipantsData() {
        String sql = "SELECT participant_id, p_name, gender, contact_number, college_name, year_of_study " +
                    "FROM participants ORDER BY participant_id";
        List<Object[]> dataList = new ArrayList<>();
        
        try (Connection conn = DatabaseConnector.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Object[] row = {
                    rs.getString("participant_id"),
                    rs.getString("p_name"),
                    rs.getString("gender"),
                    rs.getString("contact_number"),
                    rs.getString("college_name"),
                    rs.getInt("year_of_study")
                };
                dataList.add(row);
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching participant data: " + e.getMessage());
        }
        
        return dataList.toArray(new Object[0][]);
    }
    
    /**
     * DELETE - Remove a participant by ID
     */
    public boolean deleteParticipant(String participantId) {
        String sql = "DELETE FROM participants WHERE participant_id = ?";
        
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, participantId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting participant: " + e.getMessage());
            return false;
        }
    }
}
