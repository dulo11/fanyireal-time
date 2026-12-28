package com.zhou.floatingtranslator;

import java.util.ArrayList;
import java.util.List;

/** Catalog from pinned TinyASR upstream web/index.html, API 10. */
final class TinyAsrPacks {
    static final String PREFIX = "tinyasr_";
    static final String BASE = "https://huggingface.co/TelegramMessenger/TinyASR/resolve/main/models/";
    static boolean isTiny(String id) { return id != null && id.startsWith(PREFIX); }
    private static final String[][] PACKS = {
        {"en-ru-uk", "English, Russian, Ukrainian", "en,ru,uk", "33.4", "英语、俄语、乌克兰语"},
        {"en-es-it-pt", "Spanish, Italian, Portuguese", "es,it,pt", "32.2", "西班牙语、意大利语、葡萄牙语"},
        {"uz", "Uzbek", "uz-Latn,uz-Latin-Russian,uz-Cyrl", "34.2", "乌兹别克语（拉丁文、俄文混合、西里尔文）"},
        {"fa", "Persian", "fa", "35.8", "波斯语"},
        {"en-km", "Khmer", "km", "30.1", "高棉语（柬埔寨语）"},
        {"ar", "Arabic (standard + 11 dialects)", "ar,ar-EG,ar-Levantine,ar-Gulf,ar-IQ,ar-MA,ar-DZ,ar-TN,ar-LY,ar-SD,ar-YE,ar-MR", "31.3", "阿拉伯语（标准语及11种方言）"},
        {"id-ms", "Indonesian, Malay", "id,ms", "31.3", "印度尼西亚语（印尼语）、马来语"},
        {"fr-de", "French, German", "fr,de", "32.3", "法语、德语"},
        {"zh", "Chinese (Simplified, Traditional)", "zh-Hans,zh-Hant", "37.2", "普通话（中文·简体、繁体）"},
        {"tr-az", "Turkish, Azerbaijani", "tr,az", "31.3", "土耳其语、阿塞拜疆语"},
        {"hi-mr-ur", "Hindi, Marathi, Urdu", "hi,hi-Deva,mr,mr-Deva,ur", "31.8", "印地语、马拉地语、乌尔都语"},
        {"pl-cs-sk", "Polish, Czech, Slovak", "pl,cs,sk", "31.8", "波兰语、捷克语、斯洛伐克语"},
        {"bg-sr-hr-bs-sl-mk", "Bulgarian, Serbian, Croatian, Bosnian, Slovenian, Macedonian", "bg,sr,sr_latn,hr,bs,sl,mk", "35.8", "保加利亚语、塞尔维亚语、克罗地亚语、波斯尼亚语、斯洛文尼亚语、马其顿语"},
        {"ko", "Korean", "ko", "36.0", "韩语（朝鲜语）"},
        {"vi", "Vietnamese", "vi", "35.1", "越南语"},
        {"nl-sv-no-da-is-af", "Dutch, Swedish, Norwegian, Danish, Icelandic, Afrikaans", "nl,sv,no-Bokmål,no-Nynorsk,da,is,af", "36.5", "荷兰语、瑞典语、挪威语、丹麦语、冰岛语、南非荷兰语"},
        {"ja", "Japanese (Standard, Hiragana, Katakana)", "ja,ja-Hira,ja-Kana", "37.0", "日语（标准、平假名、片假名）"},
        {"he", "Hebrew", "he", "36.1", "希伯来语"},
        {"kk-ky", "Kazakh, Kyrgyz", "kk,ky", "36.0", "哈萨克语、吉尔吉斯语"},
        {"th-lo", "Thai, Lao", "th,lo", "35.1", "泰语、老挝语"},
        {"my", "Burmese", "my", "34.2", "缅甸语"},
        {"gu-bn-pa-si-or-as", "Gujarati, Bengali, Punjabi, Sinhala, Odia, Assamese", "gu,bn,pa,si,or,as", "36.5", "古吉拉特语、孟加拉语、旁遮普语、僧伽罗语、奥里亚语、阿萨姆语"},
        {"ta-te-kn-ml", "Tamil, Telugu, Kannada, Malayalam", "ta,te,kn,ml", "37.0", "泰米尔语、泰卢固语、卡纳达语、马拉雅拉姆语"},
        {"hu-fi-et", "Hungarian, Finnish, Estonian", "hu,fi,et", "36.2", "匈牙利语、芬兰语、爱沙尼亚语"},
        {"ro-sq", "Romanian, Albanian", "ro,sq", "35.1", "罗马尼亚语、阿尔巴尼亚语"},
        {"el", "Greek", "el", "34.2", "希腊语"},
        {"ka-hy", "Georgian, Armenian", "ka,hy", "35.1", "格鲁吉亚语、亚美尼亚语"},
        {"yue", "Cantonese", "yue", "37.9", "粤语（广东话、广府话）"},
        {"lt-lv", "Lithuanian, Latvian", "lt,lv", "35.1", "立陶宛语、拉脱维亚语"},
        {"ku", "Kurdish (Kurmanji, Sorani)", "ku-Kurmanji,ku-Sorani", "35.1", "库尔德语（库尔曼吉、索拉尼）"},
        {"tt-ba", "Tatar, Bashkir", "tt,ba", "36.0", "鞑靼语、巴什基尔语"},
        {"mn", "Mongolian", "mn", "35.0", "蒙古语"},
        {"tg", "Tajik", "tg", "35.0", "塔吉克语"},
        {"tk", "Turkmen", "tk", "35.0", "土库曼语"},
        {"am", "Amharic", "am", "35.0", "阿姆哈拉语"},
        {"be", "Belarusian", "be", "35.1", "白俄罗斯语"},
        {"bn", "Bengali", "bn", "34.2", "孟加拉语"},
    };
    static List<OfflineAsrModelCatalog.Model> models() {
        List<OfflineAsrModelCatalog.Model> out = new ArrayList<>();
        for (String[] p : PACKS) {
            out.add(new OfflineAsrModelCatalog.Model(PREFIX + p[0], "TinyASR · " + p[4],
                "INT4版｜固定单语｜纯本地\n英文：" + p[1] + "\n文件：" + p[0] + ".tzf.gz\n语言代码：" + p[2],
                BASE + p[0] + ".tzf.gz", "", "约 " + p[3] + " MiB（压缩）", "tinyasr", false, false));
        }
        return out;
    }
    static boolean matches(OfflineAsrModelCatalog.Model model, String query) {
        String q = query == null ? "" : query.trim().toLowerCase(java.util.Locale.ROOT);
        if (q.isEmpty()) return true;
        String haystack = (model.name + " " + model.remark + " " + model.id + " " + model.url)
            .toLowerCase(java.util.Locale.ROOT);
        if (model.id.equals(PREFIX + "zh")) haystack += " 汉语 国语 简体中文 繁体中文 mandarin";
        if (model.id.equals(PREFIX + "yue")) haystack += " 香港话 广东语 cantonese";
        for (String token : q.split("\\s+")) if (!haystack.contains(token)) return false;
        return true;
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
