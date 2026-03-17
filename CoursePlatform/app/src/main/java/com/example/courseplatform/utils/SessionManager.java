package com.example.courseplatform.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private SharedPreferences sp;
    private SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        sp = context.getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        editor = sp.edit();
    }

    public void saveLogin(String uid, String role) {
        editor.putBoolean("isLoggedIn", true);
        editor.putString("uid", uid);
        editor.putString("role", role);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return sp.getBoolean("isLoggedIn", false);
    }

    public String getRole() {
        return sp.getString("role", "");
    }

    public void logout() {
        editor.clear();
        editor.apply();
    }
}