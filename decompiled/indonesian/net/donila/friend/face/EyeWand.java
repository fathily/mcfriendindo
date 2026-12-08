package net.donila.friend.face;

import net.minecraft.class_124;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1271;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1838;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_5321;
import net.minecraft.class_1792.class_1793;

public class EyeWand extends class_1792 {
   private static volatile class_243 target;
   private static volatile class_5321<class_1937> where;
   private static volatile class_1297 живое;

   public EyeWand(class_1793 properties) {
      super(properties);
   }

   public static class_243 target(class_1937 level) {
      class_5321<class_1937> мир = where;
      if (мир != null && мир.equals(level.method_27983())) {
         class_1297 кто = живое;
         if (кто != null) {
            if (!кто.method_31481() && кто.method_37908() == level) {
               return кто.method_33571();
            }

            живое = null;
         }

         return target;
      } else {
         return null;
      }
   }

   public static boolean alive() {
      class_1297 кто = живое;
      return кто != null && !кто.method_31481();
   }

   public static void forget() {
      target = null;
      where = null;
      живое = null;
   }

   public class_1269 method_7884(class_1838 context) {
      class_1937 level = context.method_8045();
      if (level.field_9236) {
         return class_1269.field_5812;
      } else {
         target = context.method_17698();
         where = level.method_27983();
         живое = null;
         сказать(
            context.method_8036(),
            String.format(
               "[\u0433\u043b\u0430\u0437\u0430] \u0441\u043c\u043e\u0442\u0440\u0438\u0442 \u0441\u044e\u0434\u0430: %.1f %.1f %.1f",
               target.field_1352,
               target.field_1351,
               target.field_1350
            )
         );
         return class_1269.field_21466;
      }
   }

   public class_1269 method_7847(class_1799 stack, class_1657 player, class_1309 кто, class_1268 hand) {
      class_1937 level = player.method_37908();
      if (level.field_9236) {
         return class_1269.field_5812;
      } else {
         живое = кто;
         target = кто.method_33571();
         where = level.method_27983();
         сказать(
            player,
            "[\u0433\u043b\u0430\u0437\u0430] \u0441\u043c\u043e\u0442\u0440\u0438\u0442 \u043d\u0430 "
               + кто.method_5477().getString()
               + " \u2014 \u0446\u0435\u043b\u044c \u0436\u0438\u0432\u0430\u044f, \u043f\u043b\u0430\u0432\u0430\u043d\u0438\u0435 \u0441\u043b\u0430\u0431\u0435\u0435"
         );
         return class_1269.field_21466;
      }
   }

   public class_1271<class_1799> method_7836(class_1937 level, class_1657 player, class_1268 hand) {
      if (!level.field_9236) {
         forget();
         сказать(
            player,
            "[\u0433\u043b\u0430\u0437\u0430] \u043e\u0442\u043f\u0443\u0441\u0442\u0438\u043b, \u0432\u0437\u0433\u043b\u044f\u0434 \u0441\u043d\u043e\u0432\u0430 \u043f\u043e \u043f\u043e\u043b\u0437\u0443\u043d\u043a\u0430\u043c"
         );
      }

      return class_1271.method_29237(player.method_5998(hand), level.field_9236);
   }

   private static void сказать(class_1657 кому, String что) {
      if (кому != null) {
         кому.method_7353(class_2561.method_43470(что).method_27692(class_124.field_1080), true);
      }
   }

   public static float[] aim(class_243 eye, class_243 at, float headYaw, float headPitch, float sweep) {
      return Aim.pupil(eye.field_1352, eye.field_1351, eye.field_1350, at.field_1352, at.field_1351, at.field_1350, headYaw, headPitch, sweep);
   }
}
