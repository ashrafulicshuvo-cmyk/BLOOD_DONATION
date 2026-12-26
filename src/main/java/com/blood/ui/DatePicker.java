package com.blood.ui;

import com.blood.model.Date;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.time.*;
import java.time.format.TextStyle;
import java.util.Locale;
import javax.swing.*;

/** Button that opens a calendar dialog with direct month and year selection. */
public class DatePicker extends JButton {
    private LocalDate value = LocalDate.now();

    public DatePicker() {
        Theme.style(this, false);
        setFont(Theme.BODY);
        setHorizontalAlignment(LEFT);
        setText(Date.of(value).toString());
        setToolTipText("Choose a date (day-month-year)");
        addActionListener(e -> open());
    }

    public void setDate(Date d) { value = d.toLocalDate(); setText(d.toString()); }

    public Date getDate() { return Date.of(value); }

    private void open() {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Choose date",
                Dialog.ModalityType.APPLICATION_MODAL);
        JComboBox<String> month = new JComboBox<>();
        for (Month m : Month.values()) month.addItem(m.getDisplayName(TextStyle.FULL, Locale.ENGLISH));
        JComboBox<Integer> year = new JComboBox<>();
        for (int y = Math.max(LocalDate.now().getYear(), value.getYear()); y >= Math.min(1900, value.getYear()); y--)
            year.addItem(y);
        month.setName("month");
        year.setName("year");
        month.setSelectedIndex(value.getMonthValue() - 1);
        year.setSelectedItem(value.getYear());

        JPanel head = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        head.add(month);
        head.add(year);
        JPanel grid = new JPanel(new GridLayout(7, 7, 2, 2));
        Runnable draw = () -> {
            YearMonth shown = YearMonth.of((Integer) year.getSelectedItem(), month.getSelectedIndex() + 1);
            grid.removeAll();
            for (String d : new String[]{"Mo", "Tu", "We", "Th", "Fr", "Sa", "Su"}) {
                JLabel l = Theme.label(d, Theme.HELPER, Theme.SECONDARY);
                l.setHorizontalAlignment(SwingConstants.CENTER);
                grid.add(l);
            }
            int cells = 7;
            for (int i = 1; i < shown.atDay(1).getDayOfWeek().getValue(); i++, cells++) grid.add(new JLabel());
            for (int i = 1; i <= shown.lengthOfMonth(); i++, cells++) {
                LocalDate day = shown.atDay(i);
                JButton b = day.equals(value) ? Theme.primary(String.valueOf(i)) : Theme.secondary(String.valueOf(i));
                b.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
                b.addActionListener(e -> { setDate(Date.of(day)); dialog.dispose(); });
                grid.add(b);
            }
            for (; cells < 49; cells++) grid.add(new JLabel());
            grid.revalidate();
            grid.repaint();
        };
        month.addActionListener(e -> draw.run());
        year.addActionListener(e -> draw.run());
        draw.run();

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        content.add(head, BorderLayout.NORTH);
        content.add(grid);
        grid.setPreferredSize(new Dimension(300, 240));
        dialog.setContentPane(content);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.setResizable(false);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
}
