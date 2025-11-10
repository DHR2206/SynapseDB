package ui;

import dao.PassDAO;
import dao.ParticipantDAO;
import models.Participant;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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
        setLayout(new BorderLayout(15, 15));
        setBackground(MainApp.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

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
        panel.setBackground(MainApp.PANEL_BACKGROUND);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainApp.BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 4;
        JLabel titleLabel = new JLabel("🎫 Add New Pass");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(new Color(245, 158, 11)); // Amber
        panel.add(titleLabel, gbc);
        gbc.gridwidth = 1;

        // Row 0
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(createStyledLabel("Pass ID:"), gbc);
        gbc.gridx = 1;
        passIdField = createStyledTextField();
        panel.add(passIdField, gbc);

        gbc.gridx = 2;
        panel.add(createStyledLabel("Pass Type:"), gbc);
        gbc.gridx = 3;
        passTypeField = createStyledTextField();
        panel.add(passTypeField, gbc);

        // Row 1
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(createStyledLabel("Issue Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        dateField = createStyledTextField();
        panel.add(dateField, gbc);

        gbc.gridx = 2;
        panel.add(createStyledLabel("Barcode Data:"), gbc);
        gbc.gridx = 3;
        barcodeField = createStyledTextField();
        panel.add(barcodeField, gbc);

        // Row 2
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(createStyledLabel("Total Sold:"), gbc);
        gbc.gridx = 1;
        soldField = createStyledTextField();
        panel.add(soldField, gbc);

        gbc.gridx = 2;
        panel.add(createStyledLabel("Total Printed:"), gbc);
        gbc.gridx = 3;
        printedField = createStyledTextField();
        panel.add(printedField, gbc);

        // Row 3
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(createStyledLabel("Check-in Status:"), gbc);
        gbc.gridx = 1;
        statusField = createStyledTextField();
        panel.add(statusField, gbc);

        // THE CRITICAL DROPDOWN
        gbc.gridx = 2;
        panel.add(createStyledLabel("Participant:*"), gbc);
        gbc.gridx = 3;
        participantComboBox = new JComboBox<>();
        participantComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        participantComboBox.setBorder(BorderFactory.createLineBorder(MainApp.BORDER_COLOR, 1));
        panel.add(participantComboBox, gbc);

        // Buttons
        gbc.gridx = 0; gbc.gridy = 5;
        JButton addButton = createStyledButton("Add Pass", new Color(245, 158, 11), new Color(217, 119, 6));
        addButton.addActionListener(e -> addPass());
        panel.add(addButton, gbc);

        gbc.gridx = 1;
        JButton refreshDropdownButton = createStyledButton("Refresh Participants", MainApp.SUCCESS_COLOR, new Color(22, 163, 74));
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
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(MainApp.PANEL_BACKGROUND);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainApp.BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        // Title
        JLabel titleLabel = new JLabel("🎟️ All Passes");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(new Color(245, 158, 11));
        panel.add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"Pass ID", "Type", "Issue Date", "Barcode",
                           "Sold", "Printed", "Status", "Participant ID"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);

        // Style the table
        styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(MainApp.BORDER_COLOR, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBackground(MainApp.PANEL_BACKGROUND);

        JButton deleteButton = createStyledButton("Delete Selected", MainApp.DELETE_BUTTON, MainApp.DELETE_HOVER);
        deleteButton.addActionListener(e -> deleteSelectedPass());

        JButton refreshButton = createStyledButton("Refresh", MainApp.SUCCESS_COLOR, new Color(22, 163, 74));
        refreshButton.addActionListener(e -> refreshTable());

        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(MainApp.TEXT_COLOR);
        return label;
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField(15);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainApp.BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return field;
    }

    private JButton createStyledButton(String text, Color bgColor, Color hoverColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(35);
        table.setShowGrid(true);
        table.setGridColor(MainApp.BORDER_COLOR);
        table.setSelectionBackground(new Color(254, 243, 199));
        table.setSelectionForeground(MainApp.TEXT_COLOR);
        table.setIntercellSpacing(new Dimension(10, 5));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(245, 158, 11));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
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
