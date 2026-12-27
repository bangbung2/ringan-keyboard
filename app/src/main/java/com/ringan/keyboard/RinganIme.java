package com.ringan.keyboard;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.inputmethodservice.InputMethodService;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.InputType;
import android.text.Layout;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.SuperscriptSpan;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ScrollView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RinganIme extends InputMethodService {

    private static final int C_BG = 0xFF1B1B20;
    private static final int C_KEY = 0xFF2C2C33;
    private static final int C_KEY_PRESSED = 0xFF4A4A55;
    private static final int C_SPECIAL = 0xFF3A3A44;
    private static final int C_SPECIAL_PRESSED = 0xFF575763;
    private static final int C_ACCENT = 0xFF4F8EF7;
    private static final int C_ACCENT_PRESSED = 0xFF3D74D1;
    private static final int C_TEXT = 0xFFFFFFFF;
    private static final int C_TEXT_DIM = 0xFFB9B9C4;

    private static final int T_CHAR = 0;
    private static final int T_SHIFT = 1;
    private static final int T_DEL = 2;
    private static final int T_ENTER = 3;
    private static final int T_SPACE = 4;
    private static final int T_CTRL = 5;
    private static final int T_MODE = 6;
    private static final int T_TRANS = 7;
    private static final int T_SETTINGS = 8;
    private static final int T_ARROW = 9;
    private static final int T_EMOJI = 10;
    private static final int T_CLIP = 11;
    private static final int T_SNIPPET = 12;
    private static final int T_KB = 13;
    private static final int T_PAGE = 14;
    private static final int T_LANG = 15;

    private static final int LONG_NONE = 0;
    private static final int LONG_FLOAT = 1;
    private static final int LONG_SETTINGS = 2;

    private static final int M_LETTERS = 0;
    private static final int M_SYMBOLS = 1;

    private static final float[] FONT_SCALES = {0.88f, 1.0f, 1.15f, 1.3f};

    /** Layout keyboard per bahasa: {kode, baris1, baris2, baris3}. */
    private static final String[][] KB_LAYOUTS = {
            {"latin", "qwertyuiop", "asdfghjkl", "zxcvbnm"},
            {"tr", "qwertyuıopğü", "asdfghjklşi", "zxcvbnmöç"},
            {"ar", "ضصثقفغعهخحجد", "شسيبلاتنمكط", "ذئءؤرىةوزظ"},
            {"es", "qwertyuiop", "asdfghjklñ", "zxcvbnm"},
            {"de", "qwertzuiopü", "asdfghjklöä", "yxcvbnm"},
            {"fr", "azertyuiop", "qsdfghjklm", "wxcvbn"}
    };

    private static final String DIGITS = "1234567890";
    /** Tekan lama pada baris angka: simbol alternatif. */
    private static final String[] NUM_ALTS = {"¹!¡", "²@", "³#", "⁴$€£¥", "⁵%‰", "⁶^", "⁷&", "⁸*×÷", "⁹(<[", "⁰)>]"};
    private static final String SYM_ROW2 = "-_:;()/@#&%";
    private static final String SYM_ROW3 = ",.?!'\"*+=<>~";

    /** Huruf yang punya varian aksen (tekan lama). */
    private static final String[][] ACCENTS = {
            {"a", "áàâäãå"}, {"e", "éèêë"}, {"i", "íìîï"}, {"o", "óòôöõø"}, {"u", "úùûü"},
            {"c", "ç"}, {"n", "ñ"}, {"s", "ßśš"}, {"y", "ýÿ"}, {"z", "žź"},
            {"d", "đ"}, {"g", "ğ"}, {"l", "ł"}, {"r", "ř"}, {"t", "ť"}, {"k", "ķ"},
            {"ı", "i"}, {"ğ", "g"}, {"ş", "s"}, {"ö", "óòô"}, {"ü", "úùû"}, {"ç", "c"}
    };

    /** Simbol alternatif saat ditekan lama di halaman simbol. */
    private static final String[][] SYM_ALTS = {
            {"$", "€£¥₺"}, {"%", "‰"}, {"-", "–—•"}, {"*", "×÷"}, {"+", "±"},
            {"(", "[{"}, {")", "]}"}, {"\"", "“”„"}, {"'", "‘’`"}, {"?", "¿"}, {"!", "¡"},
            {"/", "\\|"}, {"=", "≠≈"}, {"_", "—"}, {":", "…"}, {";", "~"}, {"#", "№"},
            {"&", "§"}, {"<", "«"}, {">", "»"}, {"[", "【"}, {"]", "】"}, {"°", "℃℉"},
            {"€", "£¥₺$"}, {"¥", "€£₺"}, {"©", "®™"}, {"•", "◦▪"}, {"×", "÷"}, {"÷", "×"}
    };

    /** Simbol untuk tekan lama huruf (bila diaktifkan di Pengaturan). */
    private static final String[][] SYM_OF_LETTER = {
            {"q", "@"}, {"w", "#"}, {"e", "$"}, {"r", "%"}, {"t", "&"}, {"y", "*"},
            {"u", "-"}, {"i", "+"}, {"o", "("}, {"p", ")"},
            {"a", "!"}, {"s", "\""}, {"d", "'"}, {"f", "/"}, {"g", "\\"}, {"h", ";"},
            {"j", ":"}, {"k", "="}, {"l", "?"}, {"ñ", "@"},
            {"z", "_"}, {"x", "<"}, {"c", ">"}, {"v", "["}, {"b", "]"}, {"n", "{"}, {"m", "}"}
    };

    /** Emoji per kategori (8 kolom per baris, 56 per kategori). */
    private static final String[] EMOJI_CATS = {
            "😀😃😄😁😆😅😂🤣🙂🙃😉😊😇🥰😍🤩😘😗😚😙😋😛😜🤪😝🤑🤗🤭🤫🤔🤐🤨😐😑😶😏😒🙄😬🤥😌😔😪😴😷🤒🤕🤢🤮🤧🥵🥶🥴😵🤯🤠",
            "👍👎👌🤌✌🤞🤟🤘🤙👈👉👆👇☝✋🤚🖐🖖👋🤝🙏💪🦾✍💅👏🙌👐🤲🤜🤛✊👊👤👥👶👧🧒👦👩👨🧑👱👵👴🙇🙋🙆🙅🤷🤦💁🙍🤰🤱💃",
            "🐶🐱🐭🐹🐰🦊🐻🐼🐨🐯🦁🐮🐷🐸🐵🙈🙉🙊🐒🐔🐧🐦🐤🐣🐥🦆🦅🦉🦇🐺🐗🐴🦄🐝🐛🦋🐌🐞🐜🦗🕷🦂🐢🐍🦎🐙🦑🦐🦞🦀🐡🐠🐟🐬🐳🦈",
            "🍏🍎🍐🍊🍋🍌🍉🍇🍓🍈🍒🍑🥭🍍🥥🥝🍅🍆🥑🥦🥬🥒🌶🌽🥕🧄🧅🥔🍠🥐🍞🥖🧀🥚🍳🥞🧇🥓🍔🍟🍕🌭🥪🌮🌯🥗🍝🍜🍲🍛🍣🍱🍤🍩🍪🎂",
            "⚽🏀🏈⚾🥎🎾🏐🏉🎱🏓🏸🥅🏒🏑🥍🏏⛳🏹🎣🥊🥋🎽🛹🛷🥌🎿⛸🥾🎒🎓📱💻⌨🖥🖨🖱💾💿📀🎮🕹🎲🧩🎯🎨🎤🎧🎬📷📹📺📻🎵🎹🏅🥇",
            "🚗🚕🚙🚌🚎🏎🚓🚑🚒🚐🚚🚛🚜🛴🚲🛵🏍🚨🚔🚍🚘🚖🚡🚠🚟🚃🚋🚞🚝🚄🚅🚈🚂🚆🚇🚊🚉✈🛫🛬🚀🛰🚁🛸⛵🚤🛳⛴🚢⚓🚧🚦🚥🗺🧭🚏",
            "❗❓‼⁉💯🔅🔆⚠🚸🔱⚜🔰♻✅❎✳❇✴🆚🅰🅱🆎🅾💠♈♉♊♋♌♍♎♏♐♑♒♓⛎🔀🔁🔂▶◀🔼🔽⏩⏪⏫⏬⏭⏮⏯🔒🔓🔔🔕🔇",
            "💗💓💞💕💟💔💖💘💙💚💛💜🧡🤍🤎🖤💢💥💫💦💨💣💬💭💤👁🧠👣👀👅👄👑🎩💐🌹🌺🌻🌼🌷🌱🌲🌳🌴🌵🌾🌿🍀🍁🍂🍃🌍🌎🌏🌞🌝🌚",
            "☀🌤⛅🌥☁🌦🌧⛈🌩🌪🌈❄☃⛄🔥💧☔⚡🌊🌋🏔⛰🌄🌅🌇🌆🏙🌃🌉🌌🌠🎑🗻🏕🏖🏜🌍🌎🌏🌕🌖🌗🌘🌑🌒🌓🌔🌙⭐🌟💫✨☄🌫🌬🌀",
            "⌚📲📱💻⌨🖥🖨🖱💽💾💿📀📷📸📹🎥📞☎📟📠📺📻🎙🎚🎛⏰⏲⌛⏳📡🔋🔌💡🔦🕯🪔🧯🛢💸💵💴💶💷💰💳🧾💎⚖🔧🔨⚒🛠⛏🔩⚙🧱"
    };

    private static final class Key {
        final String label;
        final int type;
        final int code;
        final float weight;
        final int textSize;
        final boolean special;
        String alts = null;
        int longAct = LONG_NONE;

        Key(String label, int type, int code, float weight, int textSize) {
            this.label = label;
            this.type = type;
            this.code = code;
            this.weight = weight;
            this.textSize = textSize;
            this.special = type != T_CHAR;
        }
    }

    // view
    private FrameLayout rootView;
    private LinearLayout content;
    private LinearLayout keyboardArea;
    private LinearLayout panelArea;
    private LinearLayout emojiArea;
    private FrameLayout popupLayer;
    private LinearLayout snBar;
    private String snKey = null;
    private String snText = null;

    private final List<Button> letterButtons = new ArrayList<Button>();
    private final List<Character> letterChars = new ArrayList<Character>();

    // state
    private boolean shift = false;
    private boolean capsLock = false;
    private boolean ctrl = false;
    private boolean longSym = false;
    private int kbHeightPct = 100;
    private int kbWidthPct = 100;
    private int kbMode = M_LETTERS;
    private int symPage = 0;
    private int emojiCat = 0;
    private long lastShiftTap = 0;
    private long lastSpaceTap = 0;
    private String kbLang = "latin";
    private int fontSize = 1;

    private Button shiftBtn;
    private Button shiftTopBtn;
    private Button ctrlBtn;

    // translate panel
    private TextView tvWord;
    private TextView tvResult;
    private TextView tvDirection;
    private Button btnReplace;
    private Button btnInsert;
    private Button btnCopy;

    private String twWord = null;
    private int twLen = 0;
    private int twAfter = 0;
    private boolean twSelected = false;
    private String twResult = null;
    private ScrollView translateScroll = null;

    private int translateSeq = 0;
    private final Handler ui = new Handler(Looper.getMainLooper());

    // floating mode
    private boolean floating = false;
    private boolean inputIsTiny = false;
    private WindowManager wm;
    private FrameLayout overlayView;
    private WindowManager.LayoutParams overlayLp;
    private View tinyView;

    @Override
    public View onCreateInputView() {
        ensureUi();
        if (floating) {
            removeOverlay();
            floating = false;
        }
        if (rootView.getParent() instanceof ViewGroup) {
            try {
                ((ViewGroup) rootView.getParent()).removeView(rootView);
            } catch (Throwable ignore) {
            }
        }
        return rootView;
    }

    @Override
    public boolean onEvaluateFullscreenMode() {
        return false;
    }

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        ensureUi();
        String lang = Prefs.kbLang(this);
        int fs = Prefs.fontSize(this);
        boolean ls = Prefs.longSym(this);
        int hp = Prefs.kbHeight(this);
        int wp = Prefs.kbWidth(this);
        if (wp != kbWidthPct) {
            kbWidthPct = wp;
            applyWidth();
        }
        if (!lang.equals(kbLang) || fs != fontSize || ls != longSym || hp != kbHeightPct) {
            kbLang = lang;
            fontSize = fs;
            longSym = ls;
            kbHeightPct = hp;
            kbMode = M_LETTERS;
            symPage = 0;
            emojiArea.removeAllViews();
            buildKeyboard();
        }
        shift = false;
        capsLock = false;
        ctrl = false;
        lastShiftTap = 0;
        lastSpaceTap = 0;
        closePanel();
        closeEmoji();
        hideSnippetBar();
        refreshMods();
        captureClipboard();

        if (Prefs.isFloat(this)) {
            if (canOverlay()) {
                enterFloating();
            } else {
                Prefs.setFloat(this, false);
                Toast.makeText(this, "Izin 'tampil di atas aplikasi' belum diberikan — keyboard kembali normal", Toast.LENGTH_LONG).show();
                exitFloating();
            }
        } else {
            exitFloating();
        }
    }

    @Override
    public void onWindowShown() {
        super.onWindowShown();
        if (Prefs.isFloat(this) && canOverlay()) enterFloating();
    }

    @Override
    public void onWindowHidden() {
        super.onWindowHidden();
        teardownFloating();
    }

    @Override
    public void onFinishInputView(boolean finishingInput) {
        super.onFinishInputView(finishingInput);
        teardownFloating();
    }

    @Override
    public void onDestroy() {
        teardownFloating();
        super.onDestroy();
    }

    @Override
    public void onConfigurationChanged(android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (floating && overlayLp != null && overlayView != null && wm != null) {
            try {
                DisplayMetrics dm = getResources().getDisplayMetrics();
                int w = Math.min(dm.widthPixels - dp(10), dp(460));
                overlayLp.width = w;
                overlayLp.x = Math.min(overlayLp.x, Math.max(0, dm.widthPixels - w));
                clampLp();
                wm.updateViewLayout(overlayView, overlayLp);
            } catch (Throwable ignore) {
            }
        }
    }

    // ---------- floating keyboard ----------

    private boolean canOverlay() {
        if (Build.VERSION.SDK_INT < 23) return true;
        try {
            return Settings.canDrawOverlays(this);
        } catch (Throwable t) {
            return false;
        }
    }

    private void teardownFloating() {
        if (overlayView != null) removeOverlay();
        floating = false;
    }

    private void removeOverlay() {
        if (overlayView != null && wm != null) {
            try {
                wm.removeView(overlayView);
            } catch (Throwable ignore) {
            }
        }
        overlayView = null;
    }

    private void enterFloating() {
        if (floating && overlayView != null) return;
        ensureUi();
        try {
            ViewParent p = rootView.getParent();
            if (p instanceof ViewGroup) ((ViewGroup) p).removeView(rootView);

            if (tinyView == null) {
                tinyView = new View(this);
                tinyView.setMinimumHeight(1);
                tinyView.setLayoutParams(new ViewGroup.LayoutParams(1, 1));
            }
            setInputView(tinyView);
            inputIsTiny = true;

            wm = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
            final FrameLayout ov = new FrameLayout(this);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(C_BG);
            bg.setCornerRadius(dp(16));
            bg.setStroke(dp(1), 0xFF4A4A56);
            ov.setBackground(bg);

            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);

            LinearLayout handle = new LinearLayout(this);
            handle.setOrientation(LinearLayout.HORIZONTAL);
            handle.setGravity(Gravity.CENTER_VERTICAL);
            handle.setPadding(dp(12), 0, dp(6), 0);
            handle.setBackgroundColor(0xFF26262E);

            TextView ht = new TextView(this);
            ht.setText("⋮⋮  Geser keyboard");
            ht.setTextColor(C_TEXT_DIM);
            ht.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            handle.addView(ht, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            Button dock = new Button(this);
            dock.setText("⇲");
            dock.setAllCaps(false);
            dock.setTextColor(C_TEXT);
            dock.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            dock.setIncludeFontPadding(false);
            dock.setPadding(0, 0, 0, 0);
            dock.setMinimumWidth(0);
            dock.setMinimumHeight(0);
            dock.setBackground(bgSpecial());
            dock.setLayoutParams(new LinearLayout.LayoutParams(dp(46), dp(28)));
            dock.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Prefs.setFloat(RinganIme.this, false);
                    exitFloating();
                    Toast.makeText(RinganIme.this, "Keyboard kembali ke bawah", Toast.LENGTH_SHORT).show();
                }
            });
            handle.addView(dock);
            col.addView(handle, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(32)));

            col.addView(rootView, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            ov.addView(col, new FrameLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

            DisplayMetrics dm = getResources().getDisplayMetrics();
            int sw = dm.widthPixels;
            int sh = dm.heightPixels;
            int w = Math.min(sw - dp(10), dp(460));
            int x = (sw - w) / 2;
            int y = (int) (sh * 0.38f);

            int type = (Build.VERSION.SDK_INT >= 26)
                    ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                    : WindowManager.LayoutParams.TYPE_PHONE;
            overlayLp = new WindowManager.LayoutParams(w, WindowManager.LayoutParams.WRAP_CONTENT, type,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                            | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                            | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                    PixelFormat.TRANSLUCENT);
            overlayLp.gravity = Gravity.TOP | Gravity.START;
            overlayLp.x = x;
            overlayLp.y = y;

            handle.setOnTouchListener(new View.OnTouchListener() {
                float dx, dy;
                int ox, oy;

                @Override
                public boolean onTouch(View v, MotionEvent e) {
                    switch (e.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            dx = e.getRawX();
                            dy = e.getRawY();
                            ox = overlayLp.x;
                            oy = overlayLp.y;
                            return true;
                        case MotionEvent.ACTION_MOVE: {
                            overlayLp.x = ox + (int) (e.getRawX() - dx);
                            overlayLp.y = oy + (int) (e.getRawY() - dy);
                            clampLp();
                            try {
                                wm.updateViewLayout(ov, overlayLp);
                            } catch (Throwable ignore) {
                            }
                            return true;
                        }
                        default:
                            return false;
                    }
                }
            });

            overlayView = ov;
            wm.addView(ov, overlayLp);
            floating = true;
        } catch (Throwable t) {
            overlayView = null;
            floating = false;
            try {
                Prefs.setFloat(this, false);
            } catch (Throwable ignore) {
            }
            try {
                ViewParent p = rootView.getParent();
                if (p instanceof ViewGroup) ((ViewGroup) p).removeView(rootView);
            } catch (Throwable ignore) {
            }
            try {
                setInputView(rootView);
                inputIsTiny = false;
            } catch (Throwable ignore) {
            }
            Toast.makeText(this, "Mode melayang tidak didukung di perangkat ini", Toast.LENGTH_LONG).show();
        }
    }

    private void clampLp() {
        if (overlayView == null || overlayLp == null) return;
        DisplayMetrics dm = getResources().getDisplayMetrics();
        int w = overlayLp.width;
        int h = overlayView.getHeight() > 0 ? overlayView.getHeight() : dp(320);
        overlayLp.x = Math.max(0, Math.min(overlayLp.x, Math.max(0, dm.widthPixels - w)));
        overlayLp.y = Math.max(0, Math.min(overlayLp.y, Math.max(0, dm.heightPixels - h)));
    }

    private void exitFloating() {
        if (!floating && overlayView == null && !inputIsTiny) return;
        if (overlayView != null) removeOverlay();
        floating = false;
        if (rootView == null) return;
        if (rootView.getParent() instanceof ViewGroup) {
            try {
                ((ViewGroup) rootView.getParent()).removeView(rootView);
            } catch (Throwable ignore) {
            }
        }
        if (inputIsTiny || rootView.getParent() == null) {
            try {
                setInputView(rootView);
            } catch (Throwable ignore) {
            }
            inputIsTiny = false;
        }
    }

    private void toggleFloating() {
        boolean on = !Prefs.isFloat(this);
        if (on && !canOverlay()) {
            Toast.makeText(this, "Izinkan 'tampil di atas aplikasi' untuk keyboard melayang", Toast.LENGTH_LONG).show();
            try {
                Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
            } catch (Throwable ignore) {
            }
            return;
        }
        Prefs.setFloat(this, on);
        if (on) {
            enterFloating();
            Toast.makeText(this, "Keyboard melayang aktif — geser pegangan di atas keyboard", Toast.LENGTH_LONG).show();
        } else {
            exitFloating();
            Toast.makeText(this, "Keyboard kembali normal", Toast.LENGTH_SHORT).show();
        }
    }

    // ---------- keyboard layout ----------

    private void ensureUi() {
        if (rootView != null) return;
        rootView = new FrameLayout(this);

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(C_BG);
        bg.setCornerRadius(dp(14));
        content.setBackground(bg);
        content.setPadding(dp(4), dp(4), dp(4), dp(6));

        keyboardArea = new LinearLayout(this);
        keyboardArea.setOrientation(LinearLayout.VERTICAL);

        panelArea = new LinearLayout(this);
        panelArea.setOrientation(LinearLayout.VERTICAL);
        panelArea.setVisibility(View.GONE);

        emojiArea = new LinearLayout(this);
        emojiArea.setOrientation(LinearLayout.VERTICAL);
        emojiArea.setVisibility(View.GONE);

        snBar = new LinearLayout(this);
        snBar.setOrientation(LinearLayout.HORIZONTAL);
        snBar.setGravity(Gravity.CENTER_VERTICAL);
        snBar.setPadding(dp(4), dp(2), dp(4), dp(2));
        snBar.setBackgroundColor(0xFF26262E);
        snBar.setVisibility(View.GONE);

        content.addView(snBar);
        content.addView(keyboardArea);
        content.addView(panelArea);
        content.addView(emojiArea);
        rootView.addView(content, new FrameLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        popupLayer = new FrameLayout(this);
        rootView.addView(popupLayer, new FrameLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));

        buildKeyboard();
        applyWidth();
    }

    /** Lebar keyboard mengikuti pengaturan: sisa lebar dibagi rata kiri-kanan. */
    private void applyWidth() {
        if (rootView == null) return;
        int sw = getResources().getDisplayMetrics().widthPixels;
        int pad = Math.round(sw * (100 - kbWidthPct) / 100f / 2f);
        if (pad < 0) pad = 0;
        rootView.setPadding(pad, 0, pad, 0);
    }

    private void buildKeyboard() {
        if (keyboardArea == null) return;
        keyboardArea.removeAllViews();
        letterButtons.clear();
        letterChars.clear();
        shiftBtn = null;
        shiftTopBtn = null;
        ctrlBtn = null;
        hideAltPopup();

        if (kbMode == M_LETTERS) {
            LinearLayout r0 = newRow();
            ctrlBtn = addKey(r0, new Key("Ctrl", T_CTRL, 0, 1.0f, 14));
            shiftTopBtn = addKey(r0, new Key("Shift", T_SHIFT, 0, 0.92f, 12));
            addKey(r0, new Key("Terjemah", T_TRANS, 0, 1.5f, 12));
            addKey(r0, new Key("📋", T_CLIP, 0, 0.68f, 15));
            addKey(r0, new Key("💬", T_SNIPPET, 0, 0.68f, 15));
            addKey(r0, new Key("←", T_ARROW, KeyEvent.KEYCODE_DPAD_LEFT, 0.64f, 18));
            addKey(r0, new Key("↑", T_ARROW, KeyEvent.KEYCODE_DPAD_UP, 0.64f, 18));
            addKey(r0, new Key("↓", T_ARROW, KeyEvent.KEYCODE_DPAD_DOWN, 0.64f, 18));
            addKey(r0, new Key("→", T_ARROW, KeyEvent.KEYCODE_DPAD_RIGHT, 0.64f, 18));
            Key setK = new Key("⚙", T_SETTINGS, 0, 0.68f, 16);
            setK.longAct = LONG_FLOAT;
            addKey(r0, setK);
            keyboardArea.addView(r0);

            // Baris angka selalu tampil di atas huruf
            LinearLayout rNum = newRow();
            List<String> digits = splitCps(DIGITS);
            for (int i = 0; i < digits.size(); i++) {
                String d = digits.get(i);
                char dc = d.charAt(0);
                Key nk = new Key(d, T_CHAR, dc, 1f, 16);
                nk.alts = i < NUM_ALTS.length ? NUM_ALTS[i] : null;
                Button nb = addKey(rNum, nk);
                LinearLayout.LayoutParams nlp = (LinearLayout.LayoutParams) nb.getLayoutParams();
                nlp.height = Math.round(dp(36) * kbHeightPct / 100f);
                nb.setLayoutParams(nlp);
            }
            keyboardArea.addView(rNum);

            String[] lay = layoutFor(kbLang);
            int lts = 19;
            for (int i = 1; i <= 3; i++) {
                if (splitCps(lay[i]).size() > 10) lts = 16;
            }
            addLetterRow(lay[1], 0f, 0, lts);
            addLetterRow(lay[2], 0.35f, 1, lts);
            addShiftRow(lay[3], 2, lts);
            equalizeLetters();
            addBottomRow("?123", null);
        } else {
            LinearLayout r0 = newRow();
            addKey(r0, new Key("←", T_ARROW, KeyEvent.KEYCODE_DPAD_LEFT, 0.8f, 18));
            addKey(r0, new Key("↑", T_ARROW, KeyEvent.KEYCODE_DPAD_UP, 0.8f, 18));
            addKey(r0, new Key("↓", T_ARROW, KeyEvent.KEYCODE_DPAD_DOWN, 0.8f, 18));
            addKey(r0, new Key("→", T_ARROW, KeyEvent.KEYCODE_DPAD_RIGHT, 0.8f, 18));
            Key setK = new Key("⚙", T_SETTINGS, 0, 0.9f, 16);
            setK.longAct = LONG_FLOAT;
            addKey(r0, setK);
            keyboardArea.addView(r0);

            if (symPage == 0) {
                addSymRow("1234567890", false);
                addSymRow("@#$%&*-+()", true);
                addSymRow("\"':;!?/_=\\", false);
            } else {
                addSymRow("[]{}<>~^|`", false);
                addSymRow("€£¥₺₹₽©®™°", true);
                addSymRow("±×÷≠≈∞…•µ§", false);
            }
            addBottomRow("ABC", symPage == 0 ? "Kode" : "Simbol");
        }
        refreshMods();
    }

    private void addLetterRow(String letters, float side, int rowIdx, int ts) {
        LinearLayout row = newRow();
        if (side > 0f) row.addView(spacer(side));
        List<String> cps = splitCps(letters);
        for (int i = 0; i < cps.size(); i++) {
            char c = cps.get(i).charAt(0);
            Key k = new Key(cps.get(i), T_CHAR, c, 1f, ts);
            k.alts = altsForLetter(c, rowIdx, i);
            addLetterKey(row, k, c);
        }
        if (side > 0f) row.addView(spacer(side));
        keyboardArea.addView(row);
    }

    private void addShiftRow(String letters, int rowIdx, int ts) {
        LinearLayout row = newRow();
        shiftBtn = addKey(row, new Key("⇧", T_SHIFT, 0, 1.3f, 20));
        List<String> cps = splitCps(letters);
        for (int i = 0; i < cps.size(); i++) {
            char c = cps.get(i).charAt(0);
            Key k = new Key(cps.get(i), T_CHAR, c, 1f, ts);
            k.alts = altsForLetter(c, rowIdx, i);
            addLetterKey(row, k, c);
        }
        addDelKey(row);
        keyboardArea.addView(row);
    }

    private void addSymRow(String chars, boolean withDel) {
        LinearLayout row = newRow();
        List<String> cps = splitCps(chars);
        for (int i = 0; i < cps.size(); i++) {
            String s = cps.get(i);
            char c = s.charAt(0);
            Key k = new Key(s, T_CHAR, c, 1f, 17);
            k.alts = symAltsOf(c);
            addKey(row, k);
        }
        if (withDel) addDelKey(row);
        keyboardArea.addView(row);
    }

    private void addDelKey(LinearLayout row) {
        Key k = new Key("⌫", T_DEL, 0, 1.3f, 19);
        Button b = addKey(row, k);
        attachRepeat(b, k);
    }

    private void addBottomRow(String modeLabel, String tabLabel) {
        LinearLayout row = newRow();
        addKey(row, new Key(modeLabel, T_MODE, 0, 1.15f, 13));
        if (tabLabel != null) addKey(row, new Key(tabLabel, T_PAGE, 0, 1.05f, 12));
        Key ck = new Key(",", T_CHAR, ',', 0.65f, 17);
        ck.alts = "';";
        addKey(row, ck);
        addKey(row, new Key("😀", T_EMOJI, 0, 0.8f, 15));
        Key lk = new Key("🌐", T_LANG, 0, 0.75f, 15);
        lk.longAct = LONG_SETTINGS;
        addKey(row, lk);
        addKey(row, new Key("Spasi", T_SPACE, 0, tabLabel == null ? 3.0f : 2.6f, 13));
        Key pk = new Key(".", T_CHAR, '.', 0.65f, 17);
        pk.alts = "?!";
        addKey(row, pk);
        addKey(row, new Key("⏎", T_ENTER, 0, 1.25f, 19));
        keyboardArea.addView(row);
    }

    private static String langName(String code) {
        if ("tr".equals(code)) return "Türkçe";
        if ("ar".equals(code)) return "العربية";
        if ("es".equals(code)) return "Español";
        if ("de".equals(code)) return "Deutsch";
        if ("fr".equals(code)) return "Français";
        return "Latin";
    }

    /** Tombol 🌐: putar ke layout berikutnya yang dipilih di Pengaturan. */
    private void cycleLang() {
        List<String> list = Prefs.kbEnabled(this);
        if (list.size() < 2) {
            Toast.makeText(this, "Pilih bahasa tambahan di Pengaturan (tekan lama 🌐)", Toast.LENGTH_SHORT).show();
            return;
        }
        int idx = list.indexOf(kbLang);
        String next = list.get((idx + 1) % list.size());
        kbLang = next;
        Prefs.setKbLang(this, next);
        kbMode = M_LETTERS;
        symPage = 0;
        buildKeyboard();
        Toast.makeText(this, "Layout: " + langName(next), Toast.LENGTH_SHORT).show();
    }

    private static String[] layoutFor(String code) {
        for (String[] lay : KB_LAYOUTS) {
            if (lay[0].equals(code)) return lay;
        }
        return KB_LAYOUTS[0];
    }

    private static String accentsOf(char c) {
        for (String[] a : ACCENTS) {
            if (a[0].charAt(0) == c) return a[1];
        }
        return null;
    }

    private static String symAltsOf(char c) {
        for (String[] a : SYM_ALTS) {
            if (a[0].charAt(0) == c) return a[1];
        }
        return null;
    }

    private static String symOfLetter(char c) {
        String s = String.valueOf(c).toLowerCase(Locale.ROOT);
        for (String[] a : SYM_OF_LETTER) {
            if (a[0].equals(s)) return a[1];
        }
        return null;
    }

    private String altsForLetter(char c, int row, int pos) {
        StringBuilder sb = new StringBuilder();
        if (longSym) {
            String sy = symOfLetter(c);
            if (sy != null) sb.append(sy);
        }
        if (row == 0 && pos < DIGITS.length()) sb.append(DIGITS.charAt(pos));
        String acc = accentsOf(c);
        if (acc != null) sb.append(acc);
        if (sb.length() == 0) {
            String sym = (row == 1) ? SYM_ROW2 : SYM_ROW3;
            if (pos < sym.length()) sb.append(sym.charAt(pos));
        }
        return sb.length() > 0 ? sb.toString() : null;
    }

    private LinearLayout newRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        return row;
    }

    private View spacer(float weight) {
        View v = new View(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, keyH(), weight);
        lp.setMargins(dp(4), dp(2), dp(4), dp(2));
        v.setLayoutParams(lp);
        return v;
    }

    private int scaled(int ts) {
        float f = FONT_SCALES[Math.max(0, Math.min(fontSize, FONT_SCALES.length - 1))];
        float h = kbHeightPct / 100f;
        return Math.max(9, Math.round(ts * f * h));
    }

    /** Tinggi satu tombol keyboard, ikut pengaturan tinggi keyboard. */
    private int keyH() {
        return Math.round(dp(46) * kbHeightPct / 100f);
    }

    private Button makeBtn(String label, float weight, int textSize, Drawable bg, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, scaled(textSize));
        b.setSingleLine(true);
        b.setEllipsize(null);
        b.setTextColor(C_TEXT);
        b.setIncludeFontPadding(false);
        b.setPadding(0, 0, 0, 0);
        b.setMinimumWidth(0);
        b.setMinimumHeight(0);
        b.setGravity(Gravity.CENTER);
        b.setFocusable(false);
        b.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, keyH(), weight);
        lp.setMargins(dp(4), dp(2), dp(4), dp(2));
        b.setLayoutParams(lp);
        if (l != null) b.setOnClickListener(l);
        fitOneLine(b);
        return b;
    }

    /** Pastikan teks tombol selalu satu baris: perkecil otomatis bila tidak muat. */
    /** Samakan ukuran huruf semua tombol huruf: yang paling lebar menentukan, sisanya ikut. */
    private void equalizeLetters() {
        if (keyboardArea == null) return;
        keyboardArea.post(new Runnable() {
            @Override
            public void run() {
                if (letterButtons.isEmpty()) return;
                float minRatio = 1f;
                for (Button b : letterButtons) {
                    int avail = b.getWidth() - b.getPaddingLeft() - b.getPaddingRight();
                    if (avail <= 0) continue;
                    String up = upperOf(String.valueOf(b.getText()));
                    float need = b.getPaint().measureText(up);
                    if (need > avail) minRatio = Math.min(minRatio, (avail - 1f) / need);
                }
                if (minRatio < 0.999f) {
                    for (Button b : letterButtons) {
                        b.setTextSize(TypedValue.COMPLEX_UNIT_PX, b.getTextSize() * minRatio);
                    }
                }
            }
        });
    }

    private void fitOneLine(final Button b) {
        b.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                       int oLeft, int oTop, int oRight, int oBottom) {
                if (letterButtons.contains(b)) return;
                int avail = (right - left) - b.getPaddingLeft() - b.getPaddingRight();
                CharSequence cs = b.getText();
                if (avail <= 0 || cs == null || cs.length() == 0) return;
                float cur = b.getTextSize();
                float need = (cs instanceof Spanned)
                        ? Layout.getDesiredWidth(cs, b.getPaint())
                        : b.getPaint().measureText(cs, 0, cs.length());
                if (need <= avail) return;
                float ns = cur * (avail - 1f) / need;
                float min = dp(7);
                if (ns < min) ns = min;
                if (ns < cur - 0.25f) b.setTextSize(TypedValue.COMPLEX_UNIT_PX, ns);
            }
        });
    }

    private Button addKey(LinearLayout row, final Key key) {
        final Button b = makeBtn(key.label, key.weight, key.textSize,
                key.special ? bgSpecial() : bgKey(), new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                        hideAltPopup();
                        onKey(key);
                    }
                });
        if (key.alts != null && key.alts.length() > 0) {
            b.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                    showAltPopup(b, key.alts);
                    return true;
                }
            });
        } else if (key.longAct == LONG_FLOAT) {
            b.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                    toggleFloating();
                    return true;
                }
            });
        } else if (key.longAct == LONG_SETTINGS) {
            b.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                    startSettings();
                    return true;
                }
            });
        }
        row.addView(b);
        return b;
    }

    private void attachRepeat(final Button b, final Key key) {
        final Runnable rep = new Runnable() {
            @Override
            public void run() {
                onKey(key);
                ui.postDelayed(this, 70);
            }
        };
        b.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        v.setPressed(true);
                        v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                        hideAltPopup();
                        onKey(key);
                        ui.postDelayed(rep, 420);
                        return true;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        v.setPressed(false);
                        ui.removeCallbacks(rep);
                        return true;
                    default:
                        return false;
                }
            }
        });
    }

    private Drawable bgKey() {
        return stateBg(C_KEY, C_KEY_PRESSED);
    }

    private Drawable bgSpecial() {
        return stateBg(C_SPECIAL, C_SPECIAL_PRESSED);
    }

    private Drawable bgAccent() {
        return stateBg(C_ACCENT, C_ACCENT_PRESSED);
    }

    private Drawable stateBg(int normal, int pressed) {
        StateListDrawable sd = new StateListDrawable();
        sd.addState(new int[]{android.R.attr.state_pressed}, roundBg(pressed));
        sd.addState(new int[]{}, roundBg(normal));
        return sd;
    }

    private GradientDrawable roundBg(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(8));
        return g;
    }

    private Button smallBtn(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        b.setTextColor(C_TEXT);
        b.setIncludeFontPadding(false);
        b.setPadding(dp(10), 0, dp(10), 0);
        b.setMinimumWidth(0);
        b.setMinimumHeight(0);
        b.setBackground(bgSpecial());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(38));
        lp.setMargins(dp(2), dp(2), dp(2), dp(2));
        b.setLayoutParams(lp);
        return b;
    }

    private Locale caseLocale() {
        if ("tr".equals(kbLang)) return new Locale("tr", "TR");
        return Locale.ROOT;
    }

    private String upperOf(String s) {
        return s.toUpperCase(caseLocale());
    }

    /** Label huruf; saat tekan-lama-simbol aktif, simbolnya tampil kecil di atas huruf. */
    /** Label huruf saja (kecil/besar); simbol tekan lama tampil di pojok kanan atas tombol. */
    private CharSequence letterLabel(char c, boolean upper) {
        String base = String.valueOf(c);
        return upper ? upperOf(base) : base;
    }

    /** Tombol huruf + (bila aktif) simbol kecil di pojok kanan atas, tidak berdampingan dengan huruf. */
    private void addLetterKey(LinearLayout row, Key k, char c) {
        Button b = addKey(row, k);
        letterButtons.add(b);
        letterChars.add(c);
        if (!longSym) return;
        final String sy = symOfLetter(c);
        if (sy == null) return;
        LinearLayout.LayoutParams blp = (LinearLayout.LayoutParams) b.getLayoutParams();
        row.removeView(b);
        FrameLayout box = new FrameLayout(this);
        box.setLayoutParams(blp);
        b.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        box.addView(b);
        TextView hint = new TextView(this);
        hint.setText(sy);
        hint.setTextColor(0xFF9CC2FF);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, scaled(9));
        // Tombol punya elevation bawaan (Material) sehingga digambar di atas TextView;
        // naikkan elevation hint agar simbol pojok kanan atas terlihat.
        if (Build.VERSION.SDK_INT >= 21) hint.setElevation(dp(6));
        hint.setIncludeFontPadding(false);
        hint.setGravity(Gravity.TOP | Gravity.END);
        hint.setPadding(0, dp(3), dp(5), 0);
        hint.setClickable(false);
        hint.setFocusable(false);
        hint.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        box.addView(hint, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        row.addView(box);
    }

    private void refreshMods() {
        boolean up = shift || capsLock;
        if (ctrlBtn != null) {
            ctrlBtn.setBackground(ctrl ? bgAccent() : bgSpecial());
        }
        if (shiftBtn != null) {
            shiftBtn.setBackground(up ? bgAccent() : bgSpecial());
            shiftBtn.setText(capsLock ? "⇪" : "⇧");
        }
        if (shiftTopBtn != null) {
            shiftTopBtn.setBackground(up ? bgAccent() : bgSpecial());
            shiftTopBtn.setText(capsLock ? "Caps" : "Shift");
        }
        for (int i = 0; i < letterButtons.size(); i++) {
            char c = letterChars.get(i);
            letterButtons.get(i).setText(letterLabel(c, up));
        }
    }

    // ---------- long press alt popup ----------

    private void showAltPopup(Button anchor, String alts) {
        hideAltPopup();
        if (popupLayer == null) return;
        final LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF4C4C5A);
        bg.setCornerRadius(dp(14));
        bg.setStroke(dp(2), C_ACCENT);
        card.setBackground(bg);
        card.setPadding(dp(5), dp(5), dp(5), dp(5));
        if (Build.VERSION.SDK_INT >= 21) card.setElevation(dp(10));
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideAltPopup();
            }
        });

        // Label tombol yang sedang ditekan, mis. "q"
        CharSequence at = anchor.getText();
        if (at != null && at.length() > 0) {
            TextView cap = new TextView(this);
            cap.setText(String.valueOf(at.charAt(0)));
            cap.setTextColor(C_TEXT_DIM);
            cap.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            cap.setPadding(dp(4), 0, dp(4), 0);
            cap.setGravity(Gravity.CENTER);
            card.addView(cap);
        }

        List<String> cps = splitCps(alts);
        int max = Math.min(cps.size(), 6);
        for (int i = 0; i < max; i++) {
            final String alt = cps.get(i);
            Button b = new Button(this);
            b.setText(alt);
            b.setAllCaps(false);
            b.setTextSize(TypedValue.COMPLEX_UNIT_SP, scaled(21));
            b.setTypeface(b.getTypeface(), Typeface.BOLD);
            b.setTextColor(C_TEXT);
            b.setIncludeFontPadding(false);
            b.setPadding(0, 0, 0, 0);
            b.setMinimumWidth(0);
            b.setMinimumHeight(0);
            b.setBackground(stateBg(0xFF33333D, 0xFF5B5B6B));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(50), dp(50));
            lp.setMargins(dp(2), dp(2), dp(2), dp(2));
            b.setLayoutParams(lp);
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    InputConnection ic = getCurrentInputConnection();
                    if (ic != null) ic.commitText(alt, 1);
                    hideAltPopup();
                }
            });
            card.addView(b);
        }

        card.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        int cw = card.getMeasuredWidth();
        int ch = card.getMeasuredHeight();

        int[] a = new int[2];
        int[] r = new int[2];
        anchor.getLocationInWindow(a);
        rootView.getLocationInWindow(r);
        int ax = a[0] - r[0];
        int ay = a[1] - r[1];

        int x = ax + anchor.getWidth() / 2 - cw / 2;
        int maxX = Math.max(0, rootView.getWidth() - cw);
        if (x < 0) x = 0;
        if (x > maxX) x = maxX;

        // Selalu tampil DI ATAS tombol yang ditekan (tidak pernah di bawah jari).
        // Kalau tidak cukup ruang di atas, tempel di paling atas keyboard.
        int y = ay - ch - dp(6);
        if (y < dp(4)) y = dp(4);
        if (rootView.getHeight() > 0) {
            int maxY = Math.max(0, rootView.getHeight() - ch - dp(4));
            if (y > maxY) y = maxY;
        }

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        lp.leftMargin = x;
        lp.topMargin = y;
        popupLayer.addView(card, lp);
        popupLayer.bringToFront();
    }

    private void hideAltPopup() {
        if (popupLayer != null) popupLayer.removeAllViews();
    }

    // ---------- key handling ----------

    private void onKey(Key k) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;

        if (k.type != T_SHIFT) lastShiftTap = 0;

        if (k.type == T_CTRL) {
            ctrl = !ctrl;
            refreshMods();
            return;
        }
        if (k.type == T_SHIFT) {
            long now = SystemClock.uptimeMillis();
            if (capsLock) {
                capsLock = false;
                shift = false;
            } else if (now - lastShiftTap < 450L) {
                capsLock = true;
                shift = false;
            } else {
                shift = !shift;
            }
            lastShiftTap = now;
            refreshMods();
            return;
        }
        if (k.type == T_LANG) {
            cycleLang();
            return;
        }
        if (k.type == T_MODE) {
            if (kbMode == M_LETTERS) {
                kbMode = M_SYMBOLS;
                symPage = 0;
            } else {
                kbMode = M_LETTERS;
            }
            buildKeyboard();
            return;
        }
        if (k.type == T_PAGE) {
            symPage = (symPage == 0) ? 1 : 0;
            buildKeyboard();
            return;
        }
        if (k.type == T_KB) {
            kbMode = M_LETTERS;
            buildKeyboard();
            return;
        }
        if (k.type == T_TRANS) {
            openTranslate(ic);
            return;
        }
        if (k.type == T_SETTINGS) {
            startSettings();
            return;
        }
        if (k.type == T_CLIP) {
            openClipPanel();
            return;
        }
        if (k.type == T_SNIPPET) {
            openSnippetPanel();
            return;
        }
        if (k.type == T_EMOJI) {
            openEmoji();
            return;
        }

        if (k.type != T_CHAR && k.type != T_DEL) hideSnippetBar();

        switch (k.type) {
            case T_CHAR: {
                char c = (char) k.code;
                if (ctrl && Character.isLetter(c)) {
                    int kc = KeyEvent.KEYCODE_A + (Character.toLowerCase(c) - 'a');
                    sendKey(ic, kc, KeyEvent.META_CTRL_ON);
                    ctrl = false;
                } else {
                    String s = String.valueOf(c);
                    if ((shift || capsLock) && Character.isLetter(c)) {
                        s = upperOf(s);
                    }
                    ic.commitText(s, 1);
                    shift = false;
                    if (ctrl) ctrl = false;
                    if (Character.isLetter(c)) scheduleSnippetCheck();
                }
                refreshMods();
                break;
            }
            case T_DEL:
                if (ctrl) {
                    deleteWord(ic);
                    ctrl = false;
                    refreshMods();
                } else {
                    sendKey(ic, KeyEvent.KEYCODE_DEL, 0);
                }
                scheduleSnippetCheck();
                break;
            case T_ENTER:
                handleEnter(ic);
                break;
            case T_SPACE: {
                long now = SystemClock.uptimeMillis();
                if (now - lastSpaceTap < 320) {
                    CharSequence b4 = ic.getTextBeforeCursor(1, 0);
                    if (b4 != null && b4.length() == 1 && b4.charAt(0) == ' ') {
                        ic.deleteSurroundingText(1, 0);
                        ic.commitText(". ", 1);
                        lastSpaceTap = 0;
                        break;
                    }
                }
                lastSpaceTap = now;
                ic.commitText(" ", 1);
                break;
            }
            case T_ARROW: {
                int meta = 0;
                if (shift) meta |= KeyEvent.META_SHIFT_ON;
                if (ctrl) meta |= KeyEvent.META_CTRL_ON;
                sendKey(ic, k.code, meta);
                break;
            }
            default:
                break;
        }
    }

    private void startSettings() {
        Intent i = new Intent(this, SettingsActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(i);
    }

    private void sendKey(InputConnection ic, int keyCode, int meta) {
        long now = SystemClock.uptimeMillis();
        ic.sendKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0, meta));
        ic.sendKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0, meta));
    }

    private void handleEnter(InputConnection ic) {
        EditorInfo ei = getCurrentInputEditorInfo();
        if (ei != null) {
            boolean multiline = (ei.inputType & InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0;
            int action = ei.imeOptions & EditorInfo.IME_MASK_ACTION;
            if (!multiline && action != EditorInfo.IME_ACTION_NONE
                    && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
                ic.performEditorAction(action);
                return;
            }
        }
        sendKey(ic, KeyEvent.KEYCODE_ENTER, 0);
    }

    private void deleteWord(InputConnection ic) {
        CharSequence before = ic.getTextBeforeCursor(200, 0);
        if (before == null || before.length() == 0) {
            sendKey(ic, KeyEvent.KEYCODE_DEL, 0);
            return;
        }
        String s = before.toString();
        int end = s.length();
        while (end > 0 && Character.isWhitespace(s.charAt(end - 1))) end--;
        while (end > 0 && isWordChar(s.charAt(end - 1))) end--;
        int n = s.length() - end;
        if (n <= 0) n = 1;
        ic.deleteSurroundingText(n, 0);
    }

    private static boolean isWordChar(char c) {
        return Character.isLetterOrDigit(c) || c == '\'' || c == '’' || c == '-' || c == '_';
    }

    // ---------- balas cepat: popup pilihan ----------

    private final Runnable snCheckTask = new Runnable() {
        @Override
        public void run() {
            checkSnippet(getCurrentInputConnection());
        }
    };

    /** Tunda sedikit supaya teks hasil commitText sudah terbaca di semua aplikasi. */
    private void scheduleSnippetCheck() {
        ui.removeCallbacks(snCheckTask);
        ui.postDelayed(snCheckTask, 45);
    }

    /** Cek kata sebelum kursor; bila sama dengan kata kunci, tampilkan bar pilihan Pakai / Biarkan. */
    private void checkSnippet(InputConnection ic) {
        if (ic == null || snBar == null) return;
        List<String[]> list = Prefs.snippets(this);
        if (list.isEmpty()) {
            hideSnippetBar();
            return;
        }
        CharSequence before = ic.getTextBeforeCursor(80, 0);
        if (before == null) {
            hideSnippetBar();
            return;
        }
        String s = before.toString();
        int end = s.length();
        if (end == 0 || Character.isWhitespace(s.charAt(end - 1))) {
            hideSnippetBar();
            return;
        }
        int start = end;
        while (start > 0 && isWordChar(s.charAt(start - 1))) start--;
        if (start == end) {
            hideSnippetBar();
            return;
        }
        String word = s.substring(start, end);
        for (String[] sn : list) {
            if (sn[0].equalsIgnoreCase(word)) {
                showSnippetBar(sn[0], sn[1]);
                return;
            }
        }
        hideSnippetBar();
    }

    private void showSnippetBar(final String key, final String text) {
        if (snBar == null) return;
        if (key.equals(snKey) && text.equals(snText) && snBar.getVisibility() == View.VISIBLE) return;
        snKey = key;
        snText = text;
        snBar.removeAllViews();

        TextView tv = new TextView(this);
        tv.setText("💬 " + preview(text, 34));
        tv.setTextColor(C_TEXT);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setPadding(dp(8), 0, dp(8), 0);
        snBar.addView(tv, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button use = smallBtn("Pakai");
        use.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                applySnippet();
            }
        });
        snBar.addView(use);

        Button keep = smallBtn("Biarkan");
        keep.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideSnippetBar();
            }
        });
        snBar.addView(keep);

        snBar.setVisibility(View.VISIBLE);
    }

    private void applySnippet() {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null && snKey != null && snText != null) {
            ic.deleteSurroundingText(snKey.length(), 0);
            ic.commitText(snText, 1);
        }
        hideSnippetBar();
    }

    private void hideSnippetBar() {
        if (snBar == null) return;
        if (snBar.getVisibility() != View.GONE) snBar.setVisibility(View.GONE);
        snKey = null;
        snText = null;
    }

    // ---------- panels ----------

    private void openPanel() {
        hideAltPopup();
        closeEmoji();
        keyboardArea.setVisibility(View.GONE);
        panelArea.setVisibility(View.VISIBLE);
    }

    private void closePanel() {
        translateSeq++;
        if (panelArea == null) return;
        panelArea.removeAllViews();
        panelArea.setVisibility(View.GONE);
        keyboardArea.setVisibility(View.VISIBLE);
    }

    private void closeEmoji() {
        if (emojiArea == null) return;
        emojiArea.setVisibility(View.GONE);
        if (panelArea == null || panelArea.getVisibility() != View.VISIBLE) {
            keyboardArea.setVisibility(View.VISIBLE);
        }
    }

    // ---------- translate panel ----------

    private static final int MAX_TRANSLATE_CHARS = 12000;

    private void openTranslate(InputConnection ic) {
        String text = null;
        boolean fromSelection = false;
        int before = 0;
        int after = 0;

        CharSequence sel = ic.getSelectedText(0);
        if (sel != null && sel.toString().trim().length() > 0) {
            text = sel.toString();
            fromSelection = true;
        } else {
            CharSequence b = ic.getTextBeforeCursor(MAX_TRANSLATE_CHARS + 1, 0);
            CharSequence a = ic.getTextAfterCursor(MAX_TRANSLATE_CHARS + 1, 0);
            String bs = b == null ? "" : b.toString();
            String as = a == null ? "" : a.toString();
            boolean cut = false;
            if (bs.length() > MAX_TRANSLATE_CHARS) {
                bs = bs.substring(bs.length() - MAX_TRANSLATE_CHARS);
                cut = true;
            }
            if (as.length() > MAX_TRANSLATE_CHARS) {
                as = as.substring(0, MAX_TRANSLATE_CHARS);
                cut = true;
            }
            if (cut) {
                Toast.makeText(this, "Teks terlalu panjang — hanya " + MAX_TRANSLATE_CHARS
                        + " karakter di sekitar kursor yang diterjemahkan", Toast.LENGTH_LONG).show();
            }
            String full = bs + as;
            if (full.trim().length() > 0) {
                text = full.trim();
                before = bs.length();
                after = as.length();
            }
        }

        twWord = text;
        twLen = before;
        twAfter = after;
        twSelected = fromSelection;
        twResult = null;
        buildTranslatePanel();

        if (text == null) {
            tvWord.setText("Belum ada teks");
            tvDirection.setText("");
            tvResult.setText("Ketik atau tempel teks di kolom, lalu tekan Terjemah. Bisa juga blok sebagian teks untuk menerjemahkan bagian itu saja.");
            setResultButtons(false);
        } else {
            tvWord.setText((fromSelection ? "✂ " : "") + preview(text, 40));
            tvDirection.setText(dirLabel(Prefs.source(this), Prefs.target(this)));
            tvResult.setText("Menerjemahkan…");
            setResultButtons(false);
            translateAsync(text);
        }
        fitTranslateScroll();
    }

    private void buildTranslatePanel() {
        panelArea.removeAllViews();
        openPanel();

        int p = dp(14);

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(p, dp(4), p, 0);

        tvWord = new TextView(this);
        tvWord.setTextColor(C_TEXT_DIM);
        tvWord.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        tvWord.setSingleLine(true);
        tvWord.setEllipsize(TextUtils.TruncateAt.END);
        head.addView(tvWord, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        tvDirection = new TextView(this);
        tvDirection.setTextColor(C_ACCENT);
        tvDirection.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        head.addView(tvDirection);

        tvResult = new TextView(this);
        tvResult.setTextColor(C_TEXT);
        tvResult.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        tvResult.setPadding(p, dp(6), p, dp(10));

        translateScroll = new ScrollView(this);
        translateScroll.addView(tvResult);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(p, 0, p, dp(6));

        btnReplace = panelBtn("Ganti");
        btnInsert = panelBtn("Sisipkan");
        btnCopy = panelBtn("Salin");
        Button btnClose = panelBtn("Tutup");
        row.addView(btnReplace);
        row.addView(btnInsert);
        row.addView(btnCopy);
        row.addView(btnClose);

        btnReplace.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                replaceWord();
            }
        });
        btnInsert.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                InputConnection ic = getCurrentInputConnection();
                if (ic != null && twResult != null) {
                    ic.commitText(twResult, 1);
                    closePanel();
                }
            }
        });
        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                closePanel();
            }
        });

        panelArea.addView(head);
        panelArea.addView(translateScroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        panelArea.addView(row);
    }

    private Button panelBtn(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        b.setTextColor(C_TEXT);
        b.setIncludeFontPadding(false);
        b.setPadding(0, 0, 0, 0);
        b.setMinimumWidth(0);
        b.setMinimumHeight(0);
        b.setBackground(bgSpecial());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(42), 1f);
        lp.setMargins(dp(2), dp(2), dp(2), dp(2));
        b.setLayoutParams(lp);
        return b;
    }

    private void setResultButtons(boolean enabled) {
        if (btnReplace == null) return;
        btnReplace.setEnabled(enabled);
        btnInsert.setEnabled(enabled);
        btnCopy.setEnabled(enabled);
        btnReplace.setAlpha(enabled ? 1f : 0.45f);
        btnInsert.setAlpha(enabled ? 1f : 0.45f);
        btnCopy.setAlpha(enabled ? 1f : 0.45f);
    }

    private void replaceWord() {
        if (twResult == null) return;
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        if (twSelected) {
            ic.commitText(twResult, 1);
        } else {
            ic.deleteSurroundingText(twLen, twAfter);
            ic.commitText(twResult, 1);
        }
        closePanel();
    }

    private void copyResult() {
        if (twResult == null) return;
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("terjemahan", twResult));
            Prefs.addClip(this, twResult);
            Toast.makeText(this, "Terjemahan disalin", Toast.LENGTH_SHORT).show();
        }
    }

    /** Batasi tinggi area hasil (maks 190dp) lalu bisa digulir. */
    private void fitTranslateScroll() {
        if (translateScroll == null || tvResult == null) return;
        translateScroll.post(new Runnable() {
            @Override
            public void run() {
                if (translateScroll == null || tvResult == null) return;
                int maxH = dp(190);
                int h = tvResult.getHeight();
                ViewGroup.LayoutParams lp = translateScroll.getLayoutParams();
                if (lp == null) return;
                int want = h > maxH ? maxH : ViewGroup.LayoutParams.WRAP_CONTENT;
                if (lp.height != want) {
                    lp.height = want;
                    translateScroll.setLayoutParams(lp);
                }
            }
        });
    }

    private void translateAsync(final String word) {
        final String source = Prefs.source(this);
        final String target = Prefs.target(this);
        final int seq = ++translateSeq;

        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                TranslateEngine.Result res = null;
                String err = null;
                try {
                    res = TranslateEngine.translate(word, source, target);
                } catch (Exception e) {
                    err = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
                }
                final TranslateEngine.Result fRes = res;
                final String fErr = err;
                ui.post(new Runnable() {
                    @Override
                    public void run() {
                        if (seq != translateSeq) return;
                        if (fRes != null) {
                            twResult = fRes.text;
                            tvResult.setTextSize(TypedValue.COMPLEX_UNIT_SP, fRes.text.length() > 160 ? 17 : 20);
                            tvResult.setText(fRes.text);
                            fitTranslateScroll();
                            String srcLabel = source.equals("auto")
                                    ? (fRes.detected != null ? fRes.detected.toUpperCase() : "AUTO")
                                    : source.toUpperCase();
                            tvDirection.setText(srcLabel + " → " + fRes.target.toUpperCase());
                            setResultButtons(true);
                        } else {
                            twResult = null;
                            tvResult.setText("Gagal menerjemahkan: " + fErr);
                            setResultButtons(false);
                            fitTranslateScroll();
                        }
                    }
                });
            }
        });
        t.start();
    }

    private static String dirLabel(String src, String tgt) {
        String s = (src == null || src.length() == 0 || src.equals("auto")) ? "AUTO" : src.toUpperCase();
        return s + " → " + tgt.toUpperCase();
    }

    // ---------- clipboard panel ----------

    private void captureClipboard() {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null && cm.hasPrimaryClip()) {
                ClipData cd = cm.getPrimaryClip();
                if (cd != null && cd.getItemCount() > 0) {
                    CharSequence cs = cd.getItemAt(0).coerceToText(this);
                    if (cs != null) Prefs.addClip(this, cs.toString());
                }
            }
        } catch (Throwable ignore) {
        }
    }

    private void openClipPanel() {
        captureClipboard();
        buildClipPanel();
    }

    private static String preview(String s, int max) {
        String v = s.replace("\n", " ").replace("\r", " ").replace("\t", " ").trim();
        while (v.contains("  ")) v = v.replace("  ", " ");
        if (v.length() > max) v = v.substring(0, max) + "…";
        return v;
    }

    private void buildClipPanel() {
        panelArea.removeAllViews();
        openPanel();

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(dp(10), dp(4), dp(6), dp(2));

        TextView title = new TextView(this);
        title.setText("📋 Papan klip");
        title.setTextColor(C_TEXT);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        head.addView(title, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button clr = smallBtn("Bersihkan");
        clr.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Prefs.clearClips(RinganIme.this);
                Toast.makeText(RinganIme.this, "Riwayat biasa dibersihkan — yang 📌 tetap disimpan", Toast.LENGTH_SHORT).show();
                buildClipPanel();
            }
        });
        head.addView(clr);

        Button close = smallBtn("Tutup");
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                closePanel();
            }
        });
        head.addView(close);
        panelArea.addView(head);

        List<String[]> clips = Prefs.clipsInfo(this);
        if (clips.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText("Belum ada riwayat. Salin teks dulu (Ctrl+C atau tombol Salin), lalu buka lagi.");
            tv.setTextColor(C_TEXT_DIM);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            tv.setPadding(dp(12), dp(8), dp(12), dp(12));
            panelArea.addView(tv);
            return;
        }

        int max = Math.min(clips.size(), 14);
        for (int i = 0; i < max; i++) {
            final String s = clips.get(i)[0];
            final boolean pinned = "1".equals(clips.get(i)[1]);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(44));
            rlp.setMargins(dp(6), dp(2), dp(6), dp(2));
            row.setLayoutParams(rlp);

            Button b = new Button(this);
            b.setAllCaps(false);
            b.setText((pinned ? "📌 " : "") + preview(s, 70));
            b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            b.setTextColor(C_TEXT);
            b.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            b.setPadding(dp(12), 0, dp(12), 0);
            b.setIncludeFontPadding(false);
            b.setSingleLine(true);
            b.setEllipsize(TextUtils.TruncateAt.END);
            b.setBackground(bgKey());
            b.setLayoutParams(new LinearLayout.LayoutParams(0, dp(44), 1f));
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    InputConnection ic = getCurrentInputConnection();
                    if (ic != null) ic.commitText(s, 1);
                    closePanel();
                }
            });
            b.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    Prefs.removeClip(RinganIme.this, s);
                    Toast.makeText(RinganIme.this, "Dihapus dari riwayat", Toast.LENGTH_SHORT).show();
                    buildClipPanel();
                    return true;
                }
            });
            row.addView(b);

            Button pin = new Button(this);
            pin.setAllCaps(false);
            pin.setText(pinned ? "📌" : "📍");
            pin.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            pin.setTextColor(C_TEXT);
            pin.setIncludeFontPadding(false);
            pin.setPadding(0, 0, 0, 0);
            pin.setMinimumWidth(0);
            pin.setMinimumHeight(0);
            pin.setBackground(pinned ? bgAccent() : bgSpecial());
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(dp(46), dp(44));
            plp.setMargins(dp(2), 0, 0, 0);
            pin.setLayoutParams(plp);
            pin.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    boolean now = !pinned;
                    Prefs.setPinned(RinganIme.this, s, now);
                    Toast.makeText(RinganIme.this,
                            now ? "Disematkan — tidak akan hilang" : "Sematan dilepas",
                            Toast.LENGTH_SHORT).show();
                    buildClipPanel();
                }
            });
            row.addView(pin);

            panelArea.addView(row);
        }

        TextView hint = new TextView(this);
        hint.setText("Ketuk = tempel · tekan lama = hapus · 📍 = sematkan agar tidak hilang");
        hint.setTextColor(C_TEXT_DIM);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        hint.setPadding(dp(12), dp(4), dp(12), dp(6));
        panelArea.addView(hint);
    }

    // ---------- quick reply panel ----------

    private void openSnippetPanel() {
        buildSnippetPanel();
    }

    private void buildSnippetPanel() {
        panelArea.removeAllViews();
        openPanel();

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(dp(10), dp(4), dp(6), dp(2));

        TextView title = new TextView(this);
        title.setText("💬 Balas cepat");
        title.setTextColor(C_TEXT);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        head.addView(title, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button close = smallBtn("Tutup");
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                closePanel();
            }
        });
        head.addView(close);
        panelArea.addView(head);

        final List<String[]> list = Prefs.snippets(this);
        if (list.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText("Belum ada balas cepat. Tambah di Pengaturan (⚙) → Balas cepat: isi kata kunci dan teks, lalu Simpan. "
                    + "Setelah itu ketik kata kuncinya dan tekan spasi — teks langsung terpasang.");
            tv.setTextColor(C_TEXT_DIM);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            tv.setPadding(dp(12), dp(8), dp(12), dp(12));
            panelArea.addView(tv);
            return;
        }

        int max = Math.min(list.size(), 12);
        for (int i = 0; i < max; i++) {
            final String[] sn = list.get(i);
            Button b = new Button(this);
            b.setAllCaps(false);
            b.setText(sn[0] + "  →  " + preview(sn[1], 60));
            b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            b.setTextColor(C_TEXT);
            b.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            b.setPadding(dp(12), 0, dp(12), 0);
            b.setIncludeFontPadding(false);
            b.setSingleLine(true);
            b.setEllipsize(TextUtils.TruncateAt.END);
            b.setBackground(bgKey());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(44));
            lp.setMargins(dp(6), dp(2), dp(6), dp(2));
            b.setLayoutParams(lp);
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    InputConnection ic = getCurrentInputConnection();
                    if (ic != null) ic.commitText(sn[1], 1);
                    closePanel();
                }
            });
            b.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    List<String[]> cur = Prefs.snippets(RinganIme.this);
                    for (int j = cur.size() - 1; j >= 0; j--) {
                        if (cur.get(j)[0].equalsIgnoreCase(sn[0])) cur.remove(j);
                    }
                    Prefs.saveSnippets(RinganIme.this, cur);
                    Toast.makeText(RinganIme.this, "Balas cepat dihapus", Toast.LENGTH_SHORT).show();
                    buildSnippetPanel();
                    return true;
                }
            });
            panelArea.addView(b);
        }

        TextView hint = new TextView(this);
        hint.setText("Ketuk = sisipkan teks · tekan lama = hapus · atau ketik kata kunci → muncul popup Pakai/Biarkan");
        hint.setTextColor(C_TEXT_DIM);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        hint.setPadding(dp(12), dp(4), dp(12), dp(6));
        panelArea.addView(hint);
    }

    // ---------- emoji ----------

    private void openEmoji() {
        hideAltPopup();
        panelArea.removeAllViews();
        panelArea.setVisibility(View.GONE);
        keyboardArea.setVisibility(View.GONE);
        emojiArea.setVisibility(View.VISIBLE);
        buildEmoji();
    }

    private void buildEmoji() {
        if (emojiArea == null) return;
        emojiArea.removeAllViews();

        LinearLayout tabs = newRow();
        for (int i = 0; i < EMOJI_CATS.length; i++) {
            final int idx = i;
            String label = new String(Character.toChars(EMOJI_CATS[i].codePointAt(0)));
            Button b = makeBtn(label, 1f, 16, idx == emojiCat ? bgAccent() : bgSpecial(),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            emojiCat = idx;
                            buildEmoji();
                        }
                    });
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) b.getLayoutParams();
            lp.height = dp(36);
            b.setLayoutParams(lp);
            tabs.addView(b);
        }
        emojiArea.addView(tabs);

        List<String> cps = splitCps(EMOJI_CATS[emojiCat]);
        int max = Math.min(cps.size(), 56);
        LinearLayout row = null;
        for (int i = 0; i < max; i++) {
            if (i % 8 == 0) {
                row = newRow();
                emojiArea.addView(row);
            }
            final String em = cps.get(i);
            Button b = makeBtn(em, 1f, 21, bgKey(), new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    InputConnection ic = getCurrentInputConnection();
                    if (ic != null) ic.commitText(em, 1);
                }
            });
            row.addView(b);
        }

        LinearLayout br = newRow();
        br.addView(makeBtn("ABC", 1.3f, 13, bgSpecial(), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                closeEmoji();
            }
        }));
        Key del = new Key("⌫", T_DEL, 0, 1.2f, 19);
        Button db = addKey(br, del);
        attachRepeat(db, del);
        addKey(br, new Key("Spasi", T_SPACE, 0, 3.6f, 13));
        addKey(br, new Key("⏎", T_ENTER, 0, 1.3f, 19));
        emojiArea.addView(br);
    }

    // ---------- helpers ----------

    private static List<String> splitCps(String s) {
        List<String> out = new ArrayList<String>();
        int i = 0;
        while (i < s.length()) {
            int cp = s.codePointAt(i);
            out.add(new String(Character.toChars(cp)));
            i += Character.charCount(cp);
        }
        return out;
    }

    private int dp(float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                getResources().getDisplayMetrics()));
    }
}
