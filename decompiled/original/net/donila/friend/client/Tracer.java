package net.donila.friend.client;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3486;
import net.minecraft.class_746;

@Environment(EnvType.CLIENT)
public final class Tracer {
   private static final int MAX_TICKS = 1200;
   private static final int STEADY = 6;
   private static boolean on;
   private static int tick;
   private static class_243 was;
   private static class_243 left;
   private static int leftAt;
   private static boolean leftJumping;
   private static double apex;
   private static final List<String> flights = new ArrayList<>();
   private static final List<Tracer.Leg> legs = new ArrayList<>();
   private static boolean pending;
   private static int held;

   private Tracer() {
   }

   public static boolean isOn() {
      return on;
   }

   public static void set(class_310 client, boolean want) {
      if (want != on) {
         on = want;
         if (on) {
            start(client);
         } else {
            stop();
         }
      }
   }

   private static void start(class_310 client) {
      tick = 0;
      was = client.field_1724 == null ? class_243.field_1353 : client.field_1724.method_19538();
      left = null;
      flights.clear();
      legs.clear();
      held = 0;
      McFriend.LOGGER.info("=== \u0421\u041b\u0415\u0416\u041a\u0410 \u0412\u041a\u041b\u042e\u0427\u0415\u041d\u0410 ===");
      McFriend.LOGGER
         .info(
            " \u0442\u0438\u043a        x       y       z   \u0432\u043f\u0435\u0440\u0451\u0434    \u0432\u0432\u0435\u0440\u0445  \u043a\u043b\u0430\u0432\u0438\u0448\u0438   \u0441\u043e\u0441\u0442\u043e\u044f\u043d\u0438\u0435            \u043f\u043e\u0433\u0440  \u0432\u043e\u0437\u0434\u0443\u0445"
         );
   }

   private static void stop() {
      McFriend.LOGGER
         .info("=== \u0421\u041b\u0415\u0416\u041a\u0410 \u0412\u042b\u041a\u041b\u042e\u0427\u0415\u041d\u0410, \u0442\u0438\u043a\u043e\u0432 {} ===", tick);
      legs();
      McFriend.LOGGER.info("");
      if (flights.isEmpty()) {
         McFriend.LOGGER
            .info(
               "\u043f\u043e\u043b\u0451\u0442\u043e\u0432 \u043d\u0435 \u0431\u044b\u043b\u043e \u2014 \u0441 \u0437\u0435\u043c\u043b\u0438 \u043d\u0435 \u0441\u0445\u043e\u0434\u0438\u043b"
            );
      }

      for (String line : flights) {
         McFriend.LOGGER.info(line);
      }
   }

