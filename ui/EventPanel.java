package ui;

import dao.EventDAO;
import dao.FestivalDAO;
import models.Festival;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.sql.Time;
import java.util.List;

/**
 * EventPanel - UI for managing Events
 * CRITICAL: Events are linked to Festivals via dropdown (foreign key relationship)
 */
public class EventPanel extends JPanel {
    private EventDAO eventDAO;
    private FestivalDAO festivalDAO;
    private JTable table;
    private DefaultTableModel tableModel;
    
    // Form fields
    private JTextField eventIdField, eventNameField, eventTypeField, locationField;
    private JTextField dateField, timeField, capacityField, feesField;
    private JComboBox<Festival> festivalComboBox; // THE KEY DROPDOWN
    
    public EventPanel() {
        eventDAO = new EventDAO();
        festivalDAO = new FestivalDAO();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Create and add components
        add(createFormPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        
        // Load initial data
        refreshTable();
        loadFestivalsIntoDropdown();
    }
    
    /**
     * Creates the form panel with Festival dropdown
     */
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Add New Event"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Row 0
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Event ID:"), gbc);
        gbc.gridx = 1;
        eventIdField = new JTextField(15);
        panel.add(eventIdField, gbc);
        
        gbc.gridx = 2;
        panel.add(new JLabel("Event Name:"), gbc);
        gbc.gridx = 3;
        eventNameField = new JTextField(15);
        panel.add(eventNameField, gbc);
        
        // Row 1
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Event Type:"), gbc);
        gbc.gridx = 1;
        eventTypeField = new JTextField(15);
        panel.add(eventTypeField, gbc);
        
        gbc.gridx = 2;
        panel.add(new JLabel("Location:"), gbc);
        gbc.gridx = 3;
        locationField = new JTextField(15);
        panel.add(locationField, gbc);
        
        // Row 2
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        dateField = new JTextField(15);
        panel.add(dateField, gbc);
        
        gbc.gridx = 2;
        panel.add(new JLabel("Time (HH:MM:SS):"), gbc);
        gbc.gridx = 3;
        timeField = new JTextField(15);
        panel.add(timeField, gbc);
        
        // Row 3
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Capacity:"), gbc);
        gbc.gridx = 1;
        capacityField = new JTextField(15);
        panel.add(capacityField, gbc);
        
        gbc.gridx = 2;
        panel.add(new JLabel("Registration Fees:"), gbc);
        gbc.gridx = 3;
        feesField = new JTextField(15);
        panel.add(feesField, gbc);
        
        // Row 4 - THE CRITICAL DROPDOWN
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Festival:*"), gbc);
        gbc.gridx = 1;
        festivalComboBox = new JComboBox<>();
        panel.add(festivalComboBox, gbc);
        
        // Add Button
        gbc.gridx = 2; gbc.gridy = 4;
        JButton addButton = new JButton("Add Event");
        addButton.addActionListener(e -> addEvent());
        panel.add(addButton, gbc);
        
        gbc.gridx = 3;
        JButton refreshDropdownButton = new JButton("Refresh Festivals");
        refreshDropdownButton.addActionListener(e -> loadFestivalsIntoDropdown());
        panel.add(refreshDropdownButton, gbc);
        
        return panel;
    }
    
    /**
     * CRITICAL METHOD: Loads festivals from database into the dropdown
     * This is how we "connect" Event to Festival
     */
    private void loadFestivalsIntoDropdown() {
        festivalComboBox.removeAllItems();
        List<Festival> festivals = festivalDAO.getAllFestivals();
        
        if (festivals.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "No festivals found! Please add a festival first.",
                "Warning", JOptionPane.WARNING_MESSAGE);
        }
        
        for (Festival festival : festivals) {
            festivalComboBox.addItem(festival); // toString() method makes it display nicely
        }
    }
    
    /**
     * Creates the table panel
     */
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("All Events"));
        
        String[] columns = {"Event ID", "Name", "Type", "Location", "Date", "Time", 
                           "Capacity", "Fees", "Festival ID"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.addActionListener(e -> deleteSelectedEvent());
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshTable());
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    /**
     * Adds a new event to the database
     */
    private void addEvent() {
        try {
            String eventId = eventIdField.getText().trim();
            String eventName = eventNameField.getText().trim();
            String eventType = eventTypeField.getText().trim();
            String location = locationField.getText().trim();
            Date date = Date.valueOf(dateField.getText().trim());
            Time time = Time.valueOf(timeField.getText().trim());
            int capacity = Integer.parseInt(capacityField.getText().trim());
            int fees = Integer.parseInt(feesField.getText().trim());
            
            // Get the selected festival from dropdown
            Festival selectedFestival = (Festival) festivalComboBox.getSelectedItem();
            
            if (eventId.isEmpty() || eventName.isEmpty() || selectedFestival == null) {
                JOptionPane.showMessageDialog(this, "Please fill all required fields!", 
                                            "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Extract festival_id from the selected Festival object
            String festivalId = selectedFestival.getFestivalId();
            
            boolean success = eventDAO.addEvent(eventId, eventName, eventType, location,
                                               date, time, capacity, fees, festivalId);
            
            if (success) {
                JOptionPane.showMessageDialog(this, "Event added successfully!");
                clearForm();
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add event!", 
                                            "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Invalid input format!\n" + e.getMessage(), 
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Deletes the selected event
     */
    private void deleteSelectedEvent() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an event to delete!");
            return;
        }
        
        String eventId = (String) tableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, 
                                                    "Delete event " + eventId + "?",
                                                    "Confirm Delete", 
                                                    JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = eventDAO.deleteEvent(eventId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Event deleted successfully!");
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete event!", 
                                            "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Refreshes the table
     */
    private void refreshTable() {
        tableModel.setRowCount(0);
        Object[][] data = eventDAO.getAllEventsData();
        for (Object[] row : data) {
            tableModel.addRow(row);
        }
    }
    
    /**
     * Clears all form fields
     */
    private void clearForm() {
        eventIdField.setText("");
        eventNameField.setText("");
        eventTypeField.setText("");
        locationField.setText("");
        dateField.setText("");
        timeField.setText("");
        capacityField.setText("");
        feesField.setText("");
    }
}
