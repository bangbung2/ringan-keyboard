package com.ringan.keyboard;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {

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
        title.setText("Ringan Keyboard");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
        title.setTypeface(null, Typeface.BOLD);
        ll.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Keyboard super ringan: Ctrl, panah ←↑↓→, terjemah, papan klip, balas cepat, emoji, dan keyboard melayang.");
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        sub.setPadding(0, dp(4), 0, dp(16));
        ll.addView(sub);

        Button b1 = btn("1. Aktifkan Ringan Keyboard di Pengaturan");
        b1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
            }
        });
        ll.addView(b1);

        Button b2 = btn("2. Pilih Ringan Keyboard");
        b2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.showInputMethodPicker();
            }
        });
        ll.addView(b2);

        TextView lblTest = new TextView(this);
        lblTest.setText("Coba ketik di sini:");
        lblTest.setPadding(0, dp(16), 0, dp(4));
        ll.addView(lblTest);

        EditText test = new EditText(this);
        test.setHint("Contoh: ketik satu kata, lalu tekan Terjemah");
        test.setMinLines(3);
        test.setGravity(Gravity.TOP);
        ll.addView(test);

        Button b3 = btn("Pengaturan (bahasa keyboard & terjemahan)");
        b3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, SettingsActivity.class));
            }
        });
        LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp3.topMargin = dp(16);
        b3.setLayoutParams(lp3);
        ll.addView(b3);

        TextView help = new TextView(this);
        help.setText("Cara pakai:\n"
                + "• Huruf tampil kecil; ⇧ = besar sekali, tap ⇧ dua kali = Caps Lock (⇪). Layout Türkçe: i → İ (tetap bertitik).\n"
                + "• Tekan lama tombol huruf = angka/aksen (mis. tekan lama q → 1, tekan lama a → á à â). Tekan lama ⌫ = hapus cepat.\n"
                + "• Ctrl: tekan Ctrl lalu A/C/V/X/Z/Y — pilih semua, salin, tempel, potong, undo, redo. Ctrl + ⌫ hapus satu kata.\n"
                + "• ← ↑ ↓ → gerakkan kursor; ⇧ + panah = pilih teks.\n"
                + "• 📋 = papan klip (riwayat salinan, ketuk untuk tempel). 💬 = balas cepat (ketuk untuk sisipkan).\n"
                + "• Balas cepat: isi kata kunci + teks di Pengaturan; di keyboard ketik kata kunci lalu tekan spasi — teks langsung terpasang.\n"
                + "• 😀 = emoji. ?123 = angka & simbol (halaman 1), =< = simbol tambahan (halaman 2), ABC = kembali ke huruf.\n"
                + "• Spasi dua kali cepat = titik + spasi.\n"
                + "• Keyboard melayang: tekan lama ⚙ (atau centang di Pengaturan, perlu izin 'tampil di atas aplikasi'), lalu geser pegangan \"⋮⋮ Geser keyboard\". Tombol ⇲ mengembalikan ke bawah.\n"
                + "• Terjemah: tentukan arah bahasa di Pengaturan, ketik satu kata, tekan Terjemah, lalu Ganti / Sisipkan / Salin.\n"
                + "• Ukuran huruf keyboard: Kecil / Normal / Besar / Ekstra besar di Pengaturan.");
        help.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        help.setPadding(0, dp(16), 0, dp(8));
        ll.addView(help);

        TextView note = new TextView(this);
        note.setText("Terjemahan memakai layanan Google Translate gratis lewat internet — tidak perlu API key.");
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        note.setAlpha(0.7f);
        ll.addView(note);

        setContentView(sv);
    }

    private Button btn(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        return b;
    }

    private int dp(float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                getResources().getDisplayMetrics()));
    }
}
