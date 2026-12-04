package de.chatgpt.ancientdebrissound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class SoundMenuScreen extends Screen {
    private int page = 0;
    private static final int PAGE_SIZE = 12;
    private VolumeSlider volumeSlider;

    public SoundMenuScreen() {
        super(Component.literal("Ancient Debris Sound"));
    }

    @Override
    protected void init() {
        clearWidgets();
        int left = width / 2 - 150;
        int top = 48;
        int start = page * PAGE_SIZE;
        int end = Math.min(SoundChoice.ALL.length, start + PAGE_SIZE);

        for (int i = start; i < end; i++) {
            final SoundChoice choice = SoundChoice.ALL[i];
            int index = i - start;
            int x = left + (index % 2) * 154;
            int y = top + (index / 2) * 29;
            String label = (choice.soundId().equals(SoundConfig.sound) ? "✓ " : "") + choice.title();
            addRenderableWidget(Button.builder(Component.literal(label), b -> {
                SoundConfig.sound = choice.soundId();
                SoundConfig.save();
                preview(choice.soundId());
                rebuildWidgets();
            }).bounds(x, y, 148, 24).build());
        }

        addRenderableWidget(Button.builder(Component.literal("◀ Zurück"), b -> {
            page = Math.max(0, page - 1); rebuildWidgets();
        }).bounds(left, top + 6 * 29 + 4, 90, 22).build());

        addRenderableWidget(Button.builder(Component.literal("Weiter ▶"), b -> {
            if ((page + 1) * PAGE_SIZE < SoundChoice.ALL.length) page++;
            rebuildWidgets();
        }).bounds(left + 208, top + 6 * 29 + 4, 90, 22).build());

        volumeSlider = new VolumeSlider(width / 2 - 150, top + 6 * 29 + 34, 300, 20, SoundConfig.volume);
        addRenderableWidget(volumeSlider);

        addRenderableWidget(Button.builder(Component.literal("Test-Sound ▶"), b -> preview(SoundConfig.sound))
            .bounds(width / 2 - 75, top + 6 * 29 + 60, 150, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Fertig"), b -> onClose())
            .bounds(width / 2 - 50, height - 34, 100, 20).build());
    }

    private void preview(String id) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        SoundEvent event = BuiltInRegistries.SOUND_EVENT.getOptional(ResourceLocation.parse(id))
            .orElse(null);
        if (event != null) {
            mc.level.playLocalSound(mc.player.blockPosition(), event, SoundSource.PLAYERS,
                SoundConfig.volume, 1.0F, false);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, "Ancient Debris Sound – Sound auswählen", width / 2, 20, 0xFFFFFF);
        graphics.drawCenteredString(font, "Seite " + (page + 1) + "  |  Ausgewählt: " + SoundConfig.sound,
            width / 2, 34, 0xB0B0B0);
        graphics.drawString(font, "Lautstärke", width / 2 - 150, 48 + 6 * 29 + 24, 0xFFFFFF);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    private static class VolumeSlider extends AbstractSliderButton {
        VolumeSlider(int x, int y, int width, int height, double value) {
            super(x, y, width, height, Component.empty(), value);
            updateMessage();
        }
        @Override
        protected void updateMessage() {
            setMessage(Component.literal("Lautstärke: " + Math.round(value * 100) + "%"));
        }
        @Override
        protected void applyValue() {
            SoundConfig.volume = (float) value;
            SoundConfig.save();
        }
    }
}
