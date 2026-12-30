package hotbarcat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

/** config/hotbarcat.json */
final class Settings {
    boolean visible = true, sounds = true;
    String coat = "gray";

    /** Colors in the order of Pictures.LETTERS: outline, fur, stripes, white parts, pink, eyes, shine. */
    static final Map<String, int[]> COATS = new LinkedHashMap<>();
    private static void coat(String name, int... c) { for (int i = 0; i < c.length; i++) c[i] |= 0xFF000000; COATS.put(name, c); }
    static {
        coat("gray", 0x1E1D26, 0x8E929C, 0x646873, 0xFBF6EC, 0xE58F93, 0x1E1D26, 0xFFFFFF);
        coat("black", 0x0B0A10, 0x34323D, 0x292731, 0x3D3B47, 0xC77C84, 0xE8C74A, 0xFFF3B0);
        coat("tuxedo", 0x0B0A10, 0x34323D, 0x292731, 0xFBF6EC, 0xE58F93, 0x86C25A, 0xE9FFD0);
        coat("orange", 0x3A1C10, 0xE0914A, 0xBF6B2C, 0xFFF1DC, 0xE58F93, 0x2C1B12, 0xFFFFFF);
        coat("white", 0x55525E, 0xF1EEE8, 0xDAD5CD, 0xFFFFFF, 0xF0A3A8, 0x3F7FB8, 0xFFFFFF);
        coat("brown", 0x24170F, 0x8A6748, 0x5F4430, 0xEBD9BE, 0xD9858A, 0x1E1510, 0xFFFFFF);
        coat("cream", 0x3B2D28, 0xE9D9BF, 0x8D6E5C, 0xFFF9EE, 0xD9858A, 0x2F6FA8, 0xFFFFFF);
    }
    int[] colors() { return COATS.getOrDefault(coat, COATS.get("gray")); }

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("hotbarcat.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    static Settings load() {
        try { if (Files.exists(FILE)) { Settings s = GSON.fromJson(Files.readString(FILE), Settings.class); if (s != null && s.coat != null) return s; } }
        catch (IOException | RuntimeException e) { HotbarCat.LOG.warn("Could not read {}", FILE, e); }
        return new Settings();
    }
    void save() { try { Files.writeString(FILE, GSON.toJson(this)); } catch (IOException e) { HotbarCat.LOG.warn("Could not write {}", FILE, e); } }
}
