package ui;

import javax.swing.*;
import DBconnector.DatabaseConnector;
/**
 * MainApp - The main application class
 * Creates the JFrame window with a tabbed interface for each table
 */
public class MainApp extends JFrame {
    
    public MainApp() {
        // Set up the main window
        setTitle("Synapse Festival Management System");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen
        
        // Create tabbed pane
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // Add tabs for each table
        tabbedPane.addTab("Festivals", new FestivalPanel());
        tabbedPane.addTab("Events", new EventPanel());
        tabbedPane.addTab("Artists", new ArtistPanel());
        tabbedPane.addTab("Participants", new ParticipantPanel());
        tabbedPane.addTab("Passes", new PassPanel());
        
        // Add tabbed pane to frame
        add(tabbedPane);
        
        // Make visible
        setVisible(true);
    }
    
    /**
     * Main entry point of the application
     */
    public static void main(String[] args) {
        // Use SwingUtilities to ensure thread safety
        SwingUtilities.invokeLater(() -> {
            System.out.println("=== Synapse Festival Management System ===");
            System.out.println("Starting application...\n");
            
            // Test database connection first
            DatabaseConnector.testConnection();
            System.out.println();
            
            // Create and display the main window
            new MainApp();
        });
    }
}
