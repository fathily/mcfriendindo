package net.donila.friend.debug;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.donila.friend.McFriend;
import net.donila.friend.move.Moves;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2561;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2350.class_2351;

public final class Slice {
   private static final int WIDE = 4;
   private static final int DOWN = 2;
   private static final int UP = 5;

   private Slice() {
   }

   public static void dump(class_1657 player, class_2338 centre) {
      class_1937 level = player.method_37908();
      class_2350 look = player.method_5735();
      boolean alongX = look.method_10166() == class_2351.field_11048;
      Map<String, String> found = new LinkedHashMap<>();
      McFriend.LOGGER
         .info(
            "=== \u0421\u0420\u0415\u0417 \u0432\u043e\u043a\u0440\u0443\u0433 {} \u00b7 \u0432\u0434\u043e\u043b\u044c {} \u00b7 \u0441\u043c\u043e\u0442\u0440\u0438\u0448\u044c \u043d\u0430 {} ===",
            new Object[]{centre.method_23854(), alongX ? "X" : "Z", side(look)}
         );
      StringBuilder head = new StringBuilder("        ");

      for (int d = -4; d <= 4; d++) {
         head.append(String.format("%4d", (alongX ? centre.method_10263() : centre.method_10260()) + d));
      }

      McFriend.LOGGER.info(head.toString());

      for (int y = centre.method_10264() + 5; y >= centre.method_10264() - 2; y--) {
         StringBuilder row = new StringBuilder(String.format("%6d  ", y));

         for (int d = -4; d <= 4; d++) {
            class_2338 pos = alongX
               ? new class_2338(centre.method_10263() + d, y, centre.method_10260())
               : new class_2338(centre.method_10263(), y, centre.method_10260() + d);
            class_2680 state = level.method_8320(pos);
            String mark = mark(level, pos, state);
            if (!state.method_26215()) {
               found.putIfAbsent(mark + " " + state.method_26204().method_9518().getString(), describe(level, pos, state));
            }

            boolean hit = d == 0 && y == centre.method_10264();
            row.append(String.format(hit ? " [%s]" : "  %s ", mark));
         }

         McFriend.LOGGER.info(row.toString());
      }

      McFriend.LOGGER
         .info(
            "        \u043d\u0435\u043f\u043e\u0434\u0432\u0438\u0436\u043d\u0430\u044f \u043e\u0441\u044c: {} = {}",
            alongX ? "z" : "x",
            alongX ? centre.method_10260() : centre.method_10263()
         );
      layers(level, centre, found);
      McFriend.LOGGER.info("--- \u0447\u0442\u043e \u0441\u0442\u043e\u0438\u0442 ---");

      for (Entry<String, String> e : found.entrySet()) {
         McFriend.LOGGER.info("{}  {}", e.getKey(), e.getValue());
      }

      if (found.isEmpty()) {
         McFriend.LOGGER.info("\u043f\u0443\u0441\u0442\u043e, \u043e\u0434\u0438\u043d \u0432\u043e\u0437\u0434\u0443\u0445");
      }

      McFriend.LOGGER.info("--- \u0437\u043d\u0430\u043a\u0438 ---");
      McFriend.LOGGER
         .info(
            ".  \u0432\u043e\u0437\u0434\u0443\u0445    ~ \u043f\u0440\u043e\u0445\u043e\u0434\u0438\u043c\u043e, \u043d\u043e \u043d\u0435 \u0432\u043e\u0437\u0434\u0443\u0445    # \u043f\u043e\u043b\u043d\u044b\u0439 \u0431\u043b\u043e\u043a"
         );
      McFriend.LOGGER
         .info(
            "=  \u0432\u0435\u0440\u0445 0,5..1    _ \u043d\u0438\u0437\u043a\u0438\u0439, \u0434\u043e 0,5    ^ \u0432\u0438\u0441\u0438\u0442 \u0441\u0432\u0435\u0440\u0445\u0443    T \u0432\u044b\u0448\u0435 \u0441\u0432\u043e\u0435\u0439 \u043a\u043b\u0435\u0442\u043a\u0438"
         );
      player.method_7353(
         class_2561.method_43470(
            "[\u0441\u0440\u0435\u0437 \u0432\u043e\u043a\u0440\u0443\u0433 " + centre.method_23854() + " \u2014 \u0432 \u043b\u043e\u0433\u0435]"
         ),
         true
      );
   }

