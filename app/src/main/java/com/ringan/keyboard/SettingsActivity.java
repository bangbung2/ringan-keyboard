package com.ringan.keyboard;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class SettingsActivity extends Activity {

    /** Pilihan bahasa keyboard (label, kode). */
    static final String[][] KB = {
            {"Latin (English/Indonesia)", "latin"},
            {"Türkçe", "tr"},
            {"العربية", "ar"},
            {"Español", "es"},
            {"Deutsch", "de"},
            {"Français", "fr"}
    };

    static final String[] FONT_NAMES = {"Kecil", "Normal", "Besar", "Ekstra besar"};

    static final String[][] LANGS = {
            {"Indonesia", "id"},
            {"English", "en"},
            {"日本語", "ja"},
            {"한국어", "ko"},
            {"中文", "zh-CN"},
            {"العربية", "ar"},
            {"Türkçe", "tr"},
            {"Español", "es"},
            {"Français", "fr"},
            {"Deutsch", "de"},
            {"Português", "pt"},
            {"Русский", "ru"},
            {"हिन्दी", "hi"},
            {"ไทย", "th"},
            {"Tiếng Việt", "vi"},
            {"Melayu", "ms"},
            {"Italiano", "it"},
            {"Nederlands", "nl"}
    };

    private LinearLayout snList;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        ScrollView sv = new ScrollView(this);
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        int p = dp(20);
        ll.setPadding(p, p, p, p);
        sv.addView(ll);

        TextView title = new TextView(this);
        title.setText("Pengaturan");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        ll.addView(title);

        // ---- bahasa keyboard ----
        ll.addView(label("Bahasa keyboard (layout)", 14));

        final Spinner spKb = new Spinner(this);
        String[] kbNames = new String[KB.length];
        int kbIdx = 0;
        String curKb = Prefs.kbLang(this);
        for (int i = 0; i < KB.length; i++) {
            kbNames[i] = KB[i][0];
            if (KB[i][1].equals(curKb)) kbIdx = i;
        }
        ArrayAdapter<String> adKb = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, kbNames);
        adKb.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spKb.setAdapter(adKb);
        spKb.setSelection(kbIdx);
        ll.addView(spKb);

        TextView noteKb = new TextView(this);
        noteKb.setText("Huruf tampil kecil saat biasa dan otomatis besar saat ⇧ / Caps Lock. "
                + "Layout Türkçe memakai aturan Turki: i → İ (tetap bertitik), ı → I. "
                + "Tekan lama tombol huruf untuk angka/aksen, tekan lama ⌫ untuk hapus cepat. "
                + "Tombol 🌐 di baris bawah = putar ke bahasa berikutnya yang dicentang di bawah.");
        noteKb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        noteKb.setAlpha(0.7f);
        noteKb.setPadding(0, dp(6), 0, 0);
        ll.addView(noteKb);

        // ---- bahasa yang diputar lewat tombol 🌐 ----
        ll.addView(label("Bahasa untuk tombol 🌐 (bisa pilih beberapa)", 16));
        TextView noteGlobe = new TextView(this);
        noteGlobe.setText("Centang bahasa yang sering dipakai (mis. Latin + Türkçe + العربية). "
                + "Tombol 🌐 di keyboard hanya memutar di antara bahasa yang dicentang ini — tidak semua layout. "
                + "Tekan lama 🌐 untuk membuka Pengaturan.");
        noteGlobe.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        noteGlobe.setAlpha(0.7f);
        ll.addView(noteGlobe);

        final List<String> kbOn = Prefs.kbEnabled(this);
        final CheckBox[] kbChecks = new CheckBox[KB.length];
        for (int i = 0; i < KB.length; i++) {
            final int idx = i;
            CheckBox cb = new CheckBox(this);
            cb.setText(KB[i][0]);
            cb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            cb.setChecked(kbOn.contains(KB[i][1]));
            cb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    List<String> next = new ArrayList<String>();
                    for (int j = 0; j < KB.length; j++) {
                        boolean on = (j == idx) ? isChecked : (kbChecks[j] != null && kbChecks[j].isChecked());
                        if (on) next.add(KB[j][1]);
                    }
                    if (next.isEmpty()) {
                        Toast.makeText(SettingsActivity.this,
                                "Minimal satu bahasa harus dicentang", Toast.LENGTH_SHORT).show();
                        buttonView.setChecked(true);
                        return;
                    }
                    Prefs.setKbEnabled(SettingsActivity.this, next);
                }
            });
            kbChecks[i] = cb;
            ll.addView(cb);
        }

        // ---- ukuran huruf ----
        ll.addView(label("Ukuran huruf keyboard", 16));

        final Spinner spFont = new Spinner(this);
        ArrayAdapter<String> adFont = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, FONT_NAMES);
        adFont.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFont.setAdapter(adFont);
        spFont.setSelection(Prefs.fontSize(this));
        ll.addView(spFont);

        // ---- tinggi & lebar keyboard ----
        ll.addView(label("Tinggi keyboard", 16));
        final String[] H_NAMES = {"Kecil (85%)", "Normal (100%)", "Tinggi (115%)", "Sangat tinggi (130%)", "Ekstra (145%)"};
        final int[] H_VALS = {85, 100, 115, 130, 145};
        final Spinner spH = new Spinner(this);
        ArrayAdapter<String> adH = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, H_NAMES);
        adH.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spH.setAdapter(adH);
        int hIdx = 1;
        int curH = Prefs.kbHeight(this);
        for (int i = 0; i < H_VALS.length; i++) if (H_VALS[i] == curH) hIdx = i;
        spH.setSelection(hIdx);
        ll.addView(spH);

        ll.addView(label("Lebar keyboard", 16));
        final String[] W_NAMES = {"Penuh (100%)", "Sedang (94%)", "Ramping (88%)", "Sempit (80%)"};
        final int[] W_VALS = {100, 94, 88, 80};
        final Spinner spW = new Spinner(this);
        ArrayAdapter<String> adW = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, W_NAMES);
        adW.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spW.setAdapter(adW);
        int wIdx = 0;
        int curW = Prefs.kbWidth(this);
        for (int i = 0; i < W_VALS.length; i++) if (W_VALS[i] == curW) wIdx = i;
        spW.setSelection(wIdx);
        ll.addView(spW);

        TextView noteSize = new TextView(this);
        noteSize.setText("Tinggi mengatur tinggi tombol dan ukuran huruf sekaligus (otomatis menyesuaikan, "
                + "tulisan tetap satu baris). Lebar membuat keyboard lebih ramping di tengah layar.");
        noteSize.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        noteSize.setAlpha(0.7f);
        noteSize.setPadding(0, dp(2), 0, 0);
        ll.addView(noteSize);

        // ---- keyboard melayang ----
        ll.addView(label("Keyboard melayang (floating)", 16));

        final CheckBox cbFloat = new CheckBox(this);
        cbFloat.setText("Aktifkan keyboard melayang (bisa digeser ke atas/bawah)");
        cbFloat.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        cbFloat.setChecked(Prefs.isFloat(this));
        cbFloat.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked && !canOverlay()) {
                    Toast.makeText(SettingsActivity.this,
                            "Beri izin 'tampil di atas aplikasi' dulu", Toast.LENGTH_LONG).show();
                    openOverlayPermission();
                    cbFloat.setChecked(false);
                    return;
                }
                Prefs.setFloat(SettingsActivity.this, isChecked);
            }
        });
        ll.addView(cbFloat);

        Button btnOverlay = new Button(this);
        btnOverlay.setText("Izinkan tampil di atas aplikasi (wajib untuk mode melayang)");
        btnOverlay.setAllCaps(false);
        btnOverlay.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        btnOverlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openOverlayPermission();
            }
        });
        ll.addView(btnOverlay);

        TextView tvOverlay = new TextView(this);
        tvOverlay.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tvOverlay.setAlpha(0.7f);
        tvOverlay.setPadding(0, dp(2), 0, 0);
        tvOverlay.setText(canOverlay()
                ? "Izin tampil di atas aplikasi: sudah diberikan. Di keyboard, tekan lama ⚙ untuk mengaktifkan/mematikan mode melayang."
                : "Izin tampil di atas aplikasi: belum diberikan. Mode melayang butuh izin ini.");
        ll.addView(tvOverlay);

        // ---- tekan lama untuk simbol ----
        ll.addView(label("Tekan lama untuk simbol (@ # $ % …)", 16));

        final CheckBox cbLongSym = new CheckBox(this);
        cbLongSym.setText("Aktifkan: tekan lama huruf untuk simbol (@ # $ % & * - + ( ) dst)");
        cbLongSym.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        cbLongSym.setChecked(Prefs.longSym(this));
        cbLongSym.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                Prefs.setLongSym(SettingsActivity.this, isChecked);
            }
        });
        ll.addView(cbLongSym);

        TextView noteSym = new TextView(this);
        noteSym.setText("Bila aktif: simbol tampil kecil di pojok kanan atas tiap tombol huruf (mis. q dengan @ kecil di atasnya), "
                + "dan menahan tombol huruf akan memunculkan bar pilihan besar di bagian atas keyboard dengan simbol di urutan pertama "
                + "(mis. q → @, w → #, e → $, r → %, t → &, y → *, u → -, i → +, o → (, p → )). "
                + "Angka dan aksen tetap tersedia di popup yang sama.");
        noteSym.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        noteSym.setAlpha(0.7f);
        noteSym.setPadding(0, dp(2), 0, 0);
        ll.addView(noteSym);

        // ---- bahasa asal ----
        ll.addView(label("Terjemahan — dari bahasa (asal)", 18));

        final String[] srcNames = new String[LANGS.length + 1];
        srcNames[0] = "Deteksi otomatis (auto)";
        for (int i = 0; i < LANGS.length; i++) {
            srcNames[i + 1] = LANGS[i][0] + " (" + LANGS[i][1] + ")";
        }
        final Spinner spSrc = new Spinner(this);
        ArrayAdapter<String> adSrc = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, srcNames);
        adSrc.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spSrc.setAdapter(adSrc);
        String curSrc = Prefs.source(this);
        int srcIdx = 0;
        for (int i = 0; i < LANGS.length; i++) {
            if (LANGS[i][1].equals(curSrc)) srcIdx = i + 1;
        }
        spSrc.setSelection(srcIdx);
        ll.addView(spSrc);

        // ---- bahasa tujuan ----
        ll.addView(label("Terjemahan — ke bahasa (tujuan)", 14));

        final Spinner spTgt = new Spinner(this);
        String[] tgtNames = new String[LANGS.length];
        int tgtIdx = 0;
        String curTgt = Prefs.target(this);
        for (int i = 0; i < LANGS.length; i++) {
            tgtNames[i] = LANGS[i][0] + " (" + LANGS[i][1] + ")";
            if (LANGS[i][1].equals(curTgt)) tgtIdx = i;
        }
        ArrayAdapter<String> adTgt = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, tgtNames);
        adTgt.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spTgt.setAdapter(adTgt);
        spTgt.setSelection(tgtIdx);
        ll.addView(spTgt);

        TextView noteDir = new TextView(this);
        noteDir.setText("Arah terjemahan ditetapkan di awal: bahasa asal → bahasa tujuan. "
                + "Pilih \"Deteksi otomatis\" bila ingin Google yang menebak bahasa sumber.");
        noteDir.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        noteDir.setAlpha(0.7f);
        noteDir.setPadding(0, dp(6), 0, 0);
        ll.addView(noteDir);

        // ---- balas cepat ----
        ll.addView(label("Balas cepat (kata kunci → teks)", 20));
        TextView noteSn = new TextView(this);
        noteSn.setText("Ketik kata kunci di keyboard — muncul popup berisi teks balasan: pilih \"Pakai\" untuk mengganti, "
                + "atau \"Biarkan\" untuk mempertahankan kata aslinya. Bisa juga lewat panel 💬 di keyboard.");
        noteSn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        noteSn.setAlpha(0.7f);
        ll.addView(noteSn);

        snList = new LinearLayout(this);
        snList.setOrientation(LinearLayout.VERTICAL);
        ll.addView(snList);

        final EditText edKey = new EditText(this);
        edKey.setHint("Kata kunci, mis. brb");
        edKey.setSingleLine(true);
        edKey.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        ll.addView(edKey);

        final EditText edVal = new EditText(this);
        edVal.setHint("Teks balasan, mis. Saya kembali sebentar lagi");
        edVal.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        ll.addView(edVal);

        Button addSn = new Button(this);
        addSn.setText("Tambah / perbarui balas cepat");
        addSn.setAllCaps(false);
        addSn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String k = edKey.getText().toString().trim();
                String t = edVal.getText().toString().trim();
                if (k.length() == 0 || t.length() == 0) {
                    Toast.makeText(SettingsActivity.this, "Isi kata kunci dan teks balasan", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (k.length() > 40) {
                    Toast.makeText(SettingsActivity.this, "Kata kunci terlalu panjang", Toast.LENGTH_SHORT).show();
                    return;
                }
                List<String[]> list = Prefs.snippets(SettingsActivity.this);
                boolean found = false;
                for (String[] s : list) {
                    if (s[0].equalsIgnoreCase(k)) {
                        s[1] = t;
                        found = true;
                    }
                }
                if (!found) list.add(new String[]{k, t});
                Prefs.saveSnippets(SettingsActivity.this, list);
                renderSnippets();
                edKey.setText("");
                edVal.setText("");
                Toast.makeText(SettingsActivity.this, "Balas cepat tersimpan", Toast.LENGTH_SHORT).show();
            }
        });
        ll.addView(addSn);

        renderSnippets();

        TextView noteNet = new TextView(this);
        noteNet.setText("Terjemahan memakai layanan Google Translate gratis lewat internet — tidak perlu API key.");
        noteNet.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        noteNet.setAlpha(0.7f);
        noteNet.setPadding(0, dp(14), 0, dp(16));
        ll.addView(noteNet);

        Button save = new Button(this);
        save.setText("Simpan");
        save.setAllCaps(false);
        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int ki = spKb.getSelectedItemPosition();
                if (ki < 0) ki = 0;
                int fi = spFont.getSelectedItemPosition();
                if (fi < 0) fi = 1;
                int si = spSrc.getSelectedItemPosition();
                if (si < 0) si = 0;
                int ti = spTgt.getSelectedItemPosition();
                if (ti < 0) ti = 0;
                String kb = KB[ki][1];
                String src = (si == 0) ? "auto" : LANGS[si - 1][1];
                String tgt = LANGS[ti][1];
                int hi = spH.getSelectedItemPosition();
                if (hi < 0 || hi >= H_VALS.length) hi = 1;
                int wi = spW.getSelectedItemPosition();
                if (wi < 0 || wi >= W_VALS.length) wi = 0;
                Prefs.get(SettingsActivity.this).edit()
                        .putString(Prefs.KEY_KB, kb)
                        .putString(Prefs.KEY_SOURCE, src)
                        .putString(Prefs.KEY_TARGET, tgt)
                        .putInt(Prefs.KEY_FONT, fi)
                        .putInt(Prefs.KEY_KB_H, H_VALS[hi])
                        .putInt(Prefs.KEY_KB_W, W_VALS[wi])
                        .apply();
                List<String> curOn = Prefs.kbEnabled(SettingsActivity.this);
                if (!curOn.contains(kb)) {
                    List<String> merged = new ArrayList<String>();
                    for (int j = 0; j < KB.length; j++) {
                        if (KB[j][1].equals(kb) || curOn.contains(KB[j][1])) merged.add(KB[j][1]);
                    }
                    Prefs.setKbEnabled(SettingsActivity.this, merged);
                }
                if (!src.equals("auto") && src.equals(tgt)) {
                    Toast.makeText(SettingsActivity.this,
                            "Tersimpan (asal dan tujuan sama — hasil tidak berubah)", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(SettingsActivity.this, "Tersimpan", Toast.LENGTH_SHORT).show();
                }
                finish();
            }
        });
        ll.addView(save);

        setContentView(sv);
    }

    private void renderSnippets() {
        if (snList == null) return;
        snList.removeAllViews();
        final List<String[]> list = Prefs.snippets(this);
        if (list.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText("(belum ada)");
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            tv.setAlpha(0.6f);
            tv.setPadding(0, dp(4), 0, dp(4));
            snList.addView(tv);
            return;
        }
        for (int i = 0; i < list.size(); i++) {
            final String[] sn = list.get(i);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);

            TextView tv = new TextView(this);
            tv.setText(sn[0] + "  →  " + sn[1]);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            tv.setSingleLine(true);
            tv.setEllipsize(TextUtils.TruncateAt.END);
            row.addView(tv, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            Button del = new Button(this);
            del.setText("Hapus");
            del.setAllCaps(false);
            del.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            del.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    List<String[]> cur = Prefs.snippets(SettingsActivity.this);
                    for (int j = cur.size() - 1; j >= 0; j--) {
                        if (cur.get(j)[0].equalsIgnoreCase(sn[0])) cur.remove(j);
                    }
                    Prefs.saveSnippets(SettingsActivity.this, cur);
                    renderSnippets();
                }
            });
            row.addView(del);
            snList.addView(row);
        }
    }

    private TextView label(String text, int topDp) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        tv.setPadding(0, dp(topDp), 0, dp(4));
        return tv;
    }

    private boolean canOverlay() {
        if (Build.VERSION.SDK_INT < 23) return true;
        try {
            return Settings.canDrawOverlays(this);
        } catch (Throwable t) {
            return false;
        }
    }

    private void openOverlayPermission() {
        try {
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(i);
        } catch (Throwable t) {
            try {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION));
            } catch (Throwable ignore) {
            }
        }
    }

    private int dp(float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                getResources().getDisplayMetrics()));
    }
}
