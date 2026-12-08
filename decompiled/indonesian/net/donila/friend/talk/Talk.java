package net.donila.friend.talk;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Diary;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Meter;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_124;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_2558;
import net.minecraft.class_2561;
import net.minecraft.class_2568;
import net.minecraft.class_3222;
import net.minecraft.class_5250;
import net.minecraft.class_2558.class_2559;
import net.minecraft.class_2568.class_5247;
import net.minecraft.server.MinecraftServer;

public final class Talk {
   public static final String МОЛЧИТ = "\u043c\u043e\u043b\u0447\u0438\u0442";
   public static final String ДАЛ_ВЕЩЬ = "\u0434\u0430\u043b \u0432\u0435\u0449\u044c";
   public static final int LONGEST_WAIT = 600;
   static final String COMMAND = "mcfriend";
   static final int SILENCE = -1;
   private static final Map<Long, Talk.Line> open = new HashMap<>();
   private static long nextId = 1L;

   private Talk() {
   }

   public static Talk.Line begin(
      BoryaEntity who, class_3222 to, String name, String task, List<String> answers, boolean wait, int seconds, boolean llm, Object чья
   ) {
      MinecraftServer server = to.field_13995;
      List<String> own = new ArrayList<>();
      boolean wantsGift = false;

      for (String answer : answers) {
         if (!"\u043c\u043e\u043b\u0447\u0438\u0442".equals(answer)) {
            if ("\u0434\u0430\u043b \u0432\u0435\u0449\u044c".equals(answer)) {
               wantsGift = true;
            } else {
               own.add(answer);
            }
         }
      }

      long until = wait ? (long)server.method_3780() + 20L * (long)Math.max(1, Math.min(600, seconds)) : 9223372036854775807L;
      Talk.Line line = new Talk.Line(nextId++, to.method_5667(), who.method_5667(), own, wait && wantsGift, until);
      prompt(who, name, task, own, wait, line.wantsGift, line.id);
      if (llm) {
         to.method_43496(
            class_2561.method_43470(
                  "[\u041b\u041b\u041c \u0435\u0449\u0451 \u043d\u0435 \u043f\u043e\u0434\u043a\u043b\u044e\u0447\u0435\u043d\u0430 \u2014 \u0433\u043e\u0432\u043e\u0440\u044e \u043f\u043e-\u0442\u0435\u0441\u0442\u043e\u0432\u043e\u043c\u0443]"
               )
               .method_27692(class_124.field_1063)
         );
      }

      who.bubble().сказать(task, "\u0441\u043f\u043e\u043a\u043e\u0439\u043d\u043e", чья);
      if (!wait) {
         line.answer = "";
         return line;
      } else {
         to.method_43496(buttons(line));
         open.put(line.id, line);
         return line;
      }
   }

   private static class_2561 buttons(Talk.Line line) {
      class_5250 row = class_2561.method_43470("  ");

      for (int i = 0; i < line.answers.size(); i++) {
         row.method_10852(button("[" + line.answers.get(i) + "]", line.id, i, class_124.field_1054));
         row.method_27693(" ");
      }

      return row.method_10852(button("[\u043f\u0440\u043e\u043c\u043e\u043b\u0447\u0430\u0442\u044c]", line.id, -1, class_124.field_1080));
   }

   private static class_2561 button(String text, long id, int index, class_124 colour) {
      return class_2561.method_43470(text)
         .method_27694(
            style -> style.method_10977(colour)
                  .method_10958(new class_2558(class_2559.field_11750, "/mcfriend answer " + id + " " + index))
                  .method_10949(
                     new class_2568(
                        class_5247.field_24342,
                        class_2561.method_43470(
                           index == -1
                              ? "\u043e\u0442\u0432\u0435\u0442\u0438\u0442\u044c \u043c\u043e\u043b\u0447\u0430\u043d\u0438\u0435\u043c"
                              : "\u043e\u0442\u0432\u0435\u0442\u0438\u0442\u044c \u0442\u0430\u043a"
                        )
                     )
                  )
         );
   }

