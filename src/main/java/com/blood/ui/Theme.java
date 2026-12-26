package com.blood.ui;

import java.awt.*;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;

/** Colours, type scale and shared component styling. */
public final class Theme {
    public static final Color CRIMSON = new Color(0xB42332), BURGUNDY = new Color(0x741C2B),
            BLUSH = new Color(0xF8E9EB), WARM_WHITE = new Color(0xFAF8F6), WHITE = Color.WHITE,
            CHARCOAL = new Color(0x252A34), SECONDARY = new Color(0x626A76), BORDER = new Color(0xE3DDE0),
            SUCCESS = new Color(0x1F6B45);

    private static final String FAMILY = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment()
            .getAvailableFontFamilyNames()).contains("Segoe UI") ? "Segoe UI" : Font.SANS_SERIF;

    public static final Font TITLE = new Font(FAMILY, Font.BOLD, 26), SECTION = new Font(FAMILY, Font.BOLD, 16),
            BODY = new Font(FAMILY, Font.PLAIN, 14), BOLD = new Font(FAMILY, Font.BOLD, 14),
            HELPER = new Font(FAMILY, Font.PLAIN, 12);

    public static final int FIELD_WIDTH = 360, FIELD_HEIGHT = 36;

    private Theme() { }

    /** Call once, before any component is created. */
    public static void install() {
        try {
            // The cross-platform look and feel honours custom colours on every OS.
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
            throw new IllegalStateException("Cannot set look and feel", e);
        }
        for (String key : new String[]{"Label", "Button", "TextField", "PasswordField", "ComboBox", "Table",
                "RadioButton", "CheckBox", "Menu", "MenuItem", "MenuBar", "OptionPane", "Spinner"}) {
            UIManager.put(key + ".font", new FontUIResource(BODY));
        }
        UIManager.put("OptionPane.messageFont", new FontUIResource(BODY));
        UIManager.put("OptionPane.buttonFont", new FontUIResource(BODY));
        for (String key : new String[]{"Panel.background", "OptionPane.background", "Viewport.background"}) {
            UIManager.put(key, new ColorUIResource(WARM_WHITE));
        }
        UIManager.put("ComboBox.background", new ColorUIResource(WHITE));
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(BLUSH));
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(CHARCOAL));
        UIManager.put("Label.foreground", new ColorUIResource(CHARCOAL));
        UIManager.put("MenuBar.background", new ColorUIResource(WHITE));
        UIManager.put("MenuBar.gradient", null);
        UIManager.put("MenuBar.border", BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        UIManager.put("Menu.background", new ColorUIResource(WHITE));
        UIManager.put("MenuItem.background", new ColorUIResource(WHITE));
        UIManager.put("Menu.selectionBackground", new ColorUIResource(BLUSH));
        UIManager.put("MenuItem.selectionBackground", new ColorUIResource(BLUSH));
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    private static Border fieldBorder(Color line, int width) {
        return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(line, width),
                BorderFactory.createEmptyBorder(6 - width, 11 - width, 6 - width, 11 - width));
    }

    /** White field with a crimson outline on focus, or while marked invalid. */
    public static void styleInput(JTextField f) {
        f.setBackground(WHITE);
        f.setForeground(CHARCOAL);
        f.setCaretColor(CHARCOAL);
        f.setSelectionColor(BLUSH);
        f.setSelectedTextColor(CHARCOAL);
        f.setBorder(fieldBorder(BORDER, 1));
        f.setPreferredSize(new Dimension(FIELD_WIDTH, FIELD_HEIGHT));
        f.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) { f.setBorder(fieldBorder(CRIMSON, 2)); }
            @Override public void focusLost(java.awt.event.FocusEvent e) { f.setBorder(fieldBorder(BORDER, 1)); }
        });
    }

    public static void styleCombo(JComboBox<?> c) {
        c.setUI(new BasicComboBoxUI());
        c.setBackground(WHITE);
        c.setForeground(CHARCOAL);
        c.setBorder(BorderFactory.createLineBorder(BORDER));
        c.setPreferredSize(new Dimension(FIELD_WIDTH, FIELD_HEIGHT));
    }

    public static JButton primary(String text) { return style(new JButton(text), true); }

    public static JButton secondary(String text) { return style(new JButton(text), false); }

    public static JButton style(JButton b, boolean primary) {
        flat(b, primary ? CRIMSON : WHITE, primary ? BURGUNDY : BLUSH, primary ? WHITE : CHARCOAL);
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(primary ? CRIMSON : BORDER),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        return b;
    }

    /** Solid button without look-and-feel gradients, with hover and keyboard focus feedback. */
    static void flat(AbstractButton b, Color base, Color hover, Color text) {
        b.setUI(new BasicButtonUI() {
            @Override public void paint(Graphics g, JComponent c) {
                g.setColor(b.getModel().isRollover() || b.getModel().isPressed() ? hover : b.getBackground());
                g.fillRect(0, 0, c.getWidth(), c.getHeight());
                super.paint(g, c);
                if (b.isFocusOwner()) {
                    g.setColor(b.getForeground());
                    g.drawRect(3, 3, c.getWidth() - 7, c.getHeight() - 7);
                }
            }
        });
        b.setOpaque(true);
        b.setRolloverEnabled(true);
        b.setBackground(base);
        b.setForeground(text);
        b.setFont(BOLD);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
}
