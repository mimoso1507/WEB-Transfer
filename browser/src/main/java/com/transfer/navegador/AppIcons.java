package com.transfer.navegador;

import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.content.Context;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.util.Base64;

import java.io.ByteArrayOutputStream;

/** Icono de cada app creada con CrearApp: el de la pagina ("fav:...") o un emoji/bandera. Sin icono = letra. */
final class AppIcons {
    private AppIcons() {}

    static final String[] EMOJIS = ("\uD83C\uDF10 \uD83C\uDFE0 \uD83D\uDCC1 \uD83D\uDCC2 \uD83C\uDFAC \uD83C\uDFB5 \uD83C\uDFAE \uD83D\uDCFA \uD83D\uDCF7 \uD83D\uDCF8 \uD83D\uDCDA \uD83D\uDCD6 \uD83D\uDCDD \uD83D\uDCBC "
            + "\uD83D\uDCBB \uD83D\uDCF1 \uD83D\uDD0D \uD83D\uDD25 \u2B50 \u2764\uFE0F \uD83D\uDC9B \uD83D\uDC9A \uD83D\uDC99 \uD83D\uDC9C \uD83C\uDF1F \u26A1 \u2600\uFE0F \uD83C\uDF19 \u2601\uFE0F \uD83C\uDF08 "
            + "\uD83C\uDF55 \uD83C\uDF54 \uD83C\uDF5F \uD83C\uDF70 \u2615 \uD83C\uDF7A \uD83C\uDF4E \uD83C\uDF4C \uD83C\uDF53 \uD83C\uDF3D \uD83D\uDE00 \uD83D\uDE0E \uD83D\uDE0D \uD83E\uDD29 \uD83D\uDE02 \uD83E\uDD73 "
            + "\uD83D\uDC36 \uD83D\uDC31 \uD83D\uDC3C \uD83E\uDD81 \uD83D\uDC38 \uD83E\uDD8B \uD83D\uDC20 \uD83E\uDD84 \uD83C\uDF32 \uD83C\uDF3B \uD83C\uDF39 \uD83C\uDF3A \uD83D\uDE97 \u2708\uFE0F \uD83D\uDE80 \u26BD "
            + "\uD83C\uDFC0 \uD83C\uDFAF \uD83C\uDFA8 \uD83C\uDFA4 \uD83C\uDFA7 \uD83D\uDCB0 \uD83D\uDED2 \uD83D\uDD12 \uD83D\uDD11 \uD83D\uDD27 \u2699\uFE0F \uD83D\uDCE1 \uD83D\uDCE5 \uD83D\uDCE4 \uD83D\uDCC5 \u23F0 \uD83C\uDF93 \uD83C\uDFE6 \uD83C\uDFE5 \u26EA").split(" ");

    static final String[] FLAG_CODES = ("CR US MX ES AR CO CL PE VE EC UY PY BO PA GT HN SV NI CU DO PR BR CA GB FR DE IT PT NL JP CN KR IN RU AU").split(" ");

    static String flag(String cc) {
        StringBuilder sb = new StringBuilder();
        for (char c : cc.toCharArray()) sb.appendCodePoint(0x1F1E6 + (c - 'A'));
        return sb.toString();
    }

    static String get(SharedPreferences p, String url) {
        String s = p.getString("icono:" + url, "");
        return s.isEmpty() ? null : s;
    }

    static void set(SharedPreferences p, String url, String spec) {
        SharedPreferences.Editor e = p.edit();
        if (spec == null || spec.isEmpty()) e.remove("icono:" + url); else e.putString("icono:" + url, spec);
        e.apply();
    }

    static boolean isFav(String spec) { return spec != null && spec.startsWith("fav:"); }

    static String favSpec(Bitmap b) {
        try {
            Bitmap s = Bitmap.createScaledBitmap(b, 96, 96, true);
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            s.compress(Bitmap.CompressFormat.PNG, 100, o);
            return "fav:" + Base64.encodeToString(o.toByteArray(), Base64.NO_WRAP);
        } catch (Exception e) {
            return null;
        }
    }

    static Bitmap favBitmap(String spec) {
        try {
            byte[] d = Base64.decode(spec.substring(4), Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(d, 0, d.length);
        } catch (Exception e) {
            return null;
        }
    }

    /** Vista cuadrada del icono de una app: icono de la pagina, emoji/bandera, o la letra inicial sobre azul. */
    static View iconView(Context c, SharedPreferences p, String url, String name, int px) {
        String spec = get(p, url);
        Bitmap bmp = isFav(spec) ? favBitmap(spec) : null;
        if (bmp != null) {
            ImageView iv = new ImageView(c);
            iv.setImageBitmap(bmp);
            iv.setBackgroundColor(Color.WHITE);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iv.setPadding(px / 12, px / 12, px / 12, px / 12);
            return iv;
        }
        boolean emoji = spec != null && !isFav(spec);
        TextView t = new TextView(c);
        t.setText(emoji ? spec : (name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase()));
        t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, px * 0.62f);
        t.setTextColor(emoji ? Color.BLACK : Color.WHITE);
        t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        t.setGravity(Gravity.CENTER);
        t.setIncludeFontPadding(false);
        t.setBackgroundColor(emoji ? Color.WHITE : Color.parseColor("#1E5BD8"));
        return t;
    }
}
