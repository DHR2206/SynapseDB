package ui;

import dao.PassDAO;
import dao.ParticipantDAO;
import models.Participant;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.util.List;

/**
 * PassPanel - UI for managing Passes
 * CRITICAL: Passes are linked to Participants via dropdown (foreign key relationship)
 */
public class PassPanel extends JPanel {
    private PassDAO passDAO;
    private ParticipantDAO participantDAO;
    private JTable table;
    private DefaultTableModel tableModel;
    
    // Form fields
    private JTextField passIdField, passTypeField, dateField, barcodeField;
    private JTextField soldField, printedField, statusField;
    private JComboBox<Participant> participantComboBox; // THE KEY DROPDOWN
    
    public PassPanel() {
        passDAO = new PassDAO();
        participantDAO = new ParticipantDAO();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        add(createFormPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        
        refreshTable();
        loadParticipantsIntoDropdown();
    }
    
    /**
     * Creates the form panel with Participant dropdown
     */
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Add New Pass"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Row 0
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Pass ID:"), gbc);
        gbc.gridx = 1;
        passIdField = new JTextField(15);
        panel.add(passIdField, gbc);
        
        gbc.gridx = 2;
        panel.add(new JLabel("Pass Type:"), gbc);
        gbc.gridx = 3;
        passTypeField = new JTextField(15);
        panel.add(passTypeField, gbc);
        
        // Row 1
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Issue Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        dateField = new JTextField(15);
        panel.add(dateField, gbc);
        
        gbc.gridx = 2;
        panel.add(new JLabel("Barcode Data:"), gbc);
        gbc.gridx = 3;
        barcodeField = new JTextField(15);
        panel.add(barcodeField, gbc);
        
        // Row 2
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Total Sold:"), gbc);
        gbc.gridx = 1;
        soldField = new JTextField(15);
        panel.add(soldField, gbc);
        
        gbc.gridx = 2;
        panel.add(new JLabel("Total Printed:"), gbc);
        gbc.gridx = 3;
        printedField = new JTextField(15);
        panel.add(printedField, gbc);
        
        // Row 3
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Check-in Status:"), gbc);
        gbc.gridx = 1;
        statusField = new JTextField(15);
        panel.add(statusField, gbc);
        
        // THE CRITICAL DROPDOWN
        gbc.gridx = 2;
        panel.add(new JLabel("Participant:*"), gbc);
        gbc.gridx = 3;
        participantComboBox = new JComboBox<>();
        panel.add(participantComboBox, gbc);
        
        // Buttons
        gbc.gridx = 0; gbc.gridy = 4;
        JButton addButton = new JButton("Add Pass");
        addButton.addActionListener(e -> addPass());
        panel.add(addButton, gbc);
        
        gbc.gridx = 1;
        JButton refreshDropdownButton = new JButton("Refresh Participants");
        refreshDropdownButton.addActionListener(e -> loadParticipantsIntoDropdown());
        panel.add(refreshDropdownButton, gbc);
        
        return panel;
    }
    
    /**
     * CRITICAL METHOD: Loads participants from database into the dropdown
     * This is how we "connect" Pass to Participant
     */
    private void loadParticipantsIntoDropdown() {
        participantComboBox.removeAllItems();
        List<Participant> participants = participantDAO.getAllParticipants();
        
        if (participants.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "No participants found! Please add a participant first.",
                "Warning", JOptionPane.WARNING_MESSAGE);
        }
        
        for (Participant participant : participants) {
            participantComboBox.addItem(participant); // toString() method makes it display nicely
        }
    }
    
    /**
     * Creates the table panel
     */
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("All Passes"));
        
        String[] columns = {"Pass ID", "Type", "Issue Date", "Barcode", 
                           "Sold", "Printed", "Status", "Participant ID"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel();
        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.addActionListener(e -> deleteSelectedPass());
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshTable());
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    /**
     * Adds a new pass to the database
     */
    private void addPass() {
        try {
            String passId = passIdField.getText().trim();
            String passType = passTypeField.getText().trim();
            Date issueDate = Date.valueOf(dateField.getText().trim());
            String barcode = barcodeField.getText().trim();
            int sold = Integer.parseInt(soldField.getText().trim());
            int printed = Integer.parseInt(printedField.getText().trim());
            String status = statusField.getText().trim();
            
            // Get the selected participant from dropdown
            Participant selectedParticipant = (Participant) participantComboBox.getSelectedItem();
            
            if (passId.isEmpty() || passType.isEmpty() || selectedParticipant == null) {
                JOptionPane.showMessageDialog(this, "Please fill all required fields!", 
                                            "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Extract participant_id from the selected Participant object
            String participantId = selectedParticipant.getParticipantId();
            
            boolean success = passDAO.addPass(passId, passType, issueDate, barcode,
                                            sold, printed, status, participantId);
            
            if (success) {
                JOptionPane.showMessageDialog(this, "Pass added successfully!");
                clearForm();
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add pass!", 
                                            "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Invalid input format!\n" + e.getMessage(), 
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Deletes the selected pass
     */
    private void deleteSelectedPass() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a pass to delete!");
            return;
        }
        
        String passId = (String) tableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, 
                                                    "Delete pass " + passId + "?",
                                                    "Confirm Delete", 
                                                    JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = passDAO.deletePass(passId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Pass deleted successfully!");
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete pass!", 
                                            "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Refreshes the table
     */
    private void refreshTable() {
        tableModel.setRowCount(0);
        Object[][] data = passDAO.getAllPassesData();
        for (Object[] row : data) {
            tableModel.addRow(row);
        }
    }
    
    /**
     * Clears all form fields
     */
    private void clearForm() {
        passIdField.setText("");
        passTypeField.setText("");
        dateField.setText("");
        barcodeField.setText("");
        soldField.setText("");
        printedField.setText("");
        statusField.setText("");
    }
}
