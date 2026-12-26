package com.blood.ui;

import java.awt.FlowLayout;
import java.util.*;
import javax.swing.*;

public class RadioGroup<E extends Enum<E>> extends JPanel {
    private final Map<E, JRadioButton> buttons = new LinkedHashMap<>();

    public RadioGroup(Class<E> type) {
        super(new FlowLayout(FlowLayout.LEFT, 0, 4));
        setOpaque(false);
        ButtonGroup group = new ButtonGroup();
        for (E value : type.getEnumConstants()) {
            String label = value.name().charAt(0) + value.name().substring(1).toLowerCase(Locale.ROOT);
            JRadioButton b = new JRadioButton(label, buttons.isEmpty());
            b.setOpaque(false);
            b.setForeground(Theme.CHARCOAL);
            b.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 24));
            buttons.put(value, b); group.add(b); add(b);
        }
    }

    public E get() {
        return buttons.entrySet().stream().filter(x -> x.getValue().isSelected()).findFirst().get().getKey();
    }

    public void set(E value) { buttons.get(value).setSelected(true); }
}