   private static void layers(class_1937 level, class_2338 centre, Map<String, String> found) {
      McFriend.LOGGER.info("--- \u0442\u043e \u0436\u0435 \u0441\u043b\u043e\u044f\u043c\u0438, \u0432\u0438\u0434 \u0441\u0432\u0435\u0440\u0445\u0443 ---");
      McFriend.LOGGER
         .info(
            "\u0441\u0442\u043e\u043b\u0431\u0446\u044b: x \u043e\u0442 {} \u0434\u043e {} \u00b7 \u0441\u0442\u0440\u043e\u043a\u0438: z \u043e\u0442 {} \u0434\u043e {}",
            new Object[]{centre.method_10263() - 4, centre.method_10263() + 4, centre.method_10260() - 4, centre.method_10260() + 4}
         );

      for (int y = centre.method_10264() + 5; y >= centre.method_10264() - 2; y--) {
         McFriend.LOGGER.info("\u0441\u043b\u043e\u0439 y={}:", y);

         for (int z = centre.method_10260() - 4; z <= centre.method_10260() + 4; z++) {
            StringBuilder row = new StringBuilder("  ");

            for (int x = centre.method_10263() - 4; x <= centre.method_10263() + 4; x++) {
               class_2338 pos = new class_2338(x, y, z);
               class_2680 state = level.method_8320(pos);
               String sign = mark(level, pos, state);
               if (!state.method_26215()) {
                  found.putIfAbsent(sign + " " + state.method_26204().method_9518().getString(), describe(level, pos, state));
               }

               row.append(' ').append(sign);
            }

            McFriend.LOGGER.info(row.toString());
         }
      }
   }

   private static String mark(class_1937 level, class_2338 pos, class_2680 state) {
      if (state.method_26215()) {
         return ".";
      } else {
         class_265 shape = state.method_26220(level, pos);
         if (shape.method_1110()) {
            return "~";
         } else {
            double top = shape.method_1105(class_2351.field_11052);
            double bottom = shape.method_1091(class_2351.field_11052);
            if (top > 1.0) {
               return "T";
            } else if (bottom > 0.01) {
               return "^";
            } else if (top >= 0.999) {
               return "#";
            } else {
               return top > 0.5 ? "=" : "_";
            }
         }
      }
   }

   private static String describe(class_1937 level, class_2338 pos, class_2680 state) {
      class_265 shape = state.method_26220(level, pos);
      return shape.method_1110()
         ? String.format(
            "\u043f\u0440\u043e\u0447\u043d %.2f \u00b7 \u043d\u0435 \u0434\u0435\u0440\u0436\u0438\u0442 \u0438 \u043d\u0435 \u043c\u0435\u0448\u0430\u0435\u0442",
            state.method_26214(level, pos)
         )
         : String.format(
            "\u043f\u0440\u043e\u0447\u043d %.2f \u00b7 \u0432\u0435\u0440\u0445 %.2f \u00b7 \u043d\u0438\u0437 %.2f%s",
            state.method_26214(level, pos),
            shape.method_1105(class_2351.field_11052),
            shape.method_1091(class_2351.field_11052),
            (double)state.method_26214(level, pos) < 0.0 ? " \u00b7 \u041d\u0415 \u0421\u041b\u041e\u041c\u0410\u0422\u042c" : ""
         );
   }

   public static String overJump(class_1937 level, class_2338 from, class_2338 to, Moves.Body body) {
      List<class_2338> blocked = new ArrayList<>(4);
      Moves.corridor(level, from, to, body.height(), body.width(), blocked);
      if (blocked.isEmpty()) {
         return "   \u043a\u043e\u0440\u0438\u0434\u043e\u0440 \u0447\u0438\u0441\u0442";
      } else {
         double price = Moves.clearing(level, from, to, body);
         StringBuilder sb = new StringBuilder();

         for (class_2338 cell : blocked) {
            sb.append(sb.length() == 0 ? "" : " \u00b7 ")
               .append(level.method_8320(cell).method_26204().method_9518().getString())
               .append(' ')
               .append(cell.method_23854());
         }

         return String.format(
            "   \u043a\u043e\u0440\u0438\u0434\u043e\u0440: %d \u043f\u043e\u043c\u0435\u0445, \u0443\u0431\u0440\u0430\u0442\u044c %s \u2014 %s",
            blocked.size(),
            price >= 1000000.0
               ? "\u041d\u0415\u041b\u042c\u0417\u042f (\u043d\u0435 \u043b\u043e\u043c\u0430\u0435\u0442\u0441\u044f \u0438\u043b\u0438 \u043d\u0435 \u0434\u043e\u0442\u044f\u043d\u0443\u0442\u044c\u0441\u044f)"
               : String.format("%.1f \u0442\u0438\u043a\u043e\u0432", price),
            sb
         );
      }
   }

   private static String side(class_2350 look) {
      return switch (look) {
         case field_11043 -> "\u0441\u0435\u0432\u0435\u0440";
         case field_11035 -> "\u044e\u0433";
         case field_11039 -> "\u0437\u0430\u043f\u0430\u0434";
         default -> "\u0432\u043e\u0441\u0442\u043e\u043a";
      };
   }
}
