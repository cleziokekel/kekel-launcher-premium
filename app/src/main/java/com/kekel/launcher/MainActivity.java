package com.kekel.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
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
    private final int BLACK = Color.rgb(5,5,5);
    private final int CARD = Color.rgb(20,20,20);

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(BLACK);
        getWindow().setNavigationBarColor(BLACK);

        buildScreen();
    }

    private GradientDrawable shape(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(25);
        d.setStroke(2, GOLD);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);

        if (bold) {
            t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }

        return t;
    }

    private void buildScreen() {

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BLACK);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18,25,18,30);

        scroll.addView(root);
        setContentView(scroll);

        // LOGO
        ImageView logo = new ImageView(this);

        int logoId = getResources().getIdentifier(
            "kekel_logo",
            "drawable",
            getPackageName()
        );

        if (logoId != 0) {
            logo.setImageResource(logoId);
        }

        logo.setAdjustViewBounds(true);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);

        LinearLayout.LayoutParams logoParams =
            new LinearLayout.LayoutParams(190,190);

        logoParams.gravity = Gravity.CENTER;
        root.addView(logo, logoParams);

        // NOME DA BARBEARIA
        TextView brand = text(
            "KEKEL BARBEARIA",
            25,
            GOLD,
            true
        );

        root.addView(brand);

        root.addView(text(
            "DESDE 1994",
            13,
            WHITE,
            true
        ));

        // RELÓGIO
        TextView clock = text(
            new SimpleDateFormat("HH:mm", Locale.getDefault())
                .format(new Date()),
            48,
            WHITE,
            true
        );

        clock.setPadding(0,25,0,0);
        root.addView(clock);

        TextView date = text(
            new SimpleDateFormat(
                "EEEE, d 'de' MMMM",
                new Locale("pt","BR")
            ).format(new Date()),
            14,
            GOLD,
            false
        );

        root.addView(date);

        // APLICATIVOS
        TextView section = text(
            "SEUS APLICATIVOS",
            16,
            GOLD,
            true
        );

        section.setGravity(Gravity.LEFT);
        section.setPadding(5,35,0,15);
        root.addView(section);

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(3);
        root.addView(grid);

        PackageManager pm = getPackageManager();

        Intent query = new Intent(Intent.ACTION_MAIN);
        query.addCategory(Intent.CATEGORY_LAUNCHER);

        List<ResolveInfo> apps =
            pm.queryIntentActivities(query, 0);

        Collections.sort(apps, (a,b) ->
            String.valueOf(a.loadLabel(pm))
            .compareToIgnoreCase(
                String.valueOf(b.loadLabel(pm))
            )
        );

        for (ResolveInfo app : apps) {

            String pkg = app.activityInfo.packageName;

            if (pkg.equals(getPackageName())) {
                continue;
            }

            LinearLayout tile = new LinearLayout(this);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setGravity(Gravity.CENTER);
            tile.setPadding(5,12,5,12);
            tile.setBackground(shape(CARD));

            GridLayout.LayoutParams params =
                new GridLayout.LayoutParams();

            params.width = 0;
            params.height = 120;
            params.columnSpec =
                GridLayout.spec(GridLayout.UNDEFINED, 1f);

            params.setMargins(5,5,5,5);

            tile.setLayoutParams(params);

            ImageView icon = new ImageView(this);

            try {
                icon.setImageDrawable(app.loadIcon(pm));
            } catch (Exception ignored) {}

            tile.addView(
                icon,
                new LinearLayout.LayoutParams(45,45)
            );

            TextView label = text(
                String.valueOf(app.loadLabel(pm)),
                11,
                WHITE,
                false
            );

            label.setMaxLines(2);
            label.setPadding(2,8,2,0);

            tile.addView(label);

            tile.setOnClickListener(v -> {

                Intent launch =
                    pm.getLaunchIntentForPackage(pkg);

                if (launch != null) {
                    startActivity(launch);
                }
            });

            grid.addView(tile);
        }

        // RODAPÉ
        TextView footer = text(
            "KEKEL BARBEARIA • PREMIUM",
            11,
            GOLD,
            true
        );

        footer.setPadding(0,30,0,0);
        root.addView(footer);
    }
}
