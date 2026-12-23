package edu.gui.records;

import edu.model.CriminalRecord;
import edu.service.CriminalRecordService;
import org.bson.Document;

import javax.swing.*;
import java.awt.*;
import java.util.Optional;

public class EditRecordsWindow extends JFrame {

    private final CriminalRecordService service;

    private JTextField recordIdField;
    private JTextField nameField;
    private JTextField crimeField;
    private JTextField sentenceField;
    private JComboBox<String> genderComboBox;
    private JTextField nationalityField;
    private JTextField bailStatusField;
    private JTextField jailTermField;

    private CriminalRecord loadedRecord;

    public EditRecordsWindow() {
        service = new CriminalRecordService();

        setTitle("Edit Criminal Records");
        setSize(550, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

        JPanel searchPanel = new JPanel(new FlowLayout());

        recordIdField = new JTextField(28);
        JButton searchButton = new JButton("Search");

        searchPanel.add(new JLabel("Record ID:"));
        searchPanel.add(recordIdField);
        searchPanel.add(searchButton);

        JPanel formPanel = new JPanel(new GridLayout(7, 2, 10, 10));

        formPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        nameField = new JTextField();
        crimeField = new JTextField();
        sentenceField = new JTextField();

        genderComboBox = new JComboBox<>(
                new String[]{"Male", "Female", "Other", "Unknown"}
        );

        nationalityField = new JTextField();
        bailStatusField = new JTextField();
        jailTermField = new JTextField();

        formPanel.add(new JLabel("Name:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Crime:"));
        formPanel.add(crimeField);

        formPanel.add(new JLabel("Sentence (Years):"));
        formPanel.add(sentenceField);

        formPanel.add(new JLabel("Gender:"));
        formPanel.add(genderComboBox);

        formPanel.add(new JLabel("Nationality:"));
        formPanel.add(nationalityField);

        formPanel.add(new JLabel("Bail Status:"));
        formPanel.add(bailStatusField);

        formPanel.add(new JLabel("Jail Term:"));
        formPanel.add(jailTermField);

        JPanel buttonPanel = new JPanel(new FlowLayout());

        JButton updateButton = new JButton("Update Record");
        JButton deleteButton = new JButton("Delete Record");
        JButton clearButton = new JButton("Clear Form");
        JButton exitButton = new JButton("Exit");

        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(exitButton);

        searchButton.addActionListener(e -> searchRecord());
        updateButton.addActionListener(e -> updateRecord());
        deleteButton.addActionListener(e -> deleteRecord());
        clearButton.addActionListener(e -> clearForm());
        exitButton.addActionListener(e -> dispose());

        mainPanel.add(searchPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void searchRecord() {
        String recordId = recordIdField.getText().trim();

        clearRecordFields();

        if (recordId.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a Record ID.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Optional<CriminalRecord> result =
                    service.findRecordByAppId(recordId);

            if (result.isPresent()) {
                loadedRecord = result.get();

                nameField.setText(loadedRecord.getName());
                crimeField.setText(loadedRecord.getCrime());

                sentenceField.setText(
                        String.valueOf(loadedRecord.getSentenceYears())
                );

                genderComboBox.setSelectedItem(loadedRecord.getGender());
                nationalityField.setText(loadedRecord.getNationality());
                bailStatusField.setText(loadedRecord.getBailStatus());
                jailTermField.setText(loadedRecord.getJailTerm());

            } else {
                JOptionPane.showMessageDialog(this,
                        "Criminal record not found.",
                        "Search Result",
                        JOptionPane.WARNING_MESSAGE);
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error searching record: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean hasLoadedRecord() {
        if (loadedRecord == null ||
                !loadedRecord.getRecordId().equals(recordIdField.getText().trim())) {

            JOptionPane.showMessageDialog(this,
                    "Please search for a record first.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);

            return false;
        }

        return true;
    }

    private void updateRecord() {
        if (!hasLoadedRecord()) {
            return;
        }

        String name = nameField.getText().trim();
        String crime = crimeField.getText().trim();
        String sentenceStr = sentenceField.getText().trim();
        String nationality = nationalityField.getText().trim();

        if (name.isEmpty() || crime.isEmpty() ||
                sentenceStr.isEmpty() || nationality.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please fill in all required fields.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int sentenceYears;

        try {
            sentenceYears = Integer.parseInt(sentenceStr);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Sentence (Years) must be a valid number.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Document updates = new Document("$set",
                    new Document("name", name)
                            .append("crime", crime)
                            .append("sentenceYears", sentenceYears)
                            .append("gender",
                                    genderComboBox.getSelectedItem().toString())
                            .append("nationality", nationality)
                            .append("bailStatus",
                                    bailStatusField.getText().trim())
                            .append("jailTerm",
                                    jailTermField.getText().trim())
            );

            service.updateRecord(loadedRecord.getId(), updates);

            JOptionPane.showMessageDialog(this,
                    "Record updated successfully.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

            searchRecord();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error updating record: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteRecord() {
        if (!hasLoadedRecord()) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this record?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {

            try {
                service.deleteRecord(loadedRecord.getId());

                JOptionPane.showMessageDialog(this,
                        "Record deleted successfully.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

                clearForm();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Error deleting record: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearRecordFields() {
        loadedRecord = null;

        nameField.setText("");
        crimeField.setText("");
        sentenceField.setText("");
        genderComboBox.setSelectedIndex(0);
        nationalityField.setText("");
        bailStatusField.setText("");
        jailTermField.setText("");
    }

    private void clearForm() {
        recordIdField.setText("");
        clearRecordFields();
    }
}