package edu.gui.records;

import edu.model.CriminalRecord;
import edu.service.CriminalRecordService;

import javax.swing.*;
import java.awt.*;
import java.util.UUID;

public class AddCriminalWindow extends JFrame {

    private final CriminalRecordService service;

    private JTextField nameField;
    private JTextField crimeField;
    private JTextField sentenceField;
    private JComboBox<String> genderComboBox;
    private JTextField nationalityField;
    private JTextField bailStatusField;
    private JTextField jailTermField;

    public AddCriminalWindow() {
        service = new CriminalRecordService();

        setTitle("Add Criminal Record");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(7, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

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

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

        JButton addButton = new JButton("Add Record");
        JButton clearButton = new JButton("Clear");
        JButton exitButton = new JButton("Exit");

        buttonPanel.add(addButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(exitButton);

        addButton.addActionListener(e -> addRecord());
        clearButton.addActionListener(e -> clearForm());
        exitButton.addActionListener(e -> dispose());

        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void addRecord() {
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
            CriminalRecord newRecord = new CriminalRecord();

            newRecord.setRecordId("CR-" + UUID.randomUUID());
            newRecord.setName(name);
            newRecord.setCrime(crime);
            newRecord.setSentenceYears(sentenceYears);
            newRecord.setGender(genderComboBox.getSelectedItem().toString());
            newRecord.setNationality(nationality);
            newRecord.setBailStatus(bailStatusField.getText().trim());
            newRecord.setJailTerm(jailTermField.getText().trim());

            CriminalRecord addedRecord = service.addRecord(newRecord);

            JOptionPane.showMessageDialog(this,
                    "Record added successfully!\nRecord ID: " +
                            addedRecord.getRecordId(),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

            clearForm();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error adding record: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        nameField.setText("");
        crimeField.setText("");
        sentenceField.setText("");
        genderComboBox.setSelectedIndex(0);
        nationalityField.setText("");
        bailStatusField.setText("");
        jailTermField.setText("");
    }
}