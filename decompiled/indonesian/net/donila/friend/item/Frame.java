package net.donila.friend.item;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.debug.BoxReport;
import net.donila.friend.debug.Cut;
import net.donila.friend.move.Moves;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1271;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1838;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2561;
import net.minecraft.class_3222;
import net.minecraft.class_7923;
import net.minecraft.class_1792.class_1793;

public class Frame extends class_1792 {
   private static final Map<UUID, class_2338[]> BOXES = new HashMap<>();

   public Frame(class_1793 properties) {
      super(properties);
   }

   public class_1269 method_7884(class_1838 context) {
      class_1657 player = context.method_8036();
      if (!context.method_8045().field_9236 && player instanceof class_3222 server) {
         if (player.method_5715()) {
            BOXES.remove(player.method_5667());
            show(server);
            say(server, "\u0432\u044b\u0434\u0435\u043b\u0435\u043d\u0438\u0435 \u0441\u0431\u0440\u043e\u0448\u0435\u043d\u043e");
            return class_1269.field_21466;
         } else {
            class_2338[] box = BOXES.computeIfAbsent(player.method_5667(), key -> new class_2338[2]);
            class_2338 at = context.method_8037();
            if (box[0] != null && box[1] == null) {
               box[1] = at;
               say(
                  server,
                  String.format("\u0443\u0433\u043e\u043b B: %s \u00b7 \u043a\u043e\u0440\u043e\u0431\u043a\u0430 %s", at.method_23854(), size(box[0], box[1]))
               );
            } else {
               box[0] = at;
               box[1] = null;
               say(server, "\u0443\u0433\u043e\u043b A: " + at.method_23854());
            }

            show(server);
            return class_1269.field_21466;
         }
      } else {
         return class_1269.field_5812;
      }
   }

   public class_1271<class_1799> method_7836(class_1937 level, class_1657 player, class_1268 hand) {
      class_1799 held = player.method_5998(hand);
      if (!level.field_9236 && player instanceof class_3222 server) {
         this.save(server);
         return class_1271.method_22428(held);
      } else {
         return class_1271.method_22427(held);
      }
   }

