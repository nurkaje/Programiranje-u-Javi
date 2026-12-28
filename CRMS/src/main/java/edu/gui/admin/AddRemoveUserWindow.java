package edu.gui.admin;

import edu.model.User;
import edu.service.UserService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.logging.Logger;

public class AddRemoveUserWindow extends JFrame {

    private static final Logger LOGGER =
            Logger.getLogger(AddRemoveUserWindow.class.getName());

    private final UserService userService;
    private final String loggedInUsername;

    private JTable userTable;
    private DefaultTableModel tableModel;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleComboBox;
    private JCheckBox activeCheckBox;

    public AddRemoveUserWindow(String loggedInUsername) {
        this.loggedInUsername = loggedInUsername;
        userService = new UserService();

        setTitle("Manage Users - Admin Console");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initComponents();
        loadUsers();
        setVisible(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(
                BorderFactory.createTitledBorder("User Details")
        );

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        inputPanel.add(new JLabel("Username:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        usernameField = new JTextField(20);
        inputPanel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        inputPanel.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        passwordField = new JPasswordField(20);
        inputPanel.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        inputPanel.add(new JLabel("Role:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        roleComboBox = new JComboBox<>(
                new String[]{"Admin", "Detective", "Policeman", "Public"}
        );
        inputPanel.add(roleComboBox, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        inputPanel.add(new JLabel("Active:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        activeCheckBox = new JCheckBox();
        inputPanel.add(activeCheckBox, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;

        JPanel actionButtonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 0)
        );

        JButton addButton = new JButton("Add User");
        JButton updateButton = new JButton("Update Selected User");
        JButton deleteButton = new JButton("Delete Selected User");

        actionButtonPanel.add(addButton);
        actionButtonPanel.add(updateButton);
        actionButtonPanel.add(deleteButton);

        inputPanel.add(actionButtonPanel, gbc);

        add(inputPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"Username", "Role", "Active Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        userTable = new JTable(tableModel);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(new JScrollPane(userTable), BorderLayout.CENTER);

        addButton.addActionListener(e -> addUser());
        updateButton.addActionListener(e -> updateUser());
        deleteButton.addActionListener(e -> deleteUser());

        userTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()
                    && userTable.getSelectedRow() != -1) {
                displaySelectedUser();
            }
        });
    }

    private void loadUsers() {
        tableModel.setRowCount(0);

        List<User> users = userService.getAllUsers();

        for (User user : users) {
            tableModel.addRow(new Object[]{
                    user.getUsername(),
                    user.getRole(),
                    user.isActive()
            });
        }

        LOGGER.info("Users loaded into table.");
    }

    private void displaySelectedUser() {
        int selectedRow = userTable.getSelectedRow();

        if (selectedRow == -1) {
            return;
        }

        String username =
                (String) tableModel.getValueAt(selectedRow, 0);

        String role =
                (String) tableModel.getValueAt(selectedRow, 1);

        Boolean active =
                (Boolean) tableModel.getValueAt(selectedRow, 2);

        usernameField.setText(username);
        passwordField.setText("");
        roleComboBox.setSelectedItem(role);
        activeCheckBox.setSelected(active);
    }

    private void addUser() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String role = roleComboBox.getSelectedItem().toString();
        boolean active = activeCheckBox.isSelected();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Username and Password cannot be empty.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        if (userService.register(username, password, role, active)) {
            JOptionPane.showMessageDialog(this, "User added successfully!");
            clearFields();
            loadUsers();
        } else {
            JOptionPane.showMessageDialog(this, "Username already exists.");
        }
    }

    private void updateUser() {
        int selectedRow = userTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to update.");
            return;
        }

        String oldUsername =
                (String) tableModel.getValueAt(selectedRow, 0);

        String newUsername = usernameField.getText().trim();
        String newPassword = new String(passwordField.getPassword()).trim();
        String newRole = roleComboBox.getSelectedItem().toString();
        boolean newActiveStatus = activeCheckBox.isSelected();

        if (newUsername.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username cannot be empty.");
            return;
        }

        if (oldUsername.equals(loggedInUsername)
                || oldUsername.equalsIgnoreCase("admin")) {

            if (!newActiveStatus) {
                JOptionPane.showMessageDialog(
                        this, "Admin account cannot be deactivated."
                );
                activeCheckBox.setSelected(true);
                return;
            }

            if (!newRole.equalsIgnoreCase("Admin")) {
                JOptionPane.showMessageDialog(
                        this, "Admin role cannot be changed."
                );
                roleComboBox.setSelectedItem("Admin");
                return;
            }
        }

        if (!oldUsername.equals(newUsername)) {
            JOptionPane.showMessageDialog(
                    this, "Username cannot be changed."
            );
            return;
        }

        boolean success = userService.updateUserRoleAndStatus(
                oldUsername, newRole, newActiveStatus
        );

        if (success) {
            if (!newPassword.isEmpty()) {
                if (!userService.changePassword(oldUsername, newPassword)) {
                    JOptionPane.showMessageDialog(
                            this, "Password change failed."
                    );
                    loadUsers();
                    return;
                }
            }

            JOptionPane.showMessageDialog(this, "User updated successfully!");
            clearFields();
            loadUsers();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update user.");
        }
    }

    private void deleteUser() {
        int selectedRow = userTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to delete.");
            return;
        }

        String usernameToDelete =
                (String) tableModel.getValueAt(selectedRow, 0);

        if (usernameToDelete.equals(loggedInUsername)) {
            JOptionPane.showMessageDialog(
                    this, "You cannot delete your own account!"
            );
            return;
        }

        if (usernameToDelete.equalsIgnoreCase("admin")) {
            JOptionPane.showMessageDialog(
                    this, "The default admin account cannot be deleted."
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete user: "
                        + usernameToDelete + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            if (userService.deleteUser(usernameToDelete)) {
                JOptionPane.showMessageDialog(this, "User deleted successfully!");
                clearFields();
                loadUsers();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete user.");
            }
        }
    }

    private void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        roleComboBox.setSelectedIndex(0);
        activeCheckBox.setSelected(false);
        userTable.clearSelection();
    }
}