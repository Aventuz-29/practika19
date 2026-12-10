package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Vibrator;

public class Transform {
    public static int parseIntOrDefault(String value, int defaultValue) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    public static final String APP_PREFERENCES = "mysettings";

    /**
     * Метод проверяет пустая строка или нет
     */
    public static Boolean StringNoNull(String string) {
        if (string == null) return false;
        else return string.length() != 0;
    }

    /**
     * Метод вызывает вибрацию на 1 секунду
     */
    public static void Vibrate(Context context) {
        long mills = 1000L;
        Vibrator vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator != null && vibrator.hasVibrator()) {
            vibrator.vibrate(mills);
        }
    }

    /**
     * Метод сохраняет логин и пароль в SharedPreferences
     */
    public static void SaveUser(SharedPreferences sp, String login, String password) {
        SharedPreferences.Editor e = sp.edit();
        e.putString(UserStaticInfo.LOGIN, login);
        e.putString(UserStaticInfo.PASSWORD, password);
        e.apply();
    }
}