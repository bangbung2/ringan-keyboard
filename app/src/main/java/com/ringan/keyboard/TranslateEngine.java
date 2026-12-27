package com.ringan.keyboard;

import org.json.JSONArray;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

/**
 * Mesin terjemah ringan (tanpa API key).
 * - source = "auto" -> Google mendeteksi bahasa sumber; kalau ternyata sama dengan
 *   bahasa tujuan (atau hasil sama dengan aslinya), otomatis coba bahasa pasangannya.
 * - source = kode bahasa (mis. "en") -> arah terjemahan ditetapkan dari awal: source -> target.
 */
public final class TranslateEngine {

    private static final String UA = "Mozilla/5.0 (Linux; Android 13) RinganKeyboard/1.0";

    public static final class Result {
        public final String text;
        public final String target;
        public final String detected;

        Result(String text, String target, String detected) {
            this.text = text;
            this.target = target;
            this.detected = detected;
        }
    }

    public static Result translate(String text, String source, String target) throws Exception {
        boolean auto = source == null || source.length() == 0 || source.equals("auto");
        String sl = auto ? "auto" : source;

        Result r = translateAll(text, sl, target);

        if (auto) {
            boolean sourceIsTarget = r.detected != null && r.detected.equalsIgnoreCase(target);
            boolean unchanged = r.text != null && r.text.trim().equalsIgnoreCase(text.trim());
            if (sourceIsTarget || unchanged) {
                String partner = target.equals("id") ? "en" : "id";
                Result r2 = translateAll(text, "auto", partner);
                if (r2.text != null && !r2.text.trim().equalsIgnoreCase(text.trim())) {
                    return r2;
                }
            }
        }
        return r;
    }

    /** Potongan teks panjang dipecah per ~2500 karakter di batas baris/spasi. */
    private static final int CHUNK = 2500;

    private static Result translateAll(String text, String sl, String target) throws Exception {
        if (text == null) throw new IllegalArgumentException("Teks kosong");
        if (text.length() <= CHUNK) return viaPublic(text, sl, target);

        StringBuilder out = new StringBuilder();
        String detected = null;
        int i = 0;
        while (i < text.length()) {
            int end = Math.min(text.length(), i + CHUNK);
            if (end < text.length()) {
                int nl = text.lastIndexOf('\n', end);
                if (nl > i) {
                    end = nl;
                } else {
                    int sp = text.lastIndexOf(' ', end);
                    if (sp > i) end = sp;
                }
            }
            String part = text.substring(i, end);
            if (part.trim().length() > 0) {
                Result r = viaPublic(part, sl, target);
                if (detected == null) detected = r.detected;
                if (out.length() > 0) out.append(' ');
                out.append(r.text == null ? "" : r.text.trim());
            }
            int j = end;
            boolean newline = false;
            while (j < text.length()) {
                char ch = text.charAt(j);
                if (ch == ' ' || ch == '\t' || ch == '\r') {
                    j++;
                } else if (ch == '\n') {
                    newline = true;
                    j++;
                } else {
                    break;
                }
            }
            if (j < text.length() && out.length() > 0) {
                out.append(newline ? "\n" : " ");
            }
            i = j;
        }
        return new Result(out.toString().trim(), target, detected);
    }

    private static Result viaPublic(String text, String source, String target) throws Exception {
        Exception last = null;
        try {
            return viaSingle(text, source, target);
        } catch (Exception e) {
            last = e;
        }
        try {
            return viaClients5(text, source, target);
        } catch (Exception e) {
            last = e;
        }
        throw last;
    }

    private static Result viaSingle(String text, String source, String target) throws Exception {
        String base = "https://translate.googleapis.com/translate_a/single?client=dict-chrome-ex&sl="
                + URLEncoder.encode(source, "UTF-8")
                + "&tl=" + URLEncoder.encode(target, "UTF-8")
                + "&dt=t";
        String enc = URLEncoder.encode(text, "UTF-8");
        HttpURLConnection c;
        if (enc.length() > 900) {
            c = openPost(base);
            OutputStream os = c.getOutputStream();
            os.write(("q=" + enc).getBytes("UTF-8"));
            os.flush();
            os.close();
        } else {
            c = open(base + "&q=" + enc);
        }
        try {
            int code = c.getResponseCode();
            if (code != 200) {
                throw new IOException("HTTP " + code);
            }
            String body = readAll(c.getInputStream());
            JSONArray arr = new JSONArray(body);
            JSONArray segs = arr.getJSONArray(0);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < segs.length(); i++) {
                Object o = segs.opt(i);
                if (o instanceof JSONArray) {
                    JSONArray seg = (JSONArray) o;
                    if (!seg.isNull(0)) {
                        sb.append(seg.optString(0, ""));
                    }
                }
            }
            String detected = (arr.length() > 2 && !arr.isNull(2)) ? arr.getString(2) : null;
            return new Result(unescape(sb.toString()), target, detected);
        } finally {
            c.disconnect();
        }
    }

    private static Result viaClients5(String text, String source, String target) throws Exception {
        String base = "https://clients5.google.com/translate_a/t?client=dict-chrome-ex&sl="
                + URLEncoder.encode(source, "UTF-8")
                + "&tl=" + URLEncoder.encode(target, "UTF-8");
        String enc = URLEncoder.encode(text, "UTF-8");
        HttpURLConnection c;
        if (enc.length() > 900) {
            c = openPost(base);
            OutputStream os = c.getOutputStream();
            os.write(("q=" + enc).getBytes("UTF-8"));
            os.flush();
            os.close();
        } else {
            c = open(base + "&q=" + enc);
        }
        try {
            int code = c.getResponseCode();
            if (code != 200) {
                throw new IOException("HTTP " + code);
            }
            String body = readAll(c.getInputStream());
            JSONArray arr = new JSONArray(body);
            JSONArray first = arr.getJSONArray(0);
            String tr = first.optString(0, "");
            String detected = (first.length() > 1 && !first.isNull(1)) ? first.optString(1, null) : null;
            return new Result(unescape(tr), target, detected);
        } finally {
            c.disconnect();
        }
    }

    private static HttpURLConnection openPost(String url) throws IOException {
        HttpURLConnection c = open(url);
        c.setRequestMethod("POST");
        c.setDoOutput(true);
        c.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
        return c;
    }

    private static HttpURLConnection open(String url) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(8000);
        c.setReadTimeout(8000);
        c.setRequestProperty("User-Agent", UA);
        return c;
    }

    private static String readAll(InputStream in) throws IOException {
        if (in == null) return "";
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n;
        while ((n = in.read(buf)) > 0) {
            bos.write(buf, 0, n);
        }
        in.close();
        return bos.toString("UTF-8");
    }

    private static String unescape(String s) {
        return s.replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&apos;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&amp;", "&");
    }

    private TranslateEngine() {
    }
}
