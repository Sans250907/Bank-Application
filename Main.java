import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

class BankAccount {
    int accountNumber;
    String holderName;
    String accountType;
    double balance;
    ArrayList<String> transactions;

    BankAccount(int accountNumber, String holderName, String accountType, double openingBalance) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.accountType = accountType;
        this.balance = openingBalance;
        transactions = new ArrayList<String>();
        transactions.add("Account opened with balance Rs. " + String.format("%.2f", openingBalance));
    }
}

public class Main extends JFrame {
    ArrayList<BankAccount> accounts = new ArrayList<BankAccount>();
    int nextAccountNumber = 1001;

    JTextField nameField, amountField, accountField;
    JComboBox<String> typeBox;
    DefaultTableModel tableModel;
    JTable accountTable;
    JTextArea outputArea;

    Main() {
        setTitle("Bank Management System");
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel heading = new JLabel("BANK MANAGEMENT SYSTEM", JLabel.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(new Color(25, 75, 130));
        heading.setBorder(BorderFactory.createEmptyBorder(15, 5, 10, 5));
        add(heading, BorderLayout.NORTH);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(5, 15, 15, 15));

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Account Details"));

        nameField = new JTextField();
        accountField = new JTextField();
        amountField = new JTextField();
        typeBox = new JComboBox<String>(new String[]{"Savings", "Current"});

        formPanel.add(new JLabel("Account Holder Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Account Number (for transactions):"));
        formPanel.add(accountField);
        formPanel.add(new JLabel("Account Type:"));
        formPanel.add(typeBox);
        formPanel.add(new JLabel("Amount / Opening Balance:"));
        formPanel.add(amountField);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 3, 8, 8));
        JButton createButton = new JButton("Create Account");
        JButton depositButton = new JButton("Deposit");
        JButton withdrawButton = new JButton("Withdraw");
        JButton balanceButton = new JButton("Check Balance");
        JButton historyButton = new JButton("Transaction History");
        JButton closeButton = new JButton("Close Account");

        buttonPanel.add(createButton);
        buttonPanel.add(depositButton);
        buttonPanel.add(withdrawButton);
        buttonPanel.add(balanceButton);
        buttonPanel.add(historyButton);
        buttonPanel.add(closeButton);

        JPanel topPanel = new JPanel(new BorderLayout(8, 8));
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
            new String[]{"Account No.", "Holder Name", "Account Type", "Balance (Rs.)"}, 0
        ) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        accountTable = new JTable(tableModel);
        accountTable.setRowHeight(24);
        mainPanel.add(new JScrollPane(accountTable), BorderLayout.CENTER);

        outputArea = new JTextArea(5, 30);
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        outputArea.setBorder(BorderFactory.createTitledBorder("Messages"));
        mainPanel.add(new JScrollPane(outputArea), BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);

        createButton.addActionListener(e -> createAccount());
        depositButton.addActionListener(e -> deposit());
        withdrawButton.addActionListener(e -> withdraw());
        balanceButton.addActionListener(e -> checkBalance());
        historyButton.addActionListener(e -> showHistory());
        closeButton.addActionListener(e -> closeAccount());

        setVisible(true);
    }

    BankAccount findAccount(int number) {
        for (BankAccount account : accounts) {
            if (account.accountNumber == number) {
                return account;
            }
        }
        return null;
    }

    void createAccount() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            showMessage("Please enter the account holder name.");
            return;
        }

        double openingBalance;
        try {
            openingBalance = Double.parseDouble(amountField.getText().trim());
            if (openingBalance < 0) {
                showMessage("Opening balance cannot be negative.");
                return;
            }
        } catch (NumberFormatException ex) {
            showMessage("Please enter a valid opening balance.");
            return;
        }

        int number = nextAccountNumber++;
        BankAccount account = new BankAccount(number, name, (String) typeBox.getSelectedItem(), openingBalance);
        accounts.add(account);
        refreshTable();
        accountField.setText(String.valueOf(number));
        showMessage("Account created successfully. Account Number: " + number);
        nameField.setText("");
        amountField.setText("");
    }

    void deposit() {
        BankAccount account = getSelectedOrEnteredAccount();
        if (account == null) return;

        Double amount = readAmount();
        if (amount == null) return;
        if (amount <= 0) {
            showMessage("Deposit amount must be greater than zero.");
            return;
        }

        account.balance += amount;
        account.transactions.add("Deposited Rs. " + String.format("%.2f", amount));
        refreshTable();
        showMessage("Deposit successful. New balance: Rs. " + String.format("%.2f", account.balance));
    }

    void withdraw() {
        BankAccount account = getSelectedOrEnteredAccount();
        if (account == null) return;

        Double amount = readAmount();
        if (amount == null) return;
        if (amount <= 0) {
            showMessage("Withdrawal amount must be greater than zero.");
            return;
        }
        if (amount > account.balance) {
            showMessage("Insufficient balance.");
            return;
        }

        account.balance -= amount;
        account.transactions.add("Withdrawn Rs. " + String.format("%.2f", amount));
        refreshTable();
        showMessage("Withdrawal successful. New balance: Rs. " + String.format("%.2f", account.balance));
    }

    Double readAmount() {
        try {
            return Double.parseDouble(amountField.getText().trim());
        } catch (NumberFormatException ex) {
            showMessage("Please enter a valid amount in the Amount field.");
            return null;
        }
    }

    BankAccount getSelectedOrEnteredAccount() {
        String value = accountField.getText().trim();
        if (value.isEmpty()) {
            int row = accountTable.getSelectedRow();
            if (row >= 0) {
                value = tableModel.getValueAt(row, 0).toString();
                accountField.setText(value);
            }
        }

        try {
            int number = Integer.parseInt(value);
            BankAccount account = findAccount(number);
            if (account == null) showMessage("Account not found.");
            return account;
        } catch (NumberFormatException ex) {
            showMessage("Enter an account number or select an account from the table.");
            return null;
        }
    }

    void checkBalance() {
        BankAccount account = getSelectedOrEnteredAccount();
        if (account != null) {
            showMessage("Account: " + account.accountNumber + "\nHolder: " + account.holderName
                + "\nAvailable Balance: Rs. " + String.format("%.2f", account.balance));
        }
    }

    void showHistory() {
        BankAccount account = getSelectedOrEnteredAccount();
        if (account == null) return;

        StringBuilder history = new StringBuilder("Transaction History - Account " + account.accountNumber + "\n");
        for (String transaction : account.transactions) {
            history.append("• ").append(transaction).append("\n");
        }
        JTextArea area = new JTextArea(history.toString(), 12, 35);
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Transaction History",
            JOptionPane.INFORMATION_MESSAGE);
    }

    void closeAccount() {
        BankAccount account = getSelectedOrEnteredAccount();
        if (account == null) return;

        int choice = JOptionPane.showConfirmDialog(this,
            "Close account " + account.accountNumber + " belonging to " + account.holderName + "?",
            "Confirm Account Closure", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            accounts.remove(account);
            refreshTable();
            showMessage("Account " + account.accountNumber + " closed successfully.");
            accountField.setText("");
        }
    }

    void refreshTable() {
        tableModel.setRowCount(0);
        for (BankAccount account : accounts) {
            tableModel.addRow(new Object[]{
                account.accountNumber, account.holderName, account.accountType,
                String.format("%.2f", account.balance)
            });
        }
    }

    void showMessage(String message) {
        outputArea.setText(message);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main());
    }
}
