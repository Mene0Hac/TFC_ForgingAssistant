package com.example.tfcforgingassistant;

import net.dries007.tfc.common.capabilities.forge.ForgeStep;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import net.dries007.tfc.common.container.AnvilContainer;

import java.util.List;

@Mod.EventBusSubscriber(
        modid = "tfcforgingassistant",
        value = Dist.CLIENT
)
public class AnvilButton {

    private static Button forgeButton;

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {

        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)) {
            return;
        }

        if (!(screen.getMenu() instanceof AnvilContainer)) {
            return;
        }

        int x = screen.getGuiLeft() + screen.getXSize() - 95;
        int y = screen.getGuiTop() + 5;

        forgeButton = Button.builder(
                net.minecraft.network.chat.Component.literal("AUTO FORGE"),
                button -> {

                    // Здесь будет запуск автоматической ковки
                    System.out.println("[TFC] AUTO FORGE");

                    System.out.println("[TFC FORGING ASSISTANT] BUTTON CLICKED");

                    if (Minecraft.getInstance().player != null) {
                        Minecraft.getInstance().player.sendSystemMessage(
                                Component.literal("[TFC DEBUG] КНОПКА НАЖАТА!")
                        );

                        List<ForgeStep> moves = List.of(
                                ForgeStep.DRAW,
                                ForgeStep.HIT_LIGHT,
                                ForgeStep.PUNCH
                        );

                        ForgeAutomation.start(moves);
                    }
                }
        ).bounds(
                x,
                y,
                90,
                20
        ).build();

        event.addListener(forgeButton);
    }
}