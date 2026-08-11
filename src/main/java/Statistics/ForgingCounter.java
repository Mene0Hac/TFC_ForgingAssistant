package Statistics;

import java.util.HashMap;
import java.util.Map;

public class ForgingCounter {

    private static final Map<String, Integer> counts =
            new HashMap<>();

    private static boolean loaded = false;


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

        int oldCount =
                counts.getOrDefault(itemId, 0);

        int newCount =
                oldCount + 1;

        counts.put(
                itemId,
                newCount
        );

        ForgingData.save(counts);
    }


    public static int getCount(String itemId) {

        load();

        return counts.getOrDefault(
                itemId,
                0
        );
    }
}