package com.aquasense.util;

import java.awt.AWTException;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.Set;

/**
 * Windows notification (the pop-up in the corner of the screen).
 * Each message is shown once per run, so the user is not spammed.
 */
public class DesktopNotifier {
    private static TrayIcon trayIcon;
    private static final Set<String> shown = new HashSet<>();

    public static synchronized void notify(String key, String title, String message, boolean warning) {
        if (shown.contains(key) || !SystemTray.isSupported()) {
            return;
        }
        try {
            if (trayIcon == null) {
                trayIcon = new TrayIcon(dropIcon(), "AquaSense");
                trayIcon.setImageAutoSize(true);
                SystemTray.getSystemTray().add(trayIcon);
            }
            trayIcon.displayMessage(title, message,
                    warning ? TrayIcon.MessageType.WARNING : TrayIcon.MessageType.INFO);
            shown.add(key);
        } catch (AWTException | SecurityException | UnsupportedOperationException e) {
            // notifications are a bonus: the app keeps working without them
        }
    }

    /** Small cyan water-drop icon drawn in code (no image file needed). */
    private static BufferedImage dropIcon() {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(34, 211, 238));
        g.fillOval(3, 5, 10, 10);
        g.fillPolygon(new int[] {8, 4, 12}, new int[] {0, 9, 9}, 3);
        g.dispose();
        return img;
    }
}
