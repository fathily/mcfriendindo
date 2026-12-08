package net.donila.friend.debug;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.stream.Stream;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1299;
import net.minecraft.class_1923;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2507;
import net.minecraft.class_2818;
import net.minecraft.class_2852;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_5218;
import net.minecraft.server.MinecraftServer;

public final class ОтметкаМир {
   static final int КУСКОВ = 2;
   private static final DateTimeFormatter КОГДА = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

   private ОтметкаМир() {
   }

   public static Path папка() {
      return FabricLoader.getInstance().getGameDir().resolve("mcfriend").resolve("\u043e\u0442\u043c\u0435\u0442\u043a\u0438");
   }

   public static void сохранить(MinecraftServer сервер, int номер) {
      long начал = System.nanoTime();

      try {
         Path куда = папка().resolve(LocalDateTime.now().format(КОГДА) + "_" + номер);
         Files.createDirectories(куда);
         Map<class_3218, Set<class_1923>> куски = new LinkedHashMap<>();
         StringBuilder что = new StringBuilder();
         class_3218 верх = сервер.method_30002();
         что.append(
            String.format(
               Locale.ROOT,
               "\u043e\u0442\u043c\u0435\u0442\u043a\u0430 %d; \u043c\u0438\u0440 \u00ab%s\u00bb, \u0437\u0435\u0440\u043d\u043e %d; \u0438\u0433\u0440\u043e\u0432\u043e\u0435 \u0432\u0440\u0435\u043c\u044f %d, \u0434\u0435\u043d\u044c %d, \u0432\u0440\u0435\u043c\u044f \u0434\u043d\u044f %d, %s%n",
               номер,
               сервер.method_27728().method_150(),
               верх.method_8412(),
               верх.method_8510(),
               верх.method_8532() / 24000L,
               верх.method_8532() % 24000L,
               верх.method_8546() ? "\u0433\u0440\u043e\u0437\u0430" : (верх.method_8419() ? "\u0434\u043e\u0436\u0434\u044c" : "\u044f\u0441\u043d\u043e")
            )
         );

         for (class_3222 игрок : сервер.method_3760().method_14571()) {
            вокруг(куски, игрок.method_51469(), игрок.method_31476());
            class_2507.method_30614(игрок.method_5647(new class_2487()), куда.resolve("\u0442\u044b.nbt"));
            что.append(
               String.format(
                  Locale.ROOT,
                  "\u0442\u044b: %.2f %.2f %.2f, %s%n",
                  игрок.method_23317(),
                  игрок.method_23318(),
                  игрок.method_23321(),
                  игрок.method_51469().method_27983().method_29177()
               )
            );
         }

         int борь = 0;

         for (class_3218 мир : сервер.method_3738()) {
            for (BoryaEntity боря : мир.method_18198(ModEntities.BORYA, кто -> true)) {
               борь++;
               вокруг(куски, мир, боря.method_31476());
               class_2487 весь = боря.method_5647(new class_2487());
               весь.method_10582("id", class_1299.method_5890(боря.method_5864()).toString());
               class_2507.method_30614(весь, куда.resolve("\u0431\u043e\u0440\u044f-" + борь + ".nbt"));
               что.append(
                  String.format(
                     Locale.ROOT,
                     "\u0411\u043e\u0440\u044f %d: %.2f %.2f %.2f, %s, \u0434\u0435\u043b\u043e \u00ab%s\u00bb%n",
                     борь,
                     боря.method_23317(),
                     боря.method_23318(),
                     боря.method_23321(),
                     мир.method_27983().method_29177(),
                     боря.tasks().now()
                  )
               );
            }
         }

         int всего = 0;

         for (Entry<class_3218, Set<class_1923>> один : куски.entrySet()) {
            class_3218 мир = один.getKey();
            class_2499 список = new class_2499();

            for (class_1923 p : один.getValue()) {
               class_2818 кусок = мир.method_14178().method_21730(p.field_9181, p.field_9180);
               if (кусок != null) {
                  список.add(class_2852.method_12410(мир, кусок));
               }
            }

            class_2487 всё = new class_2487();
            всё.method_10582("\u043c\u0438\u0440", мир.method_27983().method_29177().toString());
            всё.method_10566("\u043a\u0443\u0441\u043a\u0438", список);
            class_2507.method_30614(всё, куда.resolve("\u043a\u0443\u0441\u043a\u0438-" + имяФайла(мир) + ".nbt"));
            всего += список.size();
            что.append(
               String.format(
                  Locale.ROOT,
                  "\u043a\u0443\u0441\u043a\u0438 %s: %d \u0438\u0437 %d%n",
                  мир.method_27983().method_29177(),
                  список.size(),
                  один.getValue().size()
               )
            );
         }

         верх.method_17983().method_125();
         Path данные = сервер.method_27050(class_5218.field_24188).resolve("data");
         Path данныеКуда = куда.resolve("\u0434\u0430\u043d\u043d\u044b\u0435");
         Files.createDirectories(данныеКуда);
         if (Files.isDirectory(данные)) {
            try (Stream<Path> файлы = Files.list(данные)) {
               for (Path ф : файлы::iterator) {
                  if (ф.getFileName().toString().startsWith("mcfriend_")) {
                     Files.copy(ф, данныеКуда.resolve(ф.getFileName()));
                  }
               }
            }
         }

         Files.writeString(куда.resolve("\u0447\u0442\u043e.txt"), что.toString());

         long байт;
         try (Stream<Path> все = Files.walk(куда)) {
            байт = все.filter(x$0 -> Files.isRegularFile(x$0)).mapToLong(фx -> фx.toFile().length()).sum();
         }

         McFriend.LOGGER
            .info(
               "\u041e\u0422\u041c\u0415\u0422\u041a\u0410 {} | \u0441\u043d\u0438\u043c\u043e\u043a \u043c\u0438\u0440\u0430: {} \u2014 \u043a\u0443\u0441\u043a\u043e\u0432 {}, \u0411\u043e\u0440\u044c {}, {} \u041a\u0411, {} \u043c\u0441",
               new Object[]{номер, куда.getFileName(), всего, борь, байт / 1024L, (System.nanoTime() - начал) / 1000000L}
            );
      } catch (Exception var21) {
         McFriend.LOGGER
            .warn(
               "\u041e\u0422\u041c\u0415\u0422\u041a\u0410 {} | \u0441\u043d\u0438\u043c\u043e\u043a \u043c\u0438\u0440\u0430 \u043d\u0435 \u0441\u043e\u0445\u0440\u0430\u043d\u0438\u043b\u0441\u044f: {}",
               номер,
               var21.toString()
            );
      }
   }

   private static void вокруг(Map<class_3218, Set<class_1923>> куски, class_3218 мир, class_1923 середина) {
      Set<class_1923> свои = куски.computeIfAbsent(мир, м -> new LinkedHashSet<>());

      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            свои.add(new class_1923(середина.field_9181 + dx, середина.field_9180 + dz));
         }
      }
   }

   private static String имяФайла(class_3218 мир) {
      return мир.method_27983().method_29177().toString().replace(':', '_').replace('/', '_');
   }
}
