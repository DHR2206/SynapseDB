package dao;

import DBconnector.DatabaseConnector;

/**
 * ArtistDAO - Data Access Object for Artists table
 * Independent table (no foreign key dependencies)
 */
public class ArtistDAO {
    
    /**
     * CREATE - Add a new artist
     */
    public boolean addArtist(String artistId, String artistName, String genre, 
                            String managerName, String email, String contactNo, int fees) {
        String sql = "INSERT INTO artists (artist_id, artist_name, genre, manager_name, " +
                    "email, contact_no, fees) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, artistId);
            pstmt.setString(2, artistName);
            pstmt.setString(3, genre);
            pstmt.setString(4, managerName);
            pstmt.setString(5, email);
            pstmt.setString(6, contactNo);
            pstmt.setInt(7, fees);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error adding artist: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * READ - Get all artists
     */
    public Object[][] getAllArtistsData() {
        String sql = "SELECT artist_id, artist_name, genre, manager_name, email, contact_no, fees " +
                    "FROM artists ORDER BY artist_id";
        List<Object[]> dataList = new ArrayList<>();
        
        try (Connection conn = DatabaseConnector.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Object[] row = {
                    rs.getString("artist_id"),
                    rs.getString("artist_name"),
                    rs.getString("genre"),
                    rs.getString("manager_name"),
                    rs.getString("email"),
                    rs.getString("contact_no"),
                    rs.getInt("fees")
                };
                dataList.add(row);
            }
            
        } catch (SQLException e) {
            System.err.println("Error fetching artist data: " + e.getMessage());
        }
        
        return dataList.toArray(new Object[0][]);
    }
    
    /**
     * DELETE - Remove an artist by ID
     */
    public boolean deleteArtist(String artistId) {
        String sql = "DELETE FROM artists WHERE artist_id = ?";
        
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, artistId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting artist: " + e.getMessage());
            return false;
        }
    }
}
