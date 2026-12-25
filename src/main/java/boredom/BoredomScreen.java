package boredom;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Settings screen built only from vanilla widgets, so it matches Minecraft's menus. */
public class BoredomScreen extends Screen {
    private final Screen parent;
    private Button keyButton;
    private boolean listening = false;

    public BoredomScreen(Screen parent) {
        super(Component.literal("Boredom Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = height / 4;

        keyButton = addRenderableWidget(Button.builder(keyLabel(), b -> {
            listening = true;
            b.setMessage(Component.literal("> Press a key <"));
        }).bounds(x, y, 200, 20).build());

        addRenderableWidget(new AbstractSliderButton(x, y + 24, 200, 20,
                Component.empty(), (Boredom.power - 1) / 99.0) {
            {
                updateMessage();
            }

            @Override
            protected void updateMessage() {
                setMessage(Component.literal("Dopamine: " + Boredom.power + "%"));
            }

            @Override
            protected void applyValue() {
                Boredom.power = 1 + (int) Math.round(value * 99);
            }
        });

        addRenderableWidget(Button.builder(modeLabel(), b -> {
            Boredom.brainrot = !Boredom.brainrot;
            b.setMessage(modeLabel());
        }).bounds(x, y + 48, 200, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
            .bounds(x, y + 96, 200, 20).build());
    }

    private Component keyLabel() {
        return Component.literal("Rush Key: ").append(Boredom.rushKey.getTranslatedKeyMessage());
    }

    private Component modeLabel() {
        return Component.literal("Dopamine Type: " + (Boredom.brainrot ? "Brainrot" : "Scientific"));
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!listening) return super.keyPressed(keyCode, scanCode, modifiers);

        // Escape cancels without changing the key
        if (keyCode != GLFW.GLFW_KEY_ESCAPE) {
            Boredom.rushKey.setKey(InputConstants.getKey(keyCode, scanCode));
            KeyMapping.resetMapping();
            minecraft.options.save();
        }
        listening = false;
        keyButton.setMessage(keyLabel());
        return true;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, title, width / 2, height / 4 - 30, 0xFFFFFF);
        graphics.drawCenteredString(font, "Rush level: " + Boredom.reading(),
            width / 2, height / 4 + 76, 0xAAAAAA);
    }

    @Override
    public void onClose() {
        Boredom.save();
        minecraft.setScreen(parent);
    }
}
