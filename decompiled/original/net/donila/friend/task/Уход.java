package net.donila.friend.task;

import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.Load;
import net.minecraft.class_124;
import net.minecraft.class_1299;
import net.minecraft.class_1538;
import net.minecraft.class_1657;
import net.minecraft.class_18;
import net.minecraft.class_1937;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_18.class_8645;
import net.minecraft.class_7225.class_7874;
import net.minecraft.server.MinecraftServer;

public final class Уход extends class_18 {
   public static final boolean ВКЛЮЧЁН = true;
   static final int ЧАСТИЦ = 320;
   private static final String ИМЯ = "mcfriend_borya_left";
   private static final class_8645<Уход> FACTORY = new class_8645(Уход::new, Уход::load, null);
   private boolean ушёл;

   private Уход() {
   }

   private static Уход load(class_2487 тег, class_7874 реестры) {
      Уход у = new Уход();
      у.ушёл = тег.method_10577("\u0443\u0448\u0451\u043b");
      return у;
   }

   public class_2487 method_75(class_2487 тег, class_7874 реестры) {
      тег.method_10556("\u0443\u0448\u0451\u043b", this.ушёл);
      return тег;
   }

   private static Уход of(MinecraftServer сервер) {
      return (Уход)сервер.method_30002().method_17983().method_17924(FACTORY, "mcfriend_borya_left");
   }

   public static boolean ушёл(class_1937 мир) {
      if (мир instanceof class_3218 с && of(с.method_8503()).ушёл) {
         return true;
      }

      return false;
   }

   public static void забытьДляПроверки(class_3218 мир) {
      Уход у = of(мир.method_8503());
      у.ушёл = false;
      у.method_80();
   }

   public static void register() {
      ServerEntityEvents.ENTITY_LOAD
         .register(
            (Load)(сущность, мир) -> {
               if (сущность instanceof BoryaEntity && ушёл(мир)) {
                  McFriend.LOGGER
                     .info(
                        "\u0411\u043e\u0440\u044f: \u043e\u043d \u0443\u0448\u0451\u043b \u0438\u0437 \u044d\u0442\u043e\u0433\u043e \u043c\u0438\u0440\u0430 \u043d\u0430\u0432\u0441\u0435\u0433\u0434\u0430 \u2014 \u043d\u0435 \u043f\u043e\u044f\u0432\u043b\u044f\u0435\u0442\u0441\u044f"
                     );
                  сущность.method_31472();
               }
            }
         );
   }

   static void предупредить(BoryaEntity who, class_1657 ты) {
      McFriend.LOGGER
         .info(
            "\u0411\u043e\u0440\u044f: \u0437\u0430\u043c\u0443\u0440\u043e\u0432\u0430\u043b \u2014 \u0442\u044b \u0441\u043d\u043e\u0432\u0430 \u0437\u0430\u043b\u043e\u0436\u0438\u043b \u043f\u0440\u043e\u0445\u043e\u0434: \u043f\u0440\u0435\u0434\u0443\u043f\u0440\u0435\u0436\u0434\u0430\u044e"
         );
      who.bubble().замолчать();
      if (ты != null) {
         who.ворчать(Lines.ЗАМУРОВАН_ПРЕДУПРЕЖДАЮ, Set.of(), ты);
         ты.method_43496(class_2561.method_43471("mcfriend.walled.warn").method_27692(class_124.field_1061));
      } else {
         who.ворчатьНеГлядя(Lines.ЗАМУРОВАН_ПРЕДУПРЕЖДАЮ);
      }
   }

   static void сказатьПрощай(BoryaEntity who, class_1657 ты) {
      who.bubble().замолчать();
      if (ты != null) {
         who.ворчать(Lines.ЗАМУРОВАН_УХОЖУ, Set.of(), ты);
      } else {
         who.ворчатьНеГлядя(Lines.ЗАМУРОВАН_УХОЖУ);
      }
   }

   static void уйти(BoryaEntity who, class_3218 мир) {
      if (!who.method_31481()) {
         class_243 где = who.method_19538();
         мир.method_14199(
            class_2398.field_11214,
            где.field_1352,
            где.field_1351 + (double)who.method_17682() * 0.5,
            где.field_1350,
            320,
            0.6,
            (double)who.method_17682() * 0.5,
            0.6,
            0.8
         );
         мир.method_43128(null, где.field_1352, где.field_1351, где.field_1350, class_3417.field_14879, class_3419.field_15254, 1.0F, 1.0F);
         class_1538 молния = (class_1538)class_1299.field_6112.method_5883(мир);
         if (молния != null) {
            молния.method_24203(где.field_1352, где.field_1351, где.field_1350);
            мир.method_8649(молния);
         }

         for (class_3222 игрок : мир.method_8503().method_3760().method_14571()) {
            игрок.method_43496(class_2561.method_43471("mcfriend.walled.left").method_27692(class_124.field_1061));
         }

         Уход у = of(мир.method_8503());
         у.ушёл = true;
         у.method_80();
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0443\u0448\u0451\u043b \u0438\u0437 \u044d\u0442\u043e\u0433\u043e \u043c\u0438\u0440\u0430 \u043d\u0430\u0432\u0441\u0435\u0433\u0434\u0430, \u0443 {} {} {}",
               new Object[]{Math.round(где.field_1352), Math.round(где.field_1351), Math.round(где.field_1350)}
            );
         who.method_31472();
      }
   }
}
