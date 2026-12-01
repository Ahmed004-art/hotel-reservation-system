package com.hotel.view.components;

import javax.swing.BorderFactory;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.function.Predicate;

/**
 * Text field with live validation (INHERITANCE from JTextField).
 * A DocumentListener checks input as the user types and turns the border red when invalid.
 * Overrides {@link #paintComponent(Graphics)} to draw placeholder text (POLYMORPHISM).
 */
public class ValidatedTextField extends JTextField {

    private final String placeholder;
    private final Predicate<String> rule;
    private final Border normalBorder;
    private final Border errorBorder;

    public ValidatedTextField(int columns, String placeholder, Predicate<String> rule, String hint) {
        super(columns);
        this.placeholder = placeholder;
        this.rule = rule;
        this.normalBorder = getBorder();
        this.errorBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(198, 40, 40), 2),
                BorderFactory.createEmptyBorder(1, 3, 1, 3));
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

    public boolean isValidInput() {
        return rule.test(getText().trim());
    }

    private void validateNow() {
        boolean ok = getText().isEmpty() || isValidInput();
        setBorder(ok ? normalBorder : errorBorder);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getText().isEmpty() && placeholder != null) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(Color.GRAY);
            Insets in = getInsets();
            FontMetrics fm = g2.getFontMetrics();
            int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(placeholder, in.left + 2, y);
            g2.dispose();
        }
    }
}
