package com.hotel.view;

import com.hotel.ui.AnimatedButton;
import com.hotel.ui.Icons;
import com.hotel.ui.RoundedPanel;
import com.hotel.ui.StyledLabel;
import com.hotel.ui.Toast;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.sql.SQLException;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/**
 * Abstract parent of every screen in the app (INHERITANCE from JPanel).
 *
 * Each page MUST override getTitle(), getSubtitle(), getIconName() and refresh().
 * MainFrame keeps all pages in a BasePage[] array and calls these methods without knowing
 * which page it is talking to - that is POLYMORPHISM.
 *
 * It also gives every page shared helpers: cards, toasts, error messages and
 * {@link #runAsync} which runs database work in the background so the UI never freezes.
 */
public abstract class BasePage extends JPanel {

    protected BasePage() {
        super(new BorderLayout(20, 20));
        setOpaque(false);
        setBorder(new EmptyBorder(4, 28, 28, 28));
    }

    /** Page title shown in the header and the sidebar. */
    public abstract String getTitle();

    /** Short description shown under the title. */
    public abstract String getSubtitle();

    /** Name of the SVG icon (in resources/icons) used in the sidebar. */
    public abstract String getIconName();

    /** Reload this page's data from the database. */
    public abstract void refresh();

    // ------------------------------------------------------------------ helpers

    /** The window this page is in (like "frame" in the lecture examples). */
    protected JFrame frame() {
        Window w = SwingUtilities.getWindowAncestor(this);
        return w instanceof JFrame f ? f : null;
    }

    /**
     * Runs {@code task} on a background thread (SwingWorker), then hands the result to
     * {@code onSuccess} back on the Event Dispatch Thread. Errors are shown to the user.
     */
    protected <T> void runAsync(Callable<T> task, Consumer<T> onSuccess) {
        if (frame() instanceof MainFrame mf) {
            mf.setBusy(true);
        }
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return task.call();
            }

            @Override
            protected void done() {
                if (frame() instanceof MainFrame mf) {
                    mf.setBusy(false);
                }
                try {
                    T result = get();
                    if (frame() instanceof MainFrame mf) {
                        mf.setOnline(true);
                    }
                    onSuccess.accept(result);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    if (frame() instanceof MainFrame mf && e.getCause() instanceof SQLException sql
                            && sql.getSQLState() != null && sql.getSQLState().startsWith("08")) {
                        mf.setOnline(false);
                    }
                    showError(e.getCause());
                }
            }
        }.execute();
    }

    protected void toast(String message, Toast.Type type) {
        Toast.show(this, message, type);
    }

    protected void warn(String message) {
        JOptionPane.showMessageDialog(frame(), message, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    protected boolean confirm(String message, String title) {
        return JOptionPane.showConfirmDialog(frame(), message, title, JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    protected void showError(Throwable error) {
        String message;
        if (error instanceof SQLException sql && sql.getSQLState() != null && sql.getSQLState().startsWith("23")) {
            message = "This action conflicts with existing data.\n"
                    + "(A duplicate value, or a record that is still used by a booking.)";
        } else if (error instanceof SQLException sql && sql.getSQLState() != null && sql.getSQLState().startsWith("08")) {
            message = "Cannot reach the database. Please check your internet connection.";
        } else {
            message = error.getMessage();
        }
        JOptionPane.showMessageDialog(frame(), message, "Something went wrong", JOptionPane.ERROR_MESSAGE);
    }

    /** A white rounded card with a heading. */
    protected RoundedPanel card(String heading, String subheading, JComponent content) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 14));
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(new StyledLabel(heading, StyledLabel.Style.HEADING), BorderLayout.NORTH);
        if (subheading != null) {
            head.add(new StyledLabel(subheading, StyledLabel.Style.SMALL), BorderLayout.SOUTH);
        }
        card.add(head, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    /** A search box with a magnifier icon, used above each table. */
    protected JTextField searchField(String placeholder) {
        JTextField field = new JTextField(20);
        field.putClientProperty("JTextField.placeholderText", placeholder);
        field.putClientProperty("JTextField.leadingIcon", Icons.muted("search", 16));
        field.putClientProperty("JTextField.showClearButton", true);
        field.getAccessibleContext().setAccessibleName(placeholder);
        return field;
    }

    /** A row of buttons laid out with FlowLayout. */
    protected JPanel buttonRow(AnimatedButton... buttons) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(6, -8, 0, 0));
        for (AnimatedButton b : buttons) {
            row.add(b);
        }
        return row;
    }
}
