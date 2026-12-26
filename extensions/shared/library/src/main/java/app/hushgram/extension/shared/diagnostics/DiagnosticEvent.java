/*
 * Copyright 2026 icysymmetra/tiktok-patches-for-morphe contributors
 * https://github.com/icysymmetra/tiktok-patches-for-morphe
 */
package app.hushgram.extension.shared.diagnostics;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public final class DiagnosticEvent {
    /**
     * One formatter per thread, kept for the life of the thread.
     *
     * <p>{@link SimpleDateFormat} is not thread safe, so it cannot simply be a static, and
     * building one per call was costing a formatter, a time zone lookup and a pattern parse on
     * every logged line.
     */
    private static final ThreadLocal<SimpleDateFormat> TIMESTAMP = ThreadLocal.withInitial(() -> {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        return format;
    });

    public final DiagnosticCategory category;
    public final long timestamp;
    public final String thread;
    public final String source;
    public final String level;
    public final String message;

    // Retain only the sanitized fields until an export or crash snapshot actually needs text.
    private volatile String formatted;
    private final int length;

    public DiagnosticEvent(
            DiagnosticCategory category,
            long timestamp,
            String thread,
            String source,
            String level,
            String message
    ) {
        this.category = category;
        this.timestamp = timestamp;
        this.thread = thread;
        this.source = source;
        this.level = level;
        this.message = message;
        // UTC yyyy-MM-dd'T'HH:mm:ss.SSS'Z' has 24 characters for ordinary Unix dates.
        // Atypical years may need more digits. Compute those exactly before the buffer lock.
        length = timestamp >= 0 && timestamp < 253402300800000L
                ? 24 + 5 * 3 + category.value.length() + chars(thread) + chars(source) + chars(level) + chars(message)
                : format().length();
    }

    private static int chars(String text) {
        return text == null ? 4 : text.length();
    }

    public int formattedLength() {
        return length;
    }

    public String format() {
        String cached = formatted;
        if (cached != null) return cached;
        synchronized (this) {
            if (formatted == null) {
                formatted = category.value + " | " + TIMESTAMP.get().format(new Date(timestamp))
                        + " | " + thread + " | " + source + " | " + level + " | " + message;
            }
            return formatted;
        }
    }
}
