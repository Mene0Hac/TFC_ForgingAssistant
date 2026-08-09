package com.example.tfcforgingassistant;

import net.dries007.tfc.common.capabilities.forge.ForgeStep;
import net.dries007.tfc.network.PacketHandler;
import net.dries007.tfc.network.ScreenButtonPacket;
import net.minecraftforge.network.PacketDistributor;

import java.util.List;

public class ForgeAutomation {

    private static List<ForgeStep> sequence = null;

    private static int currentIndex = 0;

    private static int delay = 0;

    private static boolean running = false;


    // =========================================================
    // Запустить автоматическую ковку
    // =========================================================

    public static void start(List<ForgeStep> steps) {

        if (steps == null || steps.isEmpty()) {
            return;
        }

        sequence = steps;
        currentIndex = 0;

        delay = 0;

        running = true;
    }


    // =========================================================
    // Остановить
    // =========================================================

    public static void stop() {

        running = false;

        sequence = null;

        currentIndex = 0;

        delay = 0;
    }


    // =========================================================
    // Работает ли автоматизация
    // =========================================================

    public static boolean isRunning() {

        return running;
    }


    // =========================================================
    // Вызывать каждый ClientTick
    // =========================================================

    public static void tick() {

        if (!running) {
            return;
        }

        if (sequence == null || sequence.isEmpty()) {
            stop();
            return;
        }

        // -----------------------------------------------------
        // Задержка между ударами
        // -----------------------------------------------------

        if (delay > 0) {

            delay--;

            return;
        }


        // -----------------------------------------------------
        // Проверяем конец списка
        // -----------------------------------------------------

        if (currentIndex >= sequence.size()) {

            stop();

            return;
        }


        // -----------------------------------------------------
        // Получаем следующий шаг
        // -----------------------------------------------------

        ForgeStep step =
                sequence.get(currentIndex);


        // -----------------------------------------------------
        // Отправляем настоящий TFC-клик
        // -----------------------------------------------------

        PacketHandler.send(
                PacketDistributor.SERVER.noArg(),
                new ScreenButtonPacket(
                        step.ordinal(),
                        null
                )
        );


        // -----------------------------------------------------
        // Следующий шаг
        // -----------------------------------------------------

        currentIndex++;


        // -----------------------------------------------------
        // Задержка
        // -----------------------------------------------------

        delay = 3;
    }
}