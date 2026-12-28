package edu.gui.crimes;

import edu.model.Crime;
import edu.model.CrimeType;
import edu.service.CrimeService;
import org.bson.Document;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CrimeWindow extends JFrame {

    private final CrimeService crimeService;
    private final String userRole;

    private JTextField crimeIdField;
    private JTextField titleField;
    private JComboBox<CrimeType> typeComboBox;
    private JTextField locationField;
    private JTextField dateField;
    private JComboBox<String> statusComboBox;
    private JTextField xCoordField;
    private JTextField yCoordField;

    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;

    private JTable crimeTable;
    private DefaultTableModel tableModel;

    private List<Crime> crimes;

    public CrimeWindow(String userRole) {
        this.userRole = userRole;
        crimeService = new CrimeService();

        setTitle("Crime Records - " + userRole);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initComponents();
        loadCrimes();
        applyRolePermissions();
        setVisible(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        JPanel inputPanel = new JPanel(new GridLayout(8, 2, 10, 5));
        inputPanel.setBorder(
                BorderFactory.createTitledBorder("Crime Details")
        );

        crimeIdField = new JTextField();
        titleField = new JTextField();
        locationField = new JTextField();
        dateField = new JTextField();
        xCoordField = new JTextField();
        yCoordField = new JTextField();

        typeComboBox = new JComboBox<>(CrimeType.values());

        statusComboBox = new JComboBox<>(new String[]{
                "Reported",
                "Under Investigation",
                "Solved",
                "Unsolved",
                "Closed"
        });

        inputPanel.add(new JLabel("Crime ID:"));
        inputPanel.add(crimeIdField);

        inputPanel.add(new JLabel("Title:"));
        inputPanel.add(titleField);

        inputPanel.add(new JLabel("Type:"));
        inputPanel.add(typeComboBox);

        inputPanel.add(new JLabel("Location:"));
        inputPanel.add(locationField);

        inputPanel.add(new JLabel("Date:"));
        inputPanel.add(dateField);

        inputPanel.add(new JLabel("Status:"));
        inputPanel.add(statusComboBox);

        inputPanel.add(new JLabel("X-Coord:"));
        inputPanel.add(xCoordField);

        inputPanel.add(new JLabel("Y-Coord:"));
        inputPanel.add(yCoordField);

        addButton = new JButton("Add Crime");
        updateButton = new JButton("Update Selected Crime");
        deleteButton = new JButton("Delete Selected Crime");

        JButton clearButton = new JButton("Clear Fields");
        JButton exitButton = new JButton("Exit");

        JPanel buttonPanel = new JPanel(new FlowLayout());

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(exitButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(inputPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{
                "Crime ID",
                "Title",
                "Type",
                "Location",
                "Date",
                "Status",
                "X-Coord",
                "Y-Coord"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        crimeTable = new JTable(tableModel);
        crimeTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        add(new JScrollPane(crimeTable), BorderLayout.CENTER);

        addButton.addActionListener(e -> addCrime());
        updateButton.addActionListener(e -> updateCrime());
        deleteButton.addActionListener(e -> deleteCrime());
        clearButton.addActionListener(e -> clearFields());
        exitButton.addActionListener(e -> dispose());

        crimeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()
                    && crimeTable.getSelectedRow() != -1) {
                displaySelectedCrime();
            }
        });
    }

    private void loadCrimes() {
        tableModel.setRowCount(0);

        crimes = crimeService.getAllCrimes();

        for (Crime crime : crimes) {
            tableModel.addRow(new Object[]{
                    crime.getCrimeId(),
                    crime.getTitle(),
                    crime.getType(),
                    crime.getLocation(),
                    crime.getDate(),
                    crime.getStatus(),
                    crime.getxCoordinate(),
                    crime.getyCoordinate()
            });
        }
    }

    private void displaySelectedCrime() {
        int selectedRow = crimeTable.getSelectedRow();

        if (selectedRow == -1) {
            return;
        }

        Crime crime = crimes.get(selectedRow);

        crimeIdField.setText(crime.getCrimeId());
        titleField.setText(crime.getTitle());
        typeComboBox.setSelectedItem(crime.getType());
        locationField.setText(crime.getLocation());
        dateField.setText(crime.getDate());
        statusComboBox.setSelectedItem(crime.getStatus());

        xCoordField.setText(
                crime.getxCoordinate() == null
                        ? ""
                        : crime.getxCoordinate().toString()
        );

        yCoordField.setText(
                crime.getyCoordinate() == null
                        ? ""
                        : crime.getyCoordinate().toString()
        );
    }

    private void addCrime() {
        String crimeId = crimeIdField.getText().trim();
        String title = titleField.getText().trim();
        String location = locationField.getText().trim();
        String date = dateField.getText().trim();

        CrimeType type =
                (CrimeType) typeComboBox.getSelectedItem();

        String status =
                statusComboBox.getSelectedItem().toString();

        if (crimeId.isEmpty() || title.isEmpty()
                || location.isEmpty() || date.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Please fill in all required fields."
            );
            return;
        }

        if (crimeService.getCrimeByAppId(crimeId).isPresent()) {
            JOptionPane.showMessageDialog(
                    this, "Crime ID already exists."
            );
            return;
        }

        try {
            Integer x = xCoordField.getText().trim().isEmpty()
                    ? null
                    : Integer.parseInt(xCoordField.getText().trim());

            Integer y = yCoordField.getText().trim().isEmpty()
                    ? null
                    : Integer.parseInt(yCoordField.getText().trim());

            Crime crime = new Crime(
                    crimeId,
                    title,
                    type,
                    location,
                    date,
                    status,
                    x,
                    y
            );

            crimeService.addCrime(crime);

            JOptionPane.showMessageDialog(
                    this, "Crime added successfully!"
            );

            clearFields();
            loadCrimes();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this, "Coordinates must be valid integers."
            );
        }
    }

    private void updateCrime() {
        int selectedRow = crimeTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select a crime to update."
            );
            return;
        }

        Crime selectedCrime = crimes.get(selectedRow);

        String crimeId = crimeIdField.getText().trim();
        String title = titleField.getText().trim();
        String location = locationField.getText().trim();
        String date = dateField.getText().trim();

        CrimeType type =
                (CrimeType) typeComboBox.getSelectedItem();

        String status =
                statusComboBox.getSelectedItem().toString();

        if (crimeId.isEmpty() || title.isEmpty()
                || location.isEmpty() || date.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Please fill in all required fields."
            );
            return;
        }

        if (!crimeId.equals(selectedCrime.getCrimeId())
                && crimeService.getCrimeByAppId(crimeId).isPresent()) {
            JOptionPane.showMessageDialog(
                    this, "Crime ID already exists."
            );
            return;
        }

        try {
            Integer x = xCoordField.getText().trim().isEmpty()
                    ? null
                    : Integer.parseInt(xCoordField.getText().trim());

            Integer y = yCoordField.getText().trim().isEmpty()
                    ? null
                    : Integer.parseInt(yCoordField.getText().trim());

            Document updates = new Document("$set",
                    new Document("crimeId", crimeId)
                            .append("title", title)
                            .append("type", type.name())
                            .append("location", location)
                            .append("date", date)
                            .append("status", status)
                            .append("xCoordinate", x)
                            .append("yCoordinate", y)
            );

            crimeService.updateCrime(selectedCrime.getId(), updates);

            JOptionPane.showMessageDialog(
                    this, "Crime updated successfully!"
            );

            clearFields();
            loadCrimes();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this, "Coordinates must be valid integers."
            );
        }
    }

    private void deleteCrime() {
        int selectedRow = crimeTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select a crime to delete."
            );
            return;
        }

        Crime selectedCrime = crimes.get(selectedRow);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this crime?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            crimeService.deleteCrime(selectedCrime.getId());

            JOptionPane.showMessageDialog(
                    this, "Crime deleted successfully!"
            );

            clearFields();
            loadCrimes();
        }
    }

    private void clearFields() {
        crimeIdField.setText("");
        titleField.setText("");
        typeComboBox.setSelectedIndex(0);
        locationField.setText("");
        dateField.setText("");
        statusComboBox.setSelectedIndex(0);
        xCoordField.setText("");
        yCoordField.setText("");

        crimeTable.clearSelection();
    }

    private void applyRolePermissions() {
        boolean mozeMijenjati = userRole.equalsIgnoreCase("Admin")
                || userRole.equalsIgnoreCase("Detective")
                || userRole.equalsIgnoreCase("Policeman");

        addButton.setEnabled(mozeMijenjati);
        updateButton.setEnabled(mozeMijenjati);
        deleteButton.setEnabled(mozeMijenjati);
    }
}