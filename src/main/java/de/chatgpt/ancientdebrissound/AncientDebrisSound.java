package de.chatgpt.ancientdebrissound;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class AncientDebrisSound implements ModInitializer {
    @Override
    public void onInitialize() {
        SoundConfig.load();
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (!world.isClientSide() && state.is(Blocks.ANCIENT_DEBRIS)) {
                SoundConfig.load();
                SoundEvent event = BuiltInRegistries.SOUND_EVENT
                    .getOptional(ResourceLocation.parse(SoundConfig.sound))
                    .orElse(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE);
                world.playSound(null, pos, event, SoundSource.PLAYERS, SoundConfig.volume, 1.0F);
            }
        });
    }
}
