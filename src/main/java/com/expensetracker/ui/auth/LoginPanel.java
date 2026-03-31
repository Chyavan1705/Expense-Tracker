package com.expensetracker.ui.auth;

import com.expensetracker.constants.AppColors;
import com.expensetracker.dao.UserDAO;
import com.expensetracker.model.User;
import com.expensetracker.util.AppState;
import com.expensetracker.util.PasswordUtil;
import com.expensetracker.util.UIFactory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.function.Consumer;

public class LoginPanel extends JPanel {

    private final UserDAO userDAO = new UserDAO();
    private Consumer<User> onLoginSuccess;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel statusLabel;

    public LoginPanel() {
        setBackground(AppColors.BG_PAGE);
        setLayout(new GridBagLayout());
        buildUI();
    }

    public void setOnLoginSuccess(Consumer<User> callback) {
        this.onLoginSuccess = callback;
    }

    private void buildUI() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(AppColors.BG_SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
            new EmptyBorder(36, 40, 36, 40)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;

        // ── Logo ─────────────────────────
        card.add(buildLogo(), gbc);

        // ── Title ─────────────────────────
        gbc.gridy++;
        gbc.insets = new Insets(20, 0, 4, 0);
        card.add(UIFactory.label("Welcome back", AppColors.FONT_H2, AppColors.TEXT_PRIMARY), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 28, 0);
        card.add(UIFactory.label("Sign in to your account to continue.", AppColors.FONT_BODY, AppColors.TEXT_MUTED), gbc);

        // ── Username ─────────────────────────
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(UIFactory.fieldLabel("Username"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 16, 0);
        usernameField = UIFactory.textField(20);
        usernameField.setPreferredSize(new Dimension(340, 38));
        card.add(usernameField, gbc);

        // ── Password ─────────────────────────
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(UIFactory.fieldLabel("Password"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 10, 0);
        passwordField = UIFactory.passwordField(20);
        passwordField.setPreferredSize(new Dimension(340, 38));
        card.add(passwordField, gbc);

        // ── Show Password ─────────────────────────
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 20, 0);
        JCheckBox showPw = UIFactory.showPasswordCheckbox();
        showPw.addActionListener(e ->
            passwordField.setEchoChar(showPw.isSelected() ? (char) 0 : '•')
        );
        card.add(showPw, gbc);

        // ── Status ─────────────────────────
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 10, 0);
        statusLabel = UIFactory.label(" ", AppColors.FONT_SMALL, AppColors.EXPENSE_FG);
        card.add(statusLabel, gbc);

        // ── Login Button ─────────────────────────
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 0, 0);
        JButton loginBtn = UIFactory.primaryButton("Sign In");
        loginBtn.setPreferredSize(new Dimension(340, 40));
        loginBtn.addActionListener(e -> handleLogin());
        card.add(loginBtn, gbc);

        // ── Enter key ─────────────────────────
        KeyAdapter enterKey = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) handleLogin();
            }
        };
        usernameField.addKeyListener(enterKey);
        passwordField.addKeyListener(enterKey);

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
        textPanel.add(UIFactory.label("ExpenseTracker", AppColors.FONT_BRAND, AppColors.TEXT_PRIMARY));
        textPanel.add(UIFactory.label("Personal Finance", AppColors.FONT_SMALL, AppColors.TEXT_MUTED));

        panel.add(iconBox);
        panel.add(textPanel);
        return panel;
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter your username and password.");
            return;
        }

        User user = userDAO.findByUsername(username);
        if (user == null || !PasswordUtil.verify(password, user.getPasswordHash())) {
            statusLabel.setText("Invalid username or password.");
            passwordField.setText("");
            return;
        }

        AppState.setCurrentUser(user);
        if (onLoginSuccess != null) onLoginSuccess.accept(user);
    }

    public void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        statusLabel.setText(" ");
    }
}
