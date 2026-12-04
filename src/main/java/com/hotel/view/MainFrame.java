package com.hotel.view;

import com.hotel.Main;
import com.hotel.model.Staff;
import com.hotel.ui.AnimatedButton;
import com.hotel.ui.Avatar;
import com.hotel.ui.Icons;
import com.hotel.ui.LogoMark;
import com.hotel.ui.PageContainer;
import com.hotel.ui.Palette;
import com.hotel.ui.Sidebar;
import com.hotel.ui.SidebarItem;
import com.hotel.ui.StyledLabel;
import com.hotel.ui.Theme;
import com.hotel.ui.Toast;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.KeyStroke;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * The main application window.
 *
 * Layout: BorderLayout - Sidebar on the WEST, header + animated PageContainer in the CENTER.
 * Every screen is a BasePage. The pages are stored in a BasePage[] array and MainFrame only
 * ever calls BasePage methods (getTitle, getIconName, refresh...) - POLYMORPHISM.
 */
public class MainFrame extends JFrame {

    private final BasePage[] pages;
    private final SidebarItem[] items;
    private final Sidebar sidebar = new Sidebar("Serene Stay", "Hotel Reservation System");
    private final PageContainer pageContainer = new PageContainer();
    private final StyledLabel titleLabel = new StyledLabel("", StyledLabel.Style.TITLE);
    private final StyledLabel subtitleLabel = new StyledLabel("", StyledLabel.Style.MUTED);
    private final JProgressBar busyBar = new JProgressBar();
    private final AnimatedButton themeButton = new AnimatedButton("", AnimatedButton.Variant.GHOST);
    private final com.hotel.ui.LiveBadge liveBadge = new com.hotel.ui.LiveBadge();
    private javax.swing.Timer typewriter;
    private BasePage currentPage;
    private int busyCount;

    public MainFrame(Staff user) {
        super("Serene Stay - Hotel Reservation System");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1440, 880);
        setMinimumSize(new Dimension(1200, 760));
        setLocationRelativeTo(null);
        setIconImages(LogoMark.windowIcons());

