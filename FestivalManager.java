import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

/**
 * Festival Management System - Lab 11 JDBC Assignment
 * Complete CRUD Application using Java Swing and PostgreSQL JDBC
 * 
 * @author Your Name
 * @date November 2025
 */
public class FestivalManager extends JFrame {
    
    // ============= DATABASE CONNECTION CONFIGURATION =============
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/festivaldb";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "your_password";  // CHANGE THIS!
    
    // ============= UI COMPONENTS =============
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtFestivalID, txtTheme, txtYear, txtStartDate, txtEndDate;
    private JButton btnAdd, btnUpdate, btnDelete, btnRefresh, btnClear;
    private Connection connection;
    
    // ============= CONSTRUCTOR =============
    public FestivalManager() {
        setTitle("Festival Management System - JDBC CRUD Operations");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Initialize database connection
        connectToDatabase();
        
        // Create UI
        createUI();
        
        // Load initial data
        loadFestivalData();
    }
    
    // ============= DATABASE CONNECTION METHOD =============
    /**
     * Establishes connection to PostgreSQL database using JDBC
     * This is the core connectivity code required for Lab 11
     */
    private void connectToDatabase() {
        try {
            // Load PostgreSQL JDBC Driver
            Class.forName("org.postgresql.Driver");
            
            // Create connection
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            
            System.out.println("✓ Database connected successfully!");
            JOptionPane.showMessageDialog(this, 
                "Connected to Database Successfully!", 
                "Connection Status", 
                JOptionPane.INFORMATION_MESSAGE);
            
        } catch (ClassNotFoundException e) {
            System.err.println("PostgreSQL JDBC Driver not found!");
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "JDBC Driver not found! Please add postgresql.jar to classpath.", 
                "Driver Error", 
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        } catch (SQLException e) {
            System.err.println("Database connection failed!");
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Database connection failed!\n" + e.getMessage(), 
                "Connection Error", 
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
    
    // ============= UI CREATION =============
    private void createUI() {
        // Main panel with BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // ===== TOP PANEL: Form for Input =====
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Festival Details"));
        
        formPanel.add(new JLabel("Festival ID:"));
        txtFestivalID = new JTextField();
        formPanel.add(txtFestivalID);
        
        formPanel.add(new JLabel("Theme:"));
        txtTheme = new JTextField();
        formPanel.add(txtTheme);
        
        formPanel.add(new JLabel("Year:"));
        txtYear = new JTextField();
        formPanel.add(txtYear);
        
        formPanel.add(new JLabel("Start Date (YYYY-MM-DD):"));
        txtStartDate = new JTextField();
        formPanel.add(txtStartDate);
        
        formPanel.add(new JLabel("End Date (YYYY-MM-DD):"));
        txtEndDate = new JTextField();
        formPanel.add(txtEndDate);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btnAdd = new JButton("➕ Add Festival");
        btnUpdate = new JButton("✏️ Update");
        btnDelete = new JButton("🗑️ Delete");
        btnRefresh = new JButton("🔄 Refresh");
        btnClear = new JButton("🧹 Clear Fields");
        
        btnAdd.setBackground(new Color(46, 204, 113));
        btnUpdate.setBackground(new Color(52, 152, 219));
        btnDelete.setBackground(new Color(231, 76, 60));
        btnRefresh.setBackground(new Color(241, 196, 15));
        btnClear.setBackground(new Color(149, 165, 166));
        
        // Make buttons white text
        btnAdd.setForeground(Color.WHITE);
        btnUpdate.setForeground(Color.WHITE);
        btnDelete.setForeground(Color.WHITE);
        btnRefresh.setForeground(Color.WHITE);
        btnClear.setForeground(Color.WHITE);
        
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnClear);
        
        formPanel.add(buttonPanel);
        
        mainPanel.add(formPanel, BorderLayout.NORTH);
        
        // ===== CENTER PANEL: Table Display =====
        String[] columnNames = {"Festival ID", "Theme", "Year", "Start Date", "End Date"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        
        // Add selection listener to populate form
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                populateFormFromTable();
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Festival Records"));
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(mainPanel);
        
        // ===== ACTION LISTENERS =====
        btnAdd.addActionListener(e -> addFestival());
        btnUpdate.addActionListener(e -> updateFestival());
        btnDelete.addActionListener(e -> deleteFestival());
        btnRefresh.addActionListener(e -> loadFestivalData());
        btnClear.addActionListener(e -> clearFields());
    }
    
    // ============= CRUD OPERATION: CREATE =============
    /**
     * INSERT operation - Adds new festival to database
     */
    private void addFestival() {
        // Validate input
        if (!validateInput()) {
            return;
        }
        
        String sql = "INSERT INTO Festival (Festival_ID, Theme, Festival_Year, Start_date, End_date) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, txtFestivalID.getText().trim());
            pstmt.setString(2, txtTheme.getText().trim());
            pstmt.setString(3, txtYear.getText().trim());
            pstmt.setDate(4, Date.valueOf(txtStartDate.getText().trim()));
            pstmt.setDate(5, Date.valueOf(txtEndDate.getText().trim()));
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, 
                    "Festival added successfully!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                loadFestivalData();
                clearFields();
                System.out.println("✓ INSERT: Festival " + txtFestivalID.getText() + " added.");
            }
            
        } catch (SQLException e) {
            System.err.println("Error adding festival: " + e.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Error adding festival:\n" + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // ============= CRUD OPERATION: READ =============
    /**
     * SELECT operation - Retrieves all festivals from database
     */
    private void loadFestivalData() {
        tableModel.setRowCount(0); // Clear existing data
        
        String sql = "SELECT Festival_ID, Theme, Festival_Year, Start_date, End_date " +
                     "FROM Festival ORDER BY Festival_Year";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            int count = 0;
            while (rs.next()) {
                Object[] row = {
                    rs.getString("Festival_ID"),
                    rs.getString("Theme"),
                    rs.getString("Festival_Year"),
                    rs.getDate("Start_date"),
                    rs.getDate("End_date")
                };
                tableModel.addRow(row);
                count++;
            }
            
            System.out.println("✓ SELECT: Loaded " + count + " festival records.");
            
        } catch (SQLException e) {
            System.err.println("Error loading festival data: " + e.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Error loading data:\n" + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // ============= CRUD OPERATION: UPDATE =============
    /**
     * UPDATE operation - Modifies existing festival record
     */
    private void updateFestival() {
        if (table.getSelectedRow() == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please select a festival to update!", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (!validateInput()) {
            return;
        }
        
        String sql = "UPDATE Festival SET Theme = ?, Festival_Year = ?, " +
                     "Start_date = ?, End_date = ? WHERE Festival_ID = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, txtTheme.getText().trim());
            pstmt.setString(2, txtYear.getText().trim());
            pstmt.setDate(3, Date.valueOf(txtStartDate.getText().trim()));
            pstmt.setDate(4, Date.valueOf(txtEndDate.getText().trim()));
            pstmt.setString(5, txtFestivalID.getText().trim());
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, 
                    "Festival updated successfully!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                loadFestivalData();
                clearFields();
                System.out.println("✓ UPDATE: Festival " + txtFestivalID.getText() + " updated.");
            } else {
                JOptionPane.showMessageDialog(this, 
                    "No festival found with that ID!", 
                    "Update Failed", 
                    JOptionPane.WARNING_MESSAGE);
            }
            
        } catch (SQLException e) {
            System.err.println("Error updating festival: " + e.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Error updating festival:\n" + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // ============= CRUD OPERATION: DELETE =============
    /**
     * DELETE operation - Removes festival from database
     */
    private void deleteFestival() {
        if (table.getSelectedRow() == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please select a festival to delete!", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this festival?", 
            "Confirm Delete", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        
        String sql = "DELETE FROM Festival WHERE Festival_ID = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, txtFestivalID.getText().trim());
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, 
                    "Festival deleted successfully!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                loadFestivalData();
                clearFields();
                System.out.println("✓ DELETE: Festival " + txtFestivalID.getText() + " deleted.");
            } else {
                JOptionPane.showMessageDialog(this, 
                    "No festival found with that ID!", 
                    "Delete Failed", 
                    JOptionPane.WARNING_MESSAGE);
            }
            
        } catch (SQLException e) {
            System.err.println("Error deleting festival: " + e.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Error deleting festival:\n" + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // ============= HELPER METHODS =============
    
    /**
     * Populates form fields from selected table row
     */
    private void populateFormFromTable() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow != -1) {
            txtFestivalID.setText(tableModel.getValueAt(selectedRow, 0).toString());
            txtTheme.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtYear.setText(tableModel.getValueAt(selectedRow, 2).toString());
            txtStartDate.setText(tableModel.getValueAt(selectedRow, 3).toString());
            txtEndDate.setText(tableModel.getValueAt(selectedRow, 4).toString());
        }
    }
    
    /**
     * Clears all input fields
     */
    private void clearFields() {
        txtFestivalID.setText("");
        txtTheme.setText("");
        txtYear.setText("");
        txtStartDate.setText("");
        txtEndDate.setText("");
        table.clearSelection();
    }
    
    /**
     * Validates user input before database operations
     */
    private boolean validateInput() {
        if (txtFestivalID.getText().trim().isEmpty() ||
            txtTheme.getText().trim().isEmpty() ||
            txtYear.getText().trim().isEmpty() ||
            txtStartDate.getText().trim().isEmpty() ||
            txtEndDate.getText().trim().isEmpty()) {
            
            JOptionPane.showMessageDialog(this, 
                "All fields are required!", 
                "Validation Error", 
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        // Validate date format
        try {
            Date.valueOf(txtStartDate.getText().trim());
            Date.valueOf(txtEndDate.getText().trim());
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, 
                "Invalid date format! Use YYYY-MM-DD", 
                "Validation Error", 
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        return true;
    }
    
    /**
     * Closes database connection when application exits
     */
    private void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✓ Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
    
    // ============= MAIN METHOD =============
    public static void main(String[] args) {
        // Use system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            FestivalManager app = new FestivalManager();
            app.setVisible(true);
            
            // Add shutdown hook to close database connection
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                app.closeConnection();
            }));
        });
    }
}
