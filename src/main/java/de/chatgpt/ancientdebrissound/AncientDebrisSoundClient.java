package de.chatgpt.ancientdebrissound;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import org.lwjgl.glfw.GLFW;

public class AncientDebrisSoundClient implements ClientModInitializer {
    private static final int RADIUS = 8;
    private static final Set<BlockPos> KNOWN = new HashSet<>();
    private static KeyMapping openMenu;
    private static ClientLevel lastLevel;
    private static int tickCounter = 0;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("ancient_debris_sound", "main")
        );
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.ancient_debris_sound.open_menu",
            GLFW.GLFW_KEY_O,
            category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.consumeClick()) {
                client.setScreen(new SoundMenuScreen());
            }

            ClientLevel level = client.level;
            LocalPlayer player = client.player;
            if (level == null || player == null) {
                KNOWN.clear();
                lastLevel = null;
                return;
            }
            if (level != lastLevel) {
                KNOWN.clear();
                lastLevel = level;
            }
            checkDebris(level, player);
        });
    }

    private static void checkDebris(ClientLevel level, LocalPlayer player) {
        BlockPos center = player.blockPosition();
        double maxDist = (RADIUS + 2) * (RADIUS + 2);

        Iterator<BlockPos> it = KNOWN.iterator();
        while (it.hasNext()) {
            BlockPos p = it.next();
            if (p.distSqr(center) > maxDist || !level.hasChunkAt(p)) {
                it.remove();
                continue;
            }
            if (!level.getBlockState(p).is(Blocks.ANCIENT_DEBRIS)) {
                it.remove();
                playSound(level, player);
            }
        }

        tickCounter++;
        if (tickCounter % 5 == 0) {
            BlockPos min = center.offset(-RADIUS, -RADIUS, -RADIUS);
            BlockPos max = center.offset(RADIUS, RADIUS, RADIUS);
            for (BlockPos p : BlockPos.betweenClosed(min, max)) {
                if (level.getBlockState(p).is(Blocks.ANCIENT_DEBRIS)) {
                    KNOWN.add(p.immutable());
                }
            }
        }
    }

    private static void playSound(ClientLevel level, LocalPlayer player) {
        SoundEvent event = BuiltInRegistries.SOUND_EVENT
            .getOptional(Identifier.parse(SoundConfig.sound))
            .orElse(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE);
        level.playLocalSound(player.blockPosition(), event, SoundSource.PLAYERS,
            SoundConfig.volume, 1.0F, false);
    }
}
