package AutoForging;

import net.dries007.tfc.common.capabilities.forge.ForgeStep;
import net.dries007.tfc.common.capabilities.forge.Forging;
import net.dries007.tfc.common.capabilities.forge.ForgingCapability;
import net.dries007.tfc.network.PacketHandler;
import net.dries007.tfc.network.ScreenButtonPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.PacketDistributor;

import java.util.List;

public class ForgeAutomation {

    private static List<ForgeStep> sequence = null;

    private static int currentIndex = 0;

    private static int delay = 0;

    private static boolean running = false;

    private static boolean waitingForResult = false;

    private static int waitTicks = 0;

    private static final int MAX_WAIT_TICKS = 10;

    private static int previousWork = 0;

    public static void start(List<ForgeStep> steps) {

        if (running){
            return;
        }

        if (steps == null || steps.isEmpty()) {
            return;
        }

        sequence = List.copyOf(steps);

        currentIndex = 0;

        //delay = 0;

        waitingForResult = false;

        waitTicks = 0;

        running = true;
    }

    public static void stop() {

        running = false;

        sequence = null;

        currentIndex = 0;

        waitingForResult = false;

        waitTicks = 0;

        //delay = 0;

        previousWork = 0;
    }

    public static boolean isRunning() {

        return running;
    }

    public static void tick() {

        if (!running) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();

        if (mc.player == null || mc.level == null) {
            stop();
            return;
        }

        if (!(mc.screen instanceof AbstractContainerScreen<?> screen)) {
            stop();
            return;
        }

        //if (delay > 0) { delay--; return; }

        if (screen.getMenu().slots.size() == 0) {
            stop();
            return;
        }

        ItemStack stack = screen.getMenu().getSlot(0).getItem();

        if (stack.isEmpty()) {
            stop();
            return;
        }

        Forging forging = ForgingCapability.get(stack);

        if (forging == null) {
            stop();
            return;
        }

        if (waitingForResult) {

            int currentWork = forging.getWork();

            if (currentWork != previousWork) {

                waitingForResult = false;

                waitTicks = 0;

                currentIndex++;

                return;
            }

            waitTicks++;

            if (waitTicks >= MAX_WAIT_TICKS) {

                stop();

                return;
            }

            return;
        }

        if (sequence == null || currentIndex >= sequence.size()) {

            stop();

            return;
        }

        ForgeStep step = sequence.get(currentIndex);
        previousWork = forging.getWork();

        if (!forging.getSteps().any()
                && forging.getWork() == 0
                && step.step() < 0) {

            stop();

            return;
        }

        PacketHandler.send(
                PacketDistributor.SERVER.noArg(),
                new ScreenButtonPacket(
                        step.ordinal(),
                        null
                )
        );

        //delay = 3;

        waitingForResult = true;

        waitTicks = 0;
    }
}