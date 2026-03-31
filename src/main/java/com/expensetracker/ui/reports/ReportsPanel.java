package com.expensetracker.ui.reports;

import com.expensetracker.constants.AppColors;
import com.expensetracker.dao.TransactionDAO;
import com.expensetracker.service.ReportService;
import com.expensetracker.util.UIFactory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;

public class ReportsPanel extends JPanel {

    private final ReportService reportService = new ReportService();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    // ── Date range state ─────────────────────────
    private LocalDate fromDate;
    private LocalDate toDate;

    private JTextField fromField;
    private JTextField toField;
    private JLabel statusLabel;

    // ── Dynamic content panels ─────────────────────────
    private JPanel summaryCard;
    private JPanel chartPanel;
    private JPanel breakdownPanel;
    private JPanel contentWrapper;

    public ReportsPanel() {
        setBackground(AppColors.BG_PAGE);
        setLayout(new BorderLayout());
        // Default: current month
        fromDate = LocalDate.now().withDayOfMonth(1);
        toDate   = LocalDate.now();
        buildUI();
    }

    private void buildUI() {
        JScrollPane sp = new JScrollPane(buildContent());
        sp.setBorder(null);
        sp.getViewport().setBackground(AppColors.BG_PAGE);
        sp.getVerticalScrollBar().setUnitIncrement(12);
        add(sp, BorderLayout.CENTER);
    }

    private JPanel buildContent() {
        JPanel content = new JPanel();
        content.setBackground(AppColors.BG_PAGE);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(24, 24, 24, 24));

        // ── Header ─────────────────────────
        JLabel title = UIFactory.pageTitle("Reports");
        title.setAlignmentX(LEFT_ALIGNMENT);
        JLabel sub = UIFactory.mutedLabel("Select a date range to analyse your income and expenses.");
        sub.setAlignmentX(LEFT_ALIGNMENT);
        content.add(title);
        content.add(Box.createVerticalStrut(4));
        content.add(sub);
        content.add(Box.createVerticalStrut(20));

        // ── Date Range Filter ─────────────────────────
        content.add(buildDateRangeBar());
        content.add(Box.createVerticalStrut(20));

        // ── Dynamic Results Wrapper ─────────────────────────
        contentWrapper = new JPanel();
        contentWrapper.setBackground(AppColors.BG_PAGE);
        contentWrapper.setLayout(new BoxLayout(contentWrapper, BoxLayout.Y_AXIS));
        contentWrapper.setAlignmentX(LEFT_ALIGNMENT);
        content.add(contentWrapper);

