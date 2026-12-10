package net.donila.friend.debug;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.home.HomeEvents;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Meter;
import net.donila.friend.talk.Bubble;
import net.donila.friend.task.Threat;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;

public final class Отметка {
   private static final double ВОКРУГ = 40.0;
   private static final AtomicInteger НОМЕР = new AtomicInteger();

   private Отметка() {
   }

   public static int следующая() {
      return НОМЕР.incrementAndGet();
   }

   public static void снимок(MinecraftServer сервер, int номер) {
      for (class_3222 игрок : сервер.method_3760().method_14571()) {
         class_3218 мир = игрок.method_51469();
         строка(
            номер,
            String.format(
               Locale.ROOT,
               "\u0442\u044b: %s, %s, \u0437\u0434\u043e\u0440\u043e\u0432\u044c\u0435 %.1f, \u0440\u0435\u0436\u0438\u043c %s; \u0434\u0435\u043d\u044c %d, \u0432\u0440\u0435\u043c\u044f %d, %s",
               место(игрок),
               мир.method_27983().method_29177(),
               игрок.method_6032(),
               игрок.field_13974.method_14257().method_8381(),
               мир.method_8532() / 24000L,
               мир.method_8532() % 24000L,
               мир.method_8546() ? "\u0433\u0440\u043e\u0437\u0430" : (мир.method_8419() ? "\u0434\u043e\u0436\u0434\u044c" : "\u044f\u0441\u043d\u043e")
            )
         );
      }

      int борь = 0;

      for (class_3218 мир : сервер.method_3738()) {
         for (BoryaEntity боря : мир.method_18198(ModEntities.BORYA, кто -> true)) {
            борь++;
            боря(номер, мир, боря);
         }
      }

      if (борь == 0) {
         строка(
            номер,
            "\u0411\u043e\u0440\u044f: \u0440\u044f\u0434\u043e\u043c \u0441 \u0442\u043e\u0431\u043e\u0439 \u0435\u0433\u043e \u043d\u0435\u0442, \u043c\u0438\u0440 \u0432\u043e\u043a\u0440\u0443\u0433 \u043d\u0435\u0433\u043e \u043d\u0435 \u0437\u0430\u0433\u0440\u0443\u0436\u0435\u043d"
         );
      }

      ОтметкаМир.сохранить(сервер, номер);
   }

   public static void текст(int номер, String текст) {
      String слова = текст.strip().replaceAll("\\s*\\R\\s*", " / ");
      строка(
         номер,
         слова.isEmpty()
            ? "\u043e\u043a\u043d\u043e \u0437\u0430\u043a\u0440\u044b\u0442\u043e \u0431\u0435\u0437 \u0441\u043b\u043e\u0432"
            : "\u043d\u0430\u043f\u0438\u0441\u0430\u043b: " + слова
      );
   }

   private static void боря(int номер, class_3218 мир, BoryaEntity боря) {
      HomeMemory.Дом дом = боря.дом().дом();
      StringBuilder показатели = new StringBuilder();

      for (Meter показатель : боря.meters().all()) {
         показатели.append(String.format(Locale.ROOT, " %s %.1f", показатель.name(), показатель.value()));
      }

      строка(
         номер,
         String.format(
            Locale.ROOT,
            "\u0411\u043e\u0440\u044f: %s, %s, \u0434\u0435\u043b\u043e \u00ab%s\u00bb, \u0437\u0434\u043e\u0440\u043e\u0432\u044c\u0435 %.1f,%s",
            место(боря),
            мир.method_27983().method_29177(),
            боря.tasks().now(),
            боря.method_6032(),
            показатели
         )
      );
      строка(
         номер,
         String.format(
            Locale.ROOT,
            "\u0411\u043e\u0440\u044f: \u0434\u043e\u043c %s, \u0443 \u0434\u043e\u043c\u0430 %s, \u043f\u0440\u043e\u0432\u043e\u0434\u044b %s, \u043f\u043e \u043f\u0440\u0438\u043a\u0430\u0437\u0443 %s, \u0434\u043e\u0440\u043e\u0433\u0430 \u0445\u043e\u0434\u043e\u0432 %d, \u0431\u0438\u043b \u0435\u0433\u043e %s; \u0432 \u043c\u0435\u0448\u043a\u0435: %s",
            дом == null ? "\u043d\u0435\u0442" : String.format(Locale.ROOT, "%.0f %.0f", дом.x(), дом.z()),
            боря.уДома(),
            боря.проводить(),
            боря.ordered(),
            боря.getRoute().moves().size(),
            имя(боря.method_6065()),
            мешок(боря)
         )
      );
      строка(номер, дом(мир, боря));
      long молчит = боря.bubble().молчит() / 20L;
      StringBuilder фразы = new StringBuilder();

      for (Bubble.Прозвучала ф : боря.bubble().прозвучали()) {
         фразы.append(фразы.isEmpty() ? "" : "; ")
            .append(
               String.format(
                  Locale.ROOT,
                  "\u00ab%s\u00bb %d \u0441 \u043d\u0430\u0437\u0430\u0434%s",
                  ф.текст(),
                  (мир.method_8510() - ф.когда()) / 20L,
                  ф.место() == null ? "" : " (" + ф.место() + ")"
               )
            );
      }

      строка(
         номер,
         String.format(
            Locale.ROOT,
            "\u0411\u043e\u0440\u044f: \u043c\u043e\u043b\u0447\u0438\u0442 %d \u0441; \u043f\u043e\u0441\u043b\u0435\u0434\u043d\u0438\u0435 \u0444\u0440\u0430\u0437\u044b: %s",
            молчит,
            фразы.isEmpty() ? "\u043d\u0435\u0442" : фразы
         )
      );
      строка(номер, "\u0411\u043e\u0440\u044f: " + боря.роща().дляОтметки(мир, боря));
      строка(номер, ЛогБеты.строка(мир, боря));
      List<class_1308> злые = мир.method_8390(class_1308.class, боря.method_5829().method_1014(40.0), м -> м.method_5805() && м != боря && Threat.угроза(м));

      for (class_1308 злой : злые) {
         строка(
            номер,
            String.format(
               Locale.ROOT,
               "\u0437\u043b\u043e\u0439: %s%s \u0432 %.1f \u0431\u043b \u043e\u0442 \u0411\u043e\u0440\u0438, %s, \u0438\u0434\u0451\u0442 \u043d\u0430: %s",
               имя(злой),
               злой.method_6109() ? " (\u043c\u0435\u043b\u043a\u0438\u0439)" : "",
               злой.method_5739(боря),
               место(злой),
               имя(Threat.наКого(злой))
            )
         );
      }

      if (злые.isEmpty()) {
         строка(
            номер,
            "\u0437\u043b\u044b\u0445 \u0431\u043b\u0438\u0436\u0435 40 \u0431\u043b\u043e\u043a\u043e\u0432 \u043a \u0411\u043e\u0440\u0435 \u043d\u0435\u0442"
         );
      }
   }

