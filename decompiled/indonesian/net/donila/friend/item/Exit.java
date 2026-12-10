package net.donila.friend.item;

import java.util.Comparator;
import java.util.List;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.move.Surface;
import net.minecraft.class_1268;
import net.minecraft.class_1271;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2561;
import net.minecraft.class_3218;
import net.minecraft.class_1792.class_1793;

public class Exit extends class_1792 {
   private static final double SEARCH = 256.0;

   public Exit(class_1793 properties) {
      super(properties);
   }

   public class_1271<class_1799> method_7836(class_1937 level, class_1657 player, class_1268 hand) {
      class_1799 held = player.method_5998(hand);
      if (level.field_9236) {
         return class_1271.method_22427(held);
      } else {
         List<WalkerEntity> walkers = level.method_18467(WalkerEntity.class, player.method_5829().method_1014(256.0));
         if (walkers.isEmpty()) {
            say(player, "\u0425\u043e\u0434\u043e\u043a\u0430 \u0440\u044f\u0434\u043e\u043c \u043d\u0435\u0442");
            return class_1271.method_22431(held);
         } else {
            walkers.sort(Comparator.comparingDouble(player::method_5858));
            WalkerEntity walker = walkers.get(0);
            class_2338 where = walker.method_24515();
            if (Surface.outside((class_3218)level, where)) {
               say(
                  player,
                  "\u041e\u043d \u0438 \u0442\u0430\u043a \u043f\u043e\u0434 \u043e\u0442\u043a\u0440\u044b\u0442\u044b\u043c \u043d\u0435\u0431\u043e\u043c"
               );
               return class_1271.method_22431(held);
            } else {
               Surface.Exit exit = Surface.near((class_3218)level, where);
               if (exit != null) {
                  go(walker, player, where, exit);
                  return class_1271.method_22427(held);
               } else {
                  say(
                     player,
                     "\u0420\u044f\u0434\u043e\u043c \u0432\u044b\u0445\u043e\u0434\u0430 \u043d\u0435\u0442 \u2014 \u0438\u0449\u0443 \u0441\u0443\u0448\u0443 \u043f\u043e \u043a\u0430\u0440\u0442\u0435 \u043c\u0438\u0440\u0430\u2026"
                  );
                  Surface.farLater((class_3218)level, where)
                     .thenAcceptAsync(
                        far -> {
                           if (walker.method_5805() && !player.method_31481()) {
                              if (far == null) {
                                 say(
                                    player,
                                    "\u0412\u044b\u0445\u043e\u0434\u0430 \u043d\u0430\u0432\u0435\u0440\u0445 \u043d\u0435 \u043d\u0430\u0448\u0451\u043b \u0434\u0430\u0436\u0435 \u043f\u043e \u043a\u0430\u0440\u0442\u0435 \u043c\u0438\u0440\u0430 \u2014 \u0432\u043e\u043a\u0440\u0443\u0433 \u0432\u043e\u0434\u0430"
                                 );
                              } else {
                                 go(walker, player, where, far);
                              }
                           }
                        },
                        ((class_3218)level).method_8503()
                     );
                  return class_1271.method_22427(held);
               }
            }
         }
      }
   }

   private static void go(WalkerEntity walker, class_1657 player, class_2338 where, Surface.Exit exit) {
      class_2338 top = exit.feet();
      walker.sendTo(top, player);
      say(
         player,
         "\u041d\u0430\u0432\u0435\u0440\u0445, \u0434\u043e "
            + top.method_23854()
            + " ("
            + (top.method_10264() - where.method_10264())
            + " \u0431\u043b\u043e\u043a\u043e\u0432 \u0432\u0432\u0435\u0440\u0445, "
            + exit.how()
            + ")"
      );
   }

   private static void say(class_1657 player, String text) {
      player.method_7353(class_2561.method_43470("[\u0432\u044b\u0445\u043e\u0434] " + text), true);
   }
}
