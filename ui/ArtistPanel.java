package ui;

import dao.ArtistDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * ArtistPanel - UI for managing Artists
 * Independent table (no foreign key dependencies)
 */
public class ArtistPanel extends JPanel {
    private ArtistDAO artistDAO;
    private JTable table;
    private DefaultTableModel tableModel;
    
    // Form fields
    private JTextField artistIdField, nameField, genreField, managerField;
    private JTextField emailField, contactField, feesField;
    
    public ArtistPanel() {
        artistDAO = new ArtistDAO();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        add(createFormPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        
        refreshTable();
    }
    
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Add New Artist"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Row 0
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Artist ID:"), gbc);
        gbc.gridx = 1;
        artistIdField = new JTextField(15);
        panel.add(artistIdField, gbc);
        
        gbc.gridx = 2;
        panel.add(new JLabel("Artist Name:"), gbc);
        gbc.gridx = 3;
        nameField = new JTextField(15);
        panel.add(nameField, gbc);
        
        // Row 1
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Genre:"), gbc);
        gbc.gridx = 1;
        genreField = new JTextField(15);
        panel.add(genreField, gbc);
        
        gbc.gridx = 2;
        panel.add(new JLabel("Manager Name:"), gbc);
        gbc.gridx = 3;
        managerField = new JTextField(15);
        panel.add(managerField, gbc);
        
        // Row 2
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        emailField = new JTextField(15);
        panel.add(emailField, gbc);
        
        gbc.gridx = 2;
        panel.add(new JLabel("Contact:"), gbc);
        gbc.gridx = 3;
        contactField = new JTextField(15);
        panel.add(contactField, gbc);
        
        // Row 3
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Fees:"), gbc);
        gbc.gridx = 1;
        feesField = new JTextField(15);
        panel.add(feesField, gbc);
        
        // Add Button
        gbc.gridx = 2; gbc.gridy = 3;
        JButton addButton = new JButton("Add Artist");
        addButton.addActionListener(e -> addArtist());
        panel.add(addButton, gbc);
        
        return panel;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("All Artists"));
        
        String[] columns = {"Artist ID", "Name", "Genre", "Manager", "Email", "Contact", "Fees"};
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
        deleteButton.addActionListener(e -> deleteSelectedArtist());
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshTable());
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void addArtist() {
        try {
            String artistId = artistIdField.getText().trim();
            String name = nameField.getText().trim();
            String genre = genreField.getText().trim();
            String manager = managerField.getText().trim();
            String email = emailField.getText().trim();
            String contact = contactField.getText().trim();
            int fees = Integer.parseInt(feesField.getText().trim());
            
            if (artistId.isEmpty() || name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill required fields!", 
                                            "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            boolean success = artistDAO.addArtist(artistId, name, genre, manager, email, contact, fees);
            
            if (success) {
                JOptionPane.showMessageDialog(this, "Artist added successfully!");
                clearForm();
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add artist!", 
                                            "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid fees format!", 
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteSelectedArtist() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an artist to delete!");
            return;
        }
        
        String artistId = (String) tableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, 
                                                    "Delete artist " + artistId + "?",
                                                    "Confirm Delete", 
                                                    JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = artistDAO.deleteArtist(artistId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Artist deleted successfully!");
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete artist!", 
                                            "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void refreshTable() {
        tableModel.setRowCount(0);
        Object[][] data = artistDAO.getAllArtistsData();
        for (Object[] row : data) {
            tableModel.addRow(row);
        }
    }
    
    private void clearForm() {
        artistIdField.setText("");
        nameField.setText("");
        genreField.setText("");
        managerField.setText("");
        emailField.setText("");
        contactField.setText("");
        feesField.setText("");
    }
}
