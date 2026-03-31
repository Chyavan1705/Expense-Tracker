package com.expensetracker.ui.dashboard;

import com.expensetracker.constants.AppColors;
import com.expensetracker.model.User;
import com.expensetracker.ui.account.AccountPanel;
import com.expensetracker.ui.reports.ReportsPanel;
import com.expensetracker.ui.transaction.AddTransactionPanel;
import com.expensetracker.ui.transaction.ManageTransactionsPanel;
import com.expensetracker.util.AppState;

import javax.swing.*;
import java.awt.*;

public class MainDashboardFrame extends JFrame {

    private CardLayout cardLayout;
    private JPanel contentPanel;

    private SidebarPanel sidebar;
    private DashboardHomePanel dashboardHome;
    private AddTransactionPanel addTransactionPanel;
    private ManageTransactionsPanel manageTransactionsPanel;
    private ReportsPanel reportsPanel;
    private AccountPanel accountPanel;

    private static final String CARD_DASHBOARD = "dashboard";
    private static final String CARD_ADD       = "add";
    private static final String CARD_MANAGE    = "manage";
    private static final String CARD_REPORTS   = "reports";
    private static final String CARD_ACCOUNT   = "account";

    public MainDashboardFrame(User user) {
        AppState.setCurrentUser(user);
        setTitle("ExpenseTracker — " + user.getFullName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1024, 680));
        setPreferredSize(new Dimension(1200, 740));
        setBackground(AppColors.BG_PAGE);
        buildUI();
        pack();
        setLocationRelativeTo(null);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(AppColors.BG_PAGE);

        // ── Sidebar ─────────────────────────
        sidebar = new SidebarPanel();
        sidebar.setOnNavigate(this::navigateTo);

        // ── Content Cards ─────────────────────────
        cardLayout   = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(AppColors.BG_PAGE);

        dashboardHome          = new DashboardHomePanel();
        addTransactionPanel    = new AddTransactionPanel();
        manageTransactionsPanel = new ManageTransactionsPanel();
        reportsPanel           = new ReportsPanel();
        accountPanel           = new AccountPanel();

        // Wire up navigation on the dashboard
        dashboardHome.setOnNavigate(this::navigateTo);

        // After a transaction is added, refresh the dashboard
        addTransactionPanel.setOnTransactionAdded(() -> {
            dashboardHome.refresh();
            manageTransactionsPanel.refresh();
        });

        contentPanel.add(dashboardHome,          CARD_DASHBOARD);
        contentPanel.add(addTransactionPanel,    CARD_ADD);
        contentPanel.add(manageTransactionsPanel, CARD_MANAGE);
        contentPanel.add(reportsPanel,           CARD_REPORTS);
        contentPanel.add(accountPanel,           CARD_ACCOUNT);

        root.add(sidebar,      BorderLayout.WEST);
        root.add(contentPanel, BorderLayout.CENTER);

        setContentPane(root);
        cardLayout.show(contentPanel, CARD_DASHBOARD);
    }

    private void navigateTo(String screenName) {
        String card;
        switch (screenName) {
            case SidebarPanel.NAV_ADD     -> { card = CARD_ADD;       addTransactionPanel.setDefaultType("expense"); }
            case SidebarPanel.NAV_MANAGE  -> { card = CARD_MANAGE;    manageTransactionsPanel.refresh(); }
            case SidebarPanel.NAV_REPORTS -> { card = CARD_REPORTS;   reportsPanel.refresh(); }
            case SidebarPanel.NAV_ACCOUNT -> card = CARD_ACCOUNT;
            default                       -> { card = CARD_DASHBOARD; dashboardHome.refresh(); }
        }
        sidebar.setActive(screenName);
        cardLayout.show(contentPanel, card);
    }
}
