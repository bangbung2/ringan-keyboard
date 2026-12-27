# Ringan Keyboard

Keyboard Android super ringan (APK ± 41 KB) — Java murni, tanpa AndroidX, tanpa Kotlin, tanpa library pihak ketiga.
Fitur: tombol **Ctrl**, **panah ← ↑ ↓ →**, **terjemah kata**, **papan klip**, **balas cepat**, **emoji**, dan **keyboard melayang (floating)**.

- Package: `com.ringan.keyboard` · minSdk 21 (Android 5.0) · targetSdk 33 (Android 13)
- Izin: `INTERNET` (terjemahan), `SYSTEM_ALERT_WINDOW` (hanya untuk mode keyboard melayang; bisa dimatikan)
- APK rilis: **`RinganKeyboard-v1.17.apk`** (ditandatangani, siap sideload)

## Cara pasang

1. Salin APK ke HP, lalu buka file-nya. Izinkan "Install unknown apps" bila diminta.
2. Buka aplikasi **Ringan Keyboard** → **1. Aktifkan Ringan Keyboard di Pengaturan** → aktifkan toggle-nya.
3. Kembali → **2. Pilih Ringan Keyboard**.
4. Uji di kolom "Coba ketik di sini".

## Fitur tombol

### Huruf & kapital
- **Baris angka 1–0 selalu tampil di atas baris huruf** (tekan lama angka = angka kecil/pangkat + simbol alternatif, mis. 2 → ² @, 4 → ⁴ $ € £ ¥).
- Huruf tampil **kecil** saat biasa; otomatis **besar** saat ⇧ atau Caps Lock aktif.
- **Shift** (tombol di baris atas, sebelah Ctrl) dan **⇧** (kiri baris huruf bawah) = huruf besar satu kali. **Tap dua kali cepat = Caps Lock** (tombol ⇧ berubah jadi ⇪, tombol Shift jadi "Caps"). Tap sekali lagi untuk mematikan.
- **Layout Türkçe** memakai aturan Turki: `i` → `İ` (tetap bertitik) dan `ı` → `I`.

### Tekan lama (long-press)
- **Tekan lama untuk simbol** (opsional, aktifkan di Pengaturan → "Tekan lama untuk simbol (@ # $ % …)"): simbol tampil kecil di pojok atas tiap tombol huruf, dan menahan tombol huruf memunculkan bar pilihan besar di bagian atas keyboard dengan simbol di urutan pertama — q → @, w → #, e → $, r → %, t → &, y → *, u → -, i → +, o → (, p → ); a → !, s → ", d → ', f → /, g → \, h → ;, j → :, k → =, l → ?; z → _, x → <, c → >, v → [, b → ], n → {, m → }.
- Tombol huruf: muncul pilihan cepat — baris atas berisi **angka 1–0**, huruf beraksen (á à â, é è ê, ñ, ü …), dan simbol sesuai barisnya.
- Tombol simbol: muncul simbol alternatif (mis. `$` → € £ ¥ ₺, `?` → ¿, `-` → – — •).
- **⌫**: tekan lama = hapus cepat berulang.
- **⚙**: tekan lama = aktif/matikan keyboard melayang.

### Baris atas
- **Ctrl**: tekan sekali → aktif untuk satu kali pakai. Ctrl + A/C/V/X/Z/Y (pilih semua, salin, tempel, potong, undo, redo), Ctrl + ⌫ hapus satu kata, Ctrl + panah lompat kata.
- **Terjemah**: menerjemahkan **seluruh teks di kolom** (atau **teks yang diblok/seleksi** bila ada) → panel hasil: **Ganti** (ganti seluruh teks / blok dengan hasil) / **Sisipkan** / **Salin** / **Tutup**. Teks panjang dipecah otomatis per ±2500 karakter; area hasil bisa digulir.
- **📋**: papan klip — riwayat salinan (maks 20 riwayat biasa + 50 yang disematkan).
  - Ketuk item = tempel · tekan lama = hapus.
  - Tombol **📍** di kanan item = sematkan (📌); item tersemat **tidak ikut terhapus** saat riwayat penuh atau saat menekan **Bersihkan**, dan selalu tampil paling atas. Tekan **📌** lagi untuk melepas sematan. Item tersemat tetap bisa dihapus lewat tekan lama.
