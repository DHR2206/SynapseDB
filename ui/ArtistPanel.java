package ui;

import dao.ArtistDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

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
        JLabel titleLabel = new JLabel("🎤 Add New Artist");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(MainApp.SECONDARY_COLOR);
        panel.add(titleLabel, gbc);
        gbc.gridwidth = 1;

        // Row 0
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(createStyledLabel("Artist ID:"), gbc);
        gbc.gridx = 1;
        artistIdField = createStyledTextField();
        panel.add(artistIdField, gbc);

        gbc.gridx = 2;
        panel.add(createStyledLabel("Artist Name:"), gbc);
        gbc.gridx = 3;
        nameField = createStyledTextField();
        panel.add(nameField, gbc);

        // Row 1
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(createStyledLabel("Genre:"), gbc);
        gbc.gridx = 1;
        genreField = createStyledTextField();
        panel.add(genreField, gbc);

        gbc.gridx = 2;
        panel.add(createStyledLabel("Manager Name:"), gbc);
        gbc.gridx = 3;
        managerField = createStyledTextField();
        panel.add(managerField, gbc);

        // Row 2
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(createStyledLabel("Email:"), gbc);
        gbc.gridx = 1;
        emailField = createStyledTextField();
        panel.add(emailField, gbc);

        gbc.gridx = 2;
        panel.add(createStyledLabel("Contact:"), gbc);
        gbc.gridx = 3;
        contactField = createStyledTextField();
        panel.add(contactField, gbc);

        // Row 3
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(createStyledLabel("Fees:"), gbc);
        gbc.gridx = 1;
        feesField = createStyledTextField();
        panel.add(feesField, gbc);

        // Add Button
        gbc.gridx = 2; gbc.gridy = 4;
        gbc.gridwidth = 2;
        JButton addButton = createStyledButton("Add Artist", MainApp.SECONDARY_COLOR, new Color(124, 58, 237));
        addButton.addActionListener(e -> addArtist());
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
        JLabel titleLabel = new JLabel("🎸 All Artists");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(MainApp.SECONDARY_COLOR);
        panel.add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"Artist ID", "Name", "Genre", "Manager", "Email", "Contact", "Fees"};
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
        deleteButton.addActionListener(e -> deleteSelectedArtist());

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
        table.setSelectionBackground(new Color(233, 213, 255));
        table.setSelectionForeground(MainApp.TEXT_COLOR);
        table.setIntercellSpacing(new Dimension(10, 5));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(MainApp.SECONDARY_COLOR);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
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