   private static void legs() {
      if (!legs.isEmpty()) {
         McFriend.LOGGER.info("");
         McFriend.LOGGER.info("=== \u0420\u0410\u0417\u0411\u041e\u0420 \u041f\u041e \u041a\u0423\u0421\u041a\u0410\u041c ===");
         McFriend.LOGGER.info("");
         McFriend.LOGGER
            .info(
               String.format(
                  "%-10s %-7s %-8s %-9s %-8s %-9s %-12s %s",
                  "\u0447\u0442\u043e",
                  "\u0442\u0438\u043a\u0438",
                  "\u0432\u0431\u043e\u043a",
                  "\u0442\u0438\u043a/\u0431\u043b\u043e\u043a",
                  "\u0432\u0432\u0435\u0440\u0445",
                  "\u0442\u0438\u043a/\u0431\u043b\u043e\u043a",
                  "\u0433\u043b\u0443\u0431\u0438\u043d\u0430",
                  "\u043f\u0440\u043e\u0447\u0435\u0435"
               )
            );

         for (Tracer.Leg leg : legs) {
            int ticks = leg.ended - leg.began;
            double flat = Math.sqrt(
               (leg.to.field_1352 - leg.from.field_1352) * (leg.to.field_1352 - leg.from.field_1352)
                  + (leg.to.field_1350 - leg.from.field_1350) * (leg.to.field_1350 - leg.from.field_1350)
            );
            double lift = leg.to.field_1351 - leg.from.field_1351;
            if (ticks >= 3 && (!(flat < 0.5) || !(Math.abs(lift) < 0.5))) {
               String extra = leg.wet
                  ? String.format(
                     "%s, \u0432\u043e\u0437\u0434\u0443\u0445\u0430 \u0443\u0448\u043b\u043e %d",
                     leg.swam
                        ? "\u0440\u0435\u0436\u0438\u043c \u043f\u043b\u0430\u0432\u0430\u043d\u044c\u044f \u0412\u041a\u041b\u042e\u0427\u0410\u041b\u0421\u042f"
                        : "\u043f\u043b\u044b\u043b \u043f\u043e\u0432\u0435\u0440\u0445\u0443",
                     leg.airFrom - leg.airTo
                  )
                  : "";
               McFriend.LOGGER
                  .info(
                     String.format(
                        "%-10s %-7d %-8s %-9s %-8s %-9s %-12s %s",
                        leg.wet ? "\u0412\u041f\u041b\u0410\u0412\u042c" : "\u043f\u043e \u0441\u0443\u0448\u0435",
                        ticks,
                        String.format("%.2f", flat),
                        flat >= 0.5 ? String.format("%.2f", (double)ticks / flat) : "\u2014",
                        String.format("%+.2f", lift),
                        Math.abs(lift) >= 0.5 ? String.format("%.2f", (double)ticks / Math.abs(lift)) : "\u2014",
                        leg.wet ? String.format("\u0434\u043e %.2f", leg.deepest) : "",
                        extra
                     )
                  );
            }
         }
      }
   }

   public static void tick(class_310 client) {
      if (on) {
         class_746 player = client.field_1724;
         if (player != null) {
            if (tick >= 1200) {
               McFriend.LOGGER
                  .info(
                     "(\u043f\u0440\u0435\u0434\u0435\u043b {} \u0442\u0438\u043a\u043e\u0432 \u2014 \u0432\u044b\u043a\u043b\u044e\u0447\u0430\u044e \u0441\u0430\u043c\u0430)",
                     1200
                  );
               on = false;
               stop();
            } else {
               class_243 now = player.method_19538();
               double dx = now.field_1352 - was.field_1352;
               double dy = now.field_1351 - was.field_1351;
               double dz = now.field_1350 - was.field_1350;
               double flat = Math.sqrt(dx * dx + dz * dz);
               boolean ground = player.method_24828();
               boolean wet = player.method_5799();
               boolean under = player.method_5869();
               boolean swims = player.method_5681();
               boolean sprint = player.method_5624();
               boolean jumpKey = client.field_1690.field_1903.method_1434();
               double deep = player.method_5861(class_3486.field_15517);
               int air = player.method_5669();
               McFriend.LOGGER
                  .info(
                     "{}  {} {} {}  {} {}  {}  {}  {} {}",
                     new Object[]{
                        String.format("%4d", tick),
                        String.format("%7.2f", now.field_1352),
                        String.format("%7.2f", now.field_1351),
                        String.format("%7.2f", now.field_1350),
                        String.format("%7.4f", flat),
                        String.format("%8.4f", dy),
                        keys(client, sprint),
                        String.format("%-20s", state(ground, wet, under, swims)),
                        String.format("%5.2f", deep),
                        String.format("%4d", air)
                     }
                  );
               track(now, wet, deep, swims, under, air);
               if (left == null && !ground) {
                  left = was;
                  leftAt = tick;
                  leftJumping = jumpKey;
                  apex = was.field_1351;
               }

               if (left != null) {
                  apex = Math.max(apex, now.field_1351);
               }

               if (left != null && ground) {
                  double step = left.field_1351 - now.field_1351;
                  double fell = apex - now.field_1351;
                  double went = Math.sqrt(
                     (now.field_1352 - left.field_1352) * (now.field_1352 - left.field_1352)
                        + (now.field_1350 - left.field_1350) * (now.field_1350 - left.field_1350)
                  );
                  flights.add(
                     String.format(
                        "\u041f\u041e\u041b\u0401\u0422 %d: %d \u0442\u0438\u043a\u043e\u0432, \u0432\u043f\u0435\u0440\u0451\u0434 %.2f, \u0441\u043f\u0443\u0441\u0442\u0438\u043b\u0441\u044f \u043d\u0430 %.2f, \u043f\u0430\u0434\u0430\u043b %.2f (\u0443\u0440\u043e\u043d %d), \u043e\u0442\u0440\u044b\u0432 %s",
                        flights.size() + 1,
                        tick - leftAt,
                        went,
                        step,
                        fell,
                        fell > 3.0 ? (int)Math.ceil(fell - 3.0) : 0,
                        leftJumping ? "\u0421 \u041f\u0420\u042b\u0416\u041a\u041e\u041c" : "\u0431\u0435\u0437 \u043f\u0440\u044b\u0436\u043a\u0430"
                     )
                  );
                  left = null;
               }

               was = now;
               tick++;
            }
         }
      }
   }

