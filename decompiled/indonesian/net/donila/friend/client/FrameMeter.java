package net.donila.friend.client;

import net.donila.friend.McFriend;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;

@Environment(EnvType.CLIENT)
public final class FrameMeter {
   private static final double LOUD_MS = 40.0;
   private static final double AWFUL_MS = 100.0;
   private static final long WINDOW_NS = 60000000000L;
   private static long previous;
   private static long windowBegan;
   private static int stalls;
   private static double worst;

   private FrameMeter() {
   }

   public static void frame(WorldRenderContext context) {
      long now = System.nanoTime();
      if (previous != 0L && now - previous <= 1000000000L) {
         double ms = (double)(now - previous) / 1000000.0;
         previous = now;
         if (ms >= 40.0) {
            stalls++;
            worst = Math.max(worst, ms);
            McFriend.LOGGER
               .warn(
                  "\u041a\u0410\u0414\u0420 \u0417\u0410\u0421\u0422\u0420\u042f\u041b: {} \u043c\u0441{}",
                  String.format("%.0f", ms),
                  ms >= 100.0
                     ? " \u2014 \u044d\u0442\u043e \u0443\u0436\u0435 \u0432\u0438\u0434\u043d\u043e \u043d\u0435\u0432\u043e\u043e\u0440\u0443\u0436\u0451\u043d\u043d\u044b\u043c \u0433\u043b\u0430\u0437\u043e\u043c"
                     : ""
               );
         }

         if (now - windowBegan >= 60000000000L) {
            if (stalls > 0) {
               McFriend.LOGGER
                  .warn(
                     "\u0417\u0410 \u041c\u0418\u041d\u0423\u0422\u0423: \u0437\u0430\u0441\u0442\u0440\u0435\u0432\u0430\u043d\u0438\u0439 {}, \u0441\u0430\u043c\u043e\u0435 \u0434\u043e\u043b\u0433\u043e\u0435 {} \u043c\u0441",
                     stalls,
                     String.format("%.0f", worst)
                  );
            }

            windowBegan = now;
            stalls = 0;
            worst = 0.0;
         }
      } else {
         previous = now;
         windowBegan = now;
      }
   }
}
