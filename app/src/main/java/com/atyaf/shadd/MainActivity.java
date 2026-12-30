package com.atyaf.shadd;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String[] MAIN_MENU = {
            "لم يعجبني",
            "إساءة للأطفال",
            "عنف",
            "سلع وخدمات غير قانونية",
            "محتوى للكبار غير قانوني",
            "معلومات خاصة",
            "نصب أو احتيال",
            "حقوق النشر",
            "إزعاج",
            "أخرى",
            "ليس مخالفاً، ولكن يجب إزالته"
    };

    private static final String[] CHILD_ABUSE_SUB = {
            "إساءة جنسية لأطفال",
            "اعتداء جنسي على الأطفال"
    };

    private static final String[] VIOLENCE_SUB = {
            "إهانات أو معلومات مضللة",
            "رسومات أو محتوى مشبوه",
            "عنف شديد، تشريح",
            "خطاب أو رموز كراهية",
            "دعوة للعنف",
            "جريمة منظمة",
            "إرهاب",
            "إساءة لحيوان"
    };

    private static final String[] ILLEGAL_GOODS_SUB = {
            "أسلحة",
            "مخدرات",
            "وثائق مزيفة",
            "مال مزيف",
            "أدوات وبرامج اختراق",
            "بضائع مزيفة",
            "سلع وخدمات أخرى"
    };

    private static final String[] ADULT_ILLEGAL_SUB = {
            "إساءة للأطفال",
            "خدمات جنسية غير مصرّح بها",
            "إساءة لحيوان",
            "صور جنسية دون موافقة",
            "إباحية",
            "محتوى جنسي غير قانوني آخر"
    };

    private static final String[] PRIVATE_INFO_SUB = {
            "صور خاصة",
            "رقم الهاتف",
            "العنوان",
            "وثائق أو بيانات مسروقة",
            "معلومات شخصية أخرى"
    };

    private static final String[] SCAM_SUB = {
            "انتحال شخصية",
            "مطالبات مالية خادعة أو غير واقعية",
            "برامج ضارة أو تصيّد",
            "بائع أو منتج أو خدمة احتيالية"
    };

    private static final String[] SPAM_SUB = {
            "إهانات أو معلومات مضللة",
            "ترويج لمحتوى غير قانوني",
            "الترويج لمحتوى آخر"
    };

    private static final String[] OTHER_SUB = {
            "لم يعجبني",
            "معلومات مزيفة أو تشهير",
            "محتوى للكبار غير قانوني",
            "سلع وخدمات غير قانونية",
            "شيء آخر"
    };

    private LocalStore store;
    private EditText etTarget, etBotToken, etChatId, etReason;
    private LinearLayout layoutReasonBox;
    private TextView tvSelectedPath, tvStatus;

    private String selectedCategoryPath = "";
    private boolean requiresReasonBox = false;
    private boolean directSendNoReason = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        store = new LocalStore(this);

        etTarget = findViewById(R.id.etTarget);
        etBotToken = findViewById(R.id.etBotToken);
        etChatId = findViewById(R.id.etChatId);
        etReason = findViewById(R.id.etReason);
        layoutReasonBox = findViewById(R.id.layoutReasonBox);
        tvSelectedPath = findViewById(R.id.tvSelectedPath);
        tvStatus = findViewById(R.id.tvStatus);

        etBotToken.setText(store.getBotToken());
        etChatId.setText(store.getChatId());

        Button btnOpenMainMenu = findViewById(R.id.btnOpenMainMenu);
        Button btnSendReport = findViewById(R.id.btnSendReport);
        Button btnDev1 = findViewById(R.id.btnDev1);
        Button btnDev2 = findViewById(R.id.btnDev2);

        btnOpenMainMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showMainMenu();
            }
        });

        btnSendReport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendCurrentReport();
            }
        });

        btnDev1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openUrl(LocalStore.DEV_1_URL);
            }
        });

        btnDev2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openUrl(LocalStore.DEV_2_URL);
            }
        });
    }

    private void showMainMenu() {
        new AlertDialog.Builder(this)
                .setTitle("القائمة الرئيسية للبلاغات")
                .setItems(MAIN_MENU, (dialog, which) -> {
                    String chosen = MAIN_MENU[which];
                    switch (which) {
                        case 0: // لم يعجبني -> لا يطلب سبب أو رسالة
                            applySelection("لم يعجبني", false, true);
                            sendCurrentReport();
                            break;
                        case 1: // إساءة للأطفال -> قائمة فرعية ثم سبب اختياري
                            showSubMenu("إساءة للأطفال", CHILD_ABUSE_SUB, "إساءة للأطفال", false);
                            break;
                        case 2: // عنف -> قائمة فرعية ثم سبب اختياري
                            showSubMenu("عنف", VIOLENCE_SUB, "عنف", false);
                            break;
                        case 3: // سلع وخدمات غير قانونية -> قائمة فرعية ثم سبب اختياري
                            showSubMenu("سلع وخدمات غير قانونية", ILLEGAL_GOODS_SUB, "سلع وخدمات غير قانونية", false);
                            break;
                        case 4: // محتوى للكبار غير قانوني -> قائمة فرعية (مع إساءة للأطفال الفرعية)
                            showAdultSubMenu("محتوى للكبار غير قانوني");
                            break;
                        case 5: // معلومات خاصة -> قائمة فرعية ثم سبب اختياري
                            showSubMenu("معلومات خاصة", PRIVATE_INFO_SUB, "معلومات خاصة", false);
                            break;
                        case 6: // نصب أو احتيال -> قائمة فرعية ثم سبب اختياري
                            showSubMenu("نصب أو احتيال", SCAM_SUB, "نصب أو احتيال", false);
                            break;
                        case 7: // حقوق النشر -> بدون قائمة فرعية، سبب اختياري
                            applySelection("حقوق النشر", true, false);
                            break;
                        case 8: // إزعاج -> قائمة فرعية ثم سبب اختياري
                            showSubMenu("إزعاج", SPAM_SUB, "إزعاج", false);
                            break;
                        case 9: // أخرى -> قائمة فرعية (شيء آخر يبلغ مباشر بدون سبب)
                            showOtherSubMenu("أخرى");
                            break;
                        case 10: // ليس مخالفاً، ولكن يجب إزالته -> يبلغ مباشر بدون سبب
                            applySelection("ليس مخالفاً، ولكن يجب إزالته", false, true);
                            sendCurrentReport();
                            break;
                        default:
                            applySelection(chosen, true, false);
                            break;
                    }
                })
                .show();
    }

    private void showSubMenu(String title, String[] options, String prefix, boolean fromAdult) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setItems(options, (dialog, which) -> {
                    String sub = options[which];
                    String fullPath = prefix + " > " + sub;
                    if (!fromAdult && "إساءة للأطفال".equals(prefix)) {
                        applySelection(fullPath, true, false);
                    } else {
                        applySelection(fullPath, true, false);
                    }
                })
                .show();
    }

    private void showAdultSubMenu(String prefix) {
        new AlertDialog.Builder(this)
                .setTitle(prefix)
                .setItems(ADULT_ILLEGAL_SUB, (dialog, which) -> {
                    String sub = ADULT_ILLEGAL_SUB[which];
                    if (which == 0) {
                        new AlertDialog.Builder(this)
                                .setTitle("إساءة للأطفال")
                                .setItems(CHILD_ABUSE_SUB, (d2, w2) -> {
                                    applySelection(prefix + " > إساءة للأطفال > " + CHILD_ABUSE_SUB[w2], true, false);
                                })
                                .show();
                    } else {
                        applySelection(prefix + " > " + sub, true, false);
                    }
                })
                .show();
    }

    private void showOtherSubMenu(String prefix) {
        new AlertDialog.Builder(this)
                .setTitle(prefix)
                .setItems(OTHER_SUB, (dialog, which) -> {
                    String sub = OTHER_SUB[which];
                    String fullPath = prefix + " > " + sub;
                    if (which == 4) { // شيء آخر -> يبلغ مباشر بدون طلب سبب
                        applySelection(fullPath, false, true);
                        sendCurrentReport();
                    } else {
                        applySelection(fullPath, true, false);
                    }
                })
                .show();
    }

    private void applySelection(String path, boolean showReason, boolean directNoReason) {
        selectedCategoryPath = path;
        requiresReasonBox = showReason;
        directSendNoReason = directNoReason;
        tvSelectedPath.setText("المحدد: " + path);
        layoutReasonBox.setVisibility(showReason ? View.VISIBLE : View.GONE);
        if (!showReason) {
            etReason.setText("");
        }
    }

    private void sendCurrentReport() {
        String target = etTarget.getText().toString().trim();
        if (target.isEmpty()) {
            Toast.makeText(this, "أدخل رابط أو يوزر الهدف أولاً", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedCategoryPath.isEmpty()) {
            Toast.makeText(this, "اختر نوع البلاغ من القائمة الرئيسية أولاً", Toast.LENGTH_SHORT).show();
            return;
        }

        String botToken = etBotToken.getText().toString().trim();
        String chatId = etChatId.getText().toString().trim();
        store.saveBotToken(botToken);
        store.saveChatId(chatId);

        String reason = directSendNoReason ? "" : etReason.getText().toString().trim();
        tvStatus.setText("الحالة: جاري الإرسال...");

        TelegramBridge.sendReport(botToken, chatId, target, selectedCategoryPath, reason, (success, message) ->
                runOnUiThread(() -> {
                    tvStatus.setText("الحالة: " + message);
                    Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                })
        );
    }

    private void openUrl(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "تعذر فتح الرابط", Toast.LENGTH_SHORT).show();
        }
    }
}
