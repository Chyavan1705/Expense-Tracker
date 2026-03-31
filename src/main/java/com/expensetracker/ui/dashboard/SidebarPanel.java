package com.expensetracker.ui.dashboard;

import com.expensetracker.constants.AppColors;
import com.expensetracker.util.AppState;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class SidebarPanel extends JPanel {

    public static final String NAV_DASHBOARD   = "Dashboard";
    public static final String NAV_ADD         = "Add Transaction";
    public static final String NAV_MANAGE      = "Manage Transactions";
    public static final String NAV_REPORTS     = "Reports";
    public static final String NAV_ACCOUNT     = "Account";

    private static final String[][] NAV_ITEMS = {
        {NAV_DASHBOARD, "Dashboard"},
        {NAV_ADD,       "Add Transaction"},
        {NAV_MANAGE,    "Manage Transactions"},
        {NAV_REPORTS,   "Reports"},
        {NAV_ACCOUNT,   "Account"},
    };

    private final List<NavItemPanel> navItems = new ArrayList<>();
    private Consumer<String> onNavigate;
    private String activeItem = NAV_DASHBOARD;

    public SidebarPanel() {
        setBackground(AppColors.BG_SIDEBAR);
        setPreferredSize(new Dimension(220, 0));
        setLayout(new BorderLayout());
        buildUI();
    }

    public void setOnNavigate(Consumer<String> callback) {
        this.onNavigate = callback;
    }

    public void setActive(String itemName) {
        this.activeItem = itemName;
        for (NavItemPanel item : navItems) {
            item.setActive(item.getName().equals(itemName));
        }
    }

    private void buildUI() {
        // ── Brand ─────────────────────────
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 14));
        brandPanel.setBackground(AppColors.BG_SIDEBAR);
        brandPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0x2E2E4A)));

        JPanel iconBox = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AppColors.ACCENT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
                FontMetrics fm = g2.getFontMetrics();
                String sym = "₹";
                g2.drawString(sym, (getWidth() - fm.stringWidth(sym)) / 2, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        iconBox.setPreferredSize(new Dimension(32, 32));
        iconBox.setOpaque(false);

        JPanel namePanel = new JPanel();
        namePanel.setLayout(new BoxLayout(namePanel, BoxLayout.Y_AXIS));
        namePanel.setBackground(AppColors.BG_SIDEBAR);

        JLabel appName = new JLabel("ExpenseTracker");
        appName.setFont(AppColors.FONT_BRAND);
        appName.setForeground(Color.WHITE);

        JLabel appSub = new JLabel("Personal Finance");
        appSub.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        appSub.setForeground(new Color(0x5A6080));

        namePanel.add(appName);
        namePanel.add(appSub);

        brandPanel.add(iconBox);
        brandPanel.add(namePanel);

        // ── Nav ─────────────────────────
        JPanel navPanel = new JPanel();
        navPanel.setBackground(AppColors.BG_SIDEBAR);
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel navLabel = new JLabel("NAVIGATION");
        navLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        navLabel.setForeground(new Color(0x3A3A5C));
        navLabel.setBorder(new EmptyBorder(8, 6, 8, 0));
        navLabel.setAlignmentX(LEFT_ALIGNMENT);
        navPanel.add(navLabel);

        for (String[] item : NAV_ITEMS) {
            NavItemPanel navItem = new NavItemPanel(item[0], item[1]);
            navItem.setActive(item[0].equals(activeItem));
            navItem.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    setActive(item[0]);
                    if (onNavigate != null) onNavigate.accept(item[0]);
                }
            });
            navItems.add(navItem);
            navPanel.add(navItem);
            navPanel.add(Box.createVerticalStrut(2));
        }

        // ── User Footer ─────────────────────────
        JPanel userPanel = buildUserFooter();

        add(brandPanel, BorderLayout.NORTH);
        add(navPanel, BorderLayout.CENTER);
        add(userPanel, BorderLayout.SOUTH);
    }

    private JPanel buildUserFooter() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        panel.setBackground(AppColors.BG_SIDEBAR);
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0x2E2E4A)));

        // Avatar circle
        JPanel avatar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AppColors.ACCENT);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                String initials = AppState.isLoggedIn() ? AppState.getCurrentUser().getInitials() : "?";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(initials, (getWidth() - fm.stringWidth(initials)) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        avatar.setPreferredSize(new Dimension(32, 32));
        avatar.setOpaque(false);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBackground(AppColors.BG_SIDEBAR);

        String fullName = AppState.isLoggedIn() ? AppState.getCurrentUser().getFullName() : "User";
        String username = AppState.isLoggedIn() ? "@" + AppState.getCurrentUser().getUsername() : "";

        JLabel nameLabel = new JLabel(fullName);
        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        nameLabel.setForeground(Color.WHITE);

        JLabel usernameLabel = new JLabel(username);
        usernameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        usernameLabel.setForeground(new Color(0x5A6080));

        info.add(nameLabel);
        info.add(usernameLabel);

        panel.add(avatar);
        panel.add(info);
        return panel;
    }

    // ── Inner Nav Item ─────────────────────────
    private static class NavItemPanel extends JPanel {

        private final String itemName;
        private boolean active;
        private final JLabel nameLabel;

        NavItemPanel(String name, String ignored) {
            this.itemName = name;
            setLayout(new BorderLayout());
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            setAlignmentX(LEFT_ALIGNMENT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            nameLabel = new JLabel(name);
            nameLabel.setFont(AppColors.FONT_NAV);
            nameLabel.setBorder(new EmptyBorder(9, 12, 9, 12));
            add(nameLabel, BorderLayout.CENTER);

            refresh();

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (!active) setBackground(new Color(0x22224A));
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    if (!active) setBackground(AppColors.BG_SIDEBAR);
                }
            });
        }

        @Override
        public String getName() { return itemName; }

        public void setActive(boolean active) {
            this.active = active;
            refresh();
        }

        private void refresh() {
            setBackground(active ? AppColors.BG_SIDEBAR_ACTIVE : AppColors.BG_SIDEBAR);
            nameLabel.setForeground(active ? Color.WHITE : AppColors.TEXT_SIDEBAR);
            repaint();
        }
    }
}
