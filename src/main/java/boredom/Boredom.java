package boredom;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class Boredom implements ClientModInitializer {
    public static KeyMapping rushKey;
    public static int power = 25;          // 1 to 100, set by the slider
    public static boolean brainrot = false;

    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir().resolve("boredom.txt");
    private static final Random RANDOM = new Random();
    private static final List<Pop> POPS = new ArrayList<>();
    private static int rushTicks = 0;
    private static long total = 0;

    private static final String[] SCIENCE = {
        "+DOPAMINE", "C8H11NO2", "D1 receptor!", "D2 receptor!", "Reward prediction error",
        "VTA firing", "Nucleus accumbens", "Synapse go brr", "153.18 g/mol"
    };
    private static final String[] BRAINROT = {
        "+1000 AURA", "W", "SHEESH", "LET HIM COOK", "GOATED", "NO CAP",
        "PEAK", "COMBO x99", "+DOPAMINE HIT"
    };
    private static final int[] COLORS = {
        0xFF5555, 0xFFAA00, 0xFFFF55, 0x55FF55, 0x55FFFF, 0xFF55FF, 0xFFFFFF
    };

    private static final class Pop {
        String text;
        int color;
        float x, y;
        int age;
    }

    @Override
    public void onInitializeClient() {
        load();
        rushKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.boredom.rush", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.boredom"));
        ClientTickEvents.END_CLIENT_TICK.register(Boredom::tick);
        HudRenderCallback.EVENT.register((graphics, delta) -> draw(graphics));
    }

    private static void tick(Minecraft mc) {
        while (rushKey.consumeClick()) {
            rushTicks = 60; // 3 seconds
        }

        Iterator<Pop> it = POPS.iterator();
        while (it.hasNext()) {
            Pop p = it.next();
            p.y -= 0.004f;
            if (++p.age > 30) it.remove();
        }

        if (rushTicks <= 0) return;
        rushTicks--;

        String[] words = brainrot ? BRAINROT : SCIENCE;
        int amount = 1 + power / 12;
        for (int i = 0; i < amount; i++) {
            Pop p = new Pop();
            p.text = words[RANDOM.nextInt(words.length)];
            p.color = COLORS[RANDOM.nextInt(COLORS.length)];
            p.x = 0.05f + RANDOM.nextFloat() * 0.9f;
            p.y = 0.15f + RANDOM.nextFloat() * 0.75f;
            POPS.add(p);
            total++;
        }
        if (rushTicks % 3 == 0) {
            float pitch = 0.7f + RANDOM.nextFloat();
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, pitch));
        }
    }

    private static void draw(GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        for (Pop p : POPS) {
            int textWidth = mc.font.width(p.text);
            int x = (int) (p.x * width) - textWidth / 2;
            x = Math.max(2, Math.min(x, width - textWidth - 2));
            graphics.drawString(mc.font, p.text, x, (int) (p.y * height), p.color, true);
        }
        if (rushTicks > 0) {
            String banner = "DOPAMINE RUSH! " + reading() + "  (total: " + total + ")";
            graphics.drawCenteredString(mc.font, banner, width / 2, 12, 0xFFFF55);
        }
    }

    /** A made-up game number, not a real measurement. */
    public static String reading() {
        return brainrot ? (power * 1000) + " aura" : (power * 10) + " nM (pretend)";
    }

    public static void save() {
        try {
            Files.writeString(CONFIG, power + "\n" + brainrot + "\n");
        } catch (IOException e) {
            System.err.println("[Boredom] Could not save settings: " + e.getMessage());
        }
    }

    private static void load() {
        try {
            if (!Files.exists(CONFIG)) return;
            List<String> lines = Files.readAllLines(CONFIG);
            power = Math.max(1, Math.min(100, Integer.parseInt(lines.get(0).trim())));
            brainrot = Boolean.parseBoolean(lines.get(1).trim());
        } catch (IOException | RuntimeException e) {
            System.err.println("[Boredom] Could not load settings: " + e.getMessage());
        }
    }
}