   private void save(class_3222 player) {
      class_2338[] box = BOXES.get(player.method_5667());
      if (box != null && box[0] != null && box[1] != null) {
         class_2338[] pair = ModItems.Wand.lastPair(player);
         if (pair == null) {
            say(
               player,
               "\u0441\u043f\u0435\u0440\u0432\u0430 \u043f\u0440\u043e\u043b\u043e\u0436\u0438 \u043c\u0430\u0440\u0448\u0440\u0443\u0442 \u0423\u043a\u0430\u0437\u043a\u043e\u0439: \u0448\u0438\u0444\u0442-\u0442\u044b\u0447\u043e\u043a \u043d\u0430\u0447\u0430\u043b\u043e, \u0448\u0438\u0444\u0442-\u0442\u044b\u0447\u043e\u043a \u043a\u043e\u043d\u0435\u0446"
            );
         } else {
            long cells = Cut.cells(box[0], box[1]);
            if (cells > 2000000L) {
               say(
                  player,
                  String.format(
                     "\u043a\u043e\u0440\u043e\u0431\u043a\u0430 \u0432\u0435\u043b\u0438\u043a\u043e\u0432\u0430\u0442\u0430: %d \u043a\u043b\u0435\u0442\u043e\u043a, \u0431\u043e\u043b\u044c\u0448\u0435 %d \u043d\u0435\u043b\u044c\u0437\u044f",
                     cells,
                     2000000L
                  )
               );
            } else if (inside(box, pair[0]) && inside(box, pair[1])) {
               Moves.Body body = ModItems.Wand.bodyFor(player, true);
               String tool = player.method_6079().method_7960() ? "" : class_7923.field_41178.method_10221(player.method_6079().method_7909()).toString();
               String name = "\u0441\u0440\u0435\u0437-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("MM-dd-HH-mm-ss"));

               try {
                  Cut.Done done = Cut.write(player.method_37908(), box[0], box[1], pair[0], pair[1], body, tool, name);
                  say(
                     player,
                     String.format(
                        "\u0437\u0430\u043f\u0438\u0441\u0430\u043d\u043e: %s \u00b7 %d \u0431\u043b\u043e\u043a\u043e\u0432 \u0438\u0437 %d \u043a\u043b\u0435\u0442\u043e\u043a",
                        done.name(),
                        done.blocks(),
                        done.cells()
                     )
                  );
                  McFriend.LOGGER
                     .info(
                        "\u0420\u0430\u043c\u043a\u0430: \u0437\u0430\u043f\u0438\u0441\u0430\u043d \u0441\u0440\u0435\u0437 {} \u2014 {} \u0431\u043b\u043e\u043a\u043e\u0432, \u043a\u043e\u0440\u043e\u0431\u043a\u0430 {} \u043a\u043b\u0435\u0442\u043e\u043a, \u043d\u0430\u0447\u0430\u043b\u043e {}, \u0446\u0435\u043b\u044c {}",
                        new Object[]{done.name(), done.blocks(), done.cells(), pair[0].method_23854(), pair[1].method_23854()}
                     );
               } catch (IOException var10) {
                  say(player, "\u043d\u0435 \u0437\u0430\u043f\u0438\u0441\u0430\u043b\u043e\u0441\u044c: " + var10.getMessage());
                  McFriend.LOGGER.warn("\u0420\u0430\u043c\u043a\u0430: \u043d\u0435 \u0437\u0430\u043f\u0438\u0441\u0430\u043b\u043e\u0441\u044c", var10);
               }
            } else {
               say(
                  player,
                  "\u043d\u0430\u0447\u0430\u043b\u043e \u0438\u043b\u0438 \u0446\u0435\u043b\u044c \u0432\u043d\u0435 \u0440\u0430\u043c\u043a\u0438 \u2014 \u0440\u0430\u0441\u0448\u0438\u0440\u044c \u0435\u0451"
               );
            }
         }
      } else {
         say(
            player,
            "\u0441\u043f\u0435\u0440\u0432\u0430 \u043e\u0431\u0432\u0435\u0434\u0438 \u043e\u0431\u043b\u0430\u0441\u0442\u044c: \u0434\u0432\u0430 \u0442\u044b\u0447\u043a\u0430 \u043f\u043e \u0431\u043b\u043e\u043a\u0430\u043c"
         );
      }
   }

   private static boolean inside(class_2338[] box, class_2338 at) {
      return at.method_10263() >= Math.min(box[0].method_10263(), box[1].method_10263())
         && at.method_10263() <= Math.max(box[0].method_10263(), box[1].method_10263())
         && at.method_10264() >= Math.min(box[0].method_10264(), box[1].method_10264())
         && at.method_10264() <= Math.max(box[0].method_10264(), box[1].method_10264())
         && at.method_10260() >= Math.min(box[0].method_10260(), box[1].method_10260())
         && at.method_10260() <= Math.max(box[0].method_10260(), box[1].method_10260());
   }

   private static String size(class_2338 a, class_2338 b) {
      return String.format(
         "%d\u00d7%d\u00d7%d = %d \u043a\u043b\u0435\u0442\u043e\u043a",
         Math.abs(a.method_10263() - b.method_10263()) + 1,
         Math.abs(a.method_10264() - b.method_10264()) + 1,
         Math.abs(a.method_10260() - b.method_10260()) + 1,
         Cut.cells(a, b)
      );
   }

   private static void show(class_3222 player) {
      class_2338[] box = BOXES.get(player.method_5667());
      BoxReport report = box == null
         ? BoxReport.none()
         : new BoxReport(box[0] != null, box[0] == null ? class_2338.field_10980 : box[0], box[1] != null, box[1] == null ? class_2338.field_10980 : box[1]);
      ServerPlayNetworking.send(player, report);
   }

   private static void say(class_3222 player, String text) {
      player.method_7353(class_2561.method_43470("[\u0440\u0430\u043c\u043a\u0430] " + text), true);
   }
}
