package models;

/**
 * Participant Model - Represents a participant record from the database
 * Used for the dropdown in PassPanel
 */
public class Participant {
    private String participantId;
    private String name;
    private String collegeName;
    
    // Constructor
    public Participant(String participantId, String name, String collegeName) {
        this.participantId = participantId;
        this.name = name;
        this.collegeName = collegeName;
    }
    
    // Getters
    public String getParticipantId() {
        return participantId;
    }
    
    public String getName() {
        return name;
    }
    
    public String getCollegeName() {
        return collegeName;
    }
    
    /**
     * Override toString() for JComboBox display
     */
    @Override
    public String toString() {
        return participantId + " - " + name + " (" + collegeName + ")";
    }
}
