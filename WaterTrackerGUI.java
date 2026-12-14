package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import model.DailyRecord;
import service.WaterService;

public class WaterTrackerGUI extends JFrame {
    private JTextField txtGoal;
    private JTextField txtAmount;
    private JLabel lblDate;
    private JLabel lblGoal;
    private JLabel lblTotal;
    private JLabel lblRemaining;
    private JLabel lblStatus;
    private JProgressBar progressBar;
    private JButton btnSetGoal;
    private JButton btnAdd;
    private JButton btnReset;
    private JButton btnClearHistory;
    private JTable historyTable;
    private DefaultTableModel tableModel;
    private WaterService waterService;

    public WaterTrackerGUI() {
        waterService = new WaterService("water_history.csv");

        setTitle("Daily Water Intake Tracker");
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel heading = new JLabel("DAILY WATER INTAKE TRACKER", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        mainPanel.add(heading, BorderLayout.NORTH);

        // ---------- Left: controls + today's summary ----------
        JPanel formPanel = new JPanel(new GridLayout(8, 2, 10, 15));
        formPanel.setBorder(BorderFactory.createTitledBorder("Today's Water Intake"));

        formPanel.add(new JLabel("Date:"));
        lblDate = new JLabel();
        formPanel.add(lblDate);

        formPanel.add(new JLabel("Daily Goal (ml):"));
        txtGoal = new JTextField();
        formPanel.add(txtGoal);

        formPanel.add(new JLabel("Add Water (ml):"));
        txtAmount = new JTextField();
        formPanel.add(txtAmount);

        formPanel.add(new JLabel("Goal:"));
        lblGoal = new JLabel();
        formPanel.add(lblGoal);

        formPanel.add(new JLabel("Total Intake:"));
        lblTotal = new JLabel();
        formPanel.add(lblTotal);

        formPanel.add(new JLabel("Remaining:"));
        lblRemaining = new JLabel();
        formPanel.add(lblRemaining);

        formPanel.add(new JLabel("Status:"));
        lblStatus = new JLabel();
        formPanel.add(lblStatus);

        formPanel.add(new JLabel("Progress:"));
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        formPanel.add(progressBar);

        // ---------- Right: history table ----------
        String[] columns = {"Date", "Goal (ml)", "Intake (ml)", "Remaining (ml)", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        historyTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Daily History"));

        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 15, 15));
        centerPanel.add(formPanel);
        centerPanel.add(scrollPane);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // ---------- Buttons ----------
        JPanel buttonPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        btnSetGoal = new JButton("Set Goal");
        btnAdd = new JButton("Add Water");
        btnReset = new JButton("Reset Today");
        btnClearHistory = new JButton("Clear History");
        buttonPanel.add(btnSetGoal);
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnReset);
        buttonPanel.add(btnClearHistory);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        btnSetGoal.addActionListener(e -> setGoal());
        btnAdd.addActionListener(e -> addWater());
        btnReset.addActionListener(e -> resetToday());
        btnClearHistory.addActionListener(e -> clearHistory());

        refreshAll();
        setVisible(true);
    }

    private void setGoal() {
        Integer goal = parsePositive(txtGoal.getText().trim(), "daily goal");
        if (goal == null) return;

        waterService.setDailyGoal(goal);
        persist();
        refreshAll();
        txtGoal.setText("");
        JOptionPane.showMessageDialog(this, "Daily goal set to " + goal + " ml!");
    }

    private void addWater() {
        Integer amount = parsePositive(txtAmount.getText().trim(), "water amount");
        if (amount == null) return;

        boolean alreadyReached = waterService.getToday().isGoalReached();
        waterService.addIntake(amount);
        persist();
        refreshAll();
        txtAmount.setText("");

        if (!alreadyReached && waterService.getToday().isGoalReached()) {
            JOptionPane.showMessageDialog(this,
                "Congratulations! You reached your daily goal!");
        } else {
            JOptionPane.showMessageDialog(this, "Water added successfully!");
        }
    }

    private void resetToday() {
        int choice = JOptionPane.showConfirmDialog(this,
            "Reset today's intake to 0?",
            "Reset Confirmation",
            JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            waterService.resetToday();
            persist();
            refreshAll();
        }
    }

    private void clearHistory() {
        int choice = JOptionPane.showConfirmDialog(this,
            "Delete all past history? (Today's record will be kept)",
            "Clear History Confirmation",
            JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            waterService.clearHistory();
            persist();
            refreshAll();
        }
    }

    private Integer parsePositive(String text, String fieldName) {
        if (text.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter " + fieldName + ".");
            return null;
        }
        try {
            int value = Integer.parseInt(text);
            if (value <= 0) {
                JOptionPane.showMessageDialog(this,
                    "The " + fieldName + " must be greater than 0.");
                return null;
            }
            return value;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Please enter a valid whole number for " + fieldName + " (in ml).");
            return null;
        }
    }

    private void persist() {
        try {
            waterService.save();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                "Could not save history: " + ex.getMessage());
        }
    }

    private void refreshAll() {
        DailyRecord today = waterService.getToday();

        lblDate.setText(today.getDate().toString());
        lblGoal.setText(today.getGoal() + " ml");
        lblTotal.setText(waterService.getTotalIntake() + " ml");
        lblRemaining.setText(waterService.getRemaining() + " ml");
        lblStatus.setText(today.isGoalReached() ? "Goal reached!" : "Keep drinking!");
        progressBar.setValue(today.getPercentage());

        refreshTable();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        ArrayList<DailyRecord> list = new ArrayList<>(waterService.getHistory());
        Collections.reverse(list); // newest first
        for (DailyRecord r : list) {
            Object[] row = {
                r.getDate(),
                r.getGoal(),
                r.getIntake(),
                r.getRemaining(),
                r.isGoalReached() ? "Reached" : "Not reached"
            };
            tableModel.addRow(row);
        }
    }
}