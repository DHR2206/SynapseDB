package ui;

import dao.ParticipantDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * ParticipantPanel - UI for managing Participants
 * Participants are referenced by the Passes table
 */
public class ParticipantPanel extends JPanel {
    private ParticipantDAO participantDAO;
    private JTable table;
    private DefaultTableModel tableModel;
    
    // Form fields
    private JTextField participantIdField, nameField, genderField;
    private JTextField contactField, collegeField, yearField;
    
    public ParticipantPanel() {
        participantDAO = new ParticipantDAO();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        add(createFormPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        
        refreshTable();
    }
    
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Add New Participant"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Row 0
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Participant ID:"), gbc);
        gbc.gridx = 1;
        participantIdField = new JTextField(15);
        panel.add(participantIdField, gbc);
        
        gbc.gridx = 2;
        panel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 3;
        nameField = new JTextField(15);
        panel.add(nameField, gbc);
        
        // Row 1
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Gender:"), gbc);
        gbc.gridx = 1;
        genderField = new JTextField(15);
        panel.add(genderField, gbc);
        
        gbc.gridx = 2;
        panel.add(new JLabel("Contact:"), gbc);
        gbc.gridx = 3;
        contactField = new JTextField(15);
        panel.add(contactField, gbc);
        
        // Row 2
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("College:"), gbc);
        gbc.gridx = 1;
        collegeField = new JTextField(15);
        panel.add(collegeField, gbc);
        
        gbc.gridx = 2;
        panel.add(new JLabel("Year of Study:"), gbc);
        gbc.gridx = 3;
        yearField = new JTextField(15);
        panel.add(yearField, gbc);
        
        // Add Button
        gbc.gridx = 2; gbc.gridy = 3;
        JButton addButton = new JButton("Add Participant");
        addButton.addActionListener(e -> addParticipant());
        panel.add(addButton, gbc);
        
        return panel;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("All Participants"));
        
        String[] columns = {"Participant ID", "Name", "Gender", "Contact", "College", "Year"};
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
        deleteButton.addActionListener(e -> deleteSelectedParticipant());
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshTable());
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void addParticipant() {
        try {
            String participantId = participantIdField.getText().trim();
            String name = nameField.getText().trim();
            String gender = genderField.getText().trim();
            String contact = contactField.getText().trim();
            String college = collegeField.getText().trim();
            int year = Integer.parseInt(yearField.getText().trim());
            
            if (participantId.isEmpty() || name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill required fields!", 
                                            "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            boolean success = participantDAO.addParticipant(participantId, name, gender, 
                                                           contact, college, year);
            
            if (success) {
                JOptionPane.showMessageDialog(this, "Participant added successfully!");
                clearForm();
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add participant!", 
                                            "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid year format!", 
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteSelectedParticipant() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a participant to delete!");
            return;
        }
        
        String participantId = (String) tableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, 
                                                    "Delete participant " + participantId + "?",
                                                    "Confirm Delete", 
                                                    JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = participantDAO.deleteParticipant(participantId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Participant deleted successfully!");
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete participant!", 
                                            "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void refreshTable() {
        tableModel.setRowCount(0);
        Object[][] data = participantDAO.getAllParticipantsData();
        for (Object[] row : data) {
            tableModel.addRow(row);
        }
    }
    
    private void clearForm() {
        participantIdField.setText("");
        nameField.setText("");
        genderField.setText("");
        contactField.setText("");
        collegeField.setText("");
        yearField.setText("");
    }
}
