package com.expensetracker;

import com.expensetracker.constants.AppColors;
import com.expensetracker.dao.DBConnection;
import com.expensetracker.dao.UserDAO;
import com.expensetracker.ui.auth.LoginPanel;
import com.expensetracker.ui.auth.RegisterPanel;
import com.expensetracker.ui.dashboard.MainDashboardFrame;

import javax.swing.*;
import java.awt.*;

public class App {

    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // ── Fine-tune global Swing defaults ─────────────────────────
        UIManager.put("Button.arc",            8);
        UIManager.put("Component.arc",         8);
        UIManager.put("ProgressBar.arc",       4);
        UIManager.put("TextComponent.arc",     6);
        UIManager.put("ScrollBar.thumbArc",    999);
        UIManager.put("ScrollBar.width",       8);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));

        // ── Init DB ─────────────────────────
        DBConnection.initSchema();

        // ── Launch on EDT ─────────────────────────
        SwingUtilities.invokeLater(App::start);

        Runtime.getRuntime().addShutdownHook(new Thread(DBConnection::close));
    }

    private static void start() {
        UserDAO userDAO = new UserDAO();

        // CardLayout auth window

        JFrame authFrame = new JFrame("ExpenseTracker");
        authFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        authFrame.setMinimumSize(new Dimension(520, 560));
        authFrame.setResizable(false);
        authFrame.getContentPane().setBackground(AppColors.BG_PAGE);

        CardLayout authCard = new CardLayout();
        JPanel authPanel    = new JPanel(authCard);
        authPanel.setBackground(AppColors.BG_PAGE);

        RegisterPanel registerPanel = new RegisterPanel();
        LoginPanel    loginPanel    = new LoginPanel();

        authPanel.add(registerPanel, "register");
        authPanel.add(loginPanel,    "login");

        // First launch → show register; else → show login
        if (userDAO.hasUser()) {
            authCard.show(authPanel, "login");
        } else {
            authCard.show(authPanel, "register");
        }

        // After registration → show login
        registerPanel.setOnRegistered(() -> {
            loginPanel.clearFields();
            authCard.show(authPanel, "login");
        });

        // After login → open dashboard
        loginPanel.setOnLoginSuccess(user -> {
            authFrame.dispose();
            MainDashboardFrame dashboard = new MainDashboardFrame(user);
            dashboard.setVisible(true);
        });

        authFrame.setContentPane(authPanel);
        authFrame.pack();
        authFrame.setLocationRelativeTo(null);
        authFrame.setVisible(true);
    }
}
