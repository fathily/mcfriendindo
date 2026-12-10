package net.donila.friend.item;

import net.donila.friend.McFriend;
import net.donila.friend.debug.TraceMode;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1271;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1838;
import net.minecraft.class_1937;
import net.minecraft.class_2561;
import net.minecraft.class_3222;
import net.minecraft.class_1792.class_1793;

public class Recorder extends class_1792 {
   private static boolean writing;

   public Recorder(class_1793 properties) {
      super(properties);
   }

   public class_1271<class_1799> method_7836(class_1937 level, class_1657 player, class_1268 hand) {
      class_1799 held = player.method_5998(hand);
      if (!level.field_9236) {
         toggle(player);
      }

      return class_1271.method_22427(held);
   }

   public class_1269 method_7884(class_1838 context) {
      class_1657 player = context.method_8036();
      if (!context.method_8045().field_9236 && player != null) {
         toggle(player);
      }

      return class_1269.field_5812;
   }

   private static void toggle(class_1657 player) {
      writing = !writing;
      String line = writing
         ? "\u0441\u0430\u043c\u043e\u043f\u0438\u0441\u0435\u0446: \u043f\u0438\u0448\u0443 \u043a\u0430\u0436\u0434\u044b\u0439 \u0442\u0438\u043a \u2014 \u0438\u0434\u0438 \u0438 \u043f\u0440\u044b\u0433\u0430\u0439"
         : "\u0441\u0430\u043c\u043e\u043f\u0438\u0441\u0435\u0446: \u043e\u0441\u0442\u0430\u043d\u043e\u0432\u043b\u0435\u043d, \u0438\u0442\u043e\u0433 \u0432 \u043b\u043e\u0433\u0435";
      McFriend.LOGGER.info(line);
      player.method_7353(class_2561.method_43470(line), true);
      if (player instanceof class_3222 server) {
         ServerPlayNetworking.send(server, new TraceMode(writing));
      }
   }
}
