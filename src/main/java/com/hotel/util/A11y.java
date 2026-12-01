package com.hotel.util;

import javax.accessibility.AccessibleContext;
import javax.swing.JComponent;
import javax.swing.JLabel;

/**
 * Accessibility helpers built on Swing's javax.accessibility API so that screen readers
 * (e.g. NVDA / JAWS via the Java Access Bridge) can announce every control.
 */
public final class A11y {

    private A11y() {
    }

    /** Sets the accessible name and description (and a tooltip if none exists). */
    public static <T extends JComponent> T describe(T component, String name, String description) {
        AccessibleContext ctx = component.getAccessibleContext();
        ctx.setAccessibleName(name);
        ctx.setAccessibleDescription(description);
        if (component.getToolTipText() == null) {
            component.setToolTipText(description);
        }
        return component;
    }

    /** Links a label to its field and gives it an Alt+key mnemonic. */
    public static JLabel label(String text, char mnemonic, JComponent target) {
        JLabel label = new JLabel(text);
        label.setLabelFor(target);
        if (mnemonic != 0) {
            label.setDisplayedMnemonic(mnemonic);
        }
        return label;
    }
}