   static Talk.Reply answer(long id, int index, class_3222 from) {
      Talk.Line line = open.get(id);
      if (line == null) {
         return new Talk.Reply(
            false,
            "\u044d\u0442\u043e\u0442 \u0440\u0430\u0437\u0433\u043e\u0432\u043e\u0440 \u0443\u0436\u0435 \u043a\u043e\u043d\u0447\u0438\u043b\u0441\u044f"
         );
      } else if (!line.player.equals(from.method_5667())) {
         return new Talk.Reply(false, "\u0441\u043f\u0440\u0430\u0448\u0438\u0432\u0430\u043b\u0438 \u043d\u0435 \u0442\u0435\u0431\u044f");
      } else if (index == -1 || index >= 0 && index < line.answers.size()) {
         String chosen = index == -1 ? "\u043c\u043e\u043b\u0447\u0438\u0442" : line.answers.get(index);
         finish(line, chosen);
         return new Talk.Reply(true, chosen);
      } else {
         return new Talk.Reply(false, "\u0442\u0430\u043a\u043e\u0433\u043e \u043e\u0442\u0432\u0435\u0442\u0430 \u043d\u0435\u0442");
      }
   }

   public static void gift(BoryaEntity who, class_1657 from, class_1799 what) {
      if (from != null && what != null && !what.method_7960() && !open.isEmpty()) {
         for (Talk.Line line : List.copyOf(open.values())) {
            if (line.wantsGift && line.player.equals(from.method_5667()) && line.asked.equals(who.method_5667())) {
               line.given = what.method_7972();
               line.giver = from;
               finish(line, "\u0434\u0430\u043b \u0432\u0435\u0449\u044c");
               return;
            }
         }
      }
   }

   public static void cancel(Talk.Line line) {
      if (line != null) {
         open.remove(line.id);
      }
   }

   public static void hold(Talk.Line line) {
      if (line != null && line.answer == null && line.until != 9223372036854775807L) {
         line.until++;
      }
   }

   public static void tick(MinecraftServer server) {
      if (!open.isEmpty()) {
         long now = (long)server.method_3780();
         Iterator<Talk.Line> it = open.values().iterator();

         while (it.hasNext()) {
            Talk.Line line = it.next();
            if (now > line.until) {
               it.remove();
               settle(line, "\u043c\u043e\u043b\u0447\u0438\u0442");
            }
         }
      }
   }

   private static void finish(Talk.Line line, String answer) {
      open.remove(line.id);
      settle(line, answer);
   }

   private static void settle(Talk.Line line, String answer) {
      line.answer = answer;
      McFriend.LOGGER
         .info(
            "\u0420\u0430\u0437\u0433\u043e\u0432\u043e\u0440 {}: \u043a\u043e\u043d\u0447\u0438\u043b\u0441\u044f \u043e\u0442\u0432\u0435\u0442\u043e\u043c \u00ab{}\u00bb",
            line.id,
            answer
         );
      if (line.then != null) {
         line.then.accept(answer);
      }
   }