        renderResults();
        return content;
    }

    // ── Date Range Bar ─────────────────────────
    private JPanel buildDateRangeBar() {
        JPanel card = UIFactory.card();
        card.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 8));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        card.setAlignmentX(LEFT_ALIGNMENT);

        card.add(UIFactory.mutedLabel("From:"));
        fromField = UIFactory.textField(10);
        fromField.setPreferredSize(new Dimension(110, 32));
        fromField.setText(fromDate.toString());
        card.add(fromField);

        card.add(UIFactory.mutedLabel("To:"));
        toField = UIFactory.textField(10);
        toField.setPreferredSize(new Dimension(110, 32));
        toField.setText(toDate.toString());
        card.add(toField);

        JButton applyBtn = UIFactory.primaryButton("Apply");
        applyBtn.setFont(AppColors.FONT_SMALL);
        applyBtn.setBorder(new EmptyBorder(7, 16, 7, 16));
        applyBtn.addActionListener(e -> applyDateRange());
        card.add(applyBtn);

        // Quick presets
        card.add(Box.createHorizontalStrut(8));
        card.add(buildPresetButton("This Month",  LocalDate.now().withDayOfMonth(1), LocalDate.now()));
        card.add(buildPresetButton("Last Month",
            LocalDate.now().minusMonths(1).withDayOfMonth(1),
            LocalDate.now().minusMonths(1).withDayOfMonth(
                LocalDate.now().minusMonths(1).lengthOfMonth())));
        card.add(buildPresetButton("Last 3 Months", LocalDate.now().minusMonths(3), LocalDate.now()));
        card.add(buildPresetButton("This Year",
            LocalDate.now().withDayOfYear(1), LocalDate.now()));

        statusLabel = UIFactory.label(" ", AppColors.FONT_SMALL, AppColors.EXPENSE_FG);
        card.add(statusLabel);

        return card;
    }

    private JButton buildPresetButton(String label, LocalDate from, LocalDate to) {
        JButton btn = UIFactory.secondaryButton(label);
        btn.setFont(AppColors.FONT_SMALL);
        btn.setBorder(new EmptyBorder(5, 10, 5, 10));
        btn.addActionListener(e -> {
            fromDate = from;
            toDate   = to;
            fromField.setText(fromDate.toString());
            toField.setText(toDate.toString());
            statusLabel.setText(" ");
            renderResults();
        });
        return btn;
    }

    private void applyDateRange() {
        try {
            fromDate = LocalDate.parse(fromField.getText().trim(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            toDate   = LocalDate.parse(toField.getText().trim(),   DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            if (fromDate.isAfter(toDate)) {
                statusLabel.setForeground(AppColors.EXPENSE_FG);
                statusLabel.setText("'From' date must be before 'To' date.");
                return;
            }
            statusLabel.setText(" ");
            renderResults();
        } catch (DateTimeParseException ex) {
            statusLabel.setForeground(AppColors.EXPENSE_FG);
            statusLabel.setText("Dates must be in YYYY-MM-DD format.");
        }
    }

    // ── Render all result sections for the selected range ─────────────────────────
    private void renderResults() {
        contentWrapper.removeAll();

        String from = fromDate.toString();
        String to   = toDate.toString();

        double income  = transactionDAO.sumByRange("income",  from, to);
        double expense = transactionDAO.sumByRange("expense", from, to);
        double net     = income - expense;

        // Summary cards
        JLabel summaryTitle = UIFactory.sectionTitle("Summary");
        summaryTitle.setAlignmentX(LEFT_ALIGNMENT);
        contentWrapper.add(summaryTitle);
        contentWrapper.add(Box.createVerticalStrut(10));
        contentWrapper.add(buildSummaryRow(income, expense, net));
        contentWrapper.add(Box.createVerticalStrut(24));

        // Bar chart
        JLabel chartTitle = UIFactory.sectionTitle("Income vs Expenses — Daily Totals");
        chartTitle.setAlignmentX(LEFT_ALIGNMENT);
        contentWrapper.add(chartTitle);
        contentWrapper.add(Box.createVerticalStrut(10));
        contentWrapper.add(buildBarChart(from, to));
        contentWrapper.add(Box.createVerticalStrut(24));

        // Category breakdown
        JLabel breakTitle = UIFactory.sectionTitle("Category Breakdown");
        breakTitle.setAlignmentX(LEFT_ALIGNMENT);
        contentWrapper.add(breakTitle);
        contentWrapper.add(Box.createVerticalStrut(10));
        contentWrapper.add(buildBreakdownRow(from, to));

        contentWrapper.revalidate();
        contentWrapper.repaint();
    }

    // ── Summary Row ─────────────────────────
    private JPanel buildSummaryRow(double income, double expense, double net) {
        JPanel row = new JPanel(new GridLayout(1, 3, 14, 0));
        row.setBackground(AppColors.BG_PAGE);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.add(buildStatCell("Total Income",   income,  AppColors.INCOME_FG));
        row.add(buildStatCell("Total Expenses", expense, AppColors.EXPENSE_FG));
        row.add(buildStatCell("Net Balance",    net,     net >= 0 ? AppColors.INCOME_FG : AppColors.EXPENSE_FG));
        return row;
    }

    private JPanel buildStatCell(String title, double value, Color color) {
        JPanel card = UIFactory.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel titleLbl = UIFactory.label(title, AppColors.FONT_SMALL, AppColors.TEXT_MUTED);
        JLabel valueLbl = UIFactory.label(String.format("₹ %,.2f", value), AppColors.FONT_STAT, color);
        titleLbl.setAlignmentX(LEFT_ALIGNMENT);
        valueLbl.setAlignmentX(LEFT_ALIGNMENT);
        card.add(titleLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(valueLbl);
        return card;
    }

    // ── Bar Chart ─────────────────────────
    private JPanel buildBarChart(String from, String to) {
        // Group totals by month within the range for the chart
        Map<String, double[]> monthlyMap = transactionDAO.monthlyTotalsByRange(from, to);
        java.util.List<String> labels  = new java.util.ArrayList<>(monthlyMap.keySet());
        java.util.List<double[]> pairs  = new java.util.ArrayList<>(monthlyMap.values());

        double max = 1;
        for (double[] p : pairs) max = Math.max(max, Math.max(p[0], p[1]));
        final double maxVal = max;

        JPanel chart = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (pairs.isEmpty()) {
                    g.setFont(AppColors.FONT_BODY);
                    g.setColor(AppColors.TEXT_MUTED.getRGB() > 0 ? AppColors.TEXT_MUTED : Color.GRAY);
                    g.drawString("No data for selected period.", 20, getHeight() / 2);
                    return;
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth(), h = getHeight();
                int padLeft = 70, padBottom = 44, padTop = 20, padRight = 20;
                int chartW = w - padLeft - padRight;
                int chartH = h - padBottom - padTop;

                // Grid lines
                g2.setFont(AppColors.FONT_SMALL);
                for (int i = 0; i <= 4; i++) {
                    int y = padTop + (int)(chartH * i / 4.0);
                    g2.setColor(AppColors.BORDER);
                    g2.drawLine(padLeft, y, w - padRight, y);
                    double val = maxVal * (4 - i) / 4.0;
                    g2.setColor(AppColors.TEXT_MUTED);
                    g2.drawString(String.format("₹%.0f", val), 2, y + 4);
                }

                int n = pairs.size();
                int groupW = chartW / Math.max(n, 1);
                int barW   = Math.max(8, Math.min(30, groupW / 3));

                for (int i = 0; i < n; i++) {
                    double inc = pairs.get(i)[0];
                    double exp = pairs.get(i)[1];
                    int groupX = padLeft + i * groupW + groupW / 2;

                    int incH = maxVal > 0 ? (int)(chartH * inc / maxVal) : 0;
                    int expH = maxVal > 0 ? (int)(chartH * exp / maxVal) : 0;

                    g2.setColor(AppColors.INCOME_FG);
                    g2.fillRoundRect(groupX - barW - 2, padTop + chartH - incH, barW, Math.max(incH, 1), 4, 4);

                    g2.setColor(AppColors.EXPENSE_FG);
                    g2.fillRoundRect(groupX + 2, padTop + chartH - expH, barW, Math.max(expH, 1), 4, 4);

                    g2.setFont(AppColors.FONT_SMALL);
                    g2.setColor(AppColors.TEXT_MUTED);
                    FontMetrics fm = g2.getFontMetrics();
                    String lbl = labels.get(i);
                    g2.drawString(lbl, groupX - fm.stringWidth(lbl) / 2, h - padBottom / 3 + 4);
                }

                // Legend
                int lx = padLeft, ly = h - 10;
                g2.setColor(AppColors.INCOME_FG);  g2.fillRect(lx,       ly - 8, 12, 8);
                g2.setColor(AppColors.TEXT_SECONDARY); g2.setFont(AppColors.FONT_SMALL);
                g2.drawString("Income", lx + 16, ly);
                g2.setColor(AppColors.EXPENSE_FG); g2.fillRect(lx + 80,  ly - 8, 12, 8);
                g2.setColor(AppColors.TEXT_SECONDARY);
                g2.drawString("Expense", lx + 96, ly);
                g2.dispose();
            }
        };

        chart.setBackground(AppColors.BG_SURFACE);
        chart.setPreferredSize(new Dimension(0, 260));
        chart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        chart.setAlignmentX(LEFT_ALIGNMENT);
        chart.setBorder(BorderFactory.createLineBorder(AppColors.BORDER, 1, true));
        return chart;
    }

    // ── Category Breakdown ─────────────────────────
    private JPanel buildBreakdownRow(String from, String to) {
        JPanel row = new JPanel(new GridLayout(1, 2, 14, 0));
        row.setBackground(AppColors.BG_PAGE);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        row.add(buildCategoryCard("Expense Breakdown", "expense", from, to));
        row.add(buildCategoryCard("Income Breakdown",  "income",  from, to));
        return row;
    }

    private JPanel buildCategoryCard(String title, String type, String from, String to) {
        JPanel card = UIFactory.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel titleLbl = UIFactory.sectionTitle(title);
        titleLbl.setAlignmentX(LEFT_ALIGNMENT);
        card.add(titleLbl);
        card.add(Box.createVerticalStrut(14));

        Map<String, Double> breakdown = transactionDAO.categoryBreakdownByRange(type, from, to);
        double total = breakdown.values().stream().mapToDouble(Double::doubleValue).sum();

        if (breakdown.isEmpty()) {
            JLabel empty = UIFactory.mutedLabel("No data for this period.");
            empty.setAlignmentX(LEFT_ALIGNMENT);
            card.add(empty);
            return card;
        }

        for (Map.Entry<String, Double> entry : breakdown.entrySet()) {
            double pct = total > 0 ? (entry.getValue() / total) * 100.0 : 0;
            card.add(buildCategoryRow(entry.getKey(), entry.getValue(), pct, type));
            card.add(Box.createVerticalStrut(8));
        }
        return card;
    }

    private JPanel buildCategoryRow(String name, double amount, double pct, String type) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBackground(AppColors.BG_SURFACE);
        row.setAlignmentX(LEFT_ALIGNMENT);

        JLabel nameLbl = UIFactory.label(name, AppColors.FONT_BODY, AppColors.TEXT_PRIMARY);
        JLabel amtLbl  = UIFactory.label(String.format("₹ %,.0f", amount), AppColors.FONT_BODY,
            type.equals("income") ? AppColors.INCOME_FG : AppColors.EXPENSE_FG);

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue((int) pct);
        bar.setStringPainted(false);
        bar.setBackground(AppColors.BORDER);
        bar.setForeground(type.equals("income") ? AppColors.INCOME_FG : AppColors.EXPENSE_FG);
        bar.setBorderPainted(false);
        bar.setPreferredSize(new Dimension(0, 5));

        JPanel left = new JPanel(new BorderLayout(0, 3));
        left.setBackground(AppColors.BG_SURFACE);
        left.add(nameLbl, BorderLayout.NORTH);
        left.add(bar, BorderLayout.SOUTH);

        row.add(left, BorderLayout.CENTER);
        row.add(amtLbl, BorderLayout.EAST);
        return row;
    }

    public void refresh() {
        renderResults();
    }
}
