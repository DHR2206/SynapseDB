package ui;

import dao.ParticipantDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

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
        setLayout(new BorderLayout(15, 15));
        setBackground(MainApp.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(createFormPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);

        refreshTable();
    }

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
        JLabel titleLabel = new JLabel("👥 Add New Participant");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(new Color(16, 185, 129)); // Emerald
        panel.add(titleLabel, gbc);
        gbc.gridwidth = 1;

        // Row 0
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(createStyledLabel("Participant ID:"), gbc);
        gbc.gridx = 1;
        participantIdField = createStyledTextField();
        panel.add(participantIdField, gbc);

        gbc.gridx = 2;
        panel.add(createStyledLabel("Name:"), gbc);
        gbc.gridx = 3;
        nameField = createStyledTextField();
        panel.add(nameField, gbc);

        // Row 1
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(createStyledLabel("Gender:"), gbc);
        gbc.gridx = 1;
        genderField = createStyledTextField();
        panel.add(genderField, gbc);

        gbc.gridx = 2;
        panel.add(createStyledLabel("Contact:"), gbc);
        gbc.gridx = 3;
        contactField = createStyledTextField();
        panel.add(contactField, gbc);

        // Row 2
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(createStyledLabel("College:"), gbc);
        gbc.gridx = 1;
        collegeField = createStyledTextField();
        panel.add(collegeField, gbc);

        gbc.gridx = 2;
        panel.add(createStyledLabel("Year of Study:"), gbc);
        gbc.gridx = 3;
        yearField = createStyledTextField();
        panel.add(yearField, gbc);

        // Add Button
        gbc.gridx = 2; gbc.gridy = 4;
        gbc.gridwidth = 2;
        JButton addButton = createStyledButton("Add Participant", new Color(16, 185, 129), new Color(5, 150, 105));
        addButton.addActionListener(e -> addParticipant());
        panel.add(addButton, gbc);

        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(MainApp.PANEL_BACKGROUND);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainApp.BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        // Title
        JLabel titleLabel = new JLabel("📊 All Participants");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(new Color(16, 185, 129));
        panel.add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"Participant ID", "Name", "Gender", "Contact", "College", "Year"};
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
        deleteButton.addActionListener(e -> deleteSelectedParticipant());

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
        table.setSelectionBackground(new Color(209, 250, 229));
        table.setSelectionForeground(MainApp.TEXT_COLOR);
        table.setIntercellSpacing(new Dimension(10, 5));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(16, 185, 129));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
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
