package de.chatgpt.ancientdebrissound;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class SoundConfig {
    private static final Path FILE = Path.of("config", "ancient-debris-sound.json");
    public static String sound = "minecraft:ui.toast.challenge_complete";
    public static float volume = 1.0F;

    private SoundConfig() {}

    public static void load() {
        try {
            Files.createDirectories(FILE.getParent());
            if (Files.exists(FILE)) {
                JsonObject json = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
                if (json.has("sound")) sound = json.get("sound").getAsString();
                if (json.has("volume")) volume = Math.max(0.0F, Math.min(1.0F, json.get("volume").getAsFloat()));
            } else save();
        } catch (Exception e) {
            System.err.println("[Ancient Debris Sound] Config konnte nicht geladen werden: " + e.getMessage());
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            JsonObject json = new JsonObject();
            json.addProperty("sound", sound);
            json.addProperty("volume", volume);
            Files.writeString(FILE, json.toString());
        } catch (IOException e) {
            System.err.println("[Ancient Debris Sound] Config konnte nicht gespeichert werden: " + e.getMessage());
        }
    }
}
