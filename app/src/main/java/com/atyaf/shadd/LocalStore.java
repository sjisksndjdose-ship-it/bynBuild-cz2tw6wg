package com.atyaf.shadd;

import android.content.Context;
import android.content.SharedPreferences;

public class LocalStore {
    private static final String PREFS_NAME = "atyaf_shadd_prefs";

    public static final int FIXED_API_ID = 2040;
    public static final String FIXED_API_HASH = "b18441a1ff607e10a989891a5462e627";

    public static final String DEV_1_URL = "https://t.me/yokairos";
    public static final String DEV_2_URL = "https://t.me/nq6q6";

    private final SharedPreferences prefs;

    public LocalStore(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public int getApiId() {
        return FIXED_API_ID;
    }

    public String getApiHash() {
        return FIXED_API_HASH;
    }

    public void saveBotToken(String token) {
        prefs.edit().putString("bot_token", token == null ? "" : token.trim()).apply();
    }

    public String getBotToken() {
        return prefs.getString("bot_token", "");
    }

    public void saveChatId(String chatId) {
        prefs.edit().putString("chat_id", chatId == null ? "" : chatId.trim()).apply();
    }

    public String getChatId() {
        return prefs.getString("chat_id", "");
    }
}
