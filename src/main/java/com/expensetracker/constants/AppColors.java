package com.expensetracker.constants;

import java.awt.Color;
import java.awt.Font;

public final class AppColors {

    // ── Background ─────────────────────────
    public static final Color BG_PAGE        = new Color(0xF8F7F4);
    public static final Color BG_SURFACE     = new Color(0xFFFFFF);
    public static final Color BG_SIDEBAR     = new Color(0x1A1A2E);
    public static final Color BG_SIDEBAR_HOVER   = new Color(0x16213E);
    public static final Color BG_SIDEBAR_ACTIVE  = new Color(0x4361EE);

    // ── Accent ─────────────────────────
    public static final Color ACCENT         = new Color(0x4361EE);
    public static final Color ACCENT_HOVER   = new Color(0x3451D1);
    public static final Color ACCENT_LIGHT   = new Color(0xEEF1FD);

    // ── Text ─────────────────────────
    public static final Color TEXT_PRIMARY   = new Color(0x1C1C2E);
    public static final Color TEXT_SECONDARY = new Color(0x6B6B80);
    public static final Color TEXT_MUTED     = new Color(0x9B9BAA);
    public static final Color TEXT_SIDEBAR   = new Color(0xB8C1D4);
    public static final Color TEXT_WHITE     = new Color(0xFFFFFF);

    // ── Borders ─────────────────────────
    public static final Color BORDER         = new Color(0xE8E7F0);
    public static final Color BORDER_STRONG  = new Color(0xD0CFE0);

    // ── Status ─────────────────────────
    public static final Color INCOME_FG      = new Color(0x0D9E75);
    public static final Color INCOME_BG      = new Color(0xE8F8F2);
    public static final Color EXPENSE_FG     = new Color(0xE24B4A);
    public static final Color EXPENSE_BG     = new Color(0xFCEBEB);
    public static final Color WARNING_FG     = new Color(0xBA7517);
    public static final Color WARNING_BG     = new Color(0xFAEEDA);

    // ── Fonts ─────────────────────────
    public static final Font FONT_H1         = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_H2         = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_H3         = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY       = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL      = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_LABEL      = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BOLD       = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_NAV        = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BRAND      = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_STAT       = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font FONT_MONO       = new Font("Consolas", Font.PLAIN, 12);

    private AppColors() {}
}
