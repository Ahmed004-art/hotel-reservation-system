package com.hotel.ui;

import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.util.function.Predicate;

/**
 * Text field with live validation (INHERITANCE from JTextField).
 * A DocumentListener checks the text on every keystroke and outlines the field in red
 * while it is invalid. {@link #check()} also plays a small "shake" animation.
 */
public class ValidatedTextField extends JTextField {

    private final Predicate<String> rule;

    public ValidatedTextField(String placeholder, Predicate<String> rule, String hint) {
        super();
        this.rule = rule;
        putClientProperty("JTextField.placeholderText", placeholder);
        putClientProperty("JTextField.showClearButton", true);
        setToolTipText(hint);
        getAccessibleContext().setAccessibleDescription(hint);

        getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { validateNow(); }

            @Override
            public void removeUpdate(DocumentEvent e) { validateNow(); }

            @Override
            public void changedUpdate(DocumentEvent e) { validateNow(); }
        });
    }

    /** Adds a small icon inside the left edge of the field. */
    public ValidatedTextField withIcon(String iconName) {
        putClientProperty("JTextField.leadingIcon", Icons.muted(iconName, 16));
        return this;
    }

    public boolean isValidInput() {
        return rule.test(getText().trim());
    }

    /** Validates; if invalid, outlines in red, shakes and focuses the field. */
    public boolean check() {
        boolean ok = isValidInput();
        putClientProperty("JComponent.outline", ok ? null : "error");
        if (!ok) {
            requestFocusInWindow();
            shake(this);
        }
        return ok;
    }

    private void validateNow() {
        boolean ok = getText().isEmpty() || isValidInput();
        putClientProperty("JComponent.outline", ok ? null : "error");
    }

    /** Shakes any component left and right - used for invalid input and failed login. */
    public static void shake(java.awt.Component c) {
        int startX = c.getX();
        Animator.animate(420, p -> c.setLocation(
                startX + (int) Math.round(Math.sin(p * Math.PI * 6) * 7 * (1 - p)), c.getY()),
                () -> c.setLocation(startX, c.getY()));
    }
}
