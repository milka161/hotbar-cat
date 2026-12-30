package hotbarcat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** The pictures from cat.txt, kept as strips of equal pixels. */
final class Pictures {
    static final String LETTERS = "ogdwpke";

    record Strip(int x, int y, int length, int letter) {}
    record Picture(int width, int height, List<Strip> strips) {
        /** Stands on the line y with its middle at x. */
        void draw(GuiGraphicsExtractor g, int[] coat, int x, int y, boolean mirrored) {
            int left = x - width / 2, top = y - height;
            for (Strip s : strips) {
                int a = mirrored ? left + width - s.x - s.length : left + s.x;
                g.fill(a, top + s.y, a + s.length, top + s.y + 1, coat[s.letter]);
            }
        }
    }

    private static final Map<String, Picture> ALL = new HashMap<>();
    static Picture get(String name) { if (ALL.isEmpty()) load(); return ALL.get(name); }

    private static void load() {
        try (var in = new BufferedReader(new InputStreamReader(Pictures.class.getResourceAsStream("/assets/hotbarcat/cat.txt"), StandardCharsets.UTF_8))) {
            String name = null; List<String> rows = new ArrayList<>();
            for (String l; (l = in.readLine()) != null; ) {
                if (l.startsWith("#") || l.isBlank()) continue;
                if (l.startsWith("= ")) { add(name, rows); name = l.substring(2).trim(); rows = new ArrayList<>(); } else rows.add(l);
            }
            add(name, rows);
        } catch (IOException e) { throw new UncheckedIOException(e); }
    }

    private static void add(String name, List<String> rows) {
        if (name == null) return;
        List<Strip> strips = new ArrayList<>(); int width = 0;
        for (int y = 0; y < rows.size(); y++) {
            String r = rows.get(y); width = Math.max(width, r.length());
            for (int x = 0, n; x < r.length(); x = n) {
                n = x + 1; while (n < r.length() && r.charAt(n) == r.charAt(x)) n++;
                int letter = LETTERS.indexOf(r.charAt(x));
                if (letter >= 0) strips.add(new Strip(x, y, n - x, letter));
            }
        }
        ALL.put(name, new Picture(width, rows.size(), List.copyOf(strips)));
    }
}
