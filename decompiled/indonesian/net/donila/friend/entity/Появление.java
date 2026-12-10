package net.donila.friend.entity;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.item.КиркаХозяйки;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Teleport;
import net.donila.friend.task.Уход;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Join;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_18;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3730;
import net.minecraft.class_18.class_8645;
import net.minecraft.class_7225.class_7874;
import net.minecraft.server.MinecraftServer;

public final class Появление extends class_18 {
   private static final String ИМЯ = "mcfriend_borya_appeared";
   private static final class_8645<Появление> FACTORY = new class_8645(Появление::new, Появление::load, null);
   private static final long ПЕРВЫЕ_ДНИ = 1L;
   public static boolean первыеДниНаСтенде;
   private static final boolean СТЕНД = System.getProperty("fabric-api.gametest") != null;
   private static final long НОВЫЙ_МИР = 1200L;
   private boolean решено;
   private static final Set<UUID> ЗАГРУЖЕНЫ = ConcurrentHashMap.newKeySet();

   public static boolean первыеДни(class_1937 мир) {
      return (!СТЕНД || первыеДниНаСтенде) && мир.method_8532() / 24000L < 1L;
   }

   private Появление() {
   }

   private static Появление load(class_2487 тег, class_7874 реестры) {
      Появление память = new Появление();
      память.решено = тег.method_10577("\u0440\u0435\u0448\u0435\u043d\u043e");
      return память;
   }

   public class_2487 method_75(class_2487 тег, class_7874 реестры) {
      тег.method_10556("\u0440\u0435\u0448\u0435\u043d\u043e", this.решено);
      return тег;
   }

   public static void register() {
      ServerPlayConnectionEvents.JOIN.register((Join)(связь, отправитель, сервер) -> вошёл(связь.method_32311(), сервер));
      ServerPlayConnectionEvents.DISCONNECT.register((Disconnect)(связь, сервер) -> ЗАГРУЖЕНЫ.remove(связь.method_32311().method_5667()));
      PayloadTypeRegistry.playC2S().register(МирЗагружен.TYPE, МирЗагружен.CODEC);
      ServerPlayNetworking.registerGlobalReceiver(МирЗагружен.TYPE, (знак, context) -> context.server().execute(() -> загрузился(context.player())));
   }

   public static void загрузился(class_3222 игрок) {
      if (игрок != null) {
         ЗАГРУЖЕНЫ.add(игрок.method_5667());
      }
   }

   static boolean загружен(class_1657 игрок) {
      return ЗАГРУЖЕНЫ.contains(игрок.method_5667());
   }

   public static void поздороваться(BoryaEntity боря) {
      if (!Lines.знаем(Lines.ПЕРВАЯ_ФРАЗА)) {
         боря.поздороваться(false);
      } else {
         for (class_1657 игрок : боря.method_37908().method_18456()) {
            if (игрок.method_5805()
               && !игрок.method_7325()
               && загружен(игрок)
               && Teleport.наЭкране(игрок, боря)
               && Remark.сказать(боря, Lines.ПЕРВАЯ_ФРАЗА, null)) {
               боря.поздороваться(false);
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u043d\u043e\u0432\u044b\u0439 \u043c\u0438\u0440 \u2014 \u0442\u044b \u043c\u0435\u043d\u044f \u0443\u0432\u0438\u0434\u0435\u043b, \u043f\u0435\u0440\u0432\u0430\u044f \u0444\u0440\u0430\u0437\u0430"
                  );
               return;
            }
         }
      }
   }

   private static void вошёл(class_3222 игрок, MinecraftServer сервер) {
      ЗАГРУЖЕНЫ.remove(игрок.method_5667());
      if (System.getProperty("fabric-api.gametest") == null) {
         class_3218 мир = сервер.method_30002();
         Появление память = (Появление)мир.method_17983().method_17924(FACTORY, "mcfriend_borya_appeared");
         if (!память.решено) {
            память.решено = true;
            память.method_80();
            if (мир.method_8510() < 1200L && игрок.method_51469() == мир) {
               BoryaEntity боря = появиться(игрок);
               if (боря != null) {
                  боря.поздороваться(true);
               }
            }
         }
      }
   }

   public static BoryaEntity появиться(class_3222 игрок) {
      class_3218 мир = игрок.method_51469();
      if (Уход.ушёл(мир)) {
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0443\u0448\u0451\u043b \u0438\u0437 \u044d\u0442\u043e\u0433\u043e \u043c\u0438\u0440\u0430 \u043d\u0430\u0432\u0441\u0435\u0433\u0434\u0430 \u2014 \u043d\u0435 \u043f\u043e\u044f\u0432\u043b\u044f\u044e\u0441\u044c"
            );
         return null;
      } else {
         BoryaEntity боря = (BoryaEntity)ModEntities.BORYA.method_5883(мир);
         if (боря == null) {
            return null;
         } else {
            боря.bag().method_5447(35, new class_1799(class_1802.field_8831, 64));
            боря.bag().method_5447(36, new class_1799(class_1802.field_8831, 64));
            боря.bag().method_5447(27, КиркаХозяйки.новая());
            class_2338 я = игрок.method_24515();
            class_2338 место = Spots.near(мир, Spots.of(мир), я, 2, 4, 4, 3, я, (double)боря.method_17682());
            class_243 где = class_243.method_24955(место != null ? место : я);
            float поворот = (float)(Math.atan2(игрок.method_23321() - где.field_1350, игрок.method_23317() - где.field_1352) * 180.0 / 3.141592653589793)
               - 90.0F;
            боря.method_5808(где.field_1352, где.field_1351, где.field_1350, поворот, 0.0F);
            боря.method_5847(поворот);
            боря.method_5943(мир, мир.method_8404(боря.method_24515()), class_3730.field_16462, null);
            мир.method_8649(боря);
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u043d\u043e\u0432\u044b\u0439 \u043c\u0438\u0440 \u2014 \u043f\u043e\u044f\u0432\u0438\u043b\u0441\u044f \u0440\u044f\u0434\u043e\u043c \u0441 \u0442\u043e\u0431\u043e\u0439, {}",
                  боря.method_24515().method_23854()
               );
            return боря;
         }
      }
   }
}
