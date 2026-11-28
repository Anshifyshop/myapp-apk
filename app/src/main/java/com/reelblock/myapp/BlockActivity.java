package com.reelblock.myapp;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Full-screen "limit reached" screen shown instead of a locked app. */
public class BlockActivity extends Activity {
    TextView title, msg;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        float d = getResources().getDisplayMetrics().density;
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.parseColor("#0F1115"));
        root.setPadding((int) (24 * d), 0, (int) (24 * d), 0);

        title = new TextView(this);
        title.setTextSize(30);
        title.setTextColor(Color.parseColor("#FF3B5C"));
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        msg = new TextView(this);
        msg.setTextSize(16);
        msg.setTextColor(Color.parseColor("#C5CAD6"));
        msg.setGravity(Gravity.CENTER);
        msg.setPadding(0, (int) (10 * d), 0, (int) (28 * d));
        root.addView(msg);

        TextView btn = new TextView(this);
        btn.setText("OK, go home");
        btn.setTextSize(16);
        btn.setTextColor(Color.WHITE);
        btn.setTypeface(null, Typeface.BOLD);
        btn.setGravity(Gravity.CENTER);
        GradientDrawable g = new GradientDrawable();
        g.setColor(Color.parseColor("#FF3B5C"));
        g.setCornerRadius(12 * d);
        btn.setBackground(g);
        btn.setPadding((int) (32 * d), (int) (14 * d), (int) (32 * d), (int) (14 * d));
        btn.setOnClickListener(new android.view.View.OnClickListener() { public void onClick(android.view.View v) { home(); } });
        root.addView(btn);

        setContentView(root);
        bind(getIntent());
    }

    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        setIntent(i);
        bind(i);
    }

    void bind(Intent i) {
        String a = i == null ? null : i.getStringExtra("app");
        String m = i == null ? null : i.getStringExtra("msg");
        title.setText((a == null ? "App" : a) + " is locked");
        msg.setText(m == null ? "Limit reached." : m);
    }

    void home() {
        startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        finish();
    }

    @Override
    public void onBackPressed() { home(); }
}
