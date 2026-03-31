package com.expensetracker.dao;

import com.expensetracker.model.Transaction;
import com.expensetracker.util.DateUtil;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public void insert(Transaction t) {
        String sql = "INSERT INTO transactions (amount, category_id, type, date, description) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setDouble(1, t.getAmount());
            ps.setInt(2, t.getCategoryId());
            ps.setString(3, t.getType());
            ps.setString(4, DateUtil.toDB(t.getDate()));
            ps.setString(5, t.getDescription());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void update(Transaction t) {
        String sql = "UPDATE transactions SET amount = ?, category_id = ?, type = ?, date = ?, description = ? WHERE id = ?";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setDouble(1, t.getAmount());
            ps.setInt(2, t.getCategoryId());
            ps.setString(3, t.getType());
            ps.setString(4, DateUtil.toDB(t.getDate()));
            ps.setString(5, t.getDescription());
            ps.setInt(6, t.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void delete(int id) {
        try (PreparedStatement ps = DBConnection.get().prepareStatement("DELETE FROM transactions WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteAll() {
        try (Statement st = DBConnection.get().createStatement()) {
            st.executeUpdate("DELETE FROM transactions");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Transaction> findAll() {
        return query(null, null, null, null, null);
    }

    public List<Transaction> findRecent(int limit) {
        String sql = """
            SELECT t.id, t.amount, t.category_id, c.name AS category_name, t.type, t.date, t.description
            FROM transactions t
            JOIN categories c ON t.category_id = c.id
            ORDER BY t.date DESC, t.id DESC
            LIMIT ?
        """;
        List<Transaction> list = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public List<Transaction> query(String type, String categoryName, String fromDate, String toDate, String search) {
        StringBuilder sql = new StringBuilder("""
            SELECT t.id, t.amount, t.category_id, c.name AS category_name, t.type, t.date, t.description
            FROM transactions t
            JOIN categories c ON t.category_id = c.id
            WHERE 1=1
        """);

        List<Object> params = new ArrayList<>();

        if (type != null && !type.equals("All")) {
            sql.append(" AND t.type = ?");
            params.add(type.toLowerCase());
        }
        if (categoryName != null && !categoryName.equals("All")) {
            sql.append(" AND c.name = ?");
            params.add(categoryName);
        }
        if (fromDate != null && !fromDate.isBlank()) {
            sql.append(" AND t.date >= ?");
            params.add(fromDate);
        }
        if (toDate != null && !toDate.isBlank()) {
            sql.append(" AND t.date <= ?");
            params.add(toDate);
        }
        if (search != null && !search.isBlank()) {
            sql.append(" AND (t.description LIKE ? OR c.name LIKE ?)");
            params.add("%" + search + "%");
            params.add("%" + search + "%");
        }

        sql.append(" ORDER BY t.date DESC, t.id DESC");

        List<Transaction> list = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public double sumByTypeAndMonth(String type, int year, int month) {
        String monthStr = String.format("%04d-%02d", year, month);
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE type = ? AND date LIKE ?";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setString(1, type);
            ps.setString(2, monthStr + "%");
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getDouble(1);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public double totalBalance() {
        String sql = """
            SELECT
                COALESCE(SUM(CASE WHEN type = 'income'  THEN amount ELSE 0 END), 0)
              - COALESCE(SUM(CASE WHEN type = 'expense' THEN amount ELSE 0 END), 0)
            FROM transactions
        """;
        try (Statement st = DBConnection.get().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getDouble(1);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // Returns category name -> total amount, for a given type and month
    public java.util.Map<String, Double> categoryBreakdown(String type, int year, int month) {
        String monthStr = String.format("%04d-%02d", year, month);
        String sql = """
            SELECT c.name, COALESCE(SUM(t.amount), 0) AS total
            FROM transactions t
            JOIN categories c ON t.category_id = c.id
            WHERE t.type = ? AND t.date LIKE ?
            GROUP BY c.name
            ORDER BY total DESC
        """;
        java.util.LinkedHashMap<String, Double> map = new java.util.LinkedHashMap<>();
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setString(1, type);
            ps.setString(2, monthStr + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                map.put(rs.getString("name"), rs.getDouble("total"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return map;
    }

    // Returns year-month -> {income, expense} for last N months
    public List<double[]> monthlyTotals(int months) {
        List<double[]> result = new ArrayList<>();
        LocalDate now = LocalDate.now();
        for (int i = months - 1; i >= 0; i--) {
            LocalDate m = now.minusMonths(i);
            double income  = sumByTypeAndMonth("income",  m.getYear(), m.getMonthValue());
            double expense = sumByTypeAndMonth("expense", m.getYear(), m.getMonthValue());
            result.add(new double[]{income, expense});
        }
        return result;
    }

    // ── Range-based queries for Reports ─────────────────────────

    public double sumByRange(String type, String fromDate, String toDate) {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE type = ? AND date >= ? AND date <= ?";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setString(1, type);
            ps.setString(2, fromDate);
            ps.setString(3, toDate);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getDouble(1);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public java.util.Map<String, Double> categoryBreakdownByRange(String type, String fromDate, String toDate) {
        String sql = """
            SELECT c.name, COALESCE(SUM(t.amount), 0) AS total
            FROM transactions t
            JOIN categories c ON t.category_id = c.id
            WHERE t.type = ? AND t.date >= ? AND t.date <= ?
            GROUP BY c.name
            ORDER BY total DESC
        """;
        java.util.LinkedHashMap<String, Double> map = new java.util.LinkedHashMap<>();
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setString(1, type);
            ps.setString(2, fromDate);
            ps.setString(3, toDate);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) map.put(rs.getString("name"), rs.getDouble("total"));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return map;
    }

    // Groups by year-month within the date range, returns label -> [income, expense]
    public java.util.Map<String, double[]> monthlyTotalsByRange(String fromDate, String toDate) {
        String sql = """
            SELECT strftime('%Y-%m', date) AS month,
                   COALESCE(SUM(CASE WHEN type = 'income'  THEN amount ELSE 0 END), 0) AS inc,
                   COALESCE(SUM(CASE WHEN type = 'expense' THEN amount ELSE 0 END), 0) AS exp
            FROM transactions
            WHERE date >= ? AND date <= ?
            GROUP BY month
            ORDER BY month
        """;
        java.util.LinkedHashMap<String, double[]> map = new java.util.LinkedHashMap<>();
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setString(1, fromDate);
            ps.setString(2, toDate);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String raw = rs.getString("month"); // "2025-03"
                // Format as "Mar 25"
                try {
                    java.time.YearMonth ym = java.time.YearMonth.parse(raw);
                    String label = ym.format(java.time.format.DateTimeFormatter.ofPattern("MMM yy"));
                    map.put(label, new double[]{rs.getDouble("inc"), rs.getDouble("exp")});
                } catch (Exception ex) {
                    map.put(raw, new double[]{rs.getDouble("inc"), rs.getDouble("exp")});
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return map;
    }

    private Transaction mapRow(ResultSet rs) throws SQLException {
        Transaction t = new Transaction();
        t.setId(rs.getInt("id"));
        t.setAmount(rs.getDouble("amount"));
        t.setCategoryId(rs.getInt("category_id"));
        t.setCategoryName(rs.getString("category_name"));
        t.setType(rs.getString("type"));
        t.setDate(DateUtil.fromDB(rs.getString("date")));
        t.setDescription(rs.getString("description"));
        return t;
    }
}
