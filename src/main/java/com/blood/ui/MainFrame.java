package com.blood.ui;

import com.blood.service.AuthService;
import com.blood.service.BloodService;
import java.awt.*;
import javax.swing.*;

public class MainFrame extends JFrame {
    public MainFrame(BloodService service, AuthService auth, Runnable onLogout) {
        super("Blood Donation Management");
        CardLayout cards = new CardLayout();
        JPanel content = new JPanel(cards);
        BasePanel[] panels = {new DonorPanel(service), new PatientPanel(service), new DonationPanel(service)};
        String[] names = {"Donors", "Patients", "Donations"};

        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(Theme.BURGUNDY);
        side.setPreferredSize(new Dimension(210, 0));

        JLabel brand = Theme.label("<html>Blood Donation<br>Management</html>", Theme.SECTION, Theme.WHITE);
        brand.setIcon(new BloodDrop(32, Theme.WHITE));
        brand.setIconTextGap(10);
        brand.setBorder(BorderFactory.createEmptyBorder(20, 16, 24, 12));
        side.add(brand, BorderLayout.NORTH);

        JPanel nav = new JPanel(new GridLayout(0, 1, 0, 4));
        nav.setOpaque(false);
        JPanel navTop = new JPanel(new BorderLayout());
        navTop.setOpaque(false);
        navTop.add(nav, BorderLayout.NORTH);
        side.add(navTop);

        JMenu forms = new JMenu("Forms");
        forms.setMnemonic('F');
        JButton[] links = new JButton[names.length];
        java.util.function.IntConsumer show = index -> {
            panels[index].onShow();
            cards.show(content, names[index]);
            setTitle("Blood Donation - " + names[index]);
            for (int i = 0; i < links.length; i++) {
                boolean active = i == index;
                links[i].setBackground(active ? Theme.CRIMSON : Theme.BURGUNDY);
                links[i].setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 4, 0, 0, active ? Theme.WHITE : links[i].getBackground()),
                        BorderFactory.createEmptyBorder(11, 20, 11, 12)));
            }
        };
        for (int i = 0; i < panels.length; i++) {
            int index = i;
            content.add(panels[i], names[i]);
            links[i] = new JButton(names[i]);
            links[i].setName("nav" + names[i]);
            links[i].setHorizontalAlignment(SwingConstants.LEFT);
            Theme.flat(links[i], Theme.BURGUNDY, Theme.CRIMSON, Theme.WHITE);
            links[i].addActionListener(e -> show.accept(index));
            nav.add(links[i]);
            JMenuItem item = new JMenuItem(names[i]);
            item.setAccelerator(KeyStroke.getKeyStroke("control " + (i + 1)));
            item.addActionListener(e -> show.accept(index));
            forms.add(item);
        }

        Runnable logout = () -> { auth.logout(); onLogout.run(); dispose(); };
        JMenu account = new JMenu("Account");
        account.setMnemonic('A');
        JMenuItem out = new JMenuItem("Log out");
        out.addActionListener(e -> logout.run());
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> dispose());
        account.add(out);
        account.addSeparator();
        account.add(exit);

        JPanel user = new JPanel(new GridLayout(0, 1, 0, 6));
        user.setOpaque(false);
        user.setBorder(BorderFactory.createEmptyBorder(12, 16, 16, 16));
        user.add(Theme.label("Signed in as " + auth.getCurrentUser(), Theme.HELPER, Theme.BLUSH));
        JButton logoutButton = Theme.secondary("Log out");
        logoutButton.setName("logout");
        logoutButton.addActionListener(e -> logout.run());
        user.add(logoutButton);
        side.add(user, BorderLayout.SOUTH);

        JMenuBar bar = new JMenuBar();
        bar.add(forms);
        bar.add(account);
        setJMenuBar(bar);
        add(side, BorderLayout.WEST);
        add(content);
        show.accept(0);

        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1100, screen.width), Math.min(740, screen.height));
        setMinimumSize(new Dimension(Math.min(860, screen.width), Math.min(560, screen.height)));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }
}
