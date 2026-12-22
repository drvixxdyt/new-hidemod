package pl.hidemod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;

public class HideScreen extends Screen {
    private static final int W = 300, H = 186, ROW_H = 34;
    private static final int PANEL = 0xF0141621, ROW = 0xFF1E2130, ROW_HOVER = 0xFF282C40;
    private static final int ACCENT = 0xFF7C5CFF, OFF = 0xFF44485C;
    private static final int TEXT = 0xFFF2F3F8, DIM = 0xFF8B90A8;

    private KeyBinding listening;
    private final float[] anim = new float[3];
    private long lastTime;

    public HideScreen() {
        super(Text.literal("Hide Entities"));
        for (int i = 0; i < 3; i++) anim[i] = isOn(i) ? 1 : 0;
        lastTime = Util.getMeasuringTimeMs();
    }

    private static boolean isOn(int i) {
        return i == 0 ? Config.hidePlayers : i == 1 ? Config.hideMobs : Config.hitThrough;
    }

    private static void flip(int i) {
        if (i == 0) Config.hidePlayers = !Config.hidePlayers;
        else if (i == 1) Config.hideMobs = !Config.hideMobs;
        else Config.hitThrough = !Config.hitThrough;
        Config.save();
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }
    private int rowY(int i) { return top() + 36 + i * (ROW_H + 4); }
    private int chipX() { return left() + W - 122; }
    private int menuChipY() { return top() + H - 24; }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    /** Prostokat z zaokraglonymi rogami. */
    private static void round(DrawContext c, int x, int y, int w, int h, int r, int color) {
        c.fill(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            int inset = r - (int) Math.round(Math.sqrt(r * r - d * d));
            c.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            c.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
    }

    private static int mix(int a, int b, float t) {
        int out = 0xFF000000;
        for (int s = 0; s <= 16; s += 8) {
            int from = (a >> s) & 255, to = (b >> s) & 255;
            out |= (int) (from + (to - from) * t) << s;
        }
        return out;
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta); // przyciemnione i rozmyte tlo

        long now = Util.getMeasuringTimeMs();
        float step = Math.min(1f, (now - lastTime) / 120f);
        lastTime = now;

        int x = left(), y = top();
        round(c, x - 1, y - 1, W + 2, H + 2, 8, ACCENT);
        round(c, x, y, W, H, 7, PANEL);
        c.drawText(textRenderer, "§lHIDE ENTITIES", x + 14, y + 14, TEXT, false);
        String ver = "v1.1";
        c.drawText(textRenderer, ver, x + W - 14 - textRenderer.getWidth(ver), y + 14, DIM, false);
        c.fill(x + 14, y + 28, x + W - 14, y + 29, ACCENT);

        drawRow(c, mx, my, 0, Items.PLAYER_HEAD, "Ukryj graczy", "innych niż Ty", HideMod.playersKey, step);
        drawRow(c, mx, my, 1, Items.ZOMBIE_HEAD, "Ukryj moby", "też zwierzęta", HideMod.mobsKey, step);
        drawRow(c, mx, my, 2, Items.IRON_SWORD, "Bij przez ukrytych", "cios leci dalej", null, step);

        c.drawText(textRenderer, "Klawisz menu", x + 14, menuChipY() + 4, DIM, false);
        drawChip(c, mx, my, chipX(), menuChipY(), HideMod.menuKey);
    }

    private void drawRow(DrawContext c, int mx, int my, int i, Item icon, String name, String sub,
                         KeyBinding key, float step) {
        int x = left() + 8, y = rowY(i), w = W - 16;
        anim[i] += ((isOn(i) ? 1 : 0) - anim[i]) * step;

        round(c, x, y, w, ROW_H, 5, inside(mx, my, x, y, w, ROW_H) ? ROW_HOVER : ROW);
        c.drawItem(new ItemStack(icon), x + 8, y + 9);
        c.drawText(textRenderer, name, x + 32, y + 7, TEXT, false);
        c.drawText(textRenderer, sub, x + 32, y + 19, DIM, false);

        if (key != null) drawChip(c, mx, my, chipX(), y + 9, key);

        int sx = x + w - 38, sy = y + 9;
        round(c, sx, sy, 30, 16, 8, mix(OFF, ACCENT, anim[i]));
        round(c, sx + 2 + Math.round(14 * anim[i]), sy + 2, 12, 12, 6, TEXT);
    }

    private void drawChip(DrawContext c, int mx, int my, int x, int y, KeyBinding key) {
        String label = listening == key ? "naciśnij..."
                : key.isUnbound() ? "+ bind" : key.getBoundKeyLocalizedText().getString();
        label = textRenderer.trimToWidth(label, 66);
        boolean hot = listening == key || inside(mx, my, x, y, 72, 16);
        round(c, x, y, 72, 16, 4, hot ? ACCENT : OFF);
        c.drawText(textRenderer, label, x + 36 - textRenderer.getWidth(label) / 2, y + 4, TEXT, false);
    }

    private void click() {
        client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    private void bind(InputUtil.Key input) {
        listening.setBoundKey(input);
        listening = null;
        KeyBinding.updateKeysByCode();
        client.options.write();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (listening != null) {
            bind(InputUtil.Type.MOUSE.createFromCode(button));
            return true;
        }
        if (button != 0) return false;

        KeyBinding[] keys = {HideMod.playersKey, HideMod.mobsKey, null};
        for (int i = 0; i < 3; i++) {
            if (keys[i] != null && inside(mx, my, chipX(), rowY(i) + 9, 72, 16)) {
                listening = keys[i];
                click();
                return true;
            }
            if (inside(mx, my, left() + 8, rowY(i), W - 16, ROW_H)) {
                flip(i);
                click();
                return true;
            }
        }
        if (inside(mx, my, chipX(), menuChipY(), 72, 16)) {
            listening = HideMod.menuKey;
            click();
            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (listening != null) {
            // ESC usuwa bind
            bind(keyCode == GLFW.GLFW_KEY_ESCAPE
                    ? InputUtil.UNKNOWN_KEY
                    : InputUtil.fromKeyCode(keyCode, scanCode));
            return true;
        }
        if (HideMod.menuKey.matchesKey(keyCode, scanCode)) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
