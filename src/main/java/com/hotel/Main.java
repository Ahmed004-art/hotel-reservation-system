package com.hotel;

import com.hotel.ui.LogoMark;
import com.hotel.ui.SplashScreen;
import com.hotel.ui.Theme;
import com.hotel.view.BrandPanel;
import com.hotel.view.LoginForm;
import com.hotel.view.MainFrame;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.GridLayout;

/** Application entry point. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        // All Swing work runs on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            Theme.setup();   // modern FlatLaf look and feel
            new SplashScreen().play(Main::showLogin); // animated splash, connects to the database, then login
        });
    }

    /** Builds and shows the login window. */
    public static void showLogin() {
        JFrame frame = new JFrame("Serene Stay - Login");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1080, 660);
        frame.setLocationRelativeTo(null);
        frame.setIconImages(LogoMark.windowIcons());

        JPanel panel = new JPanel(new GridLayout(1, 2));

        BrandPanel brand = new BrandPanel();
        LoginForm loginForm = new LoginForm(frame, staff -> {
            frame.dispose();
            MainFrame mainFrame = new MainFrame(staff);
            mainFrame.setVisible(true);
        });

        panel.add(brand);
        panel.add(loginForm);

        frame.add(panel);
        frame.setVisible(true);
    }
}
