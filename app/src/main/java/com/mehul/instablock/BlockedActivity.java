package com.mehul.instablock;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Full-screen "blocked" page shown instead of Instagram. */
public class BlockedActivity extends Activity {

    static final String EXTRA_REASON = "reason";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        float d = getResources().getDisplayMetrics().density;

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER);
        col.setBackgroundColor(Color.parseColor("#121212"));
        int pad = (int) (32 * d);
        col.setPadding(pad, pad, pad, pad);

        TextView icon = new TextView(this);
        icon.setText("\uD83D\uDEAB"); // 🚫
        icon.setTextSize(72);
        icon.setGravity(Gravity.CENTER);
        col.addView(icon);

        TextView title = new TextView(this);
        title.setText("Instagram is blocked");
        title.setTextColor(Color.WHITE);
        title.setTextSize(26);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, (int) (16 * d), 0, (int) (8 * d));
        col.addView(title);

        String reason = getIntent().getStringExtra(EXTRA_REASON);
        TextView sub = new TextView(this);
        sub.setText(reason != null ? reason : "Go do something better \uD83D\uDCAA");
        sub.setTextColor(Color.parseColor("#B0B0B0"));
        sub.setTextSize(16);
        sub.setGravity(Gravity.CENTER);
        col.addView(sub);

        Button home = new Button(this);
        home.setText("Go to home screen");
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = (int) (32 * d);
        home.setLayoutParams(lp);
        home.setOnClickListener(v -> goHome());
        col.addView(home);

        setContentView(col);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        goHome();
    }

    private void goHome() {
        startActivity(new Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_HOME)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        finish();
    }
}
