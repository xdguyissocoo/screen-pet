package com.antigem.screenpet;

import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {
    private static final String NAME = "screen_pet_prefs";
    public static final String KEY_PET_TYPE = "pet_type"; // builtin:blob, builtin:cat, builtin:ghost, custom
    public static final String KEY_CUSTOM_PATH = "custom_path";
    public static final String KEY_PET_NAME = "pet_name";
    public static final String KEY_SIZE = "pet_size"; // 0 small,1 med,2 large
    public static final String KEY_SPEED = "pet_speed"; // 0 slow,1 med,2 fast
    public static final String KEY_WANDER = "wander";
    public static final String KEY_MESSAGES = "messages";
    public static final String KEY_RUNNING = "running";

    private final SharedPreferences sp;

    public Prefs(Context ctx) {
        sp = ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    public String getPetType() { return sp.getString(KEY_PET_TYPE, "builtin:blob"); }
    public void setPetType(String v) { sp.edit().putString(KEY_PET_TYPE, v).apply(); }

    public String getCustomPath() { return sp.getString(KEY_CUSTOM_PATH, ""); }
    public void setCustomPath(String v) { sp.edit().putString(KEY_CUSTOM_PATH, v).apply(); }

    public String getPetName() { return sp.getString(KEY_PET_NAME, "Mochi"); }
    public void setPetName(String v) { sp.edit().putString(KEY_PET_NAME, v).apply(); }

    public int getSize() { return sp.getInt(KEY_SIZE, 1); }
    public void setSize(int v) { sp.edit().putInt(KEY_SIZE, v).apply(); }

    public int getSpeed() { return sp.getInt(KEY_SPEED, 1); }
    public void setSpeed(int v) { sp.edit().putInt(KEY_SPEED, v).apply(); }

    public boolean getWander() { return sp.getBoolean(KEY_WANDER, true); }
    public void setWander(boolean v) { sp.edit().putBoolean(KEY_WANDER, v).apply(); }

    public boolean getMessages() { return sp.getBoolean(KEY_MESSAGES, true); }
    public void setMessages(boolean v) { sp.edit().putBoolean(KEY_MESSAGES, v).apply(); }

    public boolean isRunning() { return sp.getBoolean(KEY_RUNNING, false); }
    public void setRunning(boolean v) { sp.edit().putBoolean(KEY_RUNNING, v).apply(); }

    public int sizePx(Context ctx) {
        float d = ctx.getResources().getDisplayMetrics().density;
        int s = getSize();
        if (s == 0) return (int) (72 * d);
        if (s == 2) return (int) (140 * d);
        return (int) (100 * d);
    }

    public float speedPx(Context ctx) {
        float d = ctx.getResources().getDisplayMetrics().density;
        int s = getSpeed();
        if (s == 0) return 0.8f * d;
        if (s == 2) return 2.6f * d;
        return 1.5f * d;
    }
}
