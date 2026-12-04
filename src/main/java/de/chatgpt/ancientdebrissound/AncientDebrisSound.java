package de.chatgpt.ancientdebrissound;

import net.fabricmc.api.ModInitializer;

public class AncientDebrisSound implements ModInitializer {
    @Override
    public void onInitialize() {
        SoundConfig.load();
    }
}