- **💬**: balas cepat — daftar kata kunci → teks siap pakai.
- **← ↑ ↓ →**: gerak kursor; ⇧ + panah = pilih teks.
- **⚙**: buka Pengaturan.

### Baris bawah
- **?123** → halaman angka & simbol. Di halaman simbol, tombol **ABC** tetap di baris bawah (posisi yang sama dengan ?123), dan tepat di sebelahnya ada tombol tab **Kode** / **Simbol** untuk berpindah halaman simbol (simbol biasa ↔ kode `[]{}<>~^|`).
- **🌐**: putar ke bahasa keyboard berikutnya di antara bahasa yang dicentang di **Pengaturan → Bahasa untuk tombol 🌐** (mis. Latin → Türkçe → العربية). Tekan lama 🌐 = buka Pengaturan.
- **😀**: panel emoji 10 kategori × 56 emoji (wajah, tangan, hewan, makanan, olahraga, kendaraan, simbol, hati, cuaca & alam, benda).
- **Spasi** dua kali cepat = titik + spasi.
- **⏎** menyesuaikan aksi kolom teks (kirim/cari/enter).

## Bahasa keyboard (layout)

| Layout | Huruf khusus |
|---|---|
| Latin | q w e r t y … |
| Türkçe | ğ ü ş ı ö ç |
| العربية | 12 / 11 / 10 tombol per baris |
| Español | ñ |
| Deutsch | ä ö ü ß, QWERTZ |
| Français | é è ç à, AZERTY |

Dipilih di **Pengaturan → Bahasa keyboard**. Setelah mengganti bahasa, tutup lalu buka lagi keyboard agar layout baru dimuat.

## Ukuran huruf

**Pengaturan → Ukuran huruf keyboard**: Kecil · Normal · Besar · Ekstra besar (skala 0.88× – 1.3×).

## Keyboard melayang (floating)

- Aktifkan lewat **Pengaturan → Keyboard melayang** atau tekan lama **⚙** di keyboard.
- Perlu izin "Tampil di atas aplikasi" (tombol izin tersedia di Pengaturan). Tanpa izin, mode kembali normal.
- Saat aktif, keyboard muncul sebagai panel melayang: geser pegangan **⋮⋮ Geser keyboard** untuk memindahkan, tombol **⇲** untuk mengembalikan ke bawah.
- Mode melayang memakai jendela overlay (tipe `TYPE_APPLICATION_OVERLAY`), jadi keyboard tidak lagi menempel di dasar layar.

## Terjemahan

- **Dari bahasa (asal)** — "Deteksi otomatis" atau bahasa tertentu — dan **Ke bahasa (tujuan)**; arah ditetapkan di awal.
- Memakai endpoint publik Google Translate (`translate.googleapis.com` `client=dict-chrome-ex`, fallback `clients5.google.com`) — gratis, tanpa API key.

## Balas cepat (quick reply)

- **Pengaturan → Balas cepat**: isi *kata kunci* + *teks balasan* → **Tambah / perbarui**.
- Di keyboard: begitu kata kunci selesai diketik, muncul **bar pilihan** di atas keyboard berisi pratinjau teks balasan dengan dua tombol:
  - **Pakai** → kata kunci diganti teks balasan.
  - **Biarkan** → kata kunci tetap seperti aslinya (popup hilang).
- Popup juga hilang sendiri saat Anda mengetik spasi, huruf lain, atau tombol fungsi lain.
- Atau buka panel **💬** dan ketuk salah satu untuk menyisipkan. Tekan lama item di panel = hapus.

## Build ulang

```bash
export JAVA_HOME=/path/ke/jdk17
export ANDROID_HOME=/path/ke/android-sdk
./gradlew assembleRelease     # atau gradle 7.6.4: gradle --no-daemon assembleRelease
```

Hasil: `app/build/outputs/apk/release/app-release.apk`.
Keystore rilis ada di repo: `ringan-release.jks` (alias `ringan`, password store/key `ringan123`, bisa diganti lewat env `RINGAN_STORE_PASS` / `RINGAN_KEY_PASS`). Bila file keystore dihapus, build rilis otomatis memakai tanda tangan debug.

> **Peringatan keamanan:** siapa pun yang punya file ini + password-nya bisa menandatangani update yang dianggap sah oleh Android. Jangan pakai keystore ini untuk aplikasi Play Store; untuk rilis publik sebaiknya buat keystore baru dan simpan rahasia.

