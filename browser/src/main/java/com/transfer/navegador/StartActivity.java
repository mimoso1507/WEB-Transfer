package com.transfer.navegador;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Pantalla inicial: pregunta que herramienta usar (Navegador o Archivos). */
public class StartActivity extends Activity {

    private int dp(float v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        boolean wide = getResources().getDisplayMetrics().widthPixels > getResources().getDisplayMetrics().heightPixels;

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER);
        page.setBackgroundColor(Color.parseColor("#F4F6FA"));
        page.setPadding(dp(24), dp(24), dp(24), dp(24));

        TextView title = new TextView(this);
        title.setText("¿Qué quieres usar?");
        title.setTextSize(26);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Color.parseColor("#1b2333"));
        title.setGravity(Gravity.CENTER);
        page.addView(title, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(wide ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        row.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(wide ? ViewGroup.LayoutParams.MATCH_PARENT : ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(24);
        page.addView(row, rlp);

        View web = card("🌐", "Navegador", "Abrir apps de tu red y páginas web", MainActivity.class);
        View files = card("\uD83D\uDCC2", "Archivos", "Ver, copiar, borrar, instalar apps y reproducir", FilesActivity.class);
        View transfer = card("\uD83D\uDD04", "Transfer", "Compartir archivos con otros equipos por Wi-Fi", TransferActivity.class);
        View links = card("\uD83D\uDD17", "Links", "Todos tus accesos directos con iconos grandes", LinksActivity.class);
        for (View v : new View[]{web, files, transfer, links}) {
            LinearLayout.LayoutParams clp = wide ? new LinearLayout.LayoutParams(0, dp(220), 1)
                    : new LinearLayout.LayoutParams(dp(280), dp(150));
            clp.setMargins(dp(10), dp(10), dp(10), dp(10));
            row.addView(v, clp);
        }
        addShortcuts(page);
        TextView ver = new TextView(this);
        try {
            android.content.pm.PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            ver.setText("Versión " + pi.versionName + "  (compilación " + pi.versionCode + ")");
        } catch (Exception e) {
            ver.setText("");
        }
        ver.setTextSize(14);
        ver.setTextColor(Color.parseColor("#566078"));
        ver.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        vlp.topMargin = dp(12);
        page.addView(ver, vlp);
        android.widget.ScrollView sv = new android.widget.ScrollView(this);
        sv.setFillViewport(true);
        sv.setBackgroundColor(Color.parseColor("#F4F6FA"));
        sv.addView(page, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(sv);
        web.requestFocus();
    }

    /** Fila con los accesos directos guardados: se abren directo en el navegador (sirve en TV y en moviles). */
    private void addShortcuts(LinearLayout page) {
        String raw = getSharedPreferences("navegador", MODE_PRIVATE).getString("accesos", "");
        java.util.List<String[]> list = new java.util.ArrayList<>();
        for (String line : raw.split("\n")) {
            if (line.isEmpty()) continue;
            int t = line.indexOf('\t');
            list.add(t < 0 ? new String[]{line, ""} : new String[]{line.substring(0, t), line.substring(t + 1)});
        }
        if (list.isEmpty()) return;
        TextView label = new TextView(this);
        label.setText("Mis accesos directos");
        label.setTextSize(18);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        label.setTextColor(Color.parseColor("#3b4660"));
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = dp(16);
        page.addView(label, llp);
        android.widget.HorizontalScrollView scroll = new android.widget.HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (final String[] f : list) {
            String name = f[1].isEmpty() ? f[0] : f[1];
            LinearLayout tile = new LinearLayout(this);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setGravity(Gravity.CENTER);
            tile.setBackgroundResource(R.drawable.card_bg);
            tile.setFocusable(true);
            tile.setClickable(true);
            tile.setPadding(dp(12), dp(10), dp(12), dp(10));
            String spec = getSharedPreferences("navegador", MODE_PRIVATE).getString("icono:" + f[0], "");
            View icon;
            if (spec.startsWith("fav:") && AppIcons.favBitmap(spec) != null) {
                android.widget.ImageView iv = new android.widget.ImageView(this);
                iv.setImageBitmap(AppIcons.favBitmap(spec));
                iv.setBackgroundColor(Color.WHITE);
                iv.setPadding(dp(4), dp(4), dp(4), dp(4));
                icon = iv;
            } else {
                TextView ic = new TextView(this);
                boolean emoji = !spec.isEmpty() && !spec.startsWith("fav:");
                ic.setText(emoji ? spec : name.substring(0, 1).toUpperCase());
                ic.setTextSize(26);
                ic.setTypeface(Typeface.DEFAULT_BOLD);
                ic.setTextColor(emoji ? Color.BLACK : Color.WHITE);
                ic.setGravity(Gravity.CENTER);
                ic.setBackgroundColor(emoji ? Color.WHITE : Color.parseColor("#1E5BD8"));
                icon = ic;
            }
            tile.addView(icon, new LinearLayout.LayoutParams(dp(48), dp(48)));
            TextView n = new TextView(this);
            n.setText(name);
            n.setTextSize(14);
            n.setMaxLines(2);
            n.setEllipsize(android.text.TextUtils.TruncateAt.END);
            n.setGravity(Gravity.CENTER);
            n.setTextColor(Color.parseColor("#1b2333"));
            tile.addView(n, new LinearLayout.LayoutParams(dp(110), ViewGroup.LayoutParams.WRAP_CONTENT));
            tile.setOnClickListener(v -> startActivity(new Intent(this, MainActivity.class)
                    .setAction(Intent.ACTION_VIEW).setData(android.net.Uri.parse(f[0]))));
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tlp.setMargins(dp(6), dp(6), dp(6), dp(6));
            row.addView(tile, tlp);
        }
        scroll.addView(row);
        page.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        recreate(); // vuelve a leer los accesos directos si se cambiaron en el navegador
    }

    private View card(String icon, String name, String what, final Class<?> target) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setGravity(Gravity.CENTER);
        c.setBackgroundResource(R.drawable.card_bg);
        c.setFocusable(true);
        c.setClickable(true);
        c.setPadding(dp(16), dp(16), dp(16), dp(16));
        c.setOnClickListener(v -> startActivity(new Intent(this, target)));

        TextView i = new TextView(this);
        i.setText(icon);
        i.setTextSize(48);
        i.setGravity(Gravity.CENTER);
        c.addView(i);

        TextView n = new TextView(this);
        n.setText(name);
        n.setTextSize(22);
        n.setTypeface(Typeface.DEFAULT_BOLD);
        n.setTextColor(Color.parseColor("#1b2333"));
        n.setGravity(Gravity.CENTER);
        c.addView(n);

        TextView w = new TextView(this);
        w.setText(what);
        w.setTextSize(15);
        w.setTextColor(Color.parseColor("#566078"));
        w.setGravity(Gravity.CENTER);
        c.addView(w);
        return c;
    }
}