   private static void prompt(BoryaEntity who, String name, String task, List<String> answers, boolean wait, boolean gift, long id) {
      StringBuilder text = new StringBuilder();
      text.append("# \u0440\u0430\u0437\u0433\u043e\u0432\u043e\u0440 \u00ab")
         .append(name)
         .append("\u00bb, ")
         .append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
         .append("\n\n");
      text.append("=== \u0437\u0430\u0434\u0430\u0447\u0430 ===\n").append(task).append("\n\n");
      text.append("=== \u043a\u0442\u043e \u0433\u043e\u0432\u043e\u0440\u0438\u0442 ===\n").append(who.method_5477().getString()).append('\n');

      for (Meter meter : who.meters().all()) {
         text.append(String.format("%s %.1f \u0438\u0437 %.0f%n", meter.name(), meter.value(), meter.max()));
      }

      text.append("\n=== \u0447\u0435\u043c \u043c\u043e\u0436\u0435\u0442 \u043a\u043e\u043d\u0447\u0438\u0442\u044c\u0441\u044f ===\n");
      if (!wait) {
         text.append(
            "(\u043e\u0442\u0432\u0435\u0442\u0430 \u043d\u0435 \u0436\u0434\u0451\u043c \u2014 \u043f\u0440\u043e\u0441\u0442\u043e \u0441\u043a\u0430\u0437\u0430\u0442\u044c)\n"
         );
      } else {
         for (String answer : answers) {
            text.append("- ").append(answer).append('\n');
         }

         if (gift) {
            text.append("- ")
               .append("\u0434\u0430\u043b \u0432\u0435\u0449\u044c")
               .append(
                  "   (\u043d\u0435 \u043e\u0442\u0432\u0435\u0442\u0438\u043b \u0441\u043b\u043e\u0432\u0430\u043c\u0438, \u0430 \u0434\u0430\u043b \u0432\u0435\u0449\u044c \u0432 \u0440\u0443\u043a\u0438 \u0438\u043b\u0438 \u0431\u0440\u043e\u0441\u0438\u043b \u043f\u043e\u0434 \u043d\u043e\u0433\u0438)\n"
               );
         }

         text.append("- ")
            .append("\u043c\u043e\u043b\u0447\u0438\u0442")
            .append("   (\u043d\u0435 \u043e\u0442\u0432\u0435\u0442\u0438\u043b \u0432\u043e\u0432\u0440\u0435\u043c\u044f)\n");
      }

      long now = who.method_37908().method_8510();
      List<Diary.Entry> recent = who.diary().all(now);
      text.append("\n=== \u043d\u0435\u0434\u0430\u0432\u043d\u0435\u0435 \u0438\u0437 \u0436\u0443\u0440\u043d\u0430\u043b\u0430 ===\n");
      if (recent.isEmpty()) {
         text.append("(\u043f\u0443\u0441\u0442\u043e)\n");
      }

      for (int i = 0; i < recent.size() && i < 10; i++) {
         Diary.Entry entry = recent.get(i);
         String обстановка = String.join("; ", Stream.of(entry.place(), entry.daytime()).filter(s -> !s.isEmpty()).toList());
         text.append(
            String.format(
               "%d \u043c\u0438\u043d \u043d\u0430\u0437\u0430\u0434%s: %s%s %s%s%s%n",
               (now - entry.when()) / 1200L,
               обстановка.isEmpty() ? "" : " (" + обстановка + ")",
               entry.what(),
               entry.whom().isEmpty() ? "" : " (" + entry.whom() + ")",
               entry.detail(),
               entry.count() > 1 ? " \u00d7" + entry.count() : "",
               entry.why().isEmpty() ? "" : " \u2014 " + entry.why()
            )
         );
      }

      try {
         Path folder = FabricLoader.getInstance().getGameDir().resolve("mcfriend").resolve("\u0440\u0430\u0437\u0433\u043e\u0432\u043e\u0440");
         Files.createDirectories(folder);
         String file = name.replaceAll("[\\\\/:*?\"<>|]", "_").trim() + ".txt";
         Files.writeString(folder.resolve(file), text.toString(), StandardCharsets.UTF_8);
      } catch (RuntimeException | IOException var15) {
         McFriend.LOGGER
            .warn(
               "\u0420\u0430\u0437\u0433\u043e\u0432\u043e\u0440 {}: \u043f\u0440\u043e\u043c\u0442 \u043d\u0435 \u0437\u0430\u043f\u0438\u0441\u0430\u043b\u0441\u044f \u2014 {}",
               id,
               var15.toString()
            );
      }
   }

   public static final class Line {
      final long id;
      final UUID player;
      final UUID asked;
      final List<String> answers;
      final boolean wantsGift;
      class_1799 given = class_1799.field_8037;
      class_1657 giver;
      long until;
      String answer;
      Consumer<String> then;

      private Line(long id, UUID player, UUID asked, List<String> answers, boolean wantsGift, long until) {
         this.id = id;
         this.player = player;
         this.asked = asked;
         this.answers = answers;
         this.wantsGift = wantsGift;
         this.until = until;
      }

      public String answer() {
         return this.answer;
      }

      public class_1799 given() {
         return this.given;
      }

      public class_1657 giver() {
         return this.giver;
      }
   }

   static record Reply(boolean taken, String text) {
   }
}
