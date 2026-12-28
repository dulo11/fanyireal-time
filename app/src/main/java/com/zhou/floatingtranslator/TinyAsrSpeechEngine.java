package com.zhou.floatingtranslator;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.NativeLong;
import com.sun.jna.Pointer;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.util.Collections;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/** Native TinyASR API v10. All audio stays inside the process. */
final class TinyAsrSpeechEngine implements AutoCloseable {
    public interface Api extends Library {
        int tinyasr_version();
        Pointer tinyasr_load_file(String model, String vad, byte[] error, NativeLong errorLength);
        void tinyasr_set_threads(Pointer model, int threads);
        void tinyasr_free(Pointer model);
        Pointer tinyasr_session_new(Pointer model, String language, Pointer clock, int beam,
            int lowCpu, byte[] error, NativeLong errorLength);
        Pointer tinyasr_session_push(Pointer session, float[] audio, NativeLong count);
        Pointer tinyasr_session_finish(Pointer session);
        void tinyasr_session_free(Pointer session);
    }
    private static Api api() {
        Api a = Native.load("tinyasr", Api.class, Collections.singletonMap(Library.OPTION_STRING_ENCODING, "UTF-8"));
        if (a.tinyasr_version() != 10) throw new IllegalStateException("TinyASR 引擎 API 版本不匹配");
        return a;
    }
    static void checkEngineAvailable() { api(); }
    private static String error(byte[] e) { return Native.toString(e, "UTF-8"); }
    private static Pointer load(Api a, File dir) {
        byte[] e = new byte[1024];
        Pointer p = a.tinyasr_load_file(new File(dir, "model.tzf").getAbsolutePath(),
            new File(dir, "silero_vad.onnx").getAbsolutePath(), e, new NativeLong(e.length));
        if (p == null) throw new IllegalStateException("TinyASR 模型验证失败：" + error(e));
        return p;
    }
    static void validate(File dir) {
        try {
            Api a = api();
            Pointer p = load(a, dir);
            a.tinyasr_free(p);
        } catch (Throwable e) { throw new IllegalStateException("TinyASR 原生引擎或模型验证失败", e); }
    }
    private final Context context;
    private final String id, source, profile;
    private final SherpaSpeechEngine.Callback callback;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final AtomicInteger queued = new AtomicInteger();
    private volatile boolean closed, ready;
    private Api nativeApi;
    private Pointer model, session;
    private String lang;
    TinyAsrSpeechEngine(Context context, String id, String source, String profile, SherpaSpeechEngine.Callback callback) {
        this.context = context.getApplicationContext(); this.id = id;
        this.source = source; this.profile = profile; this.callback = callback;
    }
    boolean isReady() { return ready && !closed; }
    void prepare() {
        worker.execute(() -> {
            try {
                lang = TinyAsrPacks.language(id, source);
                if (lang == null) throw new IllegalStateException("所选 TinyASR 包不支持输入语种：" + source);
                File dir;
                try (OfflineModelStore store = new OfflineModelStore(context)) {
                    if (!store.isInstalled(id)) throw new IllegalStateException("请先在离线模型中心下载该语言包");
                    dir = store.modelDir(id);
                }
                if (closed) return;
                nativeApi = api(); model = load(nativeApi, dir);
                nativeApi.tinyasr_set_threads(model, 1);
                newSession();
                ready = true;
                post(() -> callback.onReady("TinyASR INT4 · " + lang));
            } catch (Throwable e) { fail(e); }
        });
    }
    private void newSession() {
        byte[] e = new byte[1024];
        int beam = SherpaSpeechEngine.PROFILE_LOW_LATENCY.equals(profile) ? 1 : 4;
        session = nativeApi.tinyasr_session_new(model, lang, null, beam, 0, e, new NativeLong(e.length));
        if (session == null) throw new IllegalStateException("TinyASR 会话失败：" + error(e));
    }
    synchronized void acceptPcm(byte[] bytes, int length) {
        if (!isReady()) return;
        if (queued.get() >= 128) { ready = false; post(() -> callback.onError("TinyASR 推理速度不足，已停止接收声音")); return; }
        int n = Math.min(length, bytes.length) / 2;
        if (n <= 0) return;
        float[] samples = new float[n];
        for (int i = 0; i < n; i++) samples[i] = (short)((bytes[2*i] & 255) | (bytes[2*i+1] << 8)) / 32768f;
        queued.incrementAndGet();
        worker.execute(() -> {
            try {
                if (!closed && ready) events(nativeApi.tinyasr_session_push(session, samples, new NativeLong(samples.length)));
            } catch (Throwable e) { fail(e); }
            finally { queued.decrementAndGet(); }
        });
    }
    private void events(Pointer json) throws Exception {
        if (json == null) return;
        JSONArray events = new JSONArray(json.getString(0, "UTF-8"));
        for (int i = 0; i < events.length(); i++) {
            JSONObject event = events.getJSONObject(i);
            if (!"commit".equals(event.optString("type"))) continue;
            JSONArray words = event.optJSONArray("words");
            if (words == null) continue;
            StringBuilder text = new StringBuilder();
            boolean noSpaces = lang.startsWith("zh") || lang.startsWith("ja") || lang.equals("yue");
            for (int j = 0; j < words.length(); j++) {
                JSONObject word = words.getJSONObject(j);
                String w = word.optString("text");
                if (w.isEmpty()) continue;
                if (text.length() > 0 && !noSpaces && !word.optBoolean("join") && !Character.isWhitespace(w.charAt(0))) text.append(' ');
                text.append(w);
            }
            String result = text.toString().trim();
            if (!result.isEmpty()) post(() -> callback.onText(result, source));
        }
    }
    synchronized void flush() {
        if (!isReady()) return;
        worker.execute(() -> {
            if (!isReady()) return;
            try {
                events(nativeApi.tinyasr_session_finish(session));
                nativeApi.tinyasr_session_free(session); session = null;
                newSession();
            } catch (Throwable e) { fail(e); }
        });
    }
    private void post(Runnable r) { main.post(() -> { if (!closed) r.run(); }); }
    private void fail(Throwable e) {
        ready = false;
        String message = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
        post(() -> callback.onError("TinyASR：" + message));
    }
    @Override public synchronized void close() {
        if (closed) return;
        closed = true; ready = false;
        worker.execute(() -> {
            if (nativeApi != null) {
                if (session != null) nativeApi.tinyasr_session_free(session);
                if (model != null) nativeApi.tinyasr_free(model);
            }
            session = null; model = null;
        });
        worker.shutdown();
    }
}
