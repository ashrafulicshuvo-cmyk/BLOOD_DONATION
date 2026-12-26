package com.blood.ui;

import java.awt.*;
import javax.swing.*;

/** Panel that follows the viewport width and scrolls vertically. */
class Page extends JPanel implements Scrollable {
    Page(LayoutManager layout) { super(layout); }
    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 24; }
    @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return r.height - 24; }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() {
        return getParent() != null && getParent().getHeight() > getPreferredSize().height;
    }
}
