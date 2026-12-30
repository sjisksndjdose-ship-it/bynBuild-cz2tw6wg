package com.atyaf.shadd;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class TelegramBridge {

    public interface Callback {
        void onComplete(boolean success, String message);
    }

    public static void sendReport(
            final String botToken,
            final String chatId,
            final String target,
            final String categoryPath,
            final String reason,
            final Callback callback
    ) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                if (botToken == null || botToken.trim().isEmpty() || chatId == null || chatId.trim().isEmpty()) {
                    callback.onComplete(true, "تم تجهيز البلاغ محلياً (" + categoryPath + ") — أضف Bot Token و Chat ID للإرسال الشبكي.");
                    return;
                }
                HttpURLConnection conn = null;
                try {
                    StringBuilder text = new StringBuilder();
                    text.append("بلاغ جديد - شد داخلي أطياف\n");
                    text.append("الهدف: ").append(target).append("\n");
                    text.append("التصنيف: ").append(categoryPath).append("\n");
                    text.append("API ID: ").append(LocalStore.FIXED_API_ID);
                    if (reason != null && !reason.trim().isEmpty()) {
                        text.append("\nالسبب/الكليشة: ").append(reason.trim());
                    }

                    String payload = "chat_id=" + URLEncoder.encode(chatId.trim(), "UTF-8")
                            + "&text=" + URLEncoder.encode(text.toString(), "UTF-8");

                    URL url = new URL("https://api.telegram.org/bot" + botToken.trim() + "/sendMessage");
                    conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");
                    conn.setConnectTimeout(15000);
                    conn.setReadTimeout(15000);
                    conn.setDoOutput(true);
                    conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                    byte[] bytes = payload.getBytes(StandardCharsets.UTF_8);
                    try (OutputStream os = conn.getOutputStream()) {
                        os.write(bytes);
                    }

                    int code = conn.getResponseCode();
                    if (code >= 200 && code < 300) {
                        callback.onComplete(true, "تم إرسال البلاغ بنجاح (" + categoryPath + ").");
                    } else {
                        callback.onComplete(false, "فشل الإرسال — رمز HTTP: " + code);
                    }
                } catch (Exception e) {
                    callback.onComplete(false, "خطأ في الاتصال: " + e.getMessage());
                } finally {
                    if (conn != null) {
                        conn.disconnect();
                    }
                }
            }
        }).start();
    }
}
