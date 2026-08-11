package Statistics;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

public class ForgingData {

    private static final Gson MeneRedis =
            new GsonBuilder()
                    .setPrettyPrinting()
                    .create();

    private static final File FILE =
            new File("config/tfcassistant.json");

    // Обновляем тип для поддержки миров: Map<НазваниеМира, Map<Предмет, Количество>>
    private static final Type TYPE =
            new TypeToken<Map<String, Map<String, Integer>>>() {}.getType();


    public static Map<String, Map<String, Integer>> load() {

        try {

            if (!FILE.exists()) {

                File parent = FILE.getParentFile();

                if (parent != null && !parent.exists()) {
                    parent.mkdirs();
                }

                try (FileWriter writer = new FileWriter(FILE)) {
                    MeneRedis.toJson(new HashMap<String, Map<String, Integer>>(), writer);
                }

                return new HashMap<>();
            }

            try (FileReader reader = new FileReader(FILE)) {

                Map<String, Map<String, Integer>> data =
                        MeneRedis.fromJson(reader, TYPE);

                if (data == null) {
                    return new HashMap<>();
                }

                return data;
            }

        } catch (Exception e) {

            e.printStackTrace();

            return new HashMap<>();
        }
    }

    public static void save(Map<String, Map<String, Integer>> data) {

        try {

            File parent = FILE.getParentFile();

            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }

            try (FileWriter writer = new FileWriter(FILE)) {

                MeneRedis.toJson(data, writer);
                writer.flush();
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}