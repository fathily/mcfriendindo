package net.donila.friend.item;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.debug.JumpTest;
import net.donila.friend.debug.SpeedTest;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.move.Terrain;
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
import net.minecraft.class_1792.class_1793;

public class Gauge extends class_1792 {
   private static final Map<UUID, class_2338> STARTS = new HashMap<>();
   private static final Map<UUID, class_2338> FINISHES = new HashMap<>();

   public Gauge(class_1793 properties) {
      super(properties);
   }

   public class_1269 method_7884(class_1838 context) {
      if (context.method_8045().field_9236) {
         return class_1269.field_5812;
      } else if (context.method_8036() instanceof class_3222 player) {
         class_2338 var4 = Terrain.footing(context.method_8045(), context.method_8037().method_10093(context.method_8038()), 1.8);
         return player.method_5715() ? this.begin(player) : this.mark(player, var4);
      } else {
         return class_1269.field_5811;
      }
   }

   private class_1269 mark(class_1657 player, class_2338 spot) {
      UUID id = player.method_5667();
      if (STARTS.get(id) == null) {
         STARTS.put(id, spot);
         FINISHES.remove(id);
         say(
            player,
            "\u0421\u0442\u0430\u0440\u0442: "
               + spot.method_23854()
               + ". \u0422\u0435\u043f\u0435\u0440\u044c \u0442\u043a\u043d\u0438 \u0432 \u043a\u043e\u043d\u0435\u0446"
         );
         return class_1269.field_21466;
      } else if (FINISHES.get(id) == null) {
         FINISHES.put(id, spot);
         double length = Math.sqrt(STARTS.get(id).method_10262(spot));
         say(
            player,
            "\u0424\u0438\u043d\u0438\u0448: "
               + spot.method_23854()
               + ", \u0434\u043b\u0438\u043d\u0430 "
               + String.format("%.0f", length)
               + " \u0431\u043b. \u0428\u0438\u0444\u0442 \u2014 \u043f\u043e\u0435\u0445\u0430\u043b\u0438"
         );
         return class_1269.field_21466;
      } else {
         STARTS.put(id, spot);
         FINISHES.remove(id);
         say(player, "\u041d\u0430\u0447\u0438\u043d\u0430\u044e \u0437\u0430\u043d\u043e\u0432\u043e. \u0421\u0442\u0430\u0440\u0442: " + spot.method_23854());
         return class_1269.field_21466;
      }
   }

   private class_1269 begin(class_3222 player) {
      if (SpeedTest.running()) {
         SpeedTest.stop();
         say(player, "\u041f\u0440\u0435\u0436\u043d\u0438\u0439 \u0437\u0430\u043c\u0435\u0440 \u043e\u0431\u043e\u0440\u0432\u0430\u043d");
         return class_1269.field_21466;
      } else {
         class_2338 start = STARTS.get(player.method_5667());
         class_2338 finish = FINISHES.get(player.method_5667());
         if (start != null && finish != null) {
            SpeedTest.start(player, start, finish);
            return class_1269.field_21466;
         } else {
            say(
               player,
               "\u041d\u0443\u0436\u043d\u044b \u043e\u0431\u0435 \u0442\u043e\u0447\u043a\u0438: \u0442\u043a\u043d\u0438 \u0432 \u043d\u0430\u0447\u0430\u043b\u043e, \u043f\u043e\u0442\u043e\u043c \u0432 \u043a\u043e\u043d\u0435\u0446"
            );
            return class_1269.field_5814;
         }
      }
   }

   public class_1271<class_1799> method_7836(class_1937 level, class_1657 player, class_1268 hand) {
      class_1799 held = player.method_5998(hand);
      if (!level.field_9236 && player instanceof class_3222 server) {
         if (player.method_5715()) {
            WalkerEntity.tracing = !WalkerEntity.tracing;
            say(
               player,
               WalkerEntity.tracing
                  ? "\u0421\u043b\u0435\u0434 \u0432\u043a\u043b\u044e\u0447\u0451\u043d \u2014 \u0442\u0435\u043f\u0435\u0440\u044c \u043a\u0430\u0436\u0434\u044b\u0439 \u0442\u0438\u043a \u043f\u0438\u0448\u0435\u0442\u0441\u044f \u0432 \u043b\u043e\u0433"
                  : "\u0421\u043b\u0435\u0434 \u0432\u044b\u043a\u043b\u044e\u0447\u0435\u043d"
            );
            return class_1271.method_22428(held);
         } else if (JumpTest.running()) {
            JumpTest.stop();
            say(
               player,
               "\u041f\u0440\u0435\u0436\u043d\u0438\u0439 \u0437\u0430\u043c\u0435\u0440 \u043f\u0440\u044b\u0436\u043a\u0430 \u043e\u0431\u043e\u0440\u0432\u0430\u043d"
            );
            return class_1271.method_22428(held);
         } else {
            class_2338 start = STARTS.get(player.method_5667());
            class_2338 line = FINISHES.get(player.method_5667());
            if (start != null && line != null) {
               JumpTest.start(server, start, line);
               return class_1271.method_22428(held);
            } else {
               say(
                  player,
                  "\u041d\u0443\u0436\u043d\u044b \u043e\u0431\u0435 \u0442\u043e\u0447\u043a\u0438: \u043d\u0430\u0447\u0430\u043b\u043e \u0440\u0430\u0437\u0431\u0435\u0433\u0430 \u0438 \u0447\u0435\u0440\u0442\u0430, \u0441 \u043a\u043e\u0442\u043e\u0440\u043e\u0439 \u043f\u0440\u044b\u0433\u0430\u0442\u044c"
               );
               return class_1271.method_22431(held);
            }
         }
      } else {
         return class_1271.method_22427(held);
      }
   }

   private static void say(class_1657 player, String text) {
      player.method_7353(class_2561.method_43470("[\u043c\u0435\u0440\u043a\u0430] " + text), true);
   }
}
