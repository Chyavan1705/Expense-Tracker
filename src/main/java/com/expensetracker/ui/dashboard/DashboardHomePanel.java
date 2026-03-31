package com.expensetracker.ui.dashboard;

import com.expensetracker.constants.AppColors;
import com.expensetracker.model.Transaction;
import com.expensetracker.service.TransactionService;
import com.expensetracker.util.DateUtil;
import com.expensetracker.util.UIFactory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

public class DashboardHomePanel extends JPanel {

    private final TransactionService transactionService = new TransactionService();

    private JLabel balanceValue;
    private JLabel incomeValue;
    private JLabel expenseValue;
    private DefaultTableModel recentTableModel;

    private Consumer<String> onNavigate;

    public DashboardHomePanel() {
        setBackground(AppColors.BG_PAGE);
        setLayout(new BorderLayout());
        buildUI();
    }

    public void setOnNavigate(Consumer<String> onNavigate) { this.onNavigate = onNavigate; }

    private void buildUI() {
        JScrollPane scrollPane = new JScrollPane(buildContent());
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(AppColors.BG_PAGE);
        scrollPane.getVerticalScrollBar().setUnitIncrement(12);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel buildContent() {
        JPanel content = new JPanel();
        content.setBackground(AppColors.BG_PAGE);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(24, 24, 24, 24));

        // ── Header ─────────────────────────
        JLabel greeting = UIFactory.label(
            "Good " + getTimeOfDay() + "!",
            AppColors.FONT_H2, AppColors.TEXT_PRIMARY
        );
        JLabel subGreet = UIFactory.mutedLabel(DateUtil.currentMonthYear() + " — here's your overview");
        greeting.setAlignmentX(LEFT_ALIGNMENT);
        subGreet.setAlignmentX(LEFT_ALIGNMENT);
        content.add(greeting);
        content.add(Box.createVerticalStrut(4));
        content.add(subGreet);
        content.add(Box.createVerticalStrut(20));

        // ── Summary Cards ─────────────────────────
        content.add(buildSummaryGrid());
        content.add(Box.createVerticalStrut(20));

        // ── Recent Transactions ─────────────────────────
        JPanel recentHeader = new JPanel(new BorderLayout());
        recentHeader.setBackground(AppColors.BG_PAGE);
        recentHeader.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        recentHeader.setAlignmentX(LEFT_ALIGNMENT);

        JLabel recentTitle = UIFactory.sectionTitle("Recent Transactions");
        JButton viewAll = UIFactory.secondaryButton("View All");
        viewAll.setFont(AppColors.FONT_SMALL);
        viewAll.setBorder(new EmptyBorder(4, 12, 4, 12));
        viewAll.addActionListener(e -> { if (onNavigate != null) onNavigate.accept(SidebarPanel.NAV_MANAGE); });

        recentHeader.add(recentTitle, BorderLayout.WEST);
        recentHeader.add(viewAll, BorderLayout.EAST);
        content.add(recentHeader);
        content.add(Box.createVerticalStrut(10));
        content.add(buildRecentTable());

        return content;
    }

    private JPanel buildSummaryGrid() {
        JPanel grid = new JPanel(new GridLayout(1, 3, 14, 0));
        grid.setBackground(AppColors.BG_PAGE);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        grid.setAlignmentX(LEFT_ALIGNMENT);

        int year  = LocalDate.now().getYear();
        int month = LocalDate.now().getMonthValue();

        double balance = transactionService.getTotalBalance();
        double income  = transactionService.getMonthlyIncome(year, month);
        double expense = transactionService.getMonthlyExpense(year, month);

        grid.add(buildStatCard("Total Balance", balance, null));
        grid.add(buildStatCard("Monthly Income", income, AppColors.INCOME_FG));
        grid.add(buildStatCard("Monthly Expenses", expense, AppColors.EXPENSE_FG));

        return grid;
    }

    private JPanel buildStatCard(String title, double value, Color valueColor) {
        JPanel card = UIFactory.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel titleLbl = UIFactory.label(title, AppColors.FONT_SMALL, AppColors.TEXT_MUTED);
        titleLbl.setAlignmentX(LEFT_ALIGNMENT);

        Color vColor = valueColor != null ? valueColor : AppColors.TEXT_PRIMARY;
        String formatted = String.format("₹ %,.2f", value);

        JLabel valueLbl;
        if (title.equals("Total Balance")) {
            valueLbl = UIFactory.label(formatted, AppColors.FONT_STAT, vColor);
        } else {
            valueLbl = UIFactory.label(formatted, AppColors.FONT_STAT, vColor);
        }
        valueLbl.setAlignmentX(LEFT_ALIGNMENT);

        JLabel metaLbl = UIFactory.mutedLabel("This month");
        if (title.equals("Total Balance")) metaLbl = UIFactory.mutedLabel("All time");
        metaLbl.setAlignmentX(LEFT_ALIGNMENT);

        card.add(titleLbl);
        card.add(Box.createVerticalStrut(8));
        card.add(valueLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(metaLbl);

        // Store references for refresh
        if (title.equals("Total Balance"))    balanceValue = valueLbl;
        else if (title.equals("Monthly Income"))  incomeValue  = valueLbl;
        else if (title.equals("Monthly Expenses")) expenseValue = valueLbl;

        return card;
    }

    private JScrollPane buildRecentTable() {
        String[] cols = {"Date", "Category", "Description", "Type", "Amount"};
        recentTableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        JTable table = UIFactory.styledTable();
        table.setModel(recentTableModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(100);
        table.getColumnModel().getColumn(1).setPreferredWidth(120);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);

        loadRecentData();

        JScrollPane sp = UIFactory.scrollPane(table);
        sp.setAlignmentX(LEFT_ALIGNMENT);
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));
        return sp;
    }

    private void loadRecentData() {
        recentTableModel.setRowCount(0);
        List<Transaction> recent = transactionService.getRecentTransactions(10);
        for (Transaction t : recent) {
            String amountStr = (t.getType().equals("expense") ? "- " : "+ ") +
                               String.format("₹ %,.2f", t.getAmount());
            recentTableModel.addRow(new Object[]{
                DateUtil.toDisplay(t.getDate()),
                t.getCategoryName(),
                t.getDescription() != null ? t.getDescription() : "—",
                t.getType().substring(0, 1).toUpperCase() + t.getType().substring(1),
                amountStr
            });
        }
    }

    public void refresh() {
        int year  = LocalDate.now().getYear();
        int month = LocalDate.now().getMonthValue();

        if (balanceValue != null)
            balanceValue.setText(String.format("₹ %,.2f", transactionService.getTotalBalance()));
        if (incomeValue != null)
            incomeValue.setText(String.format("₹ %,.2f", transactionService.getMonthlyIncome(year, month)));
        if (expenseValue != null)
            expenseValue.setText(String.format("₹ %,.2f", transactionService.getMonthlyExpense(year, month)));

        loadRecentData();
    }

    private String getTimeOfDay() {
        int hour = java.time.LocalTime.now().getHour();
        if (hour < 12) return "morning";
        if (hour < 17) return "afternoon";
        return "evening";
    }
}
