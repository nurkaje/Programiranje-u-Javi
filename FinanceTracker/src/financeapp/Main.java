
package financeapp;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("FinanceTracker - Pracenje licnih finansija");

            frame.setContentPane(new FinanceTrackerForm().getMainPanel());
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(850, 600);
            frame.setMinimumSize(new java.awt.Dimension(700, 500));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

        });
    }
}
