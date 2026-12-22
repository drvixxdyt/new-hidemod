package pl.hidemod;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("hidemod.properties");

    public static boolean hidePlayers;
    public static boolean hideMobs;
    public static boolean hitThrough = true;

    /** Czy ta postac jest teraz ukryta. */
    public static boolean isHidden(Entity e) {
        if (e instanceof PlayerEntity) {
            return hidePlayers && e != MinecraftClient.getInstance().player;
        }
        return hideMobs && e instanceof MobEntity;
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(FILE)) {
            p.load(r);
            hidePlayers = Boolean.parseBoolean(p.getProperty("hidePlayers"));
            hideMobs = Boolean.parseBoolean(p.getProperty("hideMobs"));
            hitThrough = Boolean.parseBoolean(p.getProperty("hitThrough", "true"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("hidePlayers", Boolean.toString(hidePlayers));
        p.setProperty("hideMobs", Boolean.toString(hideMobs));
        p.setProperty("hitThrough", Boolean.toString(hitThrough));
        try (Writer w = Files.newBufferedWriter(FILE)) {
            p.store(w, "Hide Entities");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
