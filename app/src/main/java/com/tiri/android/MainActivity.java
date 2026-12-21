package com.tiri.android;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.util.ArrayList;

public class MainActivity extends Activity {

    int bg = Color.rgb(250, 248, 255);
    int panel = Color.WHITE;
    int blue = Color.rgb(112, 67, 190);
    int white = Color.rgb(65, 38, 115);
    int muted = Color.rgb(135, 125, 155);

    LinearLayout root;
    EditText input;
    LinearLayout results;

    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    TextView label(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    void space(int h) {
        View v = new View(this);
        root.addView(v, new LinearLayout.LayoutParams(-1, h));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ServerManager.connect(this);

        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22, 25, 22, 25);
        root.setBackgroundColor(bg);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        scroll.addView(root);

        TextView logo = label("TIRI", 36, blue, true);
        logo.setGravity(Gravity.CENTER);
        root.addView(logo, new LinearLayout.LayoutParams(-1, 55));

        TextView subtitle = label(
            "STYLISH TEXT GENERATOR",
            11, muted, true
        );
        subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle);

        space(30);

        root.addView(label("مرحباً بك في TIRI", 23, white, true));

        space(8);

        root.addView(label(
            "اصنع زخرفتك الخاصة بأسلوبك.",
            14, muted, false
        ));

        space(25);

        TextView title = label("✦  اكتب النص هنا", 17, white, true);
        root.addView(title);

        space(12);

        input = new EditText(this);
        input.setSingleLine(true);
        input.setTextSize(17);
        input.setTextColor(white);
        input.setHintTextColor(muted);
        input.setHint("اكتب اسمك أو النص...");
        input.setPadding(18, 15, 18, 15);
        input.setBackground(shape(panel, 18));
        root.addView(input, new LinearLayout.LayoutParams(-1, 60));

        space(15);

        TextView generate = label("✦  إنشاء الزخارف", 17, white, true);
        generate.setGravity(Gravity.CENTER);
        generate.setBackground(shape(blue, 18));
        generate.setPadding(15, 15, 15, 15);
        root.addView(generate);

        space(25);

        root.addView(label("نتائج الزخرفة", 19, white, true));

        space(12);

        results = new LinearLayout(this);
        results.setOrientation(LinearLayout.VERTICAL);
        root.addView(results);

        generate.setOnClickListener(v -> generateStyles());

        space(25);

        TextView footer = label("TIRI  •  CREATE YOUR STYLE", 11, muted, true);
        footer.setGravity(Gravity.CENTER);
        root.addView(footer);

        setContentView(scroll);
    }

    void generateStyles() {
        String name = input.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this, "اكتب النص أولاً", Toast.LENGTH_SHORT).show();
            return;
        }

        results.removeAllViews();

        String[] styles = {
            "『 " + name + " 』",
            "꧁ " + name + " ꧂",
            "★彡 " + name + " 彡★",
            "𓆩 " + name + " 𓆪",
            "【 " + name + " 】",
            "༺ " + name + " ༻",
            "✧･ﾟ " + name + " ﾟ･✧",
            "◥ " + name + " ◤"
        };

        for (String style : styles) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(14, 12, 14, 12);
            row.setBackground(shape(panel, 16));

            LinearLayout.LayoutParams rp =
                new LinearLayout.LayoutParams(-1, -2);
            rp.bottomMargin = 10;

            TextView result = label(style, 16, white, true);
            result.setGravity(Gravity.CENTER_VERTICAL);
            row.addView(result, new LinearLayout.LayoutParams(0, 48, 1));

            TextView copy = label("نسخ", 13, blue, true);
            copy.setGravity(Gravity.CENTER);
            copy.setPadding(12, 8, 12, 8);
            copy.setOnClickListener(v -> copyText(style));

            row.addView(copy);
            results.addView(row, rp);
        }
    }

    void copyText(String value) {
        ClipboardManager clipboard =
            (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);

        clipboard.setPrimaryClip(ClipData.newPlainText("TIRI", value));

        Toast.makeText(this, "تم النسخ ✓", Toast.LENGTH_SHORT).show();
    }
}
