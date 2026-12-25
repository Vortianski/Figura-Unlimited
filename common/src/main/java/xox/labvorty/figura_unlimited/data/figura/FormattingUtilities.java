package xox.labvorty.figura_unlimited.data.figura;

import java.util.Locale;

public final class FormattingUtilities {
    public static String formatSize(long bytes) {
        if (bytes >= 1048576) {
            return String.format(Locale.ROOT, "%.2f MiB", bytes / 1048576.0);
        }

        if (bytes >= 1024) {
            return String.format(Locale.ROOT, "%.2f KiB", bytes / 1024.0);
        }

        return bytes + " B";
    }

    public static String formatDuration(long milliseconds) {
        if (milliseconds >= 1000) {
            return String.format(Locale.ROOT, "%.2f s", milliseconds / 1000.0);
        }

        return milliseconds + " ms";
    }
}