        // WindowListener: ask before closing
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (JOptionPane.showConfirmDialog(MainFrame.this, "Are you sure you want to exit?", "Exit",
                        JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            }
        });

        // ----- the pages (polymorphism: all treated as BasePage) -----
        pages = new BasePage[]{new DashboardPage(user), new RoomsPage(), new GuestsPage(), new BookingsPage()};
        items = new SidebarItem[pages.length];
        for (int i = 0; i < pages.length; i++) {
            BasePage page = pages[i];
            SidebarItem item = sidebar.addItem(page.getTitle(), page.getIconName());
            item.setToolTipText(page.getSubtitle() + "  (Ctrl+" + (i + 1) + ")");
            item.addActionListener(e -> showPage(page, item));
            items[i] = item;
        }
        sidebar.setFooter(buildUserCard(user));

        // ----- header -----
        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 2));
        titles.setOpaque(false);
        titles.add(titleLabel);
        titles.add(subtitleLabel);

        StyledLabel dateChip = new StyledLabel(
                LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")),
                Icons.muted("calendar", 16), StyledLabel.Style.MUTED);
        AnimatedButton smaller = new AnimatedButton("A-", AnimatedButton.Variant.GHOST);
        AnimatedButton bigger = new AnimatedButton("A+", AnimatedButton.Variant.GHOST);
        AnimatedButton refresh = new AnimatedButton("", "refresh", AnimatedButton.Variant.GHOST);
        smaller.setToolTipText("Smaller text (Ctrl+-)");
        bigger.setToolTipText("Larger text (Ctrl+=)");
        refresh.setToolTipText("Refresh (F5)");
        themeButton.setToolTipText("Dark / light mode (Ctrl+D)");
        smaller.getAccessibleContext().setAccessibleName("Smaller text");
        bigger.getAccessibleContext().setAccessibleName("Larger text");
        refresh.getAccessibleContext().setAccessibleName("Refresh page");
        themeButton.getAccessibleContext().setAccessibleName("Toggle dark mode");
        updateThemeIcon();

        smaller.addActionListener(e -> changeTextSize(-1));
        bigger.addActionListener(e -> changeTextSize(+1));
        refresh.addActionListener(e -> refreshCurrent());
        themeButton.addActionListener(e -> toggleTheme());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(liveBadge);
        actions.add(javax.swing.Box.createHorizontalStrut(6));
        actions.add(dateChip);
        actions.add(javax.swing.Box.createHorizontalStrut(8));
        actions.add(smaller);
        actions.add(bigger);
        actions.add(refresh);
        actions.add(themeButton);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(26, 34, 14, 34));
        header.add(titles, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);

        // thin animated loading bar shown while the database is working
        busyBar.setIndeterminate(true);
        busyBar.setVisible(false);
        busyBar.setPreferredSize(new Dimension(0, 3));
        busyBar.getAccessibleContext().setAccessibleName("Loading");
        JPanel busyHolder = new JPanel(new BorderLayout());
        busyHolder.setOpaque(false);
        busyHolder.setPreferredSize(new Dimension(0, 3));
        busyHolder.add(busyBar);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(busyHolder, BorderLayout.NORTH);
        top.add(header, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(Palette.background());
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        content.setFocusable(true); // starts with focus, so no button shows a focus ring on launch
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                content.requestFocusInWindow();
            }
        });
        content.add(top, BorderLayout.NORTH);
        content.add(pageContainer, BorderLayout.CENTER);

        JPanel root = new JPanel(new BorderLayout());
        root.add(sidebar, BorderLayout.WEST);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);

        registerShortcuts();
        showPage(pages[0], items[0]);
    }

    private JComponent buildUserCard(Staff user) {
        JPanel userRow = new JPanel(new BorderLayout(12, 0));
        userRow.setOpaque(false);
        userRow.setBorder(new EmptyBorder(14, 10, 12, 10));
        userRow.add(new Avatar(user.getFullName(), 40), BorderLayout.WEST);
        JPanel who = new JPanel(new GridLayout(2, 1));
        who.setOpaque(false);
        who.add(new StyledLabel(user.getFullName(), StyledLabel.Style.STRONG, Color.WHITE));
        who.add(new StyledLabel(user.getRole() + "  ·  @" + user.getUsername(), StyledLabel.Style.SMALL,
                new Color(0x94A3B8)));
        userRow.add(who, BorderLayout.CENTER);

        SidebarItem logout = new SidebarItem("Log out", "logout");
        logout.setToolTipText("Sign out and return to the login screen");
        logout.addActionListener(e -> logout());

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(userRow, BorderLayout.NORTH);
        footer.add(logout, BorderLayout.SOUTH);
        return footer;
    }

    /** Shows a page with an animated transition and reloads its data. */
    private void showPage(BasePage page, SidebarItem item) {
        if (page == currentPage) {
            page.refresh();
            return;
        }
        currentPage = page;
        sidebar.select(item);
        titleLabel.setText(page.getTitle());
        typeSubtitle(page.getSubtitle());
        pageContainer.showPage(page);
        page.refresh();
        getAccessibleContext().setAccessibleDescription("Current page: " + page.getTitle());
    }

    /** Typewriter effect: the page subtitle is typed out a few letters at a time. */
    private void typeSubtitle(String text) {
        if (typewriter != null) {
            typewriter.stop();
        }
        subtitleLabel.getAccessibleContext().setAccessibleName(text); // screen readers get the full text at once
        final int[] shown = {0};
        typewriter = new javax.swing.Timer(16, e -> {
            shown[0] = Math.min(text.length(), shown[0] + 2);
            subtitleLabel.setText(text.substring(0, shown[0]) + (shown[0] < text.length() ? "|" : ""));
            if (shown[0] >= text.length()) {
                typewriter.stop();
            }
        });
        typewriter.start();
    }

    /** Updates the pulsing Live badge (called by pages after each database call). */
    public void setOnline(boolean online) {
        liveBadge.setOnline(online);
    }

    private void refreshCurrent() {
        if (currentPage != null) {
            currentPage.refresh();
            Toast.show(this, currentPage.getTitle() + " refreshed", Toast.Type.INFO);
        }
    }

    private void toggleTheme() {
        Theme.toggleDark();
        updateHiddenPages();
        updateThemeIcon();
    }

    /**
     * FlatLaf only restyles components that are inside a window. Pages that are not on screen
     * right now are restyled here, so they match when the user switches to them.
     */
    private void updateHiddenPages() {
        for (BasePage page : pages) {
            if (page.getParent() == null) {
                javax.swing.SwingUtilities.updateComponentTreeUI(page);
            }
        }
    }

    private void updateThemeIcon() {
        themeButton.setIcon(Icons.themed(Theme.isDark() ? "sun" : "moon", 16));
    }

    private void changeTextSize(int delta) {
        Theme.setFontSize(Theme.getFontSize() + delta);
        updateHiddenPages();
        Toast.show(this, "Text size: " + Theme.getFontSize() + " pt", Toast.Type.INFO);
    }

    /** Shows the loading bar while at least one database task is running. */
    public void setBusy(boolean busy) {
        busyCount = Math.max(0, busyCount + (busy ? 1 : -1));
        busyBar.setVisible(busyCount > 0);
    }

    private void logout() {
        if (JOptionPane.showConfirmDialog(this, "Log out now?", "Log out", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION) {
            dispose();
            Main.showLogin();
        }
    }

    /** Keyboard shortcuts (ACCESSIBILITY): Ctrl+1..4, F5, Ctrl+D, Ctrl+= / Ctrl+-, Ctrl+Q. */
    private void registerShortcuts() {
        JComponent root = getRootPane();
        for (int i = 0; i < pages.length; i++) {
            final int index = i;
            bind(root, KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, InputEvent.CTRL_DOWN_MASK), "page" + i,
                    () -> showPage(pages[index], items[index]));
        }
        bind(root, KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "refresh", this::refreshCurrent);
        bind(root, KeyStroke.getKeyStroke(KeyEvent.VK_D, InputEvent.CTRL_DOWN_MASK), "theme", this::toggleTheme);
        bind(root, KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, InputEvent.CTRL_DOWN_MASK), "bigger", () -> changeTextSize(1));
        bind(root, KeyStroke.getKeyStroke(KeyEvent.VK_MINUS, InputEvent.CTRL_DOWN_MASK), "smaller", () -> changeTextSize(-1));
        bind(root, KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK), "quit",
                () -> dispatchEvent(new WindowEvent(this, WindowEvent.WINDOW_CLOSING)));
    }

    private static void bind(JComponent root, KeyStroke key, String name, Runnable action) {
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(key, name);
        root.getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }
}
