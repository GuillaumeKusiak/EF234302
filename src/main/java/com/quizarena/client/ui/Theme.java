package com.quizarena.client.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.ListModel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;

public final class Theme {

    public static final Color BACKGROUND = new Color(0x1E1B2E);
    public static final Color SURFACE = new Color(0x2B2740);
    public static final Color TEXT = new Color(0xF2F0FA);
    public static final Color MUTED = new Color(0xA9A3C4);
    public static final Color ACCENT = new Color(0x7C5CFF);
    public static final Color SUCCESS = new Color(0x2EBD6B);
    public static final Color DANGER = new Color(0xE5484D);
    public static final Color[] ANSWER_COLORS = {
            new Color(0xE5484D), new Color(0x3E7BFA), new Color(0xE8A317), new Color(0x2EBD6B)
    };

    public static final Font TITLE = new Font(Font.SANS_SERIF, Font.BOLD, 34);
    public static final Font HEADING = new Font(Font.SANS_SERIF, Font.BOLD, 20);
    public static final Font BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 15);
    public static final Font BUTTON = new Font(Font.SANS_SERIF, Font.BOLD, 16);

    private Theme() {
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    public static JButton button(String text, Color background) {
        JButton button = new JButton(text);
        button.setFont(BUTTON);
        button.setForeground(Color.WHITE);
        button.setBackground(background);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(padding(12, 20));
        return button;
    }

    public static <T> JScrollPane list(ListModel<T> model) {
        JList<T> list = new JList<>(model);
        list.setFont(BODY);
        list.setBackground(SURFACE);
        list.setForeground(TEXT);
        list.setFocusable(false);
        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createLineBorder(SURFACE.brighter()));
        return scroll;
    }

    public static void panel(JComponent component) {
        component.setBackground(BACKGROUND);
        component.setBorder(padding(24, 32));
    }

    public static Border padding(int vertical, int horizontal) {
        return BorderFactory.createEmptyBorder(vertical, horizontal, vertical, horizontal);
    }
}
