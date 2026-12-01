package com.hotel.view;

import com.hotel.model.Staff;
import com.hotel.util.Messages;
import com.hotel.util.Theme;

import javax.swing.BorderFactory;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Main application window.
 * Layout: BorderLayout (header north, tabs center, status bar south).
 * Events: WindowListener (confirm on close), ChangeListener (tab switch),
 *         ActionListener (menu items with keyboard accelerators).
 */
public class MainFrame extends JFrame {

    private final JTabbedPane tabs = new JTabbedPane();
    private final JLabel statusLabel = new JLabel(Messages.get("status.ready"));

    public MainFrame(Staff user) {
        super(Messages.get("app.title") + " - " + user.getDisplayName());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmExit();
            }
        });

        setLayout(new BorderLayout());
        add(buildHeader(user), BorderLayout.NORTH);

        addTab(Messages.get("tab.dashboard"), new DashboardPanel(), KeyEvent.VK_1, "Summary of rooms, guests and revenue");
        addTab(Messages.get("tab.rooms"), new RoomPanel(), KeyEvent.VK_2, "Add, edit and remove rooms");
        addTab(Messages.get("tab.guests"), new GuestPanel(), KeyEvent.VK_3, "Register and manage guests");
        addTab(Messages.get("tab.bookings"), new BookingPanel(), KeyEvent.VK_4, "Reservations, check-in and check-out");
        // Polymorphism: we don't care which panel it is, we just call refresh()
        tabs.addChangeListener(e -> refreshCurrent());
        add(tabs, BorderLayout.CENTER);

        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        statusLabel.getAccessibleContext().setAccessibleName("Status message");
        statusBar.add(statusLabel, BorderLayout.WEST);
        statusBar.add(new JLabel("Alt+1..4 switch tabs  |  F5 refresh  |  Ctrl+H high contrast"), BorderLayout.EAST);
        add(statusBar, BorderLayout.SOUTH);

        setJMenuBar(buildMenuBar());
        setSize(1200, 720);
        setMinimumSize(new Dimension(950, 600));
        setLocationRelativeTo(null);
        refreshCurrent();
    }

    private JPanel buildHeader(Staff user) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(13, 71, 161));
        header.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel title = new JLabel(Messages.get("app.title"));
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        title.setForeground(Color.WHITE);
        JLabel who = new JLabel("Logged in: " + user.getFullName() + " (" + user.getRole() + ")");
        who.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        header.add(who, BorderLayout.EAST);
        return header;
    }

    private void addTab(String title, Component panel, int mnemonic, String tip) {
        tabs.addTab(title, null, panel, tip);
        int index = tabs.getTabCount() - 1;
        tabs.setMnemonicAt(index, mnemonic);
    }

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu file = new JMenu(Messages.get("menu.file"));
        file.setMnemonic(KeyEvent.VK_F);
        file.add(item(Messages.get("menu.refresh"), KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), e -> refreshCurrent()));
        file.addSeparator();
        file.add(item(Messages.get("menu.exit"), KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK),
                e -> confirmExit()));

        JMenu view = new JMenu(Messages.get("menu.view"));
        view.setMnemonic(KeyEvent.VK_V);
        JCheckBoxMenuItem contrast = new JCheckBoxMenuItem(Messages.get("menu.contrast"));
        contrast.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_H, InputEvent.CTRL_DOWN_MASK));
        contrast.addItemListener(e -> {
            Theme.setHighContrast(contrast.isSelected());
            applyTheme();
            setStatus("High contrast " + (contrast.isSelected() ? "on" : "off"));
        });
        view.add(contrast);
        view.add(item(Messages.get("menu.bigger"), KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, InputEvent.CTRL_DOWN_MASK),
                e -> changeScale(Theme.getScale() + 0.1f)));
        view.add(item(Messages.get("menu.smaller"), KeyStroke.getKeyStroke(KeyEvent.VK_MINUS, InputEvent.CTRL_DOWN_MASK),
                e -> changeScale(Theme.getScale() - 0.1f)));
        view.add(item(Messages.get("menu.resetText"), KeyStroke.getKeyStroke(KeyEvent.VK_0, InputEvent.CTRL_DOWN_MASK),
                e -> changeScale(1f)));

        JMenu help = new JMenu(Messages.get("menu.help"));
        help.setMnemonic(KeyEvent.VK_H);
        help.add(item(Messages.get("menu.shortcuts"), KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0), e -> showShortcuts()));
        help.add(item(Messages.get("menu.about"), null, e -> showAbout()));

        bar.add(file);
        bar.add(view);
        bar.add(help);
        return bar;
    }

    private static JMenuItem item(String text, KeyStroke accelerator, ActionListener action) {
        JMenuItem item = new JMenuItem(text);
        if (accelerator != null) {
            item.setAccelerator(accelerator);
        }
        item.addActionListener(action);
        return item;
    }

    private void refreshCurrent() {
        Component current = tabs.getSelectedComponent();
        if (current instanceof Refreshable r) {
            r.refresh();
        }
    }

    private void changeScale(float scale) {
        Theme.setScale(scale);
        applyTheme();
        setStatus(String.format("Text size %d%%", Math.round(Theme.getScale() * 100)));
    }

    private void applyTheme() {
        Theme.apply(getRootPane());
    }

    private void showShortcuts() {
        JOptionPane.showMessageDialog(this,
                "Alt+1 .. Alt+4   Switch tabs\n"
                        + "F5               Refresh current tab\n"
                        + "Ctrl+H           High contrast mode\n"
                        + "Ctrl+=  / Ctrl+-  Larger / smaller text\n"
                        + "Ctrl+0           Reset text size\n"
                        + "Alt+A / U / D / L  Add / Update / Delete / Clear\n"
                        + "Alt+S            Jump to search box\n"
                        + "Esc (in search)  Clear search\n"
                        + "Tab / Shift+Tab  Move between fields\n"
                        + "Ctrl+Q           Exit",
                "Keyboard shortcuts", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showAbout() {
        JOptionPane.showMessageDialog(this,
                Messages.get("app.title") + " v1.0\n\n"
                        + "PROG209 Event Driven Programming - Final Project\n"
                        + "Limkokwing University of Creative Technology, Sierra Leone\n\n"
                        + "Open source under the MIT License.\n"
                        + "Built to align with Digital Public Goods principles:\n"
                        + "open licence, accessibility, translatable text, modular design.",
                Messages.get("menu.about"), JOptionPane.INFORMATION_MESSAGE);
    }

    private void confirmExit() {
        int choice = JOptionPane.showConfirmDialog(this, Messages.get("exit.confirm"), Messages.get("menu.exit"),
                JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }

    public void setStatus(String message) {
        statusLabel.setText(message);
        statusLabel.getAccessibleContext().setAccessibleDescription(message);
    }
}
