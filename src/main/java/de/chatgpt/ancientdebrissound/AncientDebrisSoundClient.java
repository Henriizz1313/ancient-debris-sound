package de.chatgpt.ancientdebrissound;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class AncientDebrisSoundClient implements ClientModInitializer {
    private static KeyMapping openMenu;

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
        });
    }
}
