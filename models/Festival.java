package models;
import DBconnector.DatabaseConnector;
/**
 * Festival Model - Represents a festival record from the database
 * This is a simple Java object (POJO) to hold festival data
 */
public class Festival {
    private String festivalId;
    private String theme;
    private String festivalYear;
    
    // Constructor
    public Festival(String festivalId, String theme, String festivalYear) {
        this.festivalId = festivalId;
        this.theme = theme;
        this.festivalYear = festivalYear;
    }
    
    // Getters
    public String getFestivalId() {
        return festivalId;
    }
    
    public String getTheme() {
        return theme;
    }
    
    public String getFestivalYear() {
        return festivalYear;
    }
    
    /**
     * Override toString() for JComboBox display
     * This makes the dropdown show "FEST001 - Tech Fest 2024" instead of "models.Festival@hashcode"
     */
    @Override
    public String toString() {
        return festivalId + " - " + theme + " " + festivalYear;
    }
}
