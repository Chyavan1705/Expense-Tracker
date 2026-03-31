package com.expensetracker.service;

import com.expensetracker.dao.TransactionDAO;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ReportService {

    private final TransactionDAO transactionDAO = new TransactionDAO();

    // ── Monthly Summary ─────────────────────────
    public double[] getMonthlySummary(int year, int month) {
        double income  = transactionDAO.sumByTypeAndMonth("income",  year, month);
        double expense = transactionDAO.sumByTypeAndMonth("expense", year, month);
        double net     = income - expense;
        return new double[]{income, expense, net};
    }

    // ── Category Breakdown for given type/month ─────────────────────────
    public Map<String, Double> getCategoryBreakdown(String type, int year, int month) {
        return transactionDAO.categoryBreakdown(type, year, month);
    }

    // ── Last N months data for bar chart ─────────────────────────
    // Returns list of [income, expense] per month
    public List<double[]> getLast6MonthsTotals() {
        return transactionDAO.monthlyTotals(6);
    }

    // ── Last N month labels ─────────────────────────
    public List<String> getLast6MonthsLabels() {
        List<String> labels = new ArrayList<>();
        LocalDate now = LocalDate.now();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM yy");
        for (int i = 5; i >= 0; i--) {
            labels.add(now.minusMonths(i).format(fmt));
        }
        return labels;
    }

    // ── Year/Month helpers ─────────────────────────
    public int currentYear()  { return LocalDate.now().getYear(); }
    public int currentMonth() { return LocalDate.now().getMonthValue(); }
}
