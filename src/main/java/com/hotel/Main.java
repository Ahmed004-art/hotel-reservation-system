package com.hotel;

import com.hotel.model.Staff;
import com.hotel.view.LoginDialog;
import com.hotel.view.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Application entry point. All Swing work runs on the Event Dispatch Thread. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // fall back to default look and feel
            }
            LoginDialog login = new LoginDialog();
            login.setVisible(true); // modal - blocks until closed
            Staff staff = login.getStaff();
            if (staff == null) {
                System.exit(0);
            }
            new MainFrame(staff).setVisible(true);
        });
    }
}
