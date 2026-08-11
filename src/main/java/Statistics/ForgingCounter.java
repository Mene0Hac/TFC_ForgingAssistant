package Statistics;

import net.minecraft.client.Minecraft;

import java.util.HashMap;
import java.util.Map;

public class ForgingCounter {

    private static final Map<String, Map<String, Integer>> counts =
            new HashMap<>();

    private static boolean loaded = false;

    // Метод переименован для логики: теперь он ищет сид
    private static String getCurrentWorldSeed() {
        Minecraft mc = Minecraft.getInstance();

        if (mc.getSingleplayerServer() != null) {
            // Если это одиночная игра: обращаемся к главному миру (Overworld) и берем его сид
            long seed = mc.getSingleplayerServer().overworld().getSeed();
            return String.valueOf(seed);

        } else if (mc.getCurrentServer() != null) {
            // Если это сервер: клиент не знает сид, поэтому сохраняем по IP (заменяем : на _)
            return "server_" + mc.getCurrentServer().ip.replace(":", "_");
        }

        return "Unknown_Seed";
    }

    public static void load() {

        if (loaded) {
            return;
        }

        counts.clear();

        counts.putAll(
                ForgingData.load()
        );

        loaded = true;
    }


    public static void recordForging(String itemId) {

        load();

        // Получаем сид мира (или IP сервера)
        String worldSeed = getCurrentWorldSeed();

        Map<String, Integer> worldData = counts.computeIfAbsent(worldSeed, k -> new HashMap<>());

        int oldCount =
                worldData.getOrDefault(itemId, 0);

        int newCount =
                oldCount + 1;

        worldData.put(
                itemId,
                newCount
        );

        ForgingData.save(counts);
    }


    public static int getCount(String itemId) {

        load();

        // Получаем сид мира (или IP сервера)
        String worldSeed = getCurrentWorldSeed();

        Map<String, Integer> worldData = counts.getOrDefault(worldSeed, new HashMap<>());

        return worldData.getOrDefault(
                itemId,
                0
        );
    }
}