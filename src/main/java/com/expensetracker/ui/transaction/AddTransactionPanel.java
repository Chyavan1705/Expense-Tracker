package com.expensetracker.ui.transaction;

import com.expensetracker.constants.AppColors;
import com.expensetracker.dao.CategoryDAO;
import com.expensetracker.model.Category;
import com.expensetracker.service.TransactionService;
import com.expensetracker.util.UIFactory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class AddTransactionPanel extends JPanel {

    private final TransactionService transactionService = new TransactionService();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    private JTextField amountField;
    private JComboBox<Category> categoryCombo;
    private JComboBox<String> typeCombo;
    private JTextField dateField;
    private JTextArea descriptionArea;
    private JLabel statusLabel;

    private Runnable onTransactionAdded;
    private String defaultType = "expense";

    public AddTransactionPanel() {
        setBackground(AppColors.BG_PAGE);
        setLayout(new BorderLayout());
        buildUI();
    }

    public void setOnTransactionAdded(Runnable r) { this.onTransactionAdded = r; }

    public void setDefaultType(String type) {
        this.defaultType = type;
        if (typeCombo != null) {
            typeCombo.setSelectedItem(type.equals("income") ? "Income" : "Expense");
            refreshCategories();
        }
    }

    private void buildUI() {
        JScrollPane scrollPane = new JScrollPane(buildForm());
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(AppColors.BG_PAGE);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel buildForm() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(AppColors.BG_PAGE);
        wrapper.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(AppColors.BG_SURFACE);
        formCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
            new EmptyBorder(28, 32, 28, 32)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;

        // ── Title ─────────────────────────
        gbc.insets = new Insets(0, 0, 4, 0);
        formCard.add(UIFactory.pageTitle("Add Transaction"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 24, 0);
        formCard.add(UIFactory.mutedLabel("Record a new income or expense entry."), gbc);

        // ── Type ─────────────────────────
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 4, 0);
        formCard.add(UIFactory.fieldLabel("Type"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 16, 0);
        typeCombo = UIFactory.comboBox(new String[]{"Expense", "Income"});
        typeCombo.setSelectedItem(defaultType.equals("income") ? "Income" : "Expense");
        typeCombo.setPreferredSize(new Dimension(420, 36));
        typeCombo.addActionListener(e -> refreshCategories());
        formCard.add(typeCombo, gbc);

        // ── Amount & Category ─────────────────────────
        gbc.gridy++;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(0, 0, 4, 12);
        formCard.add(UIFactory.fieldLabel("Amount (₹)"), gbc);

        gbc.gridx = 1;
        gbc.insets = new Insets(0, 0, 4, 0);
        formCard.add(UIFactory.fieldLabel("Category"), gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        gbc.insets = new Insets(0, 0, 16, 12);
        amountField = UIFactory.textField(10);
        amountField.setPreferredSize(new Dimension(200, 36));
        formCard.add(amountField, gbc);

        // Category row: combo + "+ New" button side by side
        gbc.gridx = 1;
        gbc.insets = new Insets(0, 0, 16, 0);
        JPanel categoryRow = new JPanel(new BorderLayout(6, 0));
        categoryRow.setBackground(AppColors.BG_SURFACE);

        categoryCombo = new JComboBox<>();
        categoryCombo.setFont(AppColors.FONT_BODY);
        categoryCombo.setBackground(AppColors.BG_SURFACE);
        categoryCombo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
            new EmptyBorder(4, 6, 4, 6)
        ));

        JButton newCatBtn = UIFactory.secondaryButton("+ New");
        newCatBtn.setFont(AppColors.FONT_SMALL);
        newCatBtn.setBorder(new EmptyBorder(8, 10, 8, 10));
        newCatBtn.addActionListener(e -> showNewCategoryDialog());

        categoryRow.add(categoryCombo, BorderLayout.CENTER);
        categoryRow.add(newCatBtn, BorderLayout.EAST);
        formCard.add(categoryRow, gbc);
        refreshCategories();

        // ── Date ─────────────────────────
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 4, 0);
        formCard.add(UIFactory.fieldLabel("Date (YYYY-MM-DD)"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 16, 0);
        dateField = UIFactory.textField(20);
        dateField.setText(LocalDate.now().toString());
        dateField.setPreferredSize(new Dimension(420, 36));
        formCard.add(dateField, gbc);

        // ── Description ─────────────────────────
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 4, 0);
        formCard.add(UIFactory.fieldLabel("Description (optional)"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 20, 0);
        descriptionArea = UIFactory.textArea(3, 20);
        JScrollPane descScroll = UIFactory.scrollPane(descriptionArea);
        descScroll.setPreferredSize(new Dimension(420, 80));
        formCard.add(descScroll, gbc);

        // ── Status ─────────────────────────
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 10, 0);
        statusLabel = UIFactory.label(" ", AppColors.FONT_SMALL, AppColors.EXPENSE_FG);
        formCard.add(statusLabel, gbc);

        // ── Buttons ─────────────────────────
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 0, 0);
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btnPanel.setBackground(AppColors.BG_SURFACE);

        JButton saveBtn  = UIFactory.primaryButton("Save Transaction");
        JButton clearBtn = UIFactory.secondaryButton("Clear");
        clearBtn.setBorder(new EmptyBorder(9, 14, 9, 14));

        saveBtn.addActionListener(e -> handleSave());
        clearBtn.addActionListener(e -> clearForm());

        btnPanel.add(saveBtn);
        btnPanel.add(Box.createHorizontalStrut(10));
        btnPanel.add(clearBtn);
        formCard.add(btnPanel, gbc);

        wrapper.add(formCard, new GridBagConstraints());
        return wrapper;
    }

    // ── New Category Dialog ─────────────────────────
    private void showNewCategoryDialog() {
        String currentType = typeCombo.getSelectedItem().toString().toLowerCase();

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "New Category", true);
        dialog.setLayout(new BorderLayout());

        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(AppColors.BG_SURFACE);
        body.setBorder(new EmptyBorder(22, 26, 16, 26));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;

        gbc.insets = new Insets(0, 0, 4, 0);
        body.add(UIFactory.fieldLabel("Category Name"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 14, 0);
        JTextField nameField = UIFactory.textField(18);
        nameField.setPreferredSize(new Dimension(280, 36));
        body.add(nameField, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 4, 0);
        body.add(UIFactory.fieldLabel("Type"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 14, 0);
        JComboBox<String> typeEdit = UIFactory.comboBox(new String[]{"Expense", "Income"});
        typeEdit.setSelectedItem(currentType.equals("income") ? "Income" : "Expense");
        typeEdit.setPreferredSize(new Dimension(280, 36));
        body.add(typeEdit, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 0, 0);
        JLabel errLbl = UIFactory.label(" ", AppColors.FONT_SMALL, AppColors.EXPENSE_FG);
        body.add(errLbl, gbc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        btnRow.setBackground(AppColors.BG_SURFACE);
        JButton cancelBtn = UIFactory.secondaryButton("Cancel");
        JButton createBtn = UIFactory.primaryButton("Create Category");

        cancelBtn.addActionListener(e -> dialog.dispose());
        createBtn.addActionListener(e -> {
            String catName = nameField.getText().trim();
            if (catName.isEmpty()) {
                errLbl.setText("Category name is required.");
                return;
            }
            String catType = typeEdit.getSelectedItem().toString().toLowerCase();
            categoryDAO.insert(new Category(catName, catType));
            // Sync main form type to match the new category type
            typeCombo.setSelectedItem(catType.equals("income") ? "Income" : "Expense");
            refreshCategories();
            // Auto-select the newly created category
            for (int i = 0; i < categoryCombo.getItemCount(); i++) {
                if (categoryCombo.getItemAt(i).getName().equals(catName)) {
                    categoryCombo.setSelectedIndex(i);
                    break;
                }
            }
            dialog.dispose();
            showSuccess("Category \"" + catName + "\" created and selected.");
        });

        btnRow.add(cancelBtn);
        btnRow.add(createBtn);

        dialog.add(body, BorderLayout.CENTER);
        dialog.add(btnRow, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    public void refreshCategories() {
        if (categoryCombo == null) return;
        String selectedType = typeCombo.getSelectedItem().toString().toLowerCase();
        List<Category> categories = categoryDAO.findByType(selectedType);
        categoryCombo.removeAllItems();
        for (Category cat : categories) {
            categoryCombo.addItem(cat);
        }
    }

    private void handleSave() {
        String amountText = amountField.getText().trim();
        String dateText   = dateField.getText().trim();
        Category category = (Category) categoryCombo.getSelectedItem();
        String type       = typeCombo.getSelectedItem().toString().toLowerCase();
        String desc       = descriptionArea.getText().trim();

        if (amountText.isEmpty()) { showError("Please enter an amount."); return; }
        if (category == null)     { showError("Please create and select a category first."); return; }

        double amount;
        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException ex) {
            showError("Amount must be a valid number.");
            return;
        }

        LocalDate date;
        try {
            date = LocalDate.parse(dateText, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        } catch (DateTimeParseException ex) {
            showError("Date must be in YYYY-MM-DD format.");
            return;
        }

        try {
            transactionService.addTransaction(amount, category, type, date, desc);
            showSuccess("Transaction saved successfully!");
            clearForm();
            if (onTransactionAdded != null) onTransactionAdded.run();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void clearForm() {
        amountField.setText("");
        dateField.setText(LocalDate.now().toString());
        descriptionArea.setText("");
        statusLabel.setText(" ");
        refreshCategories();
    }

    private void showError(String msg) {
        statusLabel.setForeground(AppColors.EXPENSE_FG);
        statusLabel.setText(msg);
    }

    private void showSuccess(String msg) {
        statusLabel.setForeground(AppColors.INCOME_FG);
        statusLabel.setText(msg);
    }
}
