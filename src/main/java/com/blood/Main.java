package com.blood;

import com.blood.service.AuthService;
import com.blood.service.BloodService;
import com.blood.ui.AuthFrame;
import com.blood.ui.MainFrame;
import com.blood.ui.Theme;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            try {
                showLogin(new AuthService("data"), new BloodService("data"));
            } catch (IllegalStateException e) {
                JOptionPane.showMessageDialog(null, e.getMessage() + "\nThe file was not changed. Restore it from a backup.",
                        "Cannot open records", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private static void showLogin(AuthService auth, BloodService records) {
        new AuthFrame(auth, () -> new MainFrame(records, auth, () -> showLogin(auth, records)).setVisible(true))
                .setVisible(true);
    }
}
