package com.example.tfcforgingassistant;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(
        modid = "tfcforgingassistant",
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public class ClientKeybinds {

    public static final KeyMapping DEBUG_KEY = new KeyMapping(
            "Forging Helper",
            KeyConflictContext.UNIVERSAL,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_F10,
            "Forge Assistant"
    );

    public static final KeyMapping FORGE_KEY = new KeyMapping(
            "FORGE",
            KeyConflictContext.UNIVERSAL,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_F7,
            "Forge Assistant"
    );

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {

        DEBUG_KEY.setKeyConflictContext(KeyConflictContext.UNIVERSAL);
        FORGE_KEY.setKeyConflictContext(KeyConflictContext.UNIVERSAL);

        event.register(DEBUG_KEY);
        event.register(FORGE_KEY);
    }
}