package ui;

import dao.EventDAO;
import dao.FestivalDAO;
import models.Festival;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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
        setLayout(new BorderLayout(15, 15));
        setBackground(MainApp.BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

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
        JLabel titleLabel = new JLabel("🎭 Add New Event");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(MainApp.ACCENT_COLOR);
        panel.add(titleLabel, gbc);
        gbc.gridwidth = 1;

        // Row 0
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(createStyledLabel("Event ID:"), gbc);
        gbc.gridx = 1;
        eventIdField = createStyledTextField();
        panel.add(eventIdField, gbc);

        gbc.gridx = 2;
        panel.add(createStyledLabel("Event Name:"), gbc);
        gbc.gridx = 3;
        eventNameField = createStyledTextField();
        panel.add(eventNameField, gbc);

        // Row 1
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(createStyledLabel("Event Type:"), gbc);
        gbc.gridx = 1;
        eventTypeField = createStyledTextField();
        panel.add(eventTypeField, gbc);

        gbc.gridx = 2;
        panel.add(createStyledLabel("Location:"), gbc);
        gbc.gridx = 3;
        locationField = createStyledTextField();
        panel.add(locationField, gbc);

        // Row 2
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(createStyledLabel("Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        dateField = createStyledTextField();
        panel.add(dateField, gbc);

        gbc.gridx = 2;
        panel.add(createStyledLabel("Time (HH:MM:SS):"), gbc);
        gbc.gridx = 3;
        timeField = createStyledTextField();
        panel.add(timeField, gbc);

        // Row 3
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(createStyledLabel("Capacity:"), gbc);
        gbc.gridx = 1;
        capacityField = createStyledTextField();
        panel.add(capacityField, gbc);

        gbc.gridx = 2;
        panel.add(createStyledLabel("Registration Fees:"), gbc);
        gbc.gridx = 3;
        feesField = createStyledTextField();
        panel.add(feesField, gbc);

        // Row 4 - THE CRITICAL DROPDOWN
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(createStyledLabel("Festival:*"), gbc);
        gbc.gridx = 1;
        festivalComboBox = new JComboBox<>();
        festivalComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        festivalComboBox.setBorder(BorderFactory.createLineBorder(MainApp.BORDER_COLOR, 1));
        panel.add(festivalComboBox, gbc);

        // Add Button
        gbc.gridx = 2; gbc.gridy = 5;
        JButton addButton = createStyledButton("Add Event", MainApp.ACCENT_COLOR, new Color(37, 99, 235));
        addButton.addActionListener(e -> addEvent());
        panel.add(addButton, gbc);

        gbc.gridx = 3;
        JButton refreshDropdownButton = createStyledButton("Refresh Festivals", MainApp.SUCCESS_COLOR, new Color(22, 163, 74));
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
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(MainApp.PANEL_BACKGROUND);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainApp.BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        // Title
        JLabel titleLabel = new JLabel("🎪 All Events");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(MainApp.ACCENT_COLOR);
        panel.add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"Event ID", "Name", "Type", "Location", "Date", "Time",
                           "Capacity", "Fees", "Festival ID"};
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

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBackground(MainApp.PANEL_BACKGROUND);

        JButton deleteButton = createStyledButton("Delete Selected", MainApp.DELETE_BUTTON, MainApp.DELETE_HOVER);
        deleteButton.addActionListener(e -> deleteSelectedEvent());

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
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(MainApp.TEXT_COLOR);
        table.setIntercellSpacing(new Dimension(10, 5));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(MainApp.ACCENT_COLOR);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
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
