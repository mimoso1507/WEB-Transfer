package com.transfer.navegador;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** Links: todos los accesos directos (apps creadas con CrearApp) con iconos grandes, repartidos por toda la pantalla. */
public class LinksActivity extends Activity {

    private int dp(float v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        build();
    }

    @Override
    protected void onResume() {
        super.onResume();
        build(); // por si se agregaron o quitaron accesos en el navegador
    }

    private List<String[]> load(SharedPreferences prefs) {
        List<String[]> out = new ArrayList<>();
        for (String line : prefs.getString("accesos", "").split("\n")) {
            if (line.isEmpty()) continue;
            int t = line.indexOf('\t');
            out.add(t < 0 ? new String[]{line, ""} : new String[]{line.substring(0, t), line.substring(t + 1)});
        }
        return out;
    }

    private void build() {
        SharedPreferences prefs = getSharedPreferences("navegador", MODE_PRIVATE);
        List<String[]> list = load(prefs);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#F4F6FA"));
        root.setPadding(dp(10), dp(10), dp(10), dp(10));

        TextView head = new TextView(this);
        head.setText("Links  (" + list.size() + ")");
        head.setTextSize(20);
        head.setTypeface(Typeface.DEFAULT_BOLD);
        head.setTextColor(Color.parseColor("#1b2333"));
        head.setPadding(dp(6), 0, 0, dp(6));
        root.addView(head);

        if (list.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("Todavia no hay links.\n\nAbre una pagina en el Navegador y toca \"＋ CrearApp\" para agregarla aqui.");
            empty.setTextSize(20);
            empty.setGravity(Gravity.CENTER);
            empty.setTextColor(Color.parseColor("#566078"));
            root.addView(empty, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
            View open = card(prefs, "", "Abrir el Navegador", null);
            root.addView(open, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(90)));
            setContentView(root);
            open.requestFocus();
            return;
        }

        // Espacio disponible: toda la pantalla menos el titulo y los margenes.
        DisplayMetrics dm = getResources().getDisplayMetrics();
        float availW = dm.widthPixels - dp(20);
        float availH = dm.heightPixels - dp(20) - dp(46) - dp(24);
        int n = list.size(), bestCols = 1;
        float bestSize = -1;
        for (int cols = 1; cols <= n; cols++) {
            int rows = (n + cols - 1) / cols;
            float size = Math.min(availW / cols, availH / rows); // lado del cuadro mas grande que cabe
            if (size > bestSize + 0.5f) { bestSize = size; bestCols = cols; }
        }
        int cols = bestCols, rows = (n + cols - 1) / cols;

        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        int idx = 0;
        View first = null;
        for (int r = 0; r < rows; r++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < cols; c++) {
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1);
                lp.setMargins(dp(4), dp(4), dp(4), dp(4));
                if (idx < n) {
                    String[] f = list.get(idx++);
                    View t = card(prefs, f[0], f[1].isEmpty() ? f[0] : f[1], (int) (Math.min(availW / cols, availH / rows) * 0.5f));
                    if (first == null) first = t;
                    row.addView(t, lp);
                } else {
                    row.addView(new View(this), lp); // hueco para que las filas queden parejas
                }
            }
            grid.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        }
        root.addView(grid, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        setContentView(root);
        if (first != null) first.requestFocus();
    }

    /** Un cuadro: icono grande + nombre. url vacio = abre el navegador. */
    private View card(SharedPreferences prefs, final String url, String name, Integer iconPx) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setGravity(Gravity.CENTER);
        c.setBackgroundResource(R.drawable.card_bg);
        c.setFocusable(true);
        c.setClickable(true);
        c.setPadding(dp(6), dp(6), dp(6), dp(6));
        int px = iconPx == null ? dp(48) : Math.max(dp(40), iconPx);
        if (!url.isEmpty()) c.addView(AppIcons.iconView(this, prefs, url, name, px), new LinearLayout.LayoutParams(px, px));
        TextView n = new TextView(this);
        n.setText(name);
        n.setTextSize(TypedValue.COMPLEX_UNIT_PX, Math.max(dp(14), Math.min(dp(24), px * 0.2f)));
        n.setTypeface(Typeface.DEFAULT_BOLD);
        n.setTextColor(Color.parseColor("#1b2333"));
        n.setGravity(Gravity.CENTER);
        n.setMaxLines(2);
        n.setEllipsize(android.text.TextUtils.TruncateAt.END);
        n.setPadding(0, url.isEmpty() ? 0 : dp(6), 0, 0);
        c.addView(n, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        c.setOnClickListener(v -> {
            Intent i = new Intent(this, MainActivity.class);
            if (!url.isEmpty()) i.setAction(Intent.ACTION_VIEW).setData(Uri.parse(url));
            startActivity(i);
        });
        return c;
    }
}
