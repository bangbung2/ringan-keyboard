package com.ringan.keyboard;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;

public final class Prefs {

    private static final String NAME = "ringan_prefs";
    public static final String KEY_SOURCE = "source_lang";
    public static final String KEY_TARGET = "target_lang";
    public static final String KEY_KB = "kb_lang";
    public static final String KEY_FONT = "font_size";
    public static final String KEY_FLOAT = "float_kb";
    public static final String KEY_CLIPS = "clip_history";
    public static final String KEY_SNIPPETS = "snippets";

    private static final int MAX_CLIPS = 20;

    public static SharedPreferences get(Context c) {
        return c.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    public static String source(Context c) {
        return get(c).getString(KEY_SOURCE, "auto");
    }

    public static String target(Context c) {
        return get(c).getString(KEY_TARGET, "id");
    }

    public static String kbLang(Context c) {
        return get(c).getString(KEY_KB, "latin");
    }

    /** 0 = kecil, 1 = normal, 2 = besar, 3 = ekstra besar. */
    public static int fontSize(Context c) {
        int v = get(c).getInt(KEY_FONT, 1);
        if (v < 0) v = 0;
        if (v > 3) v = 3;
        return v;
    }

    public static void setFontSize(Context c, int v) {
        get(c).edit().putInt(KEY_FONT, v).apply();
    }

    public static boolean isFloat(Context c) {
        return get(c).getBoolean(KEY_FLOAT, false);
    }

    public static void setFloat(Context c, boolean v) {
        get(c).edit().putBoolean(KEY_FLOAT, v).apply();
    }

    // ---------- papan klip ----------

    public static List<String> clips(Context c) {
        List<String> out = new ArrayList<String>();
        String raw = get(c).getString(KEY_CLIPS, "[]");
        try {
            JSONArray a = new JSONArray(raw);
            for (int i = 0; i < a.length(); i++) {
                String s = a.optString(i, null);
                if (s != null && s.length() > 0) out.add(s);
            }
        } catch (Throwable ignore) {
        }
        return out;
    }

    public static void saveClips(Context c, List<String> list) {
        JSONArray a = new JSONArray();
        for (int i = 0; i < list.size() && i < MAX_CLIPS; i++) a.put(list.get(i));
        get(c).edit().putString(KEY_CLIPS, a.toString()).apply();
    }

    public static void addClip(Context c, String s) {
        if (s == null) return;
        String v = s.trim();
        if (v.length() == 0) return;
        if (v.length() > 2000) v = v.substring(0, 2000);
        List<String> list = clips(c);
        for (int i = list.size() - 1; i >= 0; i--) {
            if (list.get(i).equals(v)) list.remove(i);
        }
        list.add(0, v);
        saveClips(c, list);
    }

    public static void removeClip(Context c, String s) {
        List<String> list = clips(c);
        list.remove(s);
        saveClips(c, list);
    }

    public static void clearClips(Context c) {
        get(c).edit().putString(KEY_CLIPS, "[]").apply();
    }

    // ---------- balas cepat (kata kunci -> teks) ----------

    public static List<String[]> snippets(Context c) {
        List<String[]> out = new ArrayList<String[]>();
        String raw = get(c).getString(KEY_SNIPPETS, "[]");
        try {
            JSONArray a = new JSONArray(raw);
            for (int i = 0; i < a.length(); i++) {
                JSONArray pair = a.optJSONArray(i);
                if (pair == null || pair.length() < 2) continue;
                String k = pair.optString(0, "");
                String v = pair.optString(1, "");
                if (k.length() > 0 && v.length() > 0) out.add(new String[]{k, v});
            }
        } catch (Throwable ignore) {
        }
        return out;
    }

    public static void saveSnippets(Context c, List<String[]> list) {
        JSONArray a = new JSONArray();
        try {
            for (String[] s : list) {
                JSONArray pair = new JSONArray();
                pair.put(s[0]);
                pair.put(s[1]);
                a.put(pair);
            }
        } catch (Throwable ignore) {
        }
        get(c).edit().putString(KEY_SNIPPETS, a.toString()).apply();
    }

    private Prefs() {
    }
}
