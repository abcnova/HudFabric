package dev.nova.hudfabric;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

/** Keeps the note board's HUD text and editor preview at the same measured size. */
public final class NoteBoardLayout {
    private static String cachedNote;
    private static int cachedWidth;
    private static Object cachedFont;
    private static List<String> cachedLines;

    private NoteBoardLayout() { }

    public static List<String> lines(String note, int maxWidth, ToIntFunction<String> measure, Object font) {
        if (note != null && note.equals(cachedNote) && maxWidth == cachedWidth && font == cachedFont) return cachedLines;
        List<String> result = new ArrayList<>();
        if (note == null || note.isBlank()) return List.of();
        String[] source = note.split("\\n", -1);
        for (int row = 0; row < Math.min(5, source.length); row++) {
            String remaining = source[row];
            if (remaining.isEmpty()) {
                result.add("");
                continue;
            }
            while (!remaining.isEmpty()) {
                if (measure.applyAsInt(remaining) <= maxWidth) {
                    result.add(remaining);
                    break;
                }
                int split = 0;
                int space = -1;
                for (int end = 1; end <= remaining.length(); end++) {
                    if (end < remaining.length() && Character.isLowSurrogate(remaining.charAt(end))) continue;
                    if (measure.applyAsInt(remaining.substring(0, end)) > maxWidth) break;
                    split = end;
                    if (Character.isWhitespace(remaining.charAt(end - 1))) space = end;
                }
                if (split == 0) split = Character.charCount(remaining.codePointAt(0));
                if (space > 0) split = space;
                result.add(remaining.substring(0, split).stripTrailing());
                remaining = remaining.substring(split).stripLeading();
            }
        }
        cachedNote = note;
        cachedWidth = maxWidth;
        cachedFont = font;
        cachedLines = List.copyOf(result);
        return cachedLines;
    }

    public static int height(List<String> lines) {
        return Math.max(56, 44 + Math.max(1, lines.size()) * 12);
    }
}
