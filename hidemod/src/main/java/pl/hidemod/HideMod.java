package pl.hidemod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class HideMod implements ClientModInitializer {
    public static KeyBinding menuKey;
    public static KeyBinding playersKey;
    public static KeyBinding mobsKey;

    @Override
    public void onInitializeClient() {
        Config.load();

        menuKey = register("key.hidemod.menu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        playersKey = register("key.hidemod.players", GLFW.GLFW_KEY_UNKNOWN);
        mobsKey = register("key.hidemod.mobs", GLFW.GLFW_KEY_UNKNOWN);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                client.setScreen(new HideScreen());
            }
            while (playersKey.wasPressed()) {
                Config.hidePlayers = !Config.hidePlayers;
                Config.save();
                notify(client, "Gracze", Config.hidePlayers);
            }
            while (mobsKey.wasPressed()) {
                Config.hideMobs = !Config.hideMobs;
                Config.save();
                notify(client, "Moby", Config.hideMobs);
            }
        });
    }

    private static KeyBinding register(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyBinding(name, InputUtil.Type.KEYSYM, code, "category.hidemod"));
    }

    private static void notify(MinecraftClient client, String what, boolean hidden) {
        if (client.player != null) {
            client.player.sendMessage(Text.literal(what + ": " + (hidden ? "ukryte" : "widoczne")), true);
        }
    }
}
