package com.ringan.keyboard;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class Prefs {

    private static final String NAME = "ringan_prefs";
    public static final String KEY_SOURCE = "source_lang";
    public static final String KEY_TARGET = "target_lang";
    public static final String KEY_KB = "kb_lang";
    public static final String KEY_KB_LIST = "kb_enabled";
    public static final String KEY_FONT = "font_size";
    public static final String KEY_KB_H = "kb_height";
    public static final String KEY_KB_W = "kb_width";
    public static final String KEY_FLOAT = "float_kb";
    public static final String KEY_LONG_SYM = "long_sym";
    public static final String KEY_CLIPS = "clip_history";
    public static final String KEY_SNIPPETS = "snippets";

    private static final int MAX_CLIPS = 20;
    private static final int MAX_PINNED = 50;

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

    public static void setKbLang(Context c, String code) {
        get(c).edit().putString(KEY_KB, code).apply();
    }

    /** Layout keyboard yang dipilih untuk diputar lewat tombol 🌐. */
    public static List<String> kbEnabled(Context c) {
        List<String> out = new ArrayList<String>();
        String raw = get(c).getString(KEY_KB_LIST, "");
        if (raw != null && raw.length() > 0) {
            for (String s : raw.split(",")) {
                String v = s.trim();
                if (v.length() > 0 && !out.contains(v)) out.add(v);
            }
        }
        if (out.isEmpty()) out.add(kbLang(c));
        return out;
    }

    public static void setKbEnabled(Context c, List<String> list) {
        StringBuilder sb = new StringBuilder();
        for (String s : list) {
            if (s == null || s.length() == 0) continue;
            if (sb.length() > 0) sb.append(',');
            sb.append(s);
        }
        get(c).edit().putString(KEY_KB_LIST, sb.toString()).apply();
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

    /** Tinggi keyboard dalam persen (75–160, bawaan 100). */
    public static int kbHeight(Context c) {
        int v = get(c).getInt(KEY_KB_H, 100);
        if (v < 75) v = 75;
        if (v > 160) v = 160;
        return v;
    }

    public static void setKbHeight(Context c, int v) {
        get(c).edit().putInt(KEY_KB_H, v).apply();
    }

    /** Lebar keyboard dalam persen layar (70–100, bawaan 100). */
    public static int kbWidth(Context c) {
        int v = get(c).getInt(KEY_KB_W, 100);
        if (v < 70) v = 70;
        if (v > 100) v = 100;
        return v;
    }

    public static void setKbWidth(Context c, int v) {
        get(c).edit().putInt(KEY_KB_W, v).apply();
    }

    public static boolean isFloat(Context c) {
        return get(c).getBoolean(KEY_FLOAT, false);
    }

    public static void setFloat(Context c, boolean v) {
        get(c).edit().putBoolean(KEY_FLOAT, v).apply();
    }

    /** Tekan lama tombol huruf untuk simbol (@ # $ % …). */
    public static boolean longSym(Context c) {
        return get(c).getBoolean(KEY_LONG_SYM, false);
    }

    public static void setLongSym(Context c, boolean v) {
        get(c).edit().putBoolean(KEY_LONG_SYM, v).apply();
    }

    // ---------- papan klip ----------

    private static final class Clip {
        final String text;
        boolean pinned;

        Clip(String text, boolean pinned) {
            this.text = text;
            this.pinned = pinned;
        }
    }

    private static List<Clip> loadClips(Context c) {
        List<Clip> out = new ArrayList<Clip>();
        String raw = get(c).getString(KEY_CLIPS, "[]");
        try {
            JSONArray a = new JSONArray(raw);
            for (int i = 0; i < a.length(); i++) {
                Object o = a.opt(i);
                if (o instanceof String) {
                    String s = (String) o;
                    if (s.length() > 0) out.add(new Clip(s, false));
                } else if (o instanceof JSONObject) {
                    JSONObject j = (JSONObject) o;
                    String s = j.optString("t", "");
                    if (s.length() > 0) out.add(new Clip(s, j.optBoolean("p", false)));
                }
            }
        } catch (Throwable ignore) {
        }
        return out;
    }

    private static void saveClips(Context c, List<Clip> list) {
        JSONArray a = new JSONArray();
        for (Clip cl : list) {
            try {
                JSONObject j = new JSONObject();
                j.put("t", cl.text);
                j.put("p", cl.pinned);
                a.put(j);
            } catch (Throwable ignore) {
            }
        }
        get(c).edit().putString(KEY_CLIPS, a.toString()).apply();
    }

    /** Teks papan klip: yang disematkan (pin) tampil lebih dulu. */
    public static List<String> clips(Context c) {
        List<String> out = new ArrayList<String>();
        List<Clip> list = loadClips(c);
        for (Clip cl : list) if (cl.pinned) out.add(cl.text);
        for (Clip cl : list) if (!cl.pinned) out.add(cl.text);
        return out;
    }

    /** Teks + status pin: [0] teks, [1] "1" bila disematkan. */
    public static List<String[]> clipsInfo(Context c) {
        List<String[]> out = new ArrayList<String[]>();
        List<Clip> list = loadClips(c);
        for (Clip cl : list) if (cl.pinned) out.add(new String[]{cl.text, "1"});
        for (Clip cl : list) if (!cl.pinned) out.add(new String[]{cl.text, "0"});
        return out;
    }

    public static boolean isPinned(Context c, String s) {
        for (Clip cl : loadClips(c)) {
            if (cl.text.equals(s)) return cl.pinned;
        }
        return false;
    }

    public static void setPinned(Context c, String s, boolean pinned) {
        List<Clip> list = loadClips(c);
        for (Clip cl : list) {
            if (cl.text.equals(s)) cl.pinned = pinned;
        }
        saveClips(c, list);
    }

    public static void addClip(Context c, String s) {
        if (s == null) return;
        String v = s.trim();
        if (v.length() == 0) return;
        if (v.length() > 2000) v = v.substring(0, 2000);
        List<Clip> list = loadClips(c);
        boolean wasPinned = false;
        for (int i = list.size() - 1; i >= 0; i--) {
            if (list.get(i).text.equals(v)) {
                wasPinned = list.get(i).pinned;
                list.remove(i);
            }
        }
        list.add(0, new Clip(v, wasPinned));
        // Batasi riwayat biasa saja; yang disematkan tidak ikut terhapus.
        int unpinned = 0;
        for (int i = list.size() - 1; i >= 0; i--) {
            if (list.get(i).pinned) continue;
            unpinned++;
            if (unpinned > MAX_CLIPS) list.remove(i);
        }
        int pinned = 0;
        for (int i = list.size() - 1; i >= 0; i--) {
            if (!list.get(i).pinned) continue;
            pinned++;
            if (pinned > MAX_PINNED) list.remove(i);
        }
        saveClips(c, list);
    }

    public static void removeClip(Context c, String s) {
        List<Clip> list = loadClips(c);
        for (int i = list.size() - 1; i >= 0; i--) {
            if (list.get(i).text.equals(s)) list.remove(i);
        }
        saveClips(c, list);
    }

    /** Bersihkan riwayat biasa; yang disematkan (pin) tetap disimpan. */
    public static void clearClips(Context c) {
        List<Clip> list = loadClips(c);
        for (int i = list.size() - 1; i >= 0; i--) {
            if (!list.get(i).pinned) list.remove(i);
        }
        saveClips(c, list);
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