## Changelog

- **v1.17** — ukuran huruf semua tombol disamakan (tidak ada huruf yang lebih besar sebagian), jarak antar tombol ditambah sedikit lebih lega.
- **v1.16** — pengaturan **Tinggi keyboard** (85–145%) dan **Lebar keyboard** (80–100%): tinggi tombol + ukuran huruf menyesuaikan otomatis, layout tetap rapi.
- **v1.15** — perbaikan: simbol di pojok kanan atas tombol huruf sebelumnya tertutup tombol (elevasi), sekarang tampil jelas dengan warna biru muda.
- **v1.14** — simbol tekan lama (@ # $ …) dipindah ke pojok kanan atas tiap tombol huruf dengan ukuran lebih kecil, tidak lagi menempel di samping huruf.
- **v1.13** — jarak antar tombol huruf sedikit lebih renggang (dari 4dp jadi 6dp) supaya tidak salah klik.
- **v1.12** — emoji ditambah jadi 10 kategori × 56 (kategori baru: cuaca & alam, benda); tekan lama angka kini memberi angka kecil/pangkat (¹ ² ³ … ⁰) di urutan pertama, mis. tekan lama 2 → ².
- **v1.11** — tombol tab **Kode / Simbol** di baris bawah (sebelah ABC) untuk pindah halaman simbol; tombol **🌐** untuk memutar bahasa keyboard sesuai daftar bahasa yang dicentang di Pengaturan.
- **v1.10** — popup tekan lama tampil besar di bagian atas keyboard (tidak lagi tertutup jari), tombol simbolnya 50dp tebal; saat "tekan lama untuk simbol" aktif, tiap tombol huruf menampilkan simbolnya kecil di pojok kanan atas (mis. q dengan @ kecil).
- **v1.9** — tombol **ABC** pindah ke bawah (posisi ?123) di halaman simbol, tombol pindah halaman `=<` / `123` ada di baris atas; **tekan lama huruf untuk simbol** (@ # $ % …) bisa diaktifkan di Pengaturan; label **Terjemah** dijamin satu baris (mengecil otomatis bila sempit).
- **v1.8** — tombol **Shift** baru di baris atas (sebelah Ctrl), sinkron dengan ⇧; berubah jadi "Caps" saat Caps Lock aktif.
- **v1.7** — Terjemah menerjemahkan seluruh teks di kolom (bukan cuma kata terakhir), atau teks yang diblok; teks panjang dipecah otomatis (POST) dan hasil bisa digulir.
- **v1.6** — papan klip: tombol sematkan 📍/📌 — item tersemat tidak hilang walau riwayat penuh atau Bersihkan ditekan; tetap bisa dihapus (tekan lama / tombol sematkan dilepas).
- **v1.5** — baris angka 1–0 selalu tampil di atas huruf (tidak perlu tekan lama lagi); tekan lama angka memberi simbol alternatif.
- **v1.4** — balas cepat tidak lagi mengganti otomatis: saat kata kunci diketik muncul popup **Pakai / Biarkan** (pilih pakai template atau pertahankan kata asli).
- **v1.3** — huruf kecil/besar mengikuti ⇧ & Caps Lock; perbaikan aturan Turki i → İ; preset ukuran huruf; tekan lama untuk angka/aksen/simbol; halaman simbol kedua; panel emoji; papan klip; balas cepat (kata kunci → teks); keyboard melayang yang bisa digeser; ⌫ hapus cepat; spasi dua kali = titik.
- **v1.2** — fitur API key dihapus (terjemahan selalu lewat endpoint gratis); halaman Pengaturan baru dengan pilihan bahasa keyboard (Latin, Türkçe, العربية, Español, Deutsch, Français) plus bahasa asal & tujuan.
- **v1.1** — Caps Lock (tap ⇧ dua kali cepat); pengaturan terjemahan Dari bahasa → Ke bahasa.
- **v1.0** — rilis awal.

## Catatan

- Belum diuji di perangkat/emulator — verifikasi: build sukses, `aapt2 dump badging` (IME terdeteksi, izin benar), `apksigner verify` (v1+v2 valid), isi dex lengkap, aturan kapital Turki diuji terpisah di JVM (i → İ, ı → I).
- Mode melayang bergantung pada izin overlay perangkat; bila perangkat menolak, aplikasi otomatis kembali ke mode normal.
