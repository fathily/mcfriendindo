package net.donila.friend.debug;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Meter;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1657;
import net.minecraft.class_3218;
import net.minecraft.server.MinecraftServer;

public final class ЛогБеты {
   static final int КАЖДЫЕ = 6000;
   static final long НОВЫЙ = 1200L;

   private ЛогБеты() {
   }

   public static void подключить() {
      ServerLifecycleEvents.SERVER_STARTED.register(ЛогБеты::вошёл);
      ServerTickEvents.END_SERVER_TICK.register(ЛогБеты::тик);
   }

   static String сборка() {
      try {
         String var1;
         try (InputStream в = ЛогБеты.class.getClassLoader().getResourceAsStream("assets/mcfriend/beta.txt")) {
            var1 = в == null
               ? "\u043d\u0435 \u0437\u0430\u043f\u0438\u0441\u0430\u043d\u0430 (\u0441\u0431\u043e\u0440\u043a\u0430 \u0440\u0430\u0437\u0440\u0430\u0431\u043e\u0442\u043a\u0438)"
               : new String(в.readAllBytes(), StandardCharsets.UTF_8).strip();
         }

         return var1;
      } catch (Exception var5) {
         return "\u043d\u0435 \u043f\u0440\u043e\u0447\u0438\u0442\u0430\u043b\u0430\u0441\u044c: " + var5;
      }
   }

   private static void вошёл(MinecraftServer сервер) {
      String версия = FabricLoader.getInstance().getModContainer("mcfriend").map(м -> м.getMetadata().getVersion().getFriendlyString()).orElse("?");
      McFriend.LOGGER
         .info(
            "\u0412\u0415\u0420\u0421\u0418\u042f | \u043c\u043e\u0434 {}; \u0441\u0431\u043e\u0440\u043a\u0430 \u0434\u043b\u044f \u0440\u0435\u0431\u044f\u0442: {}",
            версия,
            сборка()
         );
      class_3218 верх = сервер.method_30002();
      long играли = верх.method_8510();
      McFriend.LOGGER
         .info(
            "\u041c\u0418\u0420 | \u00ab{}\u00bb, \u0437\u0435\u0440\u043d\u043e {}; \u0432 \u043d\u0451\u043c \u0443\u0436\u0435 \u0438\u0433\u0440\u0430\u043b\u0438 {} \u043c\u0438\u043d (\u0434\u0435\u043d\u044c {}); {}",
            new Object[]{
               сервер.method_27728().method_150(),
               верх.method_8412(),
               играли / 1200L,
               верх.method_8532() / 24000L + 1L,
               играли < 1200L ? "\u043d\u043e\u0432\u044b\u0439 \u043c\u0438\u0440" : "\u0441\u0442\u0430\u0440\u044b\u0439 \u043c\u0438\u0440"
            }
         );
   }

   private static void тик(MinecraftServer сервер) {
      if (сервер.method_3780() % 6000 == 0) {
         for (class_3218 мир : сервер.method_3738()) {
            for (BoryaEntity боря : мир.method_18198(ModEntities.BORYA, кто -> true)) {
               McFriend.LOGGER.info("\u0421\u041e\u0421\u0422\u041e\u042f\u041d\u0418\u0415 | {}", строка(мир, боря));
            }
         }
      }
   }

   public static String строка(class_3218 мир, BoryaEntity боря) {
      HomeMemory.Дом дом = боря.дом().дом();
      StringBuilder показатели = new StringBuilder();

      for (Meter показатель : боря.meters().all()) {
         показатели.append(String.format(Locale.ROOT, " %s %.0f", показатель.name(), показатель.value()));
      }

      class_1657 ты = мир.method_18460(боря, 512.0);
      return String.format(
         Locale.ROOT,
         "\u0411\u043e\u0440\u044f %.0f %.0f %.0f, %s, \u0434\u0435\u043b\u043e \u00ab%s\u00bb; \u0434\u043e\u043c \u0432 \u043f\u0430\u043c\u044f\u0442\u0438: %s; \u043f\u043e\u043a\u0430\u0437\u0430\u0442\u0435\u043b\u0438:%s; \u043c\u043e\u043b\u0447\u0438\u0442 %d \u0441; \u0442\u044b %s",
         боря.method_23317(),
         боря.method_23318(),
         боря.method_23321(),
         мир.method_27983().method_29177(),
         боря.tasks().now(),
         дом == null
            ? "\u043d\u0435\u0442"
            : String.format(
               Locale.ROOT,
               "%s, %.0f %%, \u0441\u0435\u0440\u0435\u0434\u0438\u043d\u0430 %.0f %.0f",
               дом.ступень().слово,
               100.0 * дом.вероятность(),
               дом.x(),
               дом.z()
            ),
         показатели,
         боря.bubble().молчит() / 20L,
         ты == null ? "\u0434\u0430\u043b\u0435\u043a\u043e" : String.format(Locale.ROOT, "\u0432 %.0f \u0431\u043b", боря.method_5739(ты))
      );
   }
}
