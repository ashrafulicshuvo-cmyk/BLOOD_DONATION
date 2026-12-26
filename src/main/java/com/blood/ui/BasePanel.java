package com.blood.ui;

import com.blood.model.BloodGroup;
import java.awt.*;
import java.awt.event.MouseWheelEvent;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/** Scrollable record page: title, vertical form, actions, then the records table. */
public abstract class BasePanel extends JPanel {
    /** A button action. Returns the success message, or null if the user cancelled. */
    protected interface Action { String run(); }

    /** Validation failure tied to the field that caused it. */
    protected static class FieldError extends IllegalArgumentException {
        private static final long serialVersionUID = 1L;
        private final transient JComponent field;
        FieldError(JComponent field, String message) { super(message); this.field = field; }
    }

    protected final DefaultTableModel model;
    protected final JTable table;
    private final JPanel form = new JPanel(new GridBagLayout());
    private final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    private final JLabel status = Theme.label(" ", Theme.BODY, Theme.SECONDARY);
    private int formRow;

    protected BasePanel(String title, String hint, String recordsTitle, String emptyText, String... columns) {
        super(new BorderLayout());
        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = createTable(emptyText);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mousePressed(java.awt.event.MouseEvent e) { showStatus(" ", Theme.SECONDARY); }
        });

        Page page = new Page(new GridBagLayout());
        page.setBorder(BorderFactory.createEmptyBorder(24, 32, 32, 32));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        page.add(Theme.label(title, Theme.TITLE, Theme.CHARCOAL), c);
        c.insets = new Insets(2, 0, 16, 0);
        page.add(Theme.label(hint, Theme.HELPER, Theme.SECONDARY), c);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(20, 24, 16, 24)));
        form.setOpaque(false);
        buttons.setOpaque(false);
        buttons.setBorder(BorderFactory.createEmptyBorder(0, -8, 0, 0));
        GridBagConstraints k = new GridBagConstraints();
        k.gridx = 0;
        k.weightx = 1;
        k.anchor = GridBagConstraints.WEST;
        card.add(form, k);
        k.insets = new Insets(8, 0, 8, 0);
        card.add(buttons, k);
        k.insets = new Insets(0, 0, 0, 0);
        k.fill = GridBagConstraints.HORIZONTAL;
        status.setName("status");
        card.add(status, k);

        c.insets = new Insets(0, 0, 24, 0);
        page.add(card, c);
        c.insets = new Insets(0, 0, 8, 0);
        page.add(Theme.label(recordsTitle, Theme.SECTION, Theme.CHARCOAL), c);

        JScrollPane records = new JScrollPane(table) {
            // Hand the wheel to the page once the table cannot scroll any further.
            @Override protected void processMouseWheelEvent(MouseWheelEvent e) {
                BoundedRangeModel m = getVerticalScrollBar().getModel();
                boolean stuck = e.getWheelRotation() < 0 ? m.getValue() <= m.getMinimum()
                        : m.getValue() + m.getExtent() >= m.getMaximum();
                if (stuck) getParent().dispatchEvent(SwingUtilities.convertMouseEvent(this, e, getParent()));
                else super.processMouseWheelEvent(e);
            }
        };
        records.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        records.getViewport().setBackground(Theme.WHITE);
        records.setPreferredSize(new Dimension(400, 300));
        records.setMinimumSize(new Dimension(400, 300));
        c.insets = new Insets(0, 0, 0, 0);
        page.add(records, c);
        c.weighty = 1;
        page.add(Box.createGlue(), c);

        JScrollPane scroll = new JScrollPane(page);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        add(scroll);
    }

    private JTable createTable(String emptyText) {
        JTable t = new JTable(model) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getRowCount() == 0) {
                    g.setFont(Theme.BODY);
                    g.setColor(Theme.SECONDARY);
                    g.drawString(emptyText, 16, 32);
                }
            }
        };
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setRowHeight(34);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setBackground(Theme.WHITE);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(table, value, selected, false, row, col);
                setBackground(selected ? Theme.BLUSH : row % 2 == 0 ? Theme.WHITE : Theme.WARM_WHITE);
                setForeground(Theme.CHARCOAL);
                setFont(selected ? Theme.BOLD : Theme.BODY);
                setToolTipText(value == null ? null : value.toString());
                // A crimson edge marks the selected row without relying on the pale fill alone.
                setBorder(selected && col == 0 ? BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 4, 0, 0, Theme.CRIMSON),
                        BorderFactory.createEmptyBorder(0, 6, 0, 8))
                        : BorderFactory.createEmptyBorder(0, 10, 0, 8));
                return this;
            }
        });
        JTableHeader header = t.getTableHeader();
        header.setReorderingAllowed(false); // selected row index maps directly to the record list
        DefaultTableCellRenderer head = new DefaultTableCellRenderer();
        head.setBackground(Theme.BURGUNDY);
        head.setForeground(Theme.WHITE);
        head.setFont(Theme.BOLD);
        head.setBorder(BorderFactory.createEmptyBorder(9, 10, 9, 8));
        header.setDefaultRenderer((tb, v, s, f, r, col) -> {
            head.getTableCellRendererComponent(tb, v, false, false, r, col);
            head.setFont(Theme.BOLD);
            head.setBorder(BorderFactory.createEmptyBorder(9, 10, 9, 8));
            return head;
        });
        return t;
    }

    protected void field(String label, JComponent component) {
        JLabel l = Theme.label(label, Theme.BOLD, Theme.CHARCOAL);
        l.setLabelFor(component);
        component.setName(label);
        if (component instanceof JTextField) Theme.styleInput((JTextField) component);
        else if (component instanceof JComboBox) Theme.styleCombo((JComboBox<?>) component);
        else component.setPreferredSize(new Dimension(Theme.FIELD_WIDTH, Theme.FIELD_HEIGHT));
        addToForm(l, 0, 4);
        addToForm(component, 0, 12);
    }

    /** Helper text under the last field. */
    protected void help(String text) {
        GridBagLayout layout = (GridBagLayout) form.getLayout();
        Component last = form.getComponent(form.getComponentCount() - 1);
        GridBagConstraints c = layout.getConstraints(last);
        c.insets = new Insets(0, 0, 2, 0);
        layout.setConstraints(last, c);
        addToForm(Theme.label(text, Theme.HELPER, Theme.SECONDARY), 0, 12);
    }

    private void addToForm(JComponent component, int top, int bottom) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = formRow++;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(top, 0, bottom, 0);
        form.add(component, c);
    }

    protected void button(String text, boolean primary, Action action) {
        JButton b = primary ? Theme.primary(text) : Theme.secondary(text);
        b.setName(text);
        b.addActionListener(e -> {
            try {
                String message = action.run();
                if (message == null) return;
                refresh();
                clearForm();
                showStatus(message, Theme.SUCCESS);
            } catch (FieldError ex) {
                showStatus(ex.getMessage(), Theme.CRIMSON);
                ex.field.requestFocusInWindow();
            } catch (RuntimeException ex) {
                showStatus(ex.getMessage(), Theme.CRIMSON);
            }
        });
        buttons.add(b);
    }

    protected void clearButton() {
        JButton b = Theme.secondary("Clear form");
        b.addActionListener(e -> { table.clearSelection(); clearForm(); showStatus(" ", Theme.SECONDARY); });
        buttons.add(b);
    }

    private void showStatus(String message, Color color) {
        status.setForeground(color);
        status.setText(message);
        SwingUtilities.invokeLater(() -> status.scrollRectToVisible(new Rectangle(status.getSize())));
    }

    protected boolean confirm(String question) {
        return JOptionPane.showConfirmDialog(this, question, "Confirm delete", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    protected int selected() {
        int row = table.getSelectedRow();
        if (row < 0) throw new IllegalStateException("Select a row in the table first.");
        return row;
    }

    protected static String text(JTextField f) {
        String s = f.getText().trim();
        if (s.isEmpty()) throw new FieldError(f, "Enter a value for " + f.getName() + ".");
        return s;
    }

    protected static String phone(JTextField f) {
        String s = text(f);
        int digits = s.replaceAll("\\D", "").length();
        if (!s.matches("\\+?[0-9 ()-]+") || digits < 7 || digits > 15)
            throw new FieldError(f, "Enter a phone number with 7 to 15 digits.");
        return s;
    }

    /** Drop-down that shows a prompt until something is chosen. */
    protected static DefaultListCellRenderer placeholder(String text) {
        return new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value == null ? text : value, index, selected, focus);
                setBackground(selected ? Theme.BLUSH : Theme.WHITE);
                setForeground(Theme.CHARCOAL);
                setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
                return this;
            }
        };
    }

    protected static BloodGroup chosen(JComboBox<BloodGroup> box) {
        BloodGroup g = (BloodGroup) box.getSelectedItem();
        if (g == null) throw new FieldError(box, "Select a blood group.");
        return g;
    }

    /** Called when the page is navigated to. */
    public void onShow() { }

    protected abstract void clearForm();

    public abstract void refresh();
}
