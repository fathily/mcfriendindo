package net.donila.friend.debug;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.donila.friend.move.Moves;
import net.minecraft.class_1937;
import net.minecraft.class_2259;
import net.minecraft.class_2338;
import net.minecraft.class_2680;

public final class Cut {
   private static final Path FOLDER = Path.of("Z:/polygon/\u0441\u0440\u0435\u0437\u044b");
   public static final long MAX_CELLS = 2000000L;

   private Cut() {
   }

   public static Cut.Done write(class_1937 level, class_2338 a, class_2338 b, class_2338 start, class_2338 goal, Moves.Body body, String tool, String name) throws IOException {
      class_2338 low = new class_2338(
         Math.min(a.method_10263(), b.method_10263()), Math.min(a.method_10264(), b.method_10264()), Math.min(a.method_10260(), b.method_10260())
      );
      class_2338 high = new class_2338(
         Math.max(a.method_10263(), b.method_10263()), Math.max(a.method_10264(), b.method_10264()), Math.max(a.method_10260(), b.method_10260())
      );
      StringBuilder out = new StringBuilder(65536);
      out.append("{\n");
      out.append("  \"\u0444\u043e\u0440\u043c\u0430\u0442\": \"\u0441\u0440\u0435\u0437-\u0438\u0437-\u0438\u0433\u0440\u044b\",\n");
      out.append("  \"\u0432\u0435\u0440\u0441\u0438\u044f\": 1,\n");
      out.append("  \"\u0441\u043d\u044f\u0442\": \"").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\",\n");
      out.append("  \"\u043d\u0430\u0447\u0430\u043b\u043e\": ").append(cell(start)).append(",\n");
      out.append("  \"\u0446\u0435\u043b\u044c\": ").append(cell(goal)).append(",\n");
      body(out, body, tool);
      Map<String, Integer> words = new LinkedHashMap<>();
      List<String> cells = new ArrayList<>();

      for (int x = low.method_10263(); x <= high.method_10263(); x++) {
         for (int y = low.method_10264(); y <= high.method_10264(); y++) {
            for (int z = low.method_10260(); z <= high.method_10260(); z++) {
               class_2338 at = new class_2338(x, y, z);
               class_2680 state = level.method_8320(at);
               if (!state.method_26215()) {
                  String spec = class_2259.method_9685(state);
                  int index = words.computeIfAbsent(spec, key -> words.size());
                  cells.add(String.format(Locale.ROOT, "[%d,%d,%d,%d]", x, y, z, index));
               }
            }
         }
      }

      out.append("  \"\u043c\u0438\u0440\": {\n");
      out.append("    \"\u043e\u0442\": ").append(cell(low)).append(",\n");
      out.append("    \"\u0434\u043e\": ").append(cell(high)).append(",\n");
      out.append("    \"\u0441\u043b\u043e\u0432\u0430\u0440\u044c\": [");
      int written = 0;

      for (String spec : words.keySet()) {
         out.append(written++ > 0 ? ",\n      " : "\n      ").append('"').append(spec.replace("\"", "\\\"")).append('"');
      }

      out.append("\n    ],\n");
      out.append("    \"\u0431\u043b\u043e\u043a\u0438\": [");

      for (int i = 0; i < cells.size(); i++) {
         out.append(i > 0 ? "," : "").append(i % 8 == 0 ? "\n      " : " ").append(cells.get(i));
      }

      out.append("\n    ]\n");
      out.append("  }\n");
      out.append("}\n");
      Files.createDirectories(FOLDER);
      String file = name + ".json";
      Files.writeString(FOLDER.resolve(file), out.toString(), StandardCharsets.UTF_8);
      Files.writeString(FOLDER.resolve("\u043f\u043e\u0441\u043b\u0435\u0434\u043d\u0438\u0439.json"), out.toString(), StandardCharsets.UTF_8);
      long total = (long)(high.method_10263() - low.method_10263() + 1)
         * (long)(high.method_10264() - low.method_10264() + 1)
         * (long)(high.method_10260() - low.method_10260() + 1);
      return new Cut.Done(file, cells.size(), total);
   }

   public static long cells(class_2338 a, class_2338 b) {
      return (long)(Math.abs(a.method_10263() - b.method_10263()) + 1)
         * (long)(Math.abs(a.method_10264() - b.method_10264()) + 1)
         * (long)(Math.abs(a.method_10260() - b.method_10260()) + 1);
   }

   private static void body(StringBuilder out, Moves.Body body, String tool) {
      out.append("  \"\u0442\u0435\u043b\u043e\": {\n");
      out.append(num("\u0446\u0435\u043d\u0430\u0428\u0430\u0433\u0430", body.walkCost())).append(",\n");
      out.append(num("\u0448\u0430\u0433", body.stepHeight())).append(",\n");
      out.append(num("\u0440\u043e\u0441\u0442", body.height())).append(",\n");
      out.append(num("\u0448\u0438\u0440\u0438\u043d\u0430", body.width())).append(",\n");
      out.append(num("\u0434\u043e\u043b\u044c\u0412\u0412\u043e\u0437\u0434\u0443\u0445\u0435", body.airKeep())).append(",\n");
      out.append("    \"\u043f\u0440\u044b\u0433\u0430\u0435\u0442\": ").append(body.canJump()).append(",\n");
      out.append("    \"\u0447\u0435\u0441\u0442\u043d\u0430\u044f\u041e\u043f\u043e\u0440\u0430\": ").append(body.honest()).append(",\n");
      out.append("    \"\u043a\u043e\u043f\u0430\u0435\u0442\": ").append(body.digging().allowed()).append(",\n");
      out.append(num("\u044d\u0444\u0444\u0435\u043a\u0442\u0438\u0432\u043d\u043e\u0441\u0442\u044c", body.digging().mining())).append(",\n");
      out.append(num("\u0441\u043f\u0435\u0448\u043a\u0430", body.digging().haste())).append(",\n");
      out.append("    \"\u0438\u043d\u0441\u0442\u0440\u0443\u043c\u0435\u043d\u0442\": \"").append(tool == null ? "" : tool).append("\"\n");
      out.append("  },\n");
   }

   private static String num(String key, double value) {
      return String.format(Locale.ROOT, "    \"%s\": %.6f", key, value);
   }

   private static String cell(class_2338 pos) {
      return String.format(Locale.ROOT, "[%d, %d, %d]", pos.method_10263(), pos.method_10264(), pos.method_10260());
   }

   public static record Done(String name, int blocks, long cells) {
   }
}
