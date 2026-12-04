package com.hotel.view;

import com.hotel.dao.StaffDAO;
import com.hotel.model.Staff;
import com.hotel.ui.AnimatedButton;
import com.hotel.ui.Icons;
import com.hotel.ui.Palette;
import com.hotel.ui.StyledLabel;
import com.hotel.ui.ValidatedTextField;
import com.hotel.util.A11y;

import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/** Right half of the login window: the sign-in form. */
public class LoginForm extends JPanel {

    private static final int MAX_ATTEMPTS = 3;
    private int attempts;

    public LoginForm(JFrame frame, Consumer<Staff> onSuccess) {
        super(new GridBagLayout()); // GridBagLayout centres the form box
        StaffDAO staffDAO = new StaffDAO();

        // ===================== form (GridLayout, as in the lecture example) =====================
        JPanel panel = new JPanel(new GridLayout(9, 1, 8, 8));
        panel.setOpaque(false);

        StyledLabel title = new StyledLabel("Welcome back", StyledLabel.Style.TITLE);
        StyledLabel subtitle = new StyledLabel("Sign in to manage your hotel", StyledLabel.Style.MUTED);

        JLabel usernameLabel = new JLabel("Username: ");
        ValidatedTextField usernameField = new ValidatedTextField("Enter your username",
                s -> !s.isEmpty(), "Your staff username").withIcon("user");

        JLabel passwordLabel = new JLabel("Password: ");
        JPasswordField passwordField = new JPasswordField();
        passwordField.putClientProperty("JTextField.placeholderText", "Enter your password");
        passwordField.putClientProperty("JTextField.leadingIcon", Icons.muted("lock", 16));

        JCheckBox showPassword = new JCheckBox("Show password");
        showPassword.setOpaque(false);

        AnimatedButton submit = new AnimatedButton("Sign in", "login", AnimatedButton.Variant.PRIMARY);
        StyledLabel message = new StyledLabel(" ", StyledLabel.Style.SMALL);

        panel.add(title);
        panel.add(subtitle);
        panel.add(usernameLabel);
        panel.add(usernameField);
        panel.add(passwordLabel);
        panel.add(passwordField);
        panel.add(showPassword);
        panel.add(submit);
        panel.add(message);

        A11y.link(usernameLabel, usernameField, 'U', "Enter your staff username");
        A11y.link(passwordLabel, passwordField, 'P', "Enter your password");
        showPassword.setMnemonic(KeyEvent.VK_S);
        submit.setMnemonic(KeyEvent.VK_I);

        StyledLabel hint = new StyledLabel("Demo login:  admin / admin123", Icons.muted("info", 14), StyledLabel.Style.SMALL);
        hint.setBorder(new EmptyBorder(16, 0, 0, 0));

        // the form sits in a fixed-width box, centred by GridBagLayout
        JPanel box = new JPanel(new BorderLayout());
        box.setOpaque(false);
        box.setPreferredSize(new Dimension(360, 440));
        box.add(panel, BorderLayout.CENTER);
        box.add(hint, BorderLayout.SOUTH);
        add(box);

        // ===================== EVENTS =====================
        // ItemListener: show / hide the password characters
        char echo = passwordField.getEchoChar();
        showPassword.addItemListener(e -> passwordField.setEchoChar(showPassword.isSelected() ? (char) 0 : echo));

        // ActionListener: sign in (also triggered by the Enter key - see setDefaultButton below)
        submit.addActionListener(e -> {
            String username = usernameField.getText().trim();
            char[] password = passwordField.getPassword();
            if (username.isEmpty() || password.length == 0) {
                message.setFixedColor(Palette.DANGER);
                message.setText("Please enter your username and password.");
                com.hotel.ui.ValidatedTextField.shake(box);
                return;
            }
            submit.setEnabled(false);
            submit.setLoading(true); // spinner inside the button
            submit.setText("Signing in...");
            message.setText(" ");

            // check the password on a background thread so the window does not freeze
            new SwingWorker<Staff, Void>() {
                @Override
                protected Staff doInBackground() throws SQLException {
                    try {
                        return staffDAO.authenticate(username, password);
                    } finally {
                        Arrays.fill(password, '\0');
                    }
                }

                @Override
                protected void done() {
                    submit.setEnabled(true);
                    submit.setLoading(false);
                    submit.setText("Sign in");
                    try {
                        Staff staff = get();
                        if (staff != null) {
                            onSuccess.accept(staff);
                            return;
                        }
                        attempts++;
                        if (attempts >= MAX_ATTEMPTS) {
                            JOptionPane.showMessageDialog(frame, "Too many failed attempts. The application will close.",
                                    "Login", JOptionPane.ERROR_MESSAGE);
                            System.exit(0);
                        }
                        message.setFixedColor(Palette.DANGER);
                        message.setText("Wrong username or password. " + (MAX_ATTEMPTS - attempts) + " attempt(s) left.");
                        passwordField.setText("");
                        passwordField.requestFocusInWindow();
                        com.hotel.ui.ValidatedTextField.shake(box);
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                    } catch (ExecutionException ex) {
                        JOptionPane.showMessageDialog(frame,
                                "Cannot connect to the database.\n\n" + ex.getCause().getMessage()
                                        + "\n\n1. Check your internet connection.\n"
                                        + "2. Check db.properties (copy it from db.properties.example).\n"
                                        + "3. In Supabase, make sure the project is not paused.",
                                "Database connection failed", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        });

        frame.getRootPane().setDefaultButton(submit); // Enter = Sign in
    }

    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(Palette.card());
        g.fillRect(0, 0, getWidth(), getHeight());
    }
}
