package net.donila.friend.debug;

import java.util.HashMap;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.move.Breaking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_3222;
import net.minecraft.class_5134;

public final class ChiselTest {
   private static boolean measuring;
   private static final Map<String, Long> STARTED = new HashMap<>();
   private static final class_1792[] SAMPLE = new class_1792[]{
      null,
      class_1802.field_8647,
      class_1802.field_8387,
      class_1802.field_8403,
      class_1802.field_8377,
      class_1802.field_22024,
      class_1802.field_8250,
      class_1802.field_8556
   };

   private ChiselTest() {
   }

   public static boolean measuring() {
      return measuring;
   }

   public static boolean toggle(class_1657 player) {
      measuring = !measuring;
      STARTED.clear();
      say(
         player,
         measuring
            ? "\u0437\u0443\u0431\u0438\u043b\u043e: \u0437\u0430\u043c\u0435\u0440 \u0432\u043a\u043b\u044e\u0447\u0451\u043d \u2014 \u0431\u0435\u0439 \u0431\u043b\u043e\u043a\u0438 \u0447\u0435\u043c \u0443\u0433\u043e\u0434\u043d\u043e"
            : "\u0437\u0443\u0431\u0438\u043b\u043e: \u0437\u0430\u043c\u0435\u0440 \u0432\u044b\u043a\u043b\u044e\u0447\u0435\u043d"
      );
      if (player instanceof class_3222 server) {
         ServerPlayNetworking.send(server, new ChiselMode(measuring));
      }

      return measuring;
   }

   private static void tell(class_1657 player, String line) {
      McFriend.LOGGER.info(line);
      player.method_43496(class_2561.method_43470(line));
   }

   private static void say(class_1657 player, String text) {
      player.method_7353(class_2561.method_43470("[" + text + "]"), true);
   }

   private static String key(class_1657 player, class_2338 pos) {
      return player.method_5667() + "@" + pos.method_10063();
   }

   public static void began(class_1657 player, class_1937 level, class_2338 pos) {
      if (measuring && !level.field_9236) {
         STARTED.put(key(player, pos), level.method_8510());
      }
   }

   public static void broke(class_1657 player, class_1937 level, class_2338 pos, class_2680 state) {
      if (measuring && !level.field_9236) {
         Long began = STARTED.remove(key(player, pos));
         class_1799 tool = player.method_6047();
         double hardness = (double)state.method_26214(level, pos);
         double speed = tool.method_7960() ? 1.0 : (double)tool.method_7924(state);
         boolean needs = state.method_29291();
         boolean fits = !needs || !tool.method_7960() && tool.method_7951(state);
         double predicted = Breaking.ticks(level, pos, state, player);
         long actual = began == null ? -1L : level.method_8510() - began;
         tell(
            player,
            String.format(
               "=== %s \u00b7 %s ===",
               state.method_26204().method_9518().getString(),
               tool.method_7960() ? "\u0440\u0443\u043a\u043e\u0439" : tool.method_7964().getString()
            )
         );
         double bonus = player.method_45325(class_5134.field_51581);
         tell(
            player,
            String.format(
               "\u043f\u0440\u043e\u0447\u043d\u043e\u0441\u0442\u044c %.2f | \u0441\u043a\u043e\u0440\u043e\u0441\u0442\u044c \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u0430 %.1f%s | \u0442\u0440\u0435\u0431\u0443\u0435\u0442 \u0438\u043d\u0441\u0442\u0440\u0443\u043c\u0435\u043d\u0442: %s | \u0433\u043e\u0434\u0438\u0442\u0441\u044f: %s",
               hardness,
               speed,
               bonus > 0.0 ? String.format(" + %.0f \u0437\u0430 \u0447\u0430\u0440\u044b", bonus) : "",
               needs ? "\u0434\u0430" : "\u043d\u0435\u0442",
               fits ? "\u0434\u0430" : "\u041d\u0415\u0422, \u0434\u0435\u043b\u0438\u0442\u0435\u043b\u044c \u0448\u0442\u0440\u0430\u0444\u043d\u043e\u0439"
            )
         );
         if (predicted >= 1000000.0) {
            tell(
               player,
               "\u041f\u0420\u0415\u0414\u0421\u041a\u0410\u0417\u0410\u041d\u041e: \u0441\u043b\u043e\u043c\u0430\u0442\u044c \u043d\u0435\u043b\u044c\u0437\u044f"
            );
         } else if (actual < 0L) {
            tell(
               player,
               String.format(
                  "\u041f\u0420\u0415\u0414\u0421\u041a\u0410\u0417\u0410\u041d\u041e %.2f \u0442\u0438\u043a\u043e\u0432 | \u043d\u0430\u0447\u0430\u043b\u043e \u0443\u0434\u0430\u0440\u0430 \u043d\u0435 \u043f\u043e\u0439\u043c\u0430\u043d\u043e",
                  predicted
               )
            );
         } else {
            double off = (double)actual - predicted;
            tell(
               player,
               String.format(
                  "\u041f\u0420\u0415\u0414\u0421\u041a\u0410\u0417\u0410\u041d\u041e %.2f | \u0432\u044b\u0448\u043b\u043e %d | \u0440\u0430\u0441\u0445\u043e\u0436\u0434\u0435\u043d\u0438\u0435 %+.2f (%s)",
                  predicted,
                  actual,
                  off,
                  predicted < 0.01 ? "\u043c\u0433\u043d\u043e\u0432\u0435\u043d\u043d\u044b\u0439" : String.format("%+.0f%%", off / predicted * 100.0)
               )
            );
         }

         table(player, level, pos, state);
      }
   }

   private static void table(class_1657 player, class_1937 level, class_2338 pos, class_2680 state) {
      tell(player, "--- \u0447\u0435\u043c \u043b\u043e\u043c\u0430\u0442\u044c \u044d\u0442\u043e\u0442 \u0431\u043b\u043e\u043a ---");

      for (class_1792 item : SAMPLE) {
         class_1799 stack = item == null ? class_1799.field_8037 : new class_1799(item);
         double t = Breaking.ticks(level, pos, state, stack);
         tell(
            player,
            String.format(
               "%-20s %s",
               item == null ? "\u0440\u0443\u043a\u043e\u0439" : stack.method_7964().getString(),
               t >= 1000000.0 ? "\u043d\u0435\u043b\u044c\u0437\u044f" : String.format("%7.2f \u0442\u0438\u043a\u0430 = %.2f \u0441\u0435\u043a", t, t / 20.0)
            )
         );
      }
   }
}
