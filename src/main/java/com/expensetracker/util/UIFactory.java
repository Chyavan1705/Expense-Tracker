package com.expensetracker.util;

import com.expensetracker.constants.AppColors;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class UIFactory {

    // ── Labels ─────────────────────────
    public static JLabel label(String text, Font font, Color color) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(font);
        lbl.setForeground(color);
        return lbl;
    }

    public static JLabel pageTitle(String text) {
        return label(text, AppColors.FONT_H2, AppColors.TEXT_PRIMARY);
    }

    public static JLabel sectionTitle(String text) {
        return label(text, AppColors.FONT_H3, AppColors.TEXT_PRIMARY);
    }

    public static JLabel bodyLabel(String text) {
        return label(text, AppColors.FONT_BODY, AppColors.TEXT_PRIMARY);
    }

    public static JLabel mutedLabel(String text) {
        return label(text, AppColors.FONT_SMALL, AppColors.TEXT_MUTED);
    }

    public static JLabel fieldLabel(String text) {
        return label(text, AppColors.FONT_LABEL, AppColors.TEXT_SECONDARY);
    }

    // ── Text Fields ─────────────────────────
    public static JTextField textField(int columns) {
        JTextField field = new JTextField(columns);
        styleField(field);
        return field;
    }

    public static JPasswordField passwordField(int columns) {
        JPasswordField field = new JPasswordField(columns);
        styleField(field);
        return field;
    }

    private static void styleField(JComponent field) {
        field.setFont(AppColors.FONT_BODY);
        field.setForeground(AppColors.TEXT_PRIMARY);
        field.setBackground(AppColors.BG_SURFACE);
        field.setBorder(new CompoundBorder(
            new LineBorder(AppColors.BORDER, 1, true),
            new EmptyBorder(8, 10, 8, 10)
        ));
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 36));

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(new CompoundBorder(
                    new LineBorder(AppColors.ACCENT, 1, true),
                    new EmptyBorder(8, 10, 8, 10)
                ));
            }
            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(new CompoundBorder(
                    new LineBorder(AppColors.BORDER, 1, true),
                    new EmptyBorder(8, 10, 8, 10)
                ));
            }
        });
    }

    // ── Buttons ─────────────────────────
    public static JButton primaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(AppColors.FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(AppColors.ACCENT);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9, 18, 9, 18));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { btn.setBackground(AppColors.ACCENT_HOVER); }
            @Override
            public void mouseExited(MouseEvent e) { btn.setBackground(AppColors.ACCENT); }
        });
        return btn;
    }

    public static JButton secondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(AppColors.FONT_BODY);
        btn.setForeground(AppColors.TEXT_SECONDARY);
        btn.setBackground(AppColors.BG_SURFACE);
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new CompoundBorder(
            new LineBorder(AppColors.BORDER_STRONG, 1, true),
            new EmptyBorder(8, 16, 8, 16)
        ));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setForeground(AppColors.ACCENT);
                btn.setBorder(new CompoundBorder(
                    new LineBorder(AppColors.ACCENT, 1, true),
                    new EmptyBorder(8, 16, 8, 16)
                ));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setForeground(AppColors.TEXT_SECONDARY);
                btn.setBorder(new CompoundBorder(
                    new LineBorder(AppColors.BORDER_STRONG, 1, true),
                    new EmptyBorder(8, 16, 8, 16)
                ));
            }
        });
        return btn;
    }

    public static JButton dangerButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(AppColors.FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(AppColors.EXPENSE_FG);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9, 18, 9, 18));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { btn.setBackground(new Color(0xC03A39)); }
            @Override
            public void mouseExited(MouseEvent e) { btn.setBackground(AppColors.EXPENSE_FG); }
        });
        return btn;
    }

    // ── Combo Box ─────────────────────────
    public static <T> JComboBox<T> comboBox(T[] items) {
        JComboBox<T> combo = new JComboBox<>(items);
        combo.setFont(AppColors.FONT_BODY);
        combo.setBackground(AppColors.BG_SURFACE);
        combo.setForeground(AppColors.TEXT_PRIMARY);
        combo.setBorder(new CompoundBorder(
            new LineBorder(AppColors.BORDER, 1, true),
            new EmptyBorder(4, 6, 4, 6)
        ));
        combo.setPreferredSize(new Dimension(combo.getPreferredSize().width, 36));
        return combo;
    }

    // ── Panels ─────────────────────────
    public static JPanel card() {
        JPanel panel = new JPanel();
        panel.setBackground(AppColors.BG_SURFACE);
        panel.setBorder(new CompoundBorder(
            new LineBorder(AppColors.BORDER, 1, true),
            new EmptyBorder(16, 18, 16, 18)
        ));
        return panel;
    }

    public static JPanel surfacePanel() {
        JPanel panel = new JPanel();
        panel.setBackground(AppColors.BG_SURFACE);
        panel.setBorder(new CompoundBorder(
            new LineBorder(AppColors.BORDER, 1, true),
            new EmptyBorder(20, 22, 20, 22)
        ));
        return panel;
    }

    public static Border cardBorder() {
        return new CompoundBorder(
            new LineBorder(AppColors.BORDER, 1, true),
            new EmptyBorder(16, 18, 16, 18)
        );
    }

    public static Border fieldBorder() {
        return new CompoundBorder(
            new LineBorder(AppColors.BORDER, 1, true),
            new EmptyBorder(8, 10, 8, 10)
        );
    }

    // ── Separator ─────────────────────────
    public static JSeparator separator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(AppColors.BORDER);
        sep.setBackground(AppColors.BORDER);
        return sep;
    }

    // ── Type Badge ─────────────────────────
    public static JLabel typeBadge(String type) {
        boolean isIncome = "income".equalsIgnoreCase(type);
        JLabel badge = new JLabel(isIncome ? "Income" : "Expense");
        badge.setFont(AppColors.FONT_SMALL);
        badge.setForeground(isIncome ? AppColors.INCOME_FG : AppColors.EXPENSE_FG);
        badge.setBackground(isIncome ? AppColors.INCOME_BG : AppColors.EXPENSE_BG);
        badge.setOpaque(true);
        badge.setBorder(new EmptyBorder(2, 8, 2, 8));
        return badge;
    }

    // ── Show/Hide Password Toggle ─────────────────────────
    public static JCheckBox showPasswordCheckbox() {
        JCheckBox cb = new JCheckBox("Show password");
        cb.setFont(AppColors.FONT_SMALL);
        cb.setForeground(AppColors.TEXT_MUTED);
        cb.setBackground(AppColors.BG_SURFACE);
        cb.setFocusPainted(false);
        cb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return cb;
    }

    // ── Table ─────────────────────────
    public static JTable styledTable() {
        JTable table = new JTable();
        table.setFont(AppColors.FONT_BODY);
        table.setRowHeight(38);
        table.setGridColor(AppColors.BORDER);
        table.setSelectionBackground(AppColors.ACCENT_LIGHT);
        table.setSelectionForeground(AppColors.TEXT_PRIMARY);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setBackground(AppColors.BG_SURFACE);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(AppColors.FONT_SMALL);
        table.getTableHeader().setForeground(AppColors.TEXT_MUTED);
        table.getTableHeader().setBackground(new Color(0xF4F3F8));
        table.getTableHeader().setBorder(new LineBorder(AppColors.BORDER, 1));
        table.getTableHeader().setPreferredSize(new Dimension(0, 34));
        return table;
    }

    // ── Scroll Pane ─────────────────────────
    public static JScrollPane scrollPane(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(new LineBorder(AppColors.BORDER, 1));
        sp.getViewport().setBackground(AppColors.BG_SURFACE);
        sp.setBackground(AppColors.BG_SURFACE);
        return sp;
    }

    // ── Text Area ─────────────────────────
    public static JTextArea textArea(int rows, int cols) {
        JTextArea ta = new JTextArea(rows, cols);
        ta.setFont(AppColors.FONT_BODY);
        ta.setForeground(AppColors.TEXT_PRIMARY);
        ta.setBackground(AppColors.BG_SURFACE);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setBorder(new EmptyBorder(8, 10, 8, 10));
        return ta;
    }

    private UIFactory() {}
}
