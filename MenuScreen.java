package me.visuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

public class MenuScreen extends Screen {
    public MenuScreen() {
        super(Component.literal("Visuals"));
    }

    @Override
    protected void init() {
        int y = height / 2 - 55;
        option(y, () -> "Hat: " + Config.HATS[Config.hat],
                () -> Config.hat = (Config.hat + 1) % Config.HATS.length);
        option(y + 24, () -> "Wings: " + Config.WINGS[Config.wings],
                () -> Config.wings = (Config.wings + 1) % Config.WINGS.length);
        option(y + 48, () -> "Kill effect: " + Config.KILLS[Config.kill],
                () -> Config.kill = (Config.kill + 1) % Config.KILLS.length);
        option(y + 72, () -> "Color: " + Config.COLOR_NAMES[Config.color],
                () -> Config.color = (Config.color + 1) % Config.COLORS.length);
    }

    private void option(int y, Supplier<String> label, Runnable next) {
        addRenderableWidget(Button.builder(Component.literal(label.get()), button -> {
            next.run();
            Config.save();
            button.setMessage(Component.literal(label.get()));
        }).bounds(width / 2 - 90, y, 180, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, title, width / 2, height / 2 - 75, 0xFFFFFFFF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
