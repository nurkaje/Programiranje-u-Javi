package edu.gui.records;

import edu.model.CriminalRecord;
import edu.service.CriminalRecordService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.logging.Logger;

public class ViewAllRecordsWindow extends JFrame {

    private static final Logger LOGGER =
            Logger.getLogger(ViewAllRecordsWindow.class.getName());

    private final CriminalRecordService service;

    private JTable table;
    private DefaultTableModel tableModel;

    public ViewAllRecordsWindow() {
        super("All Criminal Records");

        service = new CriminalRecordService();

        setSize(800, 400);
        setLayout(new BorderLayout(10, 10));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        loadRecords();
        setVisible(true);
    }

    private void initComponents() {
        tableModel = new DefaultTableModel(
                new Object[]{
                        "ID", "Name", "Crime", "Sentence (Years)",
                        "Gender", "Nationality", "Bail Status", "Jail Term"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setCellSelectionEnabled(true);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton exitButton = new JButton("Exit");
        exitButton.addActionListener(e -> dispose());

        JPanel southPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        southPanel.add(exitButton);
        add(southPanel, BorderLayout.SOUTH);
    }

    private void loadRecords() {
        tableModel.setRowCount(0);

        List<CriminalRecord> records = service.getAllRecords();

        if (records.isEmpty()) {
            LOGGER.info("No criminal records found in the database.");

            tableModel.addRow(new Object[]{
                    "No records found", "", "", "", "", "", "", ""
            });
        } else {
            for (CriminalRecord r : records) {
                tableModel.addRow(new Object[]{
                        r.getRecordId(),
                        r.getName(),
                        r.getCrime(),
                        r.getSentenceYears(),
                        r.getGender(),
                        r.getNationality(),
                        r.getBailStatus(),
                        r.getJailTerm()
                });
            }

            LOGGER.info(records.size()
                    + " criminal records loaded successfully.");
        }
    }
}