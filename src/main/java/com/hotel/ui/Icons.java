package com.hotel.ui;

import com.formdev.flatlaf.extras.FlatSVGIcon;

import java.awt.Color;
import java.util.function.Supplier;

/** Loads the SVG icons in src/main/resources/icons and tints them. */
public final class Icons {

    private Icons() {
    }

    /** Icon in a fixed colour. */
    public static FlatSVGIcon get(String name, int size, Color color) {
        return dynamic(name, size, () -> color);
    }

    /** Icon whose colour is looked up every time it paints (follows hover state or dark mode). */
    public static FlatSVGIcon dynamic(String name, int size, Supplier<Color> color) {
        FlatSVGIcon icon = new FlatSVGIcon("icons/" + name + ".svg", size, size);
        icon.setColorFilter(new FlatSVGIcon.ColorFilter(c -> color.get()));
        return icon;
    }

    /** Icon in the current theme's text colour. */
    public static FlatSVGIcon themed(String name, int size) {
        return dynamic(name, size, Palette::text);
    }

    /** Icon in the current theme's muted colour. */
    public static FlatSVGIcon muted(String name, int size) {
        return dynamic(name, size, Palette::muted);
    }
}