   private static void track(class_243 now, boolean wet, double deep, boolean swims, boolean under, int air) {
      Tracer.Leg last = legs.isEmpty() ? null : legs.get(legs.size() - 1);
      if (last == null) {
         last = new Tracer.Leg(wet, tick, now, air);
         legs.add(last);
         pending = wet;
         held = 0;
      } else if (wet != last.wet) {
         if (wet == pending) {
            held++;
         } else {
            pending = wet;
            held = 1;
         }

         if (held >= 6) {
            last = new Tracer.Leg(wet, tick - 6, now, air);
            legs.add(last);
            held = 0;
         }
      } else {
         pending = wet;
         held = 0;
      }

      last.ended = tick;
      last.to = now;
      last.airTo = air;
      last.deepest = Math.min(last.deepest, now.field_1351);
      last.swam |= swims;
      last.dived |= under;
   }

   private static String keys(class_310 client, boolean sprint) {
      return (client.field_1690.field_1894.method_1434() ? "W" : "-")
         + (client.field_1690.field_1913.method_1434() ? "A" : "-")
         + (client.field_1690.field_1881.method_1434() ? "S" : "-")
         + (client.field_1690.field_1849.method_1434() ? "D" : "-")
         + (client.field_1690.field_1903.method_1434() ? " ^" : "  ")
         + (client.field_1690.field_1832.method_1434() ? "v" : " ")
         + (sprint ? "\u00bb" : " ");
   }

   private static String state(boolean ground, boolean wet, boolean under, boolean swims) {
      StringBuilder out = new StringBuilder();
      out.append(ground ? "\u0437\u0435\u043c\u043b\u044f" : "     ");
      out.append(wet ? " \u0432\u043e\u0434\u0430" : "     ");
      out.append(under ? " \u0421 \u0413\u041e\u041b\u041e\u0412\u041e\u0419" : "          ");
      out.append(swims ? " \u041f\u041b\u042b\u0412\u0401\u0422" : "");
      return out.toString();
   }

   @Environment(EnvType.CLIENT)
   private static final class Leg {
      private final boolean wet;
      private final int began;
      private final class_243 from;
      private int ended;
      private class_243 to;
      private double deepest;
      private boolean swam;
      private boolean dived;
      private int airFrom;
      private int airTo;

      private Leg(boolean wet, int began, class_243 from, int air) {
         this.wet = wet;
         this.began = began;
         this.from = from;
         this.to = from;
         this.ended = began;
         this.airFrom = air;
         this.airTo = air;
         this.deepest = from.field_1351;
      }
   }
}
