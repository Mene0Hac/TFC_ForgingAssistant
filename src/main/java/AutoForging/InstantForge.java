package AutoForging;

import net.dries007.tfc.common.capabilities.forge.ForgeStep;
import net.dries007.tfc.network.PacketHandler;
import net.dries007.tfc.network.ScreenButtonPacket;
import net.minecraftforge.network.PacketDistributor;

import java.util.List;

public class InstantForge {

    public static void forge(List<ForgeStep> moves) {

        if (moves == null || moves.isEmpty()) {
            return;
        }

        for (ForgeStep step : moves) {

            PacketHandler.send(
                    PacketDistributor.SERVER.noArg(),
                    new ScreenButtonPacket(
                            step.ordinal(),
                            null
                    )
            );
        }
    }
}