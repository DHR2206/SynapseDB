package ui;

import dao.FestivalDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;

/**
 * FestivalPanel - UI for managing Festivals
 * Provides form for adding festivals and table for viewing/deleting them
 */
public class FestivalPanel extends JPanel {
    private FestivalDAO festivalDAO;
    private JTable table;
    private DefaultTableModel tableModel;
    
    // Form fields
    private JTextField festivalIdField, themeField, yearField;
    private JTextField startDateField, endDateField;
    
    public FestivalPanel() {
        festivalDAO = new FestivalDAO();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Create and add components
        add(createFormPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        
        // Load initial data
        refreshTable();
    }
    
    /**
     * Creates the form panel for adding new festivals
     */
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Add New Festival"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Festival ID
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Festival ID:"), gbc);
        gbc.gridx = 1;
        festivalIdField = new JTextField(15);
        panel.add(festivalIdField, gbc);
        
        // Theme
        gbc.gridx = 2; gbc.gridy = 0;
        panel.add(new JLabel("Theme:"), gbc);
        gbc.gridx = 3;
        themeField = new JTextField(15);
        panel.add(themeField, gbc);
        
        // Year
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Year:"), gbc);
        gbc.gridx = 1;
        yearField = new JTextField(15);
        panel.add(yearField, gbc);
        
        // Start Date
        gbc.gridx = 2; gbc.gridy = 1;
        panel.add(new JLabel("Start Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 3;
        startDateField = new JTextField(15);
        panel.add(startDateField, gbc);
        
        // End Date
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("End Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        endDateField = new JTextField(15);
        panel.add(endDateField, gbc);
        
        // Add Button
        gbc.gridx = 2; gbc.gridy = 2;
        JButton addButton = new JButton("Add Festival");
        addButton.addActionListener(e -> addFestival());
        panel.add(addButton, gbc);
        
        return panel;
    }
    
    /**
     * Creates the table panel for displaying festivals
     */
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("All Festivals"));
        
        // Create table
        String[] columns = {"Festival ID", "Theme", "Year", "Start Date", "End Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel();
        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.addActionListener(e -> deleteSelectedFestival());
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshTable());
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    /**
     * Adds a new festival to the database
     */
    private void addFestival() {
        try {
            String festivalId = festivalIdField.getText().trim();
            String theme = themeField.getText().trim();
            String year = yearField.getText().trim();
            Date startDate = Date.valueOf(startDateField.getText().trim());
            Date endDate = Date.valueOf(endDateField.getText().trim());
            
            if (festivalId.isEmpty() || theme.isEmpty() || year.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all required fields!", 
                                            "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            boolean success = festivalDAO.addFestival(festivalId, theme, year, startDate, endDate);
            
            if (success) {
                JOptionPane.showMessageDialog(this, "Festival added successfully!");
                clearForm();
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add festival!", 
                                            "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Invalid date format! Use YYYY-MM-DD", 
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Deletes the selected festival
     */
    private void deleteSelectedFestival() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a festival to delete!");
            return;
        }
        
        String festivalId = (String) tableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, 
                                                    "Delete festival " + festivalId + "?",
                                                    "Confirm Delete", 
                                                    JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = festivalDAO.deleteFestival(festivalId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Festival deleted successfully!");
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete festival!", 
                                            "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Refreshes the table with current data from database
     */
    private void refreshTable() {
        tableModel.setRowCount(0); // Clear existing rows
        Object[][] data = festivalDAO.getAllFestivalsData();
        for (Object[] row : data) {
            tableModel.addRow(row);
        }
    }
    
    /**
     * Clears all form fields
     */
    private void clearForm() {
        festivalIdField.setText("");
        themeField.setText("");
        yearField.setText("");
        startDateField.setText("");
        endDateField.setText("");
    }
}