   private static String дом(class_3218 мир, BoryaEntity боря) {
      class_3222 ты = мир.method_18460(боря, 512.0) instanceof class_3222 игрок ? игрок : null;
      List<HomeGuess.Оценка> все = HomeGuess.оценить(мир, ты != null ? ты.method_24515() : боря.method_24515(), 48, ты);
      HomeEvents события = боря.событияДома();
      String было = события.пункт() == null
         ? "\u0441\u043e\u0431\u044b\u0442\u0438\u0439 \u0434\u043e\u043c\u0430 \u043d\u0435 \u0431\u044b\u043b\u043e"
         : "\u043f\u043e\u0441\u043b\u0435\u0434\u043d\u0435\u0435 \u0441\u043e\u0431\u044b\u0442\u0438\u0435 \u0434\u043e\u043c\u0430: \u00ab"
            + события.пункт().name()
            + "\u00bb";
      if (все.isEmpty()) {
         return "\u0411\u043e\u0440\u044f: \u0434\u043e\u043c \u043d\u0430 F9 \u2014 \u043f\u043e\u0441\u0442\u0440\u043e\u0435\u043a \u0440\u044f\u0434\u043e\u043c \u0441 \u0442\u043e\u0431\u043e\u0439 \u043d\u0435\u0442; "
            + было;
      } else {
         HomeGuess.Оценка о = все.get(0);
         return String.format(
            Locale.ROOT,
            "\u0411\u043e\u0440\u044f: \u0434\u043e\u043c \u043d\u0430 F9 \u2014 %.0f %%, \u0441\u0442\u0443\u043f\u0435\u043d\u044c \u00ab%s\u00bb; \u0443\u043b\u0438\u043a\u0438: %s; \u043c\u0430\u0442\u0435\u0440\u0438\u0430\u043b: %s; \u0437\u043e\u043d %d; %s",
            100.0 * о.вероятность(),
            о.ступень().слово,
            о.словами(),
            о.материалом(),
            все.size(),
            было
         );
      }
   }

   private static String мешок(BoryaEntity боря) {
      StringBuilder что = new StringBuilder();

      for (int i = 0; i < боря.bag().method_5439(); i++) {
         class_1799 вещь = боря.bag().method_5438(i);
         if (!вещь.method_7960()) {
            что.append(что.isEmpty() ? "" : ", ").append(вещь.method_7964().getString()).append(" ").append(вещь.method_7947());
         }
      }

      return что.isEmpty() ? "\u043f\u0443\u0441\u0442\u043e" : что.toString();
   }

   private static String место(class_1297 кто) {
      return String.format(Locale.ROOT, "%.1f %.1f %.1f", кто.method_23317(), кто.method_23318(), кто.method_23321());
   }

   private static String имя(class_1309 кто) {
      return кто == null ? "\u043d\u0438\u043a\u0442\u043e" : кто.method_5477().getString();
   }

   private static void строка(int номер, String что) {
      McFriend.LOGGER.info("\u041e\u0422\u041c\u0415\u0422\u041a\u0410 {} | {}", номер, что);
   }
}
