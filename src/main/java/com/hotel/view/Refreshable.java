package com.hotel.view;

/**
 * Implemented by every screen. MainFrame calls refresh() on whichever tab is selected
 * without knowing its concrete type (POLYMORPHISM).
 */
public interface Refreshable {
    void refresh();
}
