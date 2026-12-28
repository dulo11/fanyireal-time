package com.zhou.floatingtranslator;

import java.util.ArrayList;
import java.util.List;

/** Catalog from pinned TinyASR upstream web/index.html, API 10. */
final class TinyAsrPacks {
    static final String PREFIX = "tinyasr_";
    static final String BASE = "https://huggingface.co/TelegramMessenger/TinyASR/resolve/main/models/";
    static boolean isTiny(String id) { return id != null && id.startsWith(PREFIX); }
    private static final String[][] PACKS = {
        {"en-ru-uk", "English, Russian, Ukrainian", "en,ru,uk", "33.4"},
        {"en-es-it-pt", "Spanish, Italian, Portuguese", "es,it,pt", "32.2"},
        {"uz", "Uzbek", "uz-Latn,uz-Latin-Russian,uz-Cyrl", "34.2"},
        {"fa", "Persian", "fa", "35.8"},
        {"en-km", "Khmer", "km", "30.1"},
        {"ar", "Arabic (standard + 11 dialects)", "ar,ar-EG,ar-Levantine,ar-Gulf,ar-IQ,ar-MA,ar-DZ,ar-TN,ar-LY,ar-SD,ar-YE,ar-MR", "31.3"},
        {"id-ms", "Indonesian, Malay", "id,ms", "31.3"},
        {"fr-de", "French, German", "fr,de", "32.3"},
        {"zh", "Chinese (Simplified, Traditional)", "zh-Hans,zh-Hant", "37.2"},
        {"tr-az", "Turkish, Azerbaijani", "tr,az", "31.3"},
        {"hi-mr-ur", "Hindi, Marathi, Urdu", "hi,hi-Deva,mr,mr-Deva,ur", "31.8"},
        {"pl-cs-sk", "Polish, Czech, Slovak", "pl,cs,sk", "31.8"},
        {"bg-sr-hr-bs-sl-mk", "Bulgarian, Serbian, Croatian, Bosnian, Slovenian, Macedonian", "bg,sr,sr_latn,hr,bs,sl,mk", "35.8"},
        {"ko", "Korean", "ko", "36.0"},
        {"vi", "Vietnamese", "vi", "35.1"},
        {"nl-sv-no-da-is-af", "Dutch, Swedish, Norwegian, Danish, Icelandic, Afrikaans", "nl,sv,no-Bokmål,no-Nynorsk,da,is,af", "36.5"},
        {"ja", "Japanese (Standard, Hiragana, Katakana)", "ja,ja-Hira,ja-Kana", "37.0"},
        {"he", "Hebrew", "he", "36.1"},
        {"kk-ky", "Kazakh, Kyrgyz", "kk,ky", "36.0"},
        {"th-lo", "Thai, Lao", "th,lo", "35.1"},
        {"my", "Burmese", "my", "34.2"},
        {"gu-bn-pa-si-or-as", "Gujarati, Bengali, Punjabi, Sinhala, Odia, Assamese", "gu,bn,pa,si,or,as", "36.5"},
        {"ta-te-kn-ml", "Tamil, Telugu, Kannada, Malayalam", "ta,te,kn,ml", "37.0"},
        {"hu-fi-et", "Hungarian, Finnish, Estonian", "hu,fi,et", "36.2"},
        {"ro-sq", "Romanian, Albanian", "ro,sq", "35.1"},
        {"el", "Greek", "el", "34.2"},
        {"ka-hy", "Georgian, Armenian", "ka,hy", "35.1"},
        {"yue", "Cantonese", "yue", "37.9"},
        {"lt-lv", "Lithuanian, Latvian", "lt,lv", "35.1"},
        {"ku", "Kurdish (Kurmanji, Sorani)", "ku-Kurmanji,ku-Sorani", "35.1"},
        {"tt-ba", "Tatar, Bashkir", "tt,ba", "36.0"},
        {"mn", "Mongolian", "mn", "35.0"},
        {"tg", "Tajik", "tg", "35.0"},
        {"tk", "Turkmen", "tk", "35.0"},
        {"am", "Amharic", "am", "35.0"},
        {"be", "Belarusian", "be", "35.1"},
        {"bn", "Bengali", "bn", "34.2"},
    };
    static List<OfflineAsrModelCatalog.Model> models() {
        List<OfflineAsrModelCatalog.Model> out = new ArrayList<>();
        for (String[] p : PACKS) {
            out.add(new OfflineAsrModelCatalog.Model(PREFIX + p[0], "TinyASR · " + p[1],
                "INT4版｜固定单语｜纯本地 · " + p[2],
                BASE + p[0] + ".tzf.gz", "", "约 " + p[3] + " MiB（压缩）", "tinyasr", false, false));
        }
        return out;
    }
    static long estimatedCompressedBytes(String id) {
        for (String[] p : PACKS) {
            if ((PREFIX + p[0]).equals(id)) return (long) Math.ceil(Double.parseDouble(p[3]) * 1024 * 1024);
        }
        return 0L;
    }
    static String language(String id, String source) {
        if (source == null) return null;
        String tag = source.replace('_','-');
        String base = tag.split("-")[0];
        for (String[] p : PACKS) if ((PREFIX + p[0]).equals(id)) {
            String[] langs = p[2].split(",");
            for (String s : langs) if (s.equalsIgnoreCase(tag)) return s;
            for (String s : langs) if (s.split("-")[0].equalsIgnoreCase(base)) return s;
        }
        return null;
    }
    private TinyAsrPacks() {}
}
