package com.aquasense.util;

import java.util.prefs.Preferences;

/** Saves each user's monthly water target (m³) on this computer. 0 = no target. */
public class TargetStore {
    private static final Preferences PREFS = Preferences.userRoot().node("aquasense/targets");

    public static double getTarget(int userId) {
        return PREFS.getDouble("user_" + userId, 0);
    }

    public static void setTarget(int userId, double targetM3) {
        PREFS.putDouble("user_" + userId, targetM3);
    }
}
