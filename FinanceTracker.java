import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FinanceTracker extends JFrame {

    private DefaultTableModel model;
    private JTextField amountField, descriptionField;
    private JComboBox<String> typeBox, categoryBox;
    private JLabel balanceLabel;

    private double balance = 0;

    private final List<Transaction> transactions = new ArrayList<>();

    public FinanceTracker() {
        setTitle("Finance Tracker");
        setSize(750, 450);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel input = new JPanel(new GridLayout(2, 5, 8, 8));

        amountField = new JTextField();
        descriptionField = new JTextField();
        typeBox = new JComboBox<>(new String[]{"Income", "Expense"});
        categoryBox = new JComboBox<>(new String[]{"Food", "Transport", "Rent", "Bills", "Shopping", "Other"});

        JButton addBtn = new JButton("Add");
        JButton summaryBtn = new JButton("Monthly Summary");

        input.add(new JLabel("Amount:"));
        input.add(amountField);
        input.add(new JLabel("Description:"));
        input.add(descriptionField);
        input.add(typeBox);

        input.add(new JLabel("Category:"));
        input.add(categoryBox);
        input.add(new JLabel());
        input.add(addBtn);
        input.add(summaryBtn);

        model = new DefaultTableModel(new String[]{"Amount", "Type", "Category", "Description", "Date"}, 0);
        JTable table = new JTable(model);

        JScrollPane scroll = new JScrollPane(table);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        balanceLabel = new JLabel("Balance: $0.00");
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 15));
        bottom.add(balanceLabel);

        addBtn.addActionListener(this::addTransaction);
        summaryBtn.addActionListener(e -> showSummary());

        add(input, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private void addTransaction(ActionEvent e) {
        try {
            double amount = Double.parseDouble(amountField.getText());
            String desc = descriptionField.getText();
            String type = (String) typeBox.getSelectedItem();
            String category = (String) categoryBox.getSelectedItem();

            if (desc.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter a description.");
                return;
            }

            LocalDate date = LocalDate.now();
            transactions.add(new Transaction(amount, type, category, desc, date));

            model.addRow(new Object[]{amount, type, category, desc, date});

            if (type.equals("Income")) balance += amount;
            else balance -= amount;

            balanceLabel.setText(String.format("Balance: $%.2f", balance));

            amountField.setText("");
            descriptionField.setText("");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid amount.");
        }
    }

    private void showSummary() {
        LocalDate now = LocalDate.now();

        double income = 0, expense = 0;

        for (Transaction t : transactions) {
            if (t.date.getYear() == now.getYear() && t.date.getMonthValue() == now.getMonthValue()) {
                if (t.type.equals("Income")) income += t.amount;
                else expense += t.amount;
            }
        }

        double net = income - expense;

        JOptionPane.showMessageDialog(this,
                "Monthly Summary (" + now.getMonth() + "):\n\n" +
                        "Total Income: $" + String.format("%.2f", income) + "\n" +
                        "Total Expenses: $" + String.format("%.2f", expense) + "\n" +
                        "Net Balance: $" + String.format("%.2f", net),
                "Monthly Summary",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private static class Transaction {
        double amount;
        String type, category, description;
        LocalDate date;

        public Transaction(double amount, String type, String category, String description, LocalDate date) {
            this.amount = amount;
            this.type = type;
            this.category = category;
            this.description = description;
            this.date = date;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FinanceTracker().setVisible(true));
    }
}
