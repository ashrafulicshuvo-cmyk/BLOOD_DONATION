package com.blood.ui;

import com.blood.service.AuthService;
import java.awt.*;
import java.util.Arrays;
import javax.swing.*;

/** Log in and create account screens. */
public class AuthFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final AuthService auth;
    private final Runnable onLogin;
    private final Form login, register;

    public AuthFrame(AuthService auth, Runnable onLogin) {
        super("Blood Donation - Log in");
        this.auth = auth;
        this.onLogin = onLogin;
        login = new Form("Log in", "Use your staff account to open the records.", false);
        register = new Form("Create account", "Accounts are stored on this computer only.", true);
        content.add(login.view, "login");
        content.add(register.view, "register");

        JPanel brand = new JPanel(new GridBagLayout());
        brand.setBackground(Theme.BURGUNDY);
        brand.setPreferredSize(new Dimension(300, 0));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(0, 0, 16, 0);
        brand.add(new JLabel(new BloodDrop(72, Theme.WHITE)), c);
        brand.add(Theme.label("Blood Donation", Theme.TITLE, Theme.WHITE), c);
        brand.add(Theme.label("Donor, patient and donation records", Theme.BODY, Theme.BLUSH), c);

        add(brand, BorderLayout.WEST);
        add(content);
        show(auth.hasAccounts() ? login : register);
        setSize(880, 600);
        setMinimumSize(new Dimension(760, 520));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    private void show(Form form) {
        form.reset();
        cards.show(content, form.creating ? "register" : "login");
        setTitle("Blood Donation - " + (form.creating ? "Create account" : "Log in"));
        getRootPane().setDefaultButton(form.submit);
        SwingUtilities.invokeLater(form.user::requestFocusInWindow);
    }

    private class Form {
        final boolean creating;
        final JTextField user = new JTextField();
        final JPasswordField password = new JPasswordField(), confirm = new JPasswordField();
        final JLabel status = Theme.label(" ", Theme.HELPER, Theme.CRIMSON);
        final JButton submit;
        final JScrollPane view;

        Form(String title, String hint, boolean creating) {
            this.creating = creating;
            Page page = new Page(new GridBagLayout());
            JPanel column = new JPanel(new GridLayout(0, 1, 0, 6));
            column.add(Theme.label(title, Theme.TITLE, Theme.CHARCOAL));
            column.add(Theme.label(hint, Theme.HELPER, Theme.SECONDARY));
            add(column, "Username", user, creating ? "user-new" : "user");
            add(column, "Password", password, creating ? "password-new" : "password");
            if (creating) {
                column.add(Theme.label("At least 8 characters, with a letter and a number.", Theme.HELPER, Theme.SECONDARY));
                add(column, "Confirm password", confirm, "confirm");
            }
            status.setName(creating ? "status-new" : "status");
            column.add(status);
            submit = Theme.primary(title);
            submit.setName(creating ? "create" : "login");
            submit.addActionListener(e -> submit());
            column.add(submit);
            JButton other = Theme.secondary(creating ? "Back to log in" : "Create a new account");
            other.setName(creating ? "toLogin" : "toRegister");
            other.addActionListener(e -> show(creating ? login : register));
            column.add(other);
            column.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
            column.setPreferredSize(new Dimension(Theme.FIELD_WIDTH + 48, column.getPreferredSize().height));
            page.add(column);
            view = new JScrollPane(page);
            view.setBorder(null);
        }

        private void add(JPanel column, String text, JTextField field, String name) {
            JLabel l = Theme.label(text, Theme.BOLD, Theme.CHARCOAL);
            l.setLabelFor(field);
            l.setVerticalAlignment(SwingConstants.BOTTOM);
            Theme.styleInput(field);
            field.setName(name);
            column.add(l);
            column.add(field);
        }

        void reset() {
            user.setText("");
            password.setText("");
            confirm.setText("");
            status.setText(" ");
        }

        private void submit() {
            char[] first = password.getPassword(), second = confirm.getPassword();
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            try {
                String name = user.getText().trim();
                if (creating) {
                    auth.register(name, first, second);
                    show(login);
                    login.user.setText(name);
                    login.status.setForeground(Theme.SUCCESS);
                    login.status.setText("Account created. Log in to continue.");
                } else {
                    login.status.setForeground(Theme.CRIMSON);
                    auth.login(name, first);
                    onLogin.run();
                    dispose();
                }
            } catch (RuntimeException ex) {
                status.setForeground(Theme.CRIMSON);
                status.setText(ex.getMessage());
                if (!creating) password.setText("");
            } finally {
                Arrays.fill(first, '\0');
                Arrays.fill(second, '\0');
                setCursor(Cursor.getDefaultCursor());
            }
        }
    }
}
