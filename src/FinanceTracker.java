import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class FinanceTracker extends JFrame implements ActionListener {

    // Balance Tracking
    private double balance = 0;
    private double totalIncome = 0;
    private double totalExpenses = 0;

    // Components
    private JTextField incomeField;
    private JTextField expenseField;

    private JLabel balanceLabel;

    private JButton addIncomeButton;
    private JButton addExpenseButton;

    // Transaction History
    private JTextArea historyArea;

    // Goals
    private JTextField goalNameField;
    private JTextField goalAmountField;
    private JButton addGoalButton;

    private DefaultListModel<String> goalModel;
    private JList<String> goalList;

    // Dark Mode
    private JCheckBox darkModeBox;

    // Categories
    private JComboBox<String> categoryBox;

    // Data Structures
    private ArrayList<String> transactions;
    private ArrayList<Double> goalAmounts;

    private HashMap<String, Double> categoryExpenses;

    // Custom Panels
    private PieChartPanel pieChartPanel;
    private JProgressBar goalProgressBar;
    private JLabel progressLabel;


    public FinanceTracker() {

        transactions = new ArrayList<>();
        goalAmounts = new ArrayList<>();

        categoryExpenses = new HashMap<>();
        categoryExpenses.put("Food", 0.0);
        categoryExpenses.put("Entertainment", 0.0);
        categoryExpenses.put("Transportation", 0.0);
        categoryExpenses.put("Shopping", 0.0);

        setTitle("Personal Finance Tracker");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());

        // ===== TOP PANEL =====
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new GridLayout(7, 2, 5, 5));

        topPanel.add(new JLabel("Income Amount:"));
        incomeField = new JTextField();
        topPanel.add(incomeField);

        addIncomeButton = new JButton("Add Income");
        addIncomeButton.addActionListener(this);
        topPanel.add(addIncomeButton);

        topPanel.add(new JLabel(""));

        topPanel.add(new JLabel("Expense Amount:"));
        expenseField = new JTextField();
        topPanel.add(expenseField);

        addExpenseButton = new JButton("Add Expense");
        addExpenseButton.addActionListener(this);
        topPanel.add(addExpenseButton);

        topPanel.add(new JLabel(""));

        topPanel.add(new JLabel("Expense Category:"));

        categoryBox = new JComboBox<>();
        categoryBox.addItem("Food");
        categoryBox.addItem("Entertainment");
        categoryBox.addItem("Transportation");
        categoryBox.addItem("Shopping");

        topPanel.add(categoryBox);

        balanceLabel = new JLabel("Balance: $0.00");
        topPanel.add(balanceLabel);

        darkModeBox = new JCheckBox("Dark Mode");
        darkModeBox.addActionListener(this);
        topPanel.add(darkModeBox);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // ===== CENTER =====
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new GridLayout(1, 3));

        // Transaction History
        historyArea = new JTextArea();
        historyArea.setEditable(false);
        JScrollPane historyScroll = new JScrollPane(historyArea);
        centerPanel.add(historyScroll);

        // Goals
        JPanel goalPanel = new JPanel();
        goalPanel.setLayout(new BorderLayout());

        goalProgressBar = new JProgressBar(0, 100);
        goalProgressBar.setStringPainted(true);

        progressLabel = new JLabel("Select a goal");

        JPanel progressPanel = new JPanel(new BorderLayout());

        progressPanel.add(progressLabel,
                BorderLayout.NORTH);

        progressPanel.add(goalProgressBar,
                BorderLayout.CENTER);

        goalPanel.add(progressPanel,
                BorderLayout.SOUTH);

        JPanel goalInputPanel = new JPanel();
        goalInputPanel.setLayout(new GridLayout(3, 2));

        goalInputPanel.add(new JLabel("Goal Name:"));
        goalNameField = new JTextField();
        goalInputPanel.add(goalNameField);

        goalInputPanel.add(new JLabel("Goal Amount:"));
        goalAmountField = new JTextField();
        goalInputPanel.add(goalAmountField);

        addGoalButton = new JButton("Add Goal");
        addGoalButton.addActionListener(this);

        goalInputPanel.add(addGoalButton);

        goalPanel.add(goalInputPanel, BorderLayout.NORTH);

        goalModel = new DefaultListModel<>();
        goalList = new JList<>(goalModel);

        goalList.addListSelectionListener(e -> {

            int index = goalList.getSelectedIndex();

            if (index >= 0) {

                double goalAmount =
                        goalAmounts.get(index);

                int percent =
                        (int)((balance / goalAmount) * 100);

                if(percent > 100)
                    percent = 100;

                goalProgressBar.setValue(percent);

                progressLabel.setText(
                        "Progress: " + percent + "%"
                );
            }
        });

        goalPanel.add(new JScrollPane(goalList),
                BorderLayout.CENTER);
        centerPanel.add(goalPanel);

        // Graphs
        JPanel graphContainer = new JPanel();
        graphContainer.setLayout(new GridLayout(2, 1));

        pieChartPanel = new PieChartPanel();
        graphContainer.add(pieChartPanel);
        centerPanel.add(graphContainer);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);
        setVisible(true);
        askForSession();

        balanceLabel.setText(String.format("Balance: $%.2f", balance));
        pieChartPanel.repaint();
    }


    private void askForSession() {

        int choice = JOptionPane.showOptionDialog(
                this,
                "Would you like to start a NEW session?\n\n" +
                        "Yes = Delete previous data\n" +
                        "No = Load previous session",
                "Finance Tracker",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                null,
                null);

        if(choice == JOptionPane.NO_OPTION) {

            loadData();

        } else if(choice == JOptionPane.YES_OPTION) {

            clearAllData();

            File file = new File("financeData.txt");

            if(file.exists()) {
                file.delete();
            }
        }
    }

    private void clearAllData() {

        balance = 0;
        totalIncome = 0;
        totalExpenses = 0;

        transactions.clear();
        historyArea.setText("");

        goalAmounts.clear();
        goalModel.clear();

        categoryExpenses.put("Food", 0.0);
        categoryExpenses.put("Entertainment", 0.0);
        categoryExpenses.put("Transportation", 0.0);
        categoryExpenses.put("Shopping", 0.0);

        balanceLabel.setText("Balance: $0.00");
    }


    @Override
    public void actionPerformed(ActionEvent e) {

        try {
            if (e.getSource() == addIncomeButton) {

                double income =
                        Double.parseDouble(incomeField.getText());

                balance += income;
                totalIncome += income;

                String transaction = "Income: +$" + income;

                transactions.add(transaction);
                historyArea.append(transaction + "\n");

                incomeField.setText("");

            }

            if (e.getSource() == addExpenseButton) {

                double expense =
                        Double.parseDouble(expenseField.getText());

                balance -= expense;
                totalExpenses += expense;

                String category =
                        categoryBox.getSelectedItem().toString();

                categoryExpenses.put(
                        category,
                        categoryExpenses.get(category) + expense);

                String transaction =
                        "Expense (" + category + "): -$" + expense;

                transactions.add(transaction);
                historyArea.append(transaction + "\n");

                expenseField.setText("");
            }

            if (e.getSource() == addGoalButton) {

                String name = goalNameField.getText();

                double amount =
                        Double.parseDouble(goalAmountField.getText());

                goalModel.addElement(name + " ($" + amount + ")");

                goalAmounts.add(amount);

                goalNameField.setText("");
                goalAmountField.setText("");
            }

            if (e.getSource() == darkModeBox) {

                if (darkModeBox.isSelected()) {
                    setDarkMode(this.getContentPane());
                } else {
                    setLightMode(this.getContentPane());
                }
            }

            balanceLabel.setText(
                    String.format("Balance: $%.2f", balance));

            pieChartPanel.repaint();

            saveData();

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter valid numbers."
            );
        }
    }


    private void saveData() {

        try {

            PrintWriter writer = new PrintWriter(new FileWriter("financeData.txt"));

            writer.println(balance);
            writer.println(totalIncome);
            writer.println(totalExpenses);

            for(String category :
                    categoryExpenses.keySet()) {

                writer.println(
                        "C:" +
                                category +
                                ":" +
                                categoryExpenses.get(category)
                );
            }

            for (String t : transactions) {
                writer.println("T:" + t);
            }

            for(int i = 0; i < goalModel.size(); i++) {

                writer.println(
                        "G:" +
                                goalModel.get(i));
            }


            writer.close();

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not save data."
            );
        }
    }


    private void loadData() {


        File file = new File("financeData.txt");

        if (!file.exists()) return;

        try {

            BufferedReader reader =
                    new BufferedReader(new FileReader(file));

            balance =
                    Double.parseDouble(reader.readLine());

            totalIncome =
                    Double.parseDouble(reader.readLine());

            totalExpenses =
                    Double.parseDouble(reader.readLine());

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.startsWith("G:")) {

                    String goal = line.substring(2);

                    goalModel.addElement(goal);

                    String amountText = goal.substring(goal.indexOf("$") + 1, goal.indexOf(")"));

                    goalAmounts.add(
                            Double.parseDouble(amountText)
                    );
                }

                else if (line.startsWith("T:")) {

                    String transaction =
                            line.substring(2);

                    transactions.add(transaction);
                    historyArea.append(transaction + "\n");
                }

                else if(line.startsWith("C:")) {

                    String[] parts =
                            line.split(":");

                    categoryExpenses.put(
                            parts[1],
                            Double.parseDouble(parts[2])
                    );
                }

            }

            reader.close();

        } catch (Exception ignored) {}



    }


    private void setDarkMode(Container container) {

        container.setBackground(Color.DARK_GRAY);

        for (Component c : container.getComponents()) {

            c.setBackground(Color.DARK_GRAY);
            c.setForeground(Color.WHITE);

            if (c instanceof Container) {
                setDarkMode((Container) c);
            }
        }
    }


    private void setLightMode(Container container) {

        container.setBackground(null);

        for (Component c : container.getComponents()) {

            c.setBackground(null);
            c.setForeground(Color.BLACK);

            if (c instanceof Container) {
                setLightMode((Container) c);
            }
        }
    }


    class PieChartPanel extends JPanel {

        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            double total = 0;

            for (double value : categoryExpenses.values()) {
                total += value;
            }

            if (total == 0) return;

            int startAngle = 0;

            Color[] colors = {
                    Color.RED,
                    Color.BLUE,
                    Color.GREEN,
                    Color.ORANGE
            };

            int i = 0;

            for (Map.Entry<String, Double> entry :
                    categoryExpenses.entrySet()) {

                int angle =
                        (int) Math.round(
                                (entry.getValue() / total) * 360);

                g.setColor(colors[i % colors.length]);

                g.fillArc(
                        20,
                        20,
                        150,
                        150,
                        startAngle,
                        angle);

                startAngle += angle;

                i++;
            }

            g.setColor(Color.BLACK);
            g.drawString("Spending Categories", 20, 190);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new FinanceTracker());
    }
}