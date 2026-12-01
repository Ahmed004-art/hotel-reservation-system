package com.hotel.view;

import com.hotel.dao.StaffDAO;
import com.hotel.model.Staff;
import com.hotel.util.A11y;
import com.hotel.util.Messages;
import com.hotel.view.components.StyledButton;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.util.Arrays;

/** Modal login window. Authenticates staff against the Supabase staff table. */
public class LoginDialog extends JDialog {

    private static final int MAX_ATTEMPTS = 3;

    private final JTextField txtUser = new JTextField(18);
    private final JPasswordField txtPass = new JPasswordField(18);
    private final StaffDAO staffDAO = new StaffDAO();
    private Staff staff;
    private int attempts;

    public LoginDialog() {
        super((Frame) null, Messages.get("login.title"), true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.anchor = GridBagConstraints.WEST;

        JLabel heading = new JLabel(Messages.get("app.title"));
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 18f));
        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 2;
        panel.add(heading, g);

        g.gridwidth = 1;
        g.gridy = 1;
        panel.add(A11y.label(Messages.get("login.username"), 'U', txtUser), g);
        g.gridx = 1;
        panel.add(A11y.describe(txtUser, "Username", "Enter your staff username"), g);

        g.gridx = 0;
        g.gridy = 2;
        panel.add(A11y.label(Messages.get("login.password"), 'P', txtPass), g);
        g.gridx = 1;
        panel.add(A11y.describe(txtPass, "Password", "Enter your password"), g);

        JCheckBox chkShow = new JCheckBox(Messages.get("login.show"));
        chkShow.setMnemonic(KeyEvent.VK_S);
        char echo = txtPass.getEchoChar();
        chkShow.addItemListener(e -> txtPass.setEchoChar(chkShow.isSelected() ? (char) 0 : echo));
        g.gridy = 3;
        panel.add(chkShow, g);

        StyledButton btnLogin = new StyledButton(Messages.get("login.button"), StyledButton.Variant.PRIMARY, KeyEvent.VK_L);
        btnLogin.addActionListener(e -> attemptLogin());
        g.gridy = 4;
        g.fill = GridBagConstraints.HORIZONTAL;
        panel.add(btnLogin, g);

        JLabel hint = new JLabel("Default: admin / admin123");
        hint.setFont(hint.getFont().deriveFont(Font.ITALIC, 11f));
        g.gridy = 5;
        panel.add(hint, g);

        setContentPane(panel);
        getRootPane().setDefaultButton(btnLogin); // Enter key logs in
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void attemptLogin() {
        String user = txtUser.getText().trim();
        char[] pass = txtPass.getPassword();
        try {
            if (user.isEmpty() || pass.length == 0) {
                JOptionPane.showMessageDialog(this, "Enter both username and password.", "Login",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            staff = staffDAO.authenticate(user, pass);
            if (staff != null) {
                dispose();
                return;
            }
            attempts++;
            if (attempts >= MAX_ATTEMPTS) {
                JOptionPane.showMessageDialog(this, "Too many failed attempts. The application will close.",
                        "Login", JOptionPane.ERROR_MESSAGE);
                dispose();
                return;
            }
            JOptionPane.showMessageDialog(this, "Wrong username or password. Attempts left: " + (MAX_ATTEMPTS - attempts),
                    "Login", JOptionPane.ERROR_MESSAGE);
            txtPass.setText("");
            txtPass.requestFocusInWindow();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Cannot connect to the Supabase database.\n\n" + ex.getMessage()
                            + "\n\n1. Check your internet connection.\n"
                            + "2. Run sql/schema.sql in the Supabase SQL Editor.\n"
                            + "3. Check db.properties (url / user / password from Supabase > Connect).",
                    "Database connection failed", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(pass, '\0');
        }
    }

    /** @return the logged-in staff member, or null if login was cancelled/failed */
    public Staff getStaff() {
        return staff;
    }
}
