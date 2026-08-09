package AutoForging;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Класс для регистрации событий Forge, связанных с автоматизацией.
 * value = Dist.CLIENT гарантирует, что этот код загружается только на клиенте (у игрока).
 * bus = Mod.EventBusSubscriber.Bus.FORGE означает, что мы слушаем основные игровые события (такие как тики).
 */
@Mod.EventBusSubscriber(
        modid = "tfcforgingassistant",
        bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = Dist.CLIENT
)
public class AutomationTickHandler {

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {

        // TickEvent вызывается дважды за один тик: в начале (START) и в конце (END).
        // Мы отсекаем фазу START, чтобы код выполнялся ровно 1 раз за тик.
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        // Передаем тик в наш менеджер автоматизации
        ForgeAutomation.tick();
    }
}