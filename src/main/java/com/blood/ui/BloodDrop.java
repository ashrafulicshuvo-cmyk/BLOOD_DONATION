package com.blood.ui;

import java.awt.*;
import java.awt.geom.Path2D;
import javax.swing.Icon;

/** Vector blood-drop mark, sharp at any display scale. */
public class BloodDrop implements Icon {
    private final int size;
    private final Color color;

    public BloodDrop(int size, Color color) {
        this.size = size;
        this.color = color;
    }

    @Override public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(x, y);
        g2.scale(size / 32.0, size / 32.0);
        Path2D p = new Path2D.Double();
        p.moveTo(16, 1);
        p.curveTo(19, 8, 27, 14, 27, 21);
        p.curveTo(27, 27, 22, 31, 16, 31);
        p.curveTo(10, 31, 5, 27, 5, 21);
        p.curveTo(5, 14, 13, 8, 16, 1);
        g2.setColor(color);
        g2.fill(p);
        g2.dispose();
    }

    @Override public int getIconWidth() { return size; }
    @Override public int getIconHeight() { return size; }
}
