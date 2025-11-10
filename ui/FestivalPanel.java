package ui;

import dao.FestivalDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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
        setLayout(new BorderLayout(15, 15));
        setBackground(MainApp.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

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
        JLabel titleLabel = new JLabel("➕ Add New Festival");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(MainApp.PRIMARY_COLOR);
        panel.add(titleLabel, gbc);
        gbc.gridwidth = 1;

        // Festival ID
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(createStyledLabel("Festival ID:"), gbc);
        gbc.gridx = 1;
        festivalIdField = createStyledTextField();
        panel.add(festivalIdField, gbc);

        // Theme
        gbc.gridx = 2; gbc.gridy = 1;
        panel.add(createStyledLabel("Theme:"), gbc);
        gbc.gridx = 3;
        themeField = createStyledTextField();
        panel.add(themeField, gbc);

        // Year
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(createStyledLabel("Year:"), gbc);
        gbc.gridx = 1;
        yearField = createStyledTextField();
        panel.add(yearField, gbc);

        // Start Date
        gbc.gridx = 2; gbc.gridy = 2;
        panel.add(createStyledLabel("Start Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 3;
        startDateField = createStyledTextField();
        panel.add(startDateField, gbc);

        // End Date
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(createStyledLabel("End Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        endDateField = createStyledTextField();
        panel.add(endDateField, gbc);

        // Add Button
        gbc.gridx = 2; gbc.gridy = 3;
        gbc.gridwidth = 2;
        JButton addButton = createStyledButton("Add Festival", MainApp.BUTTON_BG, MainApp.BUTTON_HOVER);
        addButton.addActionListener(e -> addFestival());
        panel.add(addButton, gbc);

        return panel;
    }

    /**
     * Creates the table panel for displaying festivals
     */
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(MainApp.PANEL_BACKGROUND);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainApp.BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        // Title
        JLabel titleLabel = new JLabel("📋 All Festivals");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(MainApp.PRIMARY_COLOR);
        panel.add(titleLabel, BorderLayout.NORTH);

        // Create table
        String[] columns = {"Festival ID", "Theme", "Year", "Start Date", "End Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };
        table = new JTable(tableModel);

        // Style the table
        styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(MainApp.BORDER_COLOR, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBackground(MainApp.PANEL_BACKGROUND);

        JButton deleteButton = createStyledButton("Delete Selected", MainApp.DELETE_BUTTON, MainApp.DELETE_HOVER);
        deleteButton.addActionListener(e -> deleteSelectedFestival());

        JButton refreshButton = createStyledButton("Refresh", MainApp.SUCCESS_COLOR, new Color(22, 163, 74));
        refreshButton.addActionListener(e -> refreshTable());

        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Creates a styled label
     */
    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(MainApp.TEXT_COLOR);
        return label;
    }

    /**
     * Creates a styled text field
     */
    private JTextField createStyledTextField() {
        JTextField field = new JTextField(15);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainApp.BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return field;
    }

    /**
     * Creates a styled button with hover effect
     */
    private JButton createStyledButton(String text, Color bgColor, Color hoverColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Add hover effect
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

    /**
     * Styles the table with modern look
     */
    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(35);
        table.setShowGrid(true);
        table.setGridColor(MainApp.BORDER_COLOR);
        table.setSelectionBackground(new Color(224, 231, 255));
        table.setSelectionForeground(MainApp.TEXT_COLOR);
        table.setIntercellSpacing(new Dimension(10, 5));

        // Style header
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(MainApp.PRIMARY_COLOR);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));

        // Center align cells
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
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
