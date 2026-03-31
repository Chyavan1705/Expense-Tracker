package com.expensetracker.ui.auth;

import com.expensetracker.constants.AppColors;
import com.expensetracker.dao.UserDAO;
import com.expensetracker.model.User;
import com.expensetracker.util.PasswordUtil;
import com.expensetracker.util.UIFactory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RegisterPanel extends JPanel {

    private final UserDAO userDAO = new UserDAO();
    private Runnable onRegistered;

    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JLabel statusLabel;

    public RegisterPanel() {
        setBackground(AppColors.BG_PAGE);
        setLayout(new GridBagLayout());
        buildUI();
    }

    public void setOnRegistered(Runnable callback) {
        this.onRegistered = callback;
    }

    private void buildUI() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(AppColors.BG_SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
            new EmptyBorder(36, 40, 36, 40)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 0, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;

        // ── Logo ─────────────────────────
        JPanel logoPanel = buildLogo();
        card.add(logoPanel, gbc);

        // ── Title ─────────────────────────
        gbc.gridy++;
        gbc.insets = new Insets(20, 0, 4, 0);
        JLabel title = UIFactory.label("Create your account", AppColors.FONT_H2, AppColors.TEXT_PRIMARY);
        card.add(title, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 24, 0);
        JLabel sub = UIFactory.label("Set up your expense tracker — takes 30 seconds.", AppColors.FONT_BODY, AppColors.TEXT_MUTED);
        card.add(sub, gbc);

        // ── Name Row ─────────────────────────
        gbc.gridy++;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(0, 0, 4, 8);
        card.add(UIFactory.fieldLabel("First Name"), gbc);

        gbc.gridx = 1;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(UIFactory.fieldLabel("Last Name"), gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        gbc.insets = new Insets(0, 0, 14, 8);
        firstNameField = UIFactory.textField(12);
        card.add(firstNameField, gbc);

        gbc.gridx = 1;
        gbc.insets = new Insets(0, 0, 14, 0);
        lastNameField = UIFactory.textField(12);
        card.add(lastNameField, gbc);

        // ── Username ─────────────────────────
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(UIFactory.fieldLabel("Username"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 14, 0);
        usernameField = UIFactory.textField(20);
        card.add(usernameField, gbc);

        // ── Password ─────────────────────────
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(UIFactory.fieldLabel("Password"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 6, 0);
        passwordField = UIFactory.passwordField(20);
        card.add(passwordField, gbc);

        // ── Confirm Password ─────────────────────────
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(UIFactory.fieldLabel("Confirm Password"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 10, 0);
        confirmPasswordField = UIFactory.passwordField(20);
        card.add(confirmPasswordField, gbc);

        // ── Show Password Toggle ─────────────────────────
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 18, 0);
        JCheckBox showPw = UIFactory.showPasswordCheckbox();
        showPw.addActionListener(e -> {
            char echo = showPw.isSelected() ? 0 : '•';
            passwordField.setEchoChar(echo == 0 ? (char) 0 : '•');
            confirmPasswordField.setEchoChar(echo == 0 ? (char) 0 : '•');
        });
        card.add(showPw, gbc);

        // ── Status Label ─────────────────────────
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 10, 0);
        statusLabel = UIFactory.label(" ", AppColors.FONT_SMALL, AppColors.EXPENSE_FG);
        card.add(statusLabel, gbc);

        // ── Register Button ─────────────────────────
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 0, 0);
        JButton registerBtn = UIFactory.primaryButton("Create Account");
        registerBtn.setPreferredSize(new Dimension(360, 40));
        registerBtn.addActionListener(e -> handleRegister());
        card.add(registerBtn, gbc);

        add(card, new GridBagConstraints());
    }

    private JPanel buildLogo() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panel.setBackground(AppColors.BG_SURFACE);

        JPanel iconBox = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AppColors.ACCENT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
                FontMetrics fm = g2.getFontMetrics();
                String sym = "₹";
                g2.drawString(sym, (getWidth() - fm.stringWidth(sym)) / 2, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        iconBox.setPreferredSize(new Dimension(36, 36));
        iconBox.setOpaque(false);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setBackground(AppColors.BG_SURFACE);
        textPanel.setBorder(new EmptyBorder(0, 10, 0, 0));
        JLabel name = UIFactory.label("ExpenseTracker", AppColors.FONT_BRAND, AppColors.TEXT_PRIMARY);
        JLabel tagline = UIFactory.label("Personal Finance", AppColors.FONT_SMALL, AppColors.TEXT_MUTED);
        textPanel.add(name);
        textPanel.add(tagline);

        panel.add(iconBox);
        panel.add(textPanel);
        return panel;
    }

    private void handleRegister() {
        String firstName  = firstNameField.getText().trim();
        String lastName   = lastNameField.getText().trim();
        String username   = usernameField.getText().trim();
        String password   = new String(passwordField.getPassword());
        String confirmPw  = new String(confirmPasswordField.getPassword());

        // ── Validation ─────────────────────────
        if (firstName.isEmpty() || lastName.isEmpty() || username.isEmpty() || password.isEmpty()) {
            showError("All fields are required.");
            return;
        }
        if (password.length() < 6) {
            showError("Password must be at least 6 characters.");
            return;
        }
        if (!password.equals(confirmPw)) {
            showError("Passwords do not match.");
            return;
        }
        if (userDAO.findByUsername(username) != null) {
            showError("Username already taken.");
            return;
        }

        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setUsername(username);
        user.setPasswordHash(PasswordUtil.hash(password));

        userDAO.insert(user);
        statusLabel.setForeground(AppColors.INCOME_FG);
        statusLabel.setText("Account created! Redirecting to login…");

        Timer timer = new Timer(1200, e -> {
            if (onRegistered != null) onRegistered.run();
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void showError(String message) {
        statusLabel.setForeground(AppColors.EXPENSE_FG);
        statusLabel.setText(message);
    }
}
