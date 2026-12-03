package com.example.musthave.data;

import android.content.Context;
import android.content.SharedPreferences;

public final class SessionManager {

    private static final String PREFS = "musthave_session";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_BIRTH_DATE = "birth_date";

    private SessionManager() {
    }

    public static void login(Context context, String token, long userId, String username, String birthDate) {
        prefs(context).edit()
                .putString(KEY_TOKEN, token)
                .putLong(KEY_USER_ID, userId)
                .putString(KEY_USERNAME, username)
                .putString(KEY_BIRTH_DATE, birthDate)
                .apply();
    }

    public static void updateProfile(Context context, String username, String birthDate) {
        prefs(context).edit()
                .putString(KEY_USERNAME, username)
                .putString(KEY_BIRTH_DATE, birthDate)
                .apply();
    }

    public static void logout(Context context) {
        prefs(context).edit()
                .remove(KEY_TOKEN)
                .remove(KEY_USER_ID)
                .remove(KEY_USERNAME)
                .remove(KEY_BIRTH_DATE)
                .apply();
    }

    public static long currentUserId(Context context) {
        if (token(context) == null) {
            return -1;
        }
        return prefs(context).getLong(KEY_USER_ID, -1);
    }

    public static String token(Context context) {
        return prefs(context).getString(KEY_TOKEN, null);
    }

    public static User currentUser(Context context) {
        SharedPreferences p = prefs(context);
        long id = currentUserId(context);
        if (id == -1) {
            return null;
        }
        return new User(id, p.getString(KEY_USERNAME, ""), p.getString(KEY_BIRTH_DATE, ""),
                p.getString(photoKey(id), null));
    }

    public static void setPhotoPath(Context context, long userId, String path) {
        prefs(context).edit().putString(photoKey(userId), path).apply();
    }

    private static String photoKey(long userId) {
        return "photo_" + userId;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
