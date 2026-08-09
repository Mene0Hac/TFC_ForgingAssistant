package com.example.tfcforgingassistant;

import net.dries007.tfc.common.capabilities.forge.ForgeStep;
import net.dries007.tfc.network.PacketHandler;
import net.dries007.tfc.network.ScreenButtonPacket;
import net.minecraftforge.network.PacketDistributor;

public class ForgeAutomation {

    private static ForgeStep[] sequence;
    private static int index = 0;
    private static int tickDelay = 0;
    private static boolean running = false;


    public static void start(ForgeStep... steps) {

        if (steps == null || steps.length == 0) {
            return;
        }

        sequence = steps;
        index = 0;
        tickDelay = 0;
        running = true;
    }


    public static void stop() {

        running = false;
        sequence = null;
        index = 0;
    }


    public static void tick() {

        if (!running) {
            return;
        }

        if (sequence == null) {
            stop();
            return;
        }

        if (tickDelay > 0) {
            tickDelay--;
            return;
        }

        if (index >= sequence.length) {
            stop();
            return;
        }

        ForgeStep step = sequence[index];

        press(step);

        index++;

        // Задержка между действиями
        tickDelay = 3;
    }


    private static void press(ForgeStep step) {

        PacketHandler.send(
                PacketDistributor.SERVER.noArg(),
                new ScreenButtonPacket(
                        step.ordinal(),
                        null
                )
        );
    }
}