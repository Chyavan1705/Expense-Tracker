package com.expensetracker.ui.account;

import com.expensetracker.constants.AppColors;
import com.expensetracker.dao.CategoryDAO;
import com.expensetracker.dao.TransactionDAO;
import com.expensetracker.dao.UserDAO;
import com.expensetracker.model.User;
import com.expensetracker.util.AppState;
import com.expensetracker.util.PasswordUtil;
import com.expensetracker.util.UIFactory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class AccountPanel extends JPanel {

    private final UserDAO userDAO = new UserDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    private Runnable onLogout;

    public AccountPanel() {
        setBackground(AppColors.BG_PAGE);
        setLayout(new BorderLayout());
        buildUI();
    }

    public void setOnLogout(Runnable r) { this.onLogout = r; }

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

        JLabel title = UIFactory.pageTitle("Account Settings");
        title.setAlignmentX(LEFT_ALIGNMENT);
        JLabel sub = UIFactory.mutedLabel("Manage your profile, password, and data.");
        sub.setAlignmentX(LEFT_ALIGNMENT);
        content.add(title);
        content.add(Box.createVerticalStrut(4));
        content.add(sub);
        content.add(Box.createVerticalStrut(24));

        // ── Profile Section ─────────────────────────
        content.add(buildProfileSection());
        content.add(Box.createVerticalStrut(20));

        // ── Change Password ─────────────────────────
        content.add(buildChangePasswordSection());
        content.add(Box.createVerticalStrut(20));

        // ── Reset Application ─────────────────────────
        content.add(buildResetSection());
        content.add(Box.createVerticalStrut(20));

        // ── Delete Account ─────────────────────────
        content.add(buildDeleteAccountSection());

        return content;
    }

    // ── Profile ─────────────────────────
    private JPanel buildProfileSection() {
        JPanel card = createSectionCard("Profile", "Update your personal details.");
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
            new EmptyBorder(20, 22, 20, 22)
        ));

        User user = AppState.getCurrentUser();

        // Avatar row
        JPanel avatarRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        avatarRow.setBackground(AppColors.BG_SURFACE);
        avatarRow.setAlignmentX(LEFT_ALIGNMENT);

        JPanel avatarCircle = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AppColors.ACCENT);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
                String initials = AppState.getCurrentUser() != null ? AppState.getCurrentUser().getInitials() : "?";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(initials, (getWidth() - fm.stringWidth(initials)) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        avatarCircle.setPreferredSize(new Dimension(52, 52));
        avatarCircle.setOpaque(false);

        JPanel userMeta = new JPanel();
        userMeta.setLayout(new BoxLayout(userMeta, BoxLayout.Y_AXIS));
        userMeta.setBackground(AppColors.BG_SURFACE);
        JLabel nameLabel = UIFactory.label(user != null ? user.getFullName() : "", AppColors.FONT_H3, AppColors.TEXT_PRIMARY);
        JLabel userLabel = UIFactory.label(user != null ? "@" + user.getUsername() : "", AppColors.FONT_BODY, AppColors.TEXT_MUTED);
        userMeta.add(nameLabel);
        userMeta.add(Box.createVerticalStrut(2));
        userMeta.add(userLabel);

        avatarRow.add(avatarCircle);
        avatarRow.add(userMeta);
        card.add(avatarRow);
        card.add(Box.createVerticalStrut(20));
        card.add(UIFactory.separator());
        card.add(Box.createVerticalStrut(16));

        // Form fields
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(AppColors.BG_SURFACE);
        form.setAlignmentX(LEFT_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 1;

        gbc.insets = new Insets(0, 0, 4, 12);
        form.add(UIFactory.fieldLabel("First Name"), gbc);
        gbc.gridx = 1;
        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(UIFactory.fieldLabel("Last Name"), gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        gbc.insets = new Insets(0, 0, 12, 12);
        JTextField firstNameField = UIFactory.textField(14);
        firstNameField.setText(user != null ? user.getFirstName() : "");
        firstNameField.setPreferredSize(new Dimension(180, 36));
        form.add(firstNameField, gbc);

        gbc.gridx = 1;
        gbc.insets = new Insets(0, 0, 12, 0);
        JTextField lastNameField = UIFactory.textField(14);
        lastNameField.setText(user != null ? user.getLastName() : "");
        lastNameField.setPreferredSize(new Dimension(180, 36));
        form.add(lastNameField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(UIFactory.fieldLabel("Username"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 16, 0);
        JTextField usernameField = UIFactory.textField(20);
        usernameField.setText(user != null ? user.getUsername() : "");
        usernameField.setPreferredSize(new Dimension(372, 36));
        form.add(usernameField, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 4, 0);
        JLabel profileStatus = UIFactory.label(" ", AppColors.FONT_SMALL, AppColors.INCOME_FG);
        form.add(profileStatus, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 0, 0);
        JButton saveBtn = UIFactory.primaryButton("Save Changes");
        saveBtn.addActionListener(e -> {
            String fn = firstNameField.getText().trim();
            String ln = lastNameField.getText().trim();
            String un = usernameField.getText().trim();
            if (fn.isEmpty() || ln.isEmpty() || un.isEmpty()) {
                profileStatus.setForeground(AppColors.EXPENSE_FG);
                profileStatus.setText("All fields are required.");
                return;
            }
            User current = AppState.getCurrentUser();
            userDAO.updateProfile(current.getId(), fn, ln, un);
            current.setFirstName(fn);
            current.setLastName(ln);
            current.setUsername(un);
            profileStatus.setForeground(AppColors.INCOME_FG);
            profileStatus.setText("Profile updated successfully.");
            nameLabel.setText(current.getFullName());
            userLabel.setText("@" + current.getUsername());
        });
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btnRow.setBackground(AppColors.BG_SURFACE);
        btnRow.add(saveBtn);
        form.add(btnRow, gbc);

        card.add(form);
        return card;
    }

    // ── Change Password ─────────────────────────
    private JPanel buildChangePasswordSection() {
        JPanel card = createSectionCard("Change Password", "Update your login password.");

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(AppColors.BG_SURFACE);
        form.setAlignmentX(LEFT_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;

        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(UIFactory.fieldLabel("Current Password"), gbc);
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 12, 0);
        JPasswordField currentPwField = UIFactory.passwordField(20);
        currentPwField.setPreferredSize(new Dimension(380, 36));
        form.add(currentPwField, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(UIFactory.fieldLabel("New Password"), gbc);
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 12, 0);
        JPasswordField newPwField = UIFactory.passwordField(20);
        newPwField.setPreferredSize(new Dimension(380, 36));
        form.add(newPwField, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(UIFactory.fieldLabel("Confirm New Password"), gbc);
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 16, 0);
        JPasswordField confirmPwField = UIFactory.passwordField(20);
        confirmPwField.setPreferredSize(new Dimension(380, 36));
        form.add(confirmPwField, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 8, 0);
        JLabel pwStatus = UIFactory.label(" ", AppColors.FONT_SMALL, AppColors.EXPENSE_FG);
        form.add(pwStatus, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 0, 0);
        JButton changeBtn = UIFactory.primaryButton("Update Password");
        changeBtn.addActionListener(e -> {
            String currentPw = new String(currentPwField.getPassword());
            String newPw     = new String(newPwField.getPassword());
            String confirmPw = new String(confirmPwField.getPassword());

            User u = AppState.getCurrentUser();
            if (!PasswordUtil.verify(currentPw, u.getPasswordHash())) {
                pwStatus.setForeground(AppColors.EXPENSE_FG);
                pwStatus.setText("Current password is incorrect.");
                return;
            }
            if (newPw.length() < 6) {
                pwStatus.setForeground(AppColors.EXPENSE_FG);
                pwStatus.setText("New password must be at least 6 characters.");
                return;
            }
            if (!newPw.equals(confirmPw)) {
                pwStatus.setForeground(AppColors.EXPENSE_FG);
                pwStatus.setText("New passwords do not match.");
                return;
            }
            String newHash = PasswordUtil.hash(newPw);
            userDAO.updatePassword(u.getId(), newHash);
            u.setPasswordHash(newHash);
            currentPwField.setText("");
            newPwField.setText("");
            confirmPwField.setText("");
            pwStatus.setForeground(AppColors.INCOME_FG);
            pwStatus.setText("Password updated successfully.");
        });
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btnRow.setBackground(AppColors.BG_SURFACE);
        btnRow.add(changeBtn);
        form.add(btnRow, gbc);

        card.add(form);
        return card;
    }

    // ── Reset Application ─────────────────────────
    private JPanel buildResetSection() {
        JPanel card = UIFactory.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(AppColors.BG_SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xF5C4B3), 1, true),
            new EmptyBorder(20, 22, 20, 22)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        card.setAlignmentX(LEFT_ALIGNMENT);

        JLabel titleLbl = UIFactory.label("Reset Application", AppColors.FONT_H3, AppColors.EXPENSE_FG);
        JLabel subLbl   = UIFactory.mutedLabel("Permanently delete all transactions and categories. This cannot be undone.");
        titleLbl.setAlignmentX(LEFT_ALIGNMENT);
        subLbl.setAlignmentX(LEFT_ALIGNMENT);

        JButton resetBtn = UIFactory.dangerButton("Reset All Data");
        resetBtn.setAlignmentX(LEFT_ALIGNMENT);
        resetBtn.addActionListener(e -> showResetDialog());

        card.add(titleLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(subLbl);
        card.add(Box.createVerticalStrut(16));
        card.add(resetBtn);

        return card;
    }

    private void showResetDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Confirm Reset", true);
        dialog.setLayout(new BorderLayout());

        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(AppColors.BG_SURFACE);
        body.setBorder(new EmptyBorder(24, 28, 16, 28));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;

        gbc.insets = new Insets(0, 0, 8, 0);
        body.add(UIFactory.label("⚠  This will delete all data", AppColors.FONT_H3, AppColors.EXPENSE_FG), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 16, 0);
        body.add(UIFactory.mutedLabel("All transactions and categories will be permanently removed.\nEnter your password to confirm."), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 4, 0);
        body.add(UIFactory.fieldLabel("Password"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 12, 0);
        JPasswordField pwField = UIFactory.passwordField(20);
        pwField.setPreferredSize(new Dimension(320, 36));
        body.add(pwField, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 0, 0);
        JLabel errLbl = UIFactory.label(" ", AppColors.FONT_SMALL, AppColors.EXPENSE_FG);
        body.add(errLbl, gbc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnRow.setBackground(AppColors.BG_SURFACE);
        btnRow.setBorder(new EmptyBorder(0, 28, 16, 28));

        JButton cancelBtn = UIFactory.secondaryButton("Cancel");
        JButton confirmBtn = UIFactory.dangerButton("Confirm Reset");

        cancelBtn.addActionListener(e -> dialog.dispose());
        confirmBtn.addActionListener(e -> {
            String pw = new String(pwField.getPassword());
            User user = AppState.getCurrentUser();
            if (!PasswordUtil.verify(pw, user.getPasswordHash())) {
                errLbl.setText("Incorrect password.");
                return;
            }
            transactionDAO.deleteAll();
            categoryDAO.deleteAll();
            dialog.dispose();
            JOptionPane.showMessageDialog(this,
                "All data has been reset successfully.", "Reset Complete",
                JOptionPane.INFORMATION_MESSAGE);
        });

        btnRow.add(cancelBtn);
        btnRow.add(Box.createHorizontalStrut(8));
        btnRow.add(confirmBtn);

        dialog.add(body, BorderLayout.CENTER);
        dialog.add(btnRow, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // ── Delete Account ─────────────────────────
    private JPanel buildDeleteAccountSection() {
        JPanel card = UIFactory.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(AppColors.BG_SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xF09595), 1, true),
            new EmptyBorder(20, 22, 20, 22)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        card.setAlignmentX(LEFT_ALIGNMENT);

        JLabel titleLbl = UIFactory.label("Delete Account", AppColors.FONT_H3, AppColors.EXPENSE_FG);
        JLabel subLbl   = UIFactory.mutedLabel("Permanently delete your account and all associated data. The app will close after deletion.");
        titleLbl.setAlignmentX(LEFT_ALIGNMENT);
        subLbl.setAlignmentX(LEFT_ALIGNMENT);

        JButton deleteBtn = UIFactory.dangerButton("Delete My Account");
        deleteBtn.setAlignmentX(LEFT_ALIGNMENT);
        deleteBtn.addActionListener(e -> showDeleteAccountDialog());

        card.add(titleLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(subLbl);
        card.add(Box.createVerticalStrut(16));
        card.add(deleteBtn);

        return card;
    }

    private void showDeleteAccountDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Delete Account", true);
        dialog.setLayout(new BorderLayout());

        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(AppColors.BG_SURFACE);
        body.setBorder(new EmptyBorder(24, 28, 16, 28));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;

        gbc.insets = new Insets(0, 0, 8, 0);
        body.add(UIFactory.label("⚠  Delete your account permanently", AppColors.FONT_H3, AppColors.EXPENSE_FG), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 16, 0);
        body.add(UIFactory.mutedLabel("All your data including transactions, categories, and profile will be deleted. This cannot be undone."), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 4, 0);
        body.add(UIFactory.fieldLabel("Enter your password to confirm"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 12, 0);
        JPasswordField pwField = UIFactory.passwordField(20);
        pwField.setPreferredSize(new Dimension(340, 36));
        body.add(pwField, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 0, 0);
        JLabel errLbl = UIFactory.label(" ", AppColors.FONT_SMALL, AppColors.EXPENSE_FG);
        body.add(errLbl, gbc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnRow.setBackground(AppColors.BG_SURFACE);
        btnRow.setBorder(new EmptyBorder(0, 28, 16, 28));

        JButton cancelBtn  = UIFactory.secondaryButton("Cancel");
        JButton confirmBtn = UIFactory.dangerButton("Delete Account");

        cancelBtn.addActionListener(e -> dialog.dispose());
        confirmBtn.addActionListener(e -> {
            String pw = new String(pwField.getPassword());
            User user = AppState.getCurrentUser();
            if (!PasswordUtil.verify(pw, user.getPasswordHash())) {
                errLbl.setText("Incorrect password.");
                return;
            }
            // Delete all data then the user record
            transactionDAO.deleteAll();
            categoryDAO.deleteAll();
            userDAO.deleteUser(user.getId());
            AppState.clearSession();
            dialog.dispose();
            JOptionPane.showMessageDialog(null,
                "Your account has been deleted. The application will now close.",
                "Account Deleted", JOptionPane.INFORMATION_MESSAGE);
            System.exit(0);
        });

        btnRow.add(cancelBtn);
        btnRow.add(Box.createHorizontalStrut(8));
        btnRow.add(confirmBtn);

        dialog.add(body, BorderLayout.CENTER);
        dialog.add(btnRow, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // ── Utility: card wrapper with title ─────────────────────────
    private JPanel createSectionCard(String title, String subtitle) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(AppColors.BG_SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
            new EmptyBorder(20, 22, 20, 22)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        card.setAlignmentX(LEFT_ALIGNMENT);

        JLabel titleLbl = UIFactory.sectionTitle(title);
        JLabel subLbl   = UIFactory.mutedLabel(subtitle);
        titleLbl.setAlignmentX(LEFT_ALIGNMENT);
        subLbl.setAlignmentX(LEFT_ALIGNMENT);

        card.add(titleLbl);
        card.add(Box.createVerticalStrut(2));
        card.add(subLbl);
        card.add(Box.createVerticalStrut(16));
        card.add(UIFactory.separator());
        card.add(Box.createVerticalStrut(16));

        return card;
    }
}
