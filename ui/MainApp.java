package ui;

import javax.swing.*;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import java.awt.*;
import DBconnector.DatabaseConnector;
/**
 * MainApp - The main application class
 * Creates the JFrame window with a tabbed interface for each table
 */
public class MainApp extends JFrame {

    // Modern color palette
    public static final Color PRIMARY_COLOR = new Color(99, 102, 241);      // Indigo
    public static final Color SECONDARY_COLOR = new Color(139, 92, 246);    // Purple
    public static final Color ACCENT_COLOR = new Color(59, 130, 246);       // Blue
    public static final Color BACKGROUND_COLOR = new Color(248, 250, 252);  // Light gray-blue
    public static final Color PANEL_BACKGROUND = new Color(255, 255, 255);  // White
    public static final Color TEXT_COLOR = new Color(30, 41, 59);           // Dark slate
    public static final Color BORDER_COLOR = new Color(226, 232, 240);      // Light border
    public static final Color BUTTON_BG = new Color(99, 102, 241);          // Indigo button
    public static final Color BUTTON_HOVER = new Color(79, 70, 229);        // Darker indigo
    public static final Color DELETE_BUTTON = new Color(239, 68, 68);       // Red
    public static final Color DELETE_HOVER = new Color(220, 38, 38);        // Darker red
    public static final Color SUCCESS_COLOR = new Color(34, 197, 94);       // Green

    public MainApp() {
        // Set up the main window
        setTitle("Synapse Festival Management System");
        setSize(1400, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen

        // Set modern look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Set background color
        getContentPane().setBackground(BACKGROUND_COLOR);

        // Create modern tabbed pane
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setBackground(PANEL_BACKGROUND);
        tabbedPane.setForeground(TEXT_COLOR);

        // Style the tabbed pane
        UIManager.put("TabbedPane.selected", PRIMARY_COLOR);
        UIManager.put("TabbedPane.contentAreaColor", PANEL_BACKGROUND);
        UIManager.put("TabbedPane.borderHightlightColor", BORDER_COLOR);

        // Add tabs for each table
        tabbedPane.addTab("🎪 Festivals", new FestivalPanel());
        tabbedPane.addTab("🎭 Events", new EventPanel());
        tabbedPane.addTab("🎤 Artists", new ArtistPanel());
        tabbedPane.addTab("👥 Participants", new ParticipantPanel());
        tabbedPane.addTab("🎫 Passes", new PassPanel());

        // Add padding around tabbed pane
        JPanel containerPanel = new JPanel(new BorderLayout());
        containerPanel.setBackground(BACKGROUND_COLOR);
        containerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        containerPanel.add(tabbedPane, BorderLayout.CENTER);

        // Add tabbed pane to frame
        add(containerPanel);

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
