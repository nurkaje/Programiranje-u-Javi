
package financeapp;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;

public class FinanceTrackerForm {

    private JPanel mainPanel;
    private JTextField amountField;
    private JTextField descriptionField;
    private JComboBox<String> typeCombo;
    private JButton addButton;
    private JTable transactionTable;
    private JLabel incomeLabel;
    private JLabel expenseLabel;
    private JLabel balanceLabel;

    private TransactionManager manager;

    public FinanceTrackerForm() {

        manager = new TransactionManager();

        createGUI();
        loadDataIntoTable();
        updateSummary();

        addButton.addActionListener(e -> addTransaction());
    }

    private void createGUI() {

        Color background = new Color(245, 247, 250);
        Color primary = new Color(37, 67, 102);
        Color green = new Color(30, 130, 76);
        Color red = new Color(190, 50, 50);

        mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(background);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Naslov
        JLabel title = new JLabel("FinanceTracker");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(primary);

        JLabel subtitle = new JLabel("Upravljanje licnim finansijama");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setOpaque(false);
        header.add(title);
        header.add(subtitle);

        // Polja za unos
        typeCombo = new JComboBox<>(
                new String[]{"Prihod", "Rashod"}
        );

        amountField = new JTextField();
        descriptionField = new JTextField();

        JPanel inputPanel = new JPanel(new GridLayout(2, 3, 10, 8));
        inputPanel.setOpaque(false);

        inputPanel.add(new JLabel("Vrsta transakcije:"));
        inputPanel.add(new JLabel("Iznos (KM):"));
        inputPanel.add(new JLabel("Opis:"));

        inputPanel.add(typeCombo);
        inputPanel.add(amountField);
        inputPanel.add(descriptionField);

        // Dugme
        addButton = new JButton("Dodaj transakciju");
        addButton.setBackground(primary);
        addButton.setForeground(Color.WHITE);
        addButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addButton.setFocusPainted(false);
        addButton.setBorder(new EmptyBorder(12, 10, 12, 10));
        addButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel formPanel = new JPanel(new BorderLayout(10, 10));
        formPanel.setOpaque(false);
        formPanel.add(inputPanel, BorderLayout.CENTER);
        formPanel.add(addButton, BorderLayout.SOUTH);

        JPanel topPanel = new JPanel(new BorderLayout(10, 20));
        topPanel.setOpaque(false);
        topPanel.add(header, BorderLayout.NORTH);
        topPanel.add(formPanel, BorderLayout.CENTER);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Tabela transakcija
        transactionTable = new JTable();
        transactionTable.setRowHeight(28);
        transactionTable.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );
        transactionTable.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );
        transactionTable.setFillsViewportHeight(true);

        JScrollPane scrollPane = new JScrollPane(transactionTable);

        JLabel tableTitle = new JLabel("Historija transakcija");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JPanel tablePanel = new JPanel(new BorderLayout(5, 10));
        tablePanel.setOpaque(false);
        tablePanel.add(tableTitle, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(tablePanel, BorderLayout.CENTER);

        // Finansijski pregled
        incomeLabel = new JLabel("0.00 KM");
        expenseLabel = new JLabel("0.00 KM");
        balanceLabel = new JLabel("0.00 KM");

        JPanel summaryPanel = new JPanel(new GridLayout(1, 3, 12, 0));
        summaryPanel.setOpaque(false);

        summaryPanel.add(createSummaryCard(
                "Ukupni prihodi", incomeLabel, green
        ));

        summaryPanel.add(createSummaryCard(
                "Ukupni rashodi", expenseLabel, red
        ));

        summaryPanel.add(createSummaryCard(
                "Trenutni saldo", balanceLabel, primary
        ));

        mainPanel.add(summaryPanel, BorderLayout.SOUTH);
    }

    private JPanel createSummaryCard(
            String title, JLabel value, Color color) {

        JPanel card = new JPanel(new GridLayout(2, 1, 0, 8));
        card.setBackground(Color.WHITE);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(220, 225, 230)
                ),
                new EmptyBorder(15, 10, 15, 10)
        ));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setForeground(Color.GRAY);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        value.setHorizontalAlignment(SwingConstants.CENTER);
        value.setFont(new Font("Segoe UI", Font.BOLD, 21));
        value.setForeground(color);

        card.add(titleLabel);
        card.add(value);

        return card;
    }

    // Dodavanje nove transakcije
    private void addTransaction() {

        try {

            String type = (String) typeCombo.getSelectedItem();

            double amount = Double.parseDouble(
                    amountField.getText().trim().replace(",", ".")
            );

            String description = descriptionField.getText().trim();

            if (!Double.isFinite(amount) || amount <= 0) {
                JOptionPane.showMessageDialog(
                        mainPanel,
                        "Iznos mora biti pozitivan broj!"
                );
                return;
            }

            if (description.isEmpty()) {
                JOptionPane.showMessageDialog(
                        mainPanel,
                        "Opis ne moze biti prazan!"
                );
                return;
            }

            Transaction t = new Transaction(
                    type, amount, description
            );

            manager.addTransaction(t);

            loadDataIntoTable();
            updateSummary();

            amountField.setText("");
            descriptionField.setText("");

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    mainPanel,
                    "Iznos mora biti broj!",
                    "Greska",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Ucitavanje transakcija iz MongoDB-a
    private void loadDataIntoTable() {

        ArrayList<Transaction> list =
                manager.getAllTransactions();

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Vrsta", "Iznos (KM)", "Opis"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Transaction t : list) {

            model.addRow(new Object[]{
                    t.getType(),
                    String.format("%.2f", t.getAmount()),
                    t.getDescription()
            });
        }

        transactionTable.setModel(model);
    }

    // Azuriranje prihoda, rashoda i salda
    private void updateSummary() {

        double income = manager.getTotalIncome();
        double expense = manager.getTotalExpense();
        double balance = income - expense;

        incomeLabel.setText(String.format("%.2f KM", income));
        expenseLabel.setText(String.format("%.2f KM", expense));
        balanceLabel.setText(String.format("%.2f KM", balance));

        if (balance < 0) {
            balanceLabel.setForeground(new Color(190, 50, 50));
        } else {
            balanceLabel.setForeground(new Color(37, 67, 102));
        }
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }
}
