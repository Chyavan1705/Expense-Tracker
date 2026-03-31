package com.expensetracker.ui.transaction;

import com.expensetracker.constants.AppColors;
import com.expensetracker.dao.CategoryDAO;
import com.expensetracker.model.Category;
import com.expensetracker.model.Transaction;
import com.expensetracker.service.TransactionService;
import com.expensetracker.util.DateUtil;
import com.expensetracker.util.UIFactory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class ManageTransactionsPanel extends JPanel {

    private final TransactionService transactionService = new TransactionService();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    private JTextField searchField;
    private JComboBox<String> typeFilter;
    private JComboBox<String> categoryFilter;
    private JTextField fromDateField;
    private JTextField toDateField;
    private DefaultTableModel tableModel;
    private JTable table;
    private JLabel countLabel;

    private List<Transaction> currentTransactions = new ArrayList<>();

    public ManageTransactionsPanel() {
        setBackground(AppColors.BG_PAGE);
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(AppColors.BG_PAGE);
        content.setBorder(new EmptyBorder(24, 24, 24, 24));

        // ── Header ─────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppColors.BG_PAGE);
        JLabel title = UIFactory.pageTitle("Manage Transactions");
        countLabel = UIFactory.mutedLabel("Loading…");
        header.add(title, BorderLayout.WEST);
        header.add(countLabel, BorderLayout.EAST);

        // ── Filter Bar ─────────────────────────
        JPanel filterCard = buildFilterBar();

        // ── Table ─────────────────────────
        JPanel tableCard = buildTableSection();

        content.add(header, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 12));
        centerPanel.setBackground(AppColors.BG_PAGE);
        centerPanel.add(filterCard, BorderLayout.NORTH);
        centerPanel.add(tableCard, BorderLayout.CENTER);

        content.add(centerPanel, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        loadData(null, null, null, null, null);
    }

    private JPanel buildFilterBar() {
        JPanel card = UIFactory.card();
        card.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        searchField = UIFactory.textField(14);
        searchField.setPreferredSize(new Dimension(180, 32));

        typeFilter = UIFactory.comboBox(new String[]{"All", "Income", "Expense"});
        typeFilter.setPreferredSize(new Dimension(110, 32));

        categoryFilter = UIFactory.comboBox(new String[]{"All"});
        categoryFilter.setPreferredSize(new Dimension(140, 32));
        refreshCategoryFilter();

        fromDateField = UIFactory.textField(8);
        fromDateField.setPreferredSize(new Dimension(110, 32));
        fromDateField.setToolTipText("From date: YYYY-MM-DD");

        toDateField = UIFactory.textField(8);
        toDateField.setPreferredSize(new Dimension(110, 32));
        toDateField.setToolTipText("To date: YYYY-MM-DD");

        JButton filterBtn = UIFactory.primaryButton("Apply Filters");
        filterBtn.setFont(AppColors.FONT_SMALL);
        filterBtn.setBorder(new EmptyBorder(7, 14, 7, 14));
        filterBtn.addActionListener(e -> applyFilters());

        JButton resetBtn = UIFactory.secondaryButton("Reset");
        resetBtn.setFont(AppColors.FONT_SMALL);
        resetBtn.setBorder(new EmptyBorder(7, 12, 7, 12));
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            typeFilter.setSelectedIndex(0);
            categoryFilter.setSelectedIndex(0);
            fromDateField.setText("");
            toDateField.setText("");
            loadData(null, null, null, null, null);
        });

        // ── Row 1: Search, Type, Category ─────────────────────────
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        card.add(UIFactory.mutedLabel("Search:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        card.add(searchField, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        card.add(UIFactory.mutedLabel("Type:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0;
        card.add(typeFilter, gbc);

        gbc.gridx = 4; gbc.weightx = 0;
        card.add(UIFactory.mutedLabel("Category:"), gbc);
        gbc.gridx = 5; gbc.weightx = 1;
        card.add(categoryFilter, gbc);

        // ── Row 2: From, To, Buttons ─────────────────────────
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        card.add(UIFactory.mutedLabel("From:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0;
        card.add(fromDateField, gbc);

        gbc.gridx = 2;
        card.add(UIFactory.mutedLabel("To:"), gbc);
        gbc.gridx = 3;
        card.add(toDateField, gbc);

        gbc.gridx = 4;
        card.add(filterBtn, gbc);
        gbc.gridx = 5;
        card.add(resetBtn, gbc);

        return card;
    }

    private JPanel buildTableSection() {
        JPanel card = UIFactory.card();
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
            new EmptyBorder(0, 0, 0, 0)
        ));

        String[] cols = {"#", "Date", "Category", "Type", "Description", "Amount", "Actions"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return col == 6; }
            @Override public Class<?> getColumnClass(int col) { return col == 6 ? JPanel.class : Object.class; }
        };

        table = UIFactory.styledTable();
        table.setModel(tableModel);

        // Column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(220);
        table.getColumnModel().getColumn(5).setPreferredWidth(110);
        table.getColumnModel().getColumn(6).setPreferredWidth(120);

        // Action button column renderer/editor
        table.getColumn("Actions").setCellRenderer((tbl, value, isSelected, hasFocus, row, col) -> {
            return buildActionPanel(row);
        });
        table.getColumn("Actions").setCellEditor(new ActionCellEditor());

        JScrollPane sp = UIFactory.scrollPane(table);
        sp.setBorder(null);
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildActionPanel(int row) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 4));
        panel.setBackground(AppColors.BG_SURFACE);

        JButton editBtn = new JButton("Edit");
        editBtn.setFont(AppColors.FONT_SMALL);
        editBtn.setForeground(AppColors.ACCENT);
        editBtn.setBackground(AppColors.ACCENT_LIGHT);
        editBtn.setBorder(new EmptyBorder(3, 8, 3, 8));
        editBtn.setBorderPainted(false);
        editBtn.setFocusPainted(false);
        editBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        editBtn.addActionListener(e -> openEditDialog(row));

        JButton delBtn = new JButton("Delete");
        delBtn.setFont(AppColors.FONT_SMALL);
        delBtn.setForeground(AppColors.EXPENSE_FG);
        delBtn.setBackground(AppColors.EXPENSE_BG);
        delBtn.setBorder(new EmptyBorder(3, 8, 3, 8));
        delBtn.setBorderPainted(false);
        delBtn.setFocusPainted(false);
        delBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        delBtn.addActionListener(e -> confirmDelete(row));

        panel.add(editBtn);
        panel.add(delBtn);
        return panel;
    }

    private void applyFilters() {
        String type     = typeFilter.getSelectedItem().toString();
        String category = categoryFilter.getSelectedItem().toString();
        String from     = fromDateField.getText().trim();
        String to       = toDateField.getText().trim();
        String search   = searchField.getText().trim();
        loadData(type, category, from.isEmpty() ? null : from, to.isEmpty() ? null : to, search.isEmpty() ? null : search);
    }

    private void loadData(String type, String category, String from, String to, String search) {
        currentTransactions = transactionService.filterTransactions(type, category, from, to, search);
        tableModel.setRowCount(0);
        int i = 1;
        for (Transaction t : currentTransactions) {
            String amountStr = String.format("%s ₹ %,.2f",
                t.getType().equals("expense") ? "-" : "+", t.getAmount());
            tableModel.addRow(new Object[]{
                i++,
                DateUtil.toDisplay(t.getDate()),
                t.getCategoryName(),
                t.getType().substring(0, 1).toUpperCase() + t.getType().substring(1),
                t.getDescription() != null ? t.getDescription() : "—",
                amountStr,
                "actions"
            });
        }
        countLabel.setText(currentTransactions.size() + " transaction(s)");
    }

    private void openEditDialog(int row) {
        if (row < 0 || row >= currentTransactions.size()) return;
        Transaction t = currentTransactions.get(row);

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit Transaction", true);
        dialog.setBackground(AppColors.BG_PAGE);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(AppColors.BG_SURFACE);
        form.setBorder(new EmptyBorder(24, 28, 24, 28));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;

        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(UIFactory.fieldLabel("Type"), gbc);
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 12, 0);
        JComboBox<String> typeEdit = UIFactory.comboBox(new String[]{"Expense", "Income"});
        typeEdit.setSelectedItem(t.getType().equals("income") ? "Income" : "Expense");
        form.add(typeEdit, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(UIFactory.fieldLabel("Amount (₹)"), gbc);
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 12, 0);
        JTextField amtEdit = UIFactory.textField(16);
        amtEdit.setText(String.valueOf(t.getAmount()));
        form.add(amtEdit, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(UIFactory.fieldLabel("Category"), gbc);
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 12, 0);
        JComboBox<Category> catEdit = new JComboBox<>();
        catEdit.setFont(AppColors.FONT_BODY);
        refreshCategoryCombo(catEdit, t.getType());
        for (int idx = 0; idx < catEdit.getItemCount(); idx++) {
            if (catEdit.getItemAt(idx).getId() == t.getCategoryId()) {
                catEdit.setSelectedIndex(idx);
                break;
            }
        }
        typeEdit.addActionListener(e ->
            refreshCategoryCombo(catEdit, typeEdit.getSelectedItem().toString().toLowerCase())
        );
        form.add(catEdit, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(UIFactory.fieldLabel("Date (YYYY-MM-DD)"), gbc);
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 12, 0);
        JTextField dateEdit = UIFactory.textField(16);
        dateEdit.setText(t.getDate().toString());
        form.add(dateEdit, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(UIFactory.fieldLabel("Description"), gbc);
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 16, 0);
        JTextField descEdit = UIFactory.textField(16);
        descEdit.setText(t.getDescription() != null ? t.getDescription() : "");
        form.add(descEdit, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 0, 0);
        JLabel errLbl = UIFactory.label(" ", AppColors.FONT_SMALL, AppColors.EXPENSE_FG);
        form.add(errLbl, gbc);

        JButton saveBtn = UIFactory.primaryButton("Save Changes");
        saveBtn.addActionListener(e -> {
            try {
                double amount = Double.parseDouble(amtEdit.getText().trim());
                LocalDate date = LocalDate.parse(dateEdit.getText().trim(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                Category cat   = (Category) catEdit.getSelectedItem();
                String type2   = typeEdit.getSelectedItem().toString().toLowerCase();
                transactionService.updateTransaction(t.getId(), amount, cat, type2, date, descEdit.getText().trim());
                dialog.dispose();
                applyFilters();
            } catch (NumberFormatException ex) {
                errLbl.setText("Invalid amount.");
            } catch (DateTimeParseException ex) {
                errLbl.setText("Invalid date format.");
            } catch (Exception ex) {
                errLbl.setText(ex.getMessage());
            }
        });

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnRow.setBackground(AppColors.BG_SURFACE);
        btnRow.setBorder(new EmptyBorder(0, 28, 16, 28));
        JButton cancelBtn = UIFactory.secondaryButton("Cancel");
        cancelBtn.addActionListener(e -> dialog.dispose());
        btnRow.add(cancelBtn);
        btnRow.add(saveBtn);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(btnRow, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void refreshCategoryCombo(JComboBox<Category> combo, String type) {
        combo.removeAllItems();
        for (Category cat : categoryDAO.findByType(type)) {
            combo.addItem(cat);
        }
    }

    private void refreshCategoryFilter() {
        String current = (String) categoryFilter.getSelectedItem();
        categoryFilter.removeAllItems();
        categoryFilter.addItem("All");
        for (Category cat : categoryDAO.findAll()) {
            categoryFilter.addItem(cat.getName());
        }
        // Restore previous selection if still valid
        if (current != null) {
            for (int i = 0; i < categoryFilter.getItemCount(); i++) {
                if (categoryFilter.getItemAt(i).equals(current)) {
                    categoryFilter.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void confirmDelete(int row) {
        if (row < 0 || row >= currentTransactions.size()) return;
        Transaction t = currentTransactions.get(row);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete this transaction?\n₹ " + String.format("%,.2f", t.getAmount()) + " — " + t.getCategoryName(),
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            transactionService.deleteTransaction(t.getId());
            applyFilters();
        }
    }

    public void refresh() {
        refreshCategoryFilter();
        applyFilters();
    }

    // ── Action cell editor (needed so buttons are clickable) ─────────────────────────
    private class ActionCellEditor extends DefaultCellEditor {
        private JPanel panel;
        private int editingRow;

        ActionCellEditor() {
            super(new JCheckBox());
        }

        @Override
        public Component getTableCellEditorComponent(JTable tbl, Object value, boolean isSelected, int row, int col) {
            editingRow = row;
            panel = buildActionPanel(row);
            return panel;
        }

        @Override
        public Object getCellEditorValue() { return null; }
    }
}
