package com.kekel.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ApplicationInfo;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private final int GOLD = Color.rgb(201,166,75);
    private final int WHITE = Color.rgb(245,241,230);
    private LinearLayout root;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.rgb(5,5,5));
        getWindow().setNavigationBarColor(Color.rgb(5,5,5));
        buildScreen();
    }

    private GradientDrawable shape(int color, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(24);
        d.setStroke(2, stroke);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.rgb(5,5,5));
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20, 22, 20, 28);
        scroll.addView(root);
        setContentView(scroll);

        ImageView logo = new ImageView(this);
        int id = getResources().getIdentifier("kekel_logo", "drawable", getPackageName());
        if (id != 0) logo.setImageResource(id);
        logo.setAdjustViewBounds(true);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(190,190);
        lp.gravity = Gravity.CENTER;
        logo.setLayoutParams(lp);
        root.addView(logo);

        TextView brand = text("KEKEL BARBEARIA", 24, GOLD, true);
        brand.setPadding(0,12,0,2); root.addView(brand);
        root.addView(text("DESDE 1994", 13, WHITE, true));
        TextView clock = text(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date()), 38, WHITE, true);
        clock.setPadding(0,22,0,0); root.addView(clock);
        root.addView(text(new SimpleDateFormat("EEEE, d 'de' MMMM", new Locale("pt","BR")).format(new Date()), 14, GOLD, false));

        TextView section = text("SEUS APLICATIVOS", 15, GOLD, true);
        section.setGravity(Gravity.LEFT); section.setPadding(4,30,0,14); root.addView(section);

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(3);
        root.addView(grid);
        PackageManager pm = getPackageManager();
        Intent query = new Intent(Intent.ACTION_MAIN, null);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = pm.queryIntentActivities(query, 0);
        Collections.sort(apps, (a,b) -> String.valueOf(a.loadLabel(pm)).compareToIgnoreCase(String.valueOf(b.loadLabel(pm))));
        for (ResolveInfo app : apps) {
            String pkg = app.activityInfo.packageName;
            if (pkg.equals(getPackageName())) continue;
            LinearLayout tile = new LinearLayout(this);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setGravity(Gravity.CENTER);
            tile.setPadding(7,12,7,12);
            tile.setBackground(shape(Color.rgb(18,18,18), GOLD));
            GridLayout.LayoutParams glp = new GridLayout.LayoutParams();
            glp.width = 0; glp.height = 116; glp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            glp.setMargins(5,5,5,5);
            tile.setLayoutParams(glp);
            ImageView icon = new ImageView(this);
            try { icon.setImageDrawable(app.loadIcon(pm)); } catch(Exception ignored) {}
            tile.addView(icon, new LinearLayout.LayoutParams(42,42));
            TextView label = text(String.valueOf(app.loadLabel(pm)), 11, WHITE, false);
            label.setMaxLines(2); label.setPadding(2,8,2,0);
            tile.addView(label);
            tile.setOnClickListener(v -> {
                Intent launch = pm.getLaunchIntentForPackage(pkg);
                if (launch != null) startActivity(launch);
            });
            grid.addView(tile);
        }
        TextView footer = text("KEKEL BARBEARIA  •  PREMIUM", 10, GOLD, true);
        footer.setPadding(0,28,0,0); root.addView(footer);
    }
}
