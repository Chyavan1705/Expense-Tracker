package com.expensetracker.service;

import com.expensetracker.dao.TransactionDAO;
import com.expensetracker.model.Category;
import com.expensetracker.model.Transaction;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class TransactionService {

    private final TransactionDAO transactionDAO = new TransactionDAO();

    public void addTransaction(double amount, Category category, String type, LocalDate date, String description) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be greater than zero.");
        if (category == null) throw new IllegalArgumentException("Please select a category.");
        if (date == null) throw new IllegalArgumentException("Please select a date.");

        Transaction t = new Transaction(amount, category.getId(), type, date, description);
        transactionDAO.insert(t);
    }

    public void updateTransaction(int id, double amount, Category category, String type, LocalDate date, String description) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be greater than zero.");
        if (category == null) throw new IllegalArgumentException("Please select a category.");
        if (date == null) throw new IllegalArgumentException("Please select a date.");

        Transaction t = new Transaction(amount, category.getId(), type, date, description);
        t.setId(id);
        transactionDAO.update(t);
    }

    public void deleteTransaction(int id) {
        transactionDAO.delete(id);
    }

    public List<Transaction> getAllTransactions() {
        return transactionDAO.findAll();
    }

    public List<Transaction> getRecentTransactions(int limit) {
        return transactionDAO.findRecent(limit);
    }

    public List<Transaction> filterTransactions(String type, String category, String fromDate, String toDate, String search) {
        return transactionDAO.query(type, category, fromDate, toDate, search);
    }

    public double getTotalBalance() {
        return transactionDAO.totalBalance();
    }

    public double getMonthlyIncome(int year, int month) {
        return transactionDAO.sumByTypeAndMonth("income", year, month);
    }

    public double getMonthlyExpense(int year, int month) {
        return transactionDAO.sumByTypeAndMonth("expense", year, month);
    }

    public Map<String, Double> getCategoryBreakdown(String type, int year, int month) {
        return transactionDAO.categoryBreakdown(type, year, month);
    }

    public List<double[]> getMonthlyTotals(int months) {
        return transactionDAO.monthlyTotals(months);
    }
}
