package com.hotel.util;

import java.util.MissingResourceException;
import java.util.ResourceBundle;

/**
 * Externalised UI text (DPG: inclusivity). Add messages_xx.properties to translate the app;
 * the language follows the OS locale or -Duser.language=fr.
 */
public final class Messages {

    private static final ResourceBundle BUNDLE = ResourceBundle.getBundle("messages");

    private Messages() {
    }

    public static String get(String key) {
        try {
            return BUNDLE.getString(key);
        } catch (MissingResourceException e) {
            return key;
        }
    }
}
