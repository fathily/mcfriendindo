package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.nodes.built.Built;

public final class Tasks {
   private static final int BROKEN_TICKS = 600;
   static final Set<String> ВЫКЛЮЧЕНЫ = Set.of("\u041f\u043e\u0435\u0441\u0442\u044c");
   private final List<Task> all;
   private Task current;
   private Task вытесняет;
   private int broken;

   private Tasks(List<Task> tasks) {
      this.all = new ArrayList<>(tasks);
      this.all.sort(Comparator.comparingInt(Task::rank).reversed());
   }

   public static Tasks forBorya() {
      List<Task> tasks = new ArrayList<>(
         List.of(
            new Fallen(),
            new Faint(),
            new Тушится(),
            new Fight(),
            new Foe(),
            new Замурован(),
            new Разгрузиться(),
            new ДомойПешком(),
            new УчитсяКопать(),
            new ГрустьОКирке(),
            new НоваяКирка(),
            new РудуТебе(),
            new ПослеСна(),
            new Уступает(),
            new Цветок(),
            new ПоказываетРуду(),
            new ПодбираетРуду(),
            new Добывает(),
            new Прислушивается(),
            new ОтдаётРуду(),
            new Разглядывает(),
            new ИграетСКристаллами(),
            new Ягоды(),
            new ДержитРыбу(),
            new ЗаПодарком(),
            new Получил(),
            new Вернуть(),
            new Инструмент(),
            new ДержитЦенное(),
            new Поесть(),
            new ПроситКусочек(),
            new ПроситсяВШахту(),
            new ПроситсяДнём(),
            new ПроситсяНочью(),
            new Follow(),
            new Boom(),
            new Ashore(),
            new Fear(),
            new Sleep(),
            new Pickup(),
            new BedCarry(),
            new Grumble(),
            new Tell(),
            new Hide(),
            new Wood(),
            new СамВШахту(),
            new Afar(),
            new Разобрать(),
            new Разгрузка(),
            new РудаВСундук(),
            new ЗаСаженцами(),
            new СажаетРощу(),
            new СаженцыВСундук(),
            new КопаетКамень(),
            new Блоки(),
            new ДелаетВещи(),
            new HomeIdle(),
            new УВхода(),
            new NothingToDo()
         )
      );

      for (Task нарисованное : Built.all()) {
         if (!ВЫКЛЮЧЕНЫ.contains(нарисованное.name())) {
            tasks.add(нарисованное);
         }
      }

      return new Tasks(tasks);
   }

   public boolean безДела() {
      return this.current == null
         || this.current instanceof Follow
         || this.current instanceof NothingToDo
         || this.current instanceof HomeIdle
         || this.current instanceof УВхода
         || this.current instanceof Блоки;
   }

   public boolean стоитЗаТобой(BoryaEntity who) {
      if (this.current instanceof Follow за && за.стоитРядом(who)) {
         return true;
      }

      return false;
   }

   public boolean ведётВТоннеле(BoryaEntity who) {
      if (this.current instanceof Follow за && за.ведётВТоннеле(who)) {
         return true;
      }

      return false;
   }

   public boolean заТобой() {
      return this.current instanceof Follow;
   }

   public Task current() {
      return this.current;
   }

   public Task вытесняет() {
      return this.вытесняет;
   }

   public String откуда() {
      if (this.current == null) {
         return null;
      } else {
         String где = this.current.откуда();
         return где != null ? где : this.current.getClass().getSimpleName() + ".claims";
      }
   }

   public String now() {
      if (this.current == null) {
         return "\u2014";
      } else {
         String doing = this.current.doing();
         return doing.isEmpty() ? this.current.name() : this.current.name() + " \u00b7 " + doing;
      }
   }

   public void tick(BoryaEntity who) {
      if (this.broken > 0) {
         this.broken--;
      } else {
         try {
            this.step(who);
         } catch (RuntimeException var3) {
            this.fault(who, var3);
         }
      }
   }

   private void step(BoryaEntity who) {
      if (who.ordered()) {
         this.drop(who, "\u043f\u0440\u0438\u043a\u0430\u0437 \u0447\u0435\u043b\u043e\u0432\u0435\u043a\u0430", true);
      } else if (who.fleeing()) {
         this.drop(who, "\u0436\u0430\u0440 \u2014 \u043e\u0442\u0445\u043e\u0434\u0438\u0442", true);
      } else if (who.выбирается()) {
         this.drop(who, "\u0437\u0430\u0441\u0442\u0440\u044f\u043b \u2014 \u0432\u044b\u0431\u0438\u0440\u0430\u0435\u0442\u0441\u044f", true);
      } else {
         Task ended = null;
         if (this.current != null && this.current.done(who)) {
            ended = this.current;
            this.drop(who, "\u043a\u043e\u043d\u0447\u0438\u043b\u043e\u0441\u044c \u0441\u0430\u043c\u043e", false);
            who.освободился();
         }

         for (Task task : this.all) {
            if (this.current != null && task.rank() <= this.current.rank()) {
               break;
            }

            if (task != ended && task.claims(who)) {
               if (this.current != null && this.current.держит(who) && task.rank() < 60) {
                  break;
               }

               this.вытесняет = task;

               try {
                  this.drop(who, "\u0432\u0430\u0436\u043d\u0435\u0435 \u00ab" + task.name() + "\u00bb", true);
               } finally {
                  this.вытесняет = null;
               }

               this.current = task;
               McFriend.LOGGER.info("\u0411\u043e\u0440\u044f: \u0432\u0437\u044f\u043b\u0441\u044f \u0437\u0430 \u00ab{}\u00bb", task.name());
               task.begin(who);
               break;
            }
         }

         if (this.current != null) {
            this.current.tick(who);
         }
      }
   }

   public void прервать(BoryaEntity who, String why) {
      try {
         this.drop(who, why, true);
      } catch (RuntimeException var4) {
         this.fault(who, var4);
      }
   }

   private void drop(BoryaEntity who, String why, boolean прервали) {
      if (this.current != null) {
         Task was = this.current;
         this.current = null;
         McFriend.LOGGER.info("\u0411\u043e\u0440\u044f: \u0431\u0440\u043e\u0441\u0438\u043b \u00ab{}\u00bb \u2014 {}", was.name(), why);
         if (прервали && (!(was instanceof Foe) || !(this.вытесняет instanceof Fight))) {
            who.bubble().оборвать(was);
         }

         was.end(who);
      }
   }

   private void fault(BoryaEntity who, RuntimeException fault) {
      Task was = this.current;
      this.current = null;
      this.broken = 600;
      McFriend.LOGGER
         .error(
            "\u0411\u043e\u0440\u044f: \u0414\u0415\u041b\u041e \u0423\u041f\u0410\u041b\u041e{} \u2014 \u0434\u0435\u043b\u0430 \u0441\u0442\u043e\u044f\u0442 {} \u0441",
            new Object[]{was == null ? "" : " \u0432 \u00ab" + was.name() + "\u00bb", 30, fault}
         );
      if (was != null) {
         who.bubble().оборвать(was);

         try {
            was.end(who);
         } catch (RuntimeException var5) {
            McFriend.LOGGER
               .error(
                  "\u0411\u043e\u0440\u044f: \u0438 \u0443\u0431\u0440\u0430\u0442\u044c \u0437\u0430 \u0434\u0435\u043b\u043e\u043c \u043d\u0435 \u0432\u044b\u0448\u043b\u043e",
                  var5
               );
         }
      }
   }
}
