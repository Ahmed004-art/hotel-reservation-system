package com.hotel.ui;

import javax.accessibility.AccessibleContext;
import javax.accessibility.AccessibleRole;
import javax.swing.JComponent;

/**
 * Base class for our custom-painted components (charts, badges, avatars, toasts...).
 *
 * A plain JComponent has NO accessibility information, so screen readers would skip it.
 * This class supplies an AccessibleContext (javax.accessibility) with a proper role.
 * Subclasses override {@link #accessibleRole()} to describe what they are (POLYMORPHISM).
 */
public abstract class AccessibleComponent extends JComponent {

    /** What a screen reader should call this component. */
    protected AccessibleRole accessibleRole() {
        return AccessibleRole.LABEL;
    }

    @Override
    public AccessibleContext getAccessibleContext() {
        if (accessibleContext == null) {
            accessibleContext = new AccessibleJComponent() {
                @Override
                public AccessibleRole getAccessibleRole() {
                    return accessibleRole();
                }
            };
        }
        return accessibleContext;
    }
}
