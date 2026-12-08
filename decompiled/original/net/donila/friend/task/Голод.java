package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.food.Food;
import net.donila.friend.meter.Meter;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.class_124;
import net.minecraft.class_1657;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_3218;
import net.minecraft.class_3222;

public final class Голод {
   static final long ПРОСИТ_НЕ_ЧАЩЕ = 6000L;
   static final long ЖДАЛ_ДОЛЬШЕ = 2400L;
   public static final String ЖДАЛ_БЫСТРО = "\u0433\u043e\u043b\u043e\u0434_\u0436\u0434\u0430\u043b_\u0431\u044b\u0441\u0442\u0440\u043e";
   static final long ЖДАЛ_БЫСТРО_ТИКОВ = 400L;
   public static final String ПРОСИТ_БЫСТРО = "\u0433\u043e\u043b\u043e\u0434_\u043f\u0440\u043e\u0441\u0438\u0442_\u0431\u044b\u0441\u0442\u0440\u043e";
   static final long ПРОСИТ_БЫСТРО_ТИКОВ = 500L;
   private long безТебяС = -1L;
   private boolean ждалТебя;
   public static final double СОВСЕМ = 2.0;
   static final int ТЕРЯЕТ_КАЖДЫЕ = 80;
   public static final String БЕЗ_ОБХОДА = "\u0433\u043e\u043b\u043e\u0434_\u0431\u0435\u0437_\u043e\u0431\u0445\u043e\u0434\u0430";
   public static final String БЕЗ_ЖРЕБИЯ = "\u0433\u043e\u043b\u043e\u0434_\u0431\u0435\u0437_\u0436\u0440\u0435\u0431\u0438\u044f";
   private long просилВ = -1L;
   private boolean сообщил;
   private boolean голоден;
   private boolean сразуПросит;
   private boolean ушёлСКнопки;
   private boolean поелСКнопки;
   private long обошёлВ = -1L;
   static final long ОБХОД_НЕ_ЧАЩЕ = 6000L;
   static final double ПОЕЛ_РЯДОМ = 8.0;
   private boolean некуда;
   private UUID ждётОт;
   private boolean ответилНет;
   private UUID кусочекОт;
   private long кусочекВ = -4611686018427387904L;
   private BoryaEntity.Подобрал кусочекДали;
   static final long КУСОЧЕК_ЖДЁТ = 600L;
   static final long КУСОЧЕК_НЕ_ЧАЩЕ = 1200L;
   private long виделДо = -9223372036854775808L;
   static final double ПОЛОСКА = 10.0;

   public Голод() {
   }

   public void tick(BoryaEntity who) {
      if (who.method_37908() instanceof class_3218 мир) {
         BoryaEntity.Подобрал подобрал = who.подобрал();
         if (подобрал != null && подобрал.когда() > this.виделДо) {
            List<BoryaEntity.Подобрал> новое = new ArrayList<>();

            for (BoryaEntity.Подобрал п : who.подобрано()) {
               if (п.когда() > this.виделДо) {
                  новое.add(п);
               }
            }

            this.виделДо = подобрал.когда();
            this.дали(who, новое, мир.method_8510());
         }

         double сыт = who.meters().value("\u0441\u044b\u0442\u043e\u0441\u0442\u044c");
         Meter сытость = who.meters().get("\u0441\u044b\u0442\u043e\u0441\u0442\u044c");
         if (сытость != null) {
            сытость.speed(who.method_6113() ? 0.5 : 1.0);
         }

         if (сыт < 5.0) {
            if (!this.голоден) {
               this.голоден = true;
               this.сразуПросит = !who.method_5752().contains("\u0433\u043e\u043b\u043e\u0434_\u0431\u0435\u0437_\u0436\u0440\u0435\u0431\u0438\u044f")
                  && who.method_59922().method_43048(10) == 0;
               this.поелСКнопки = false;
            }

            if (who.field_6012 % 20 == 0) {
               this.безТебя(who, мир);
            }
         } else {
            this.голоден = false;
            this.сразуПросит = false;
            this.обошёлВ = -1L;
            this.некуда = false;
            this.безТебяС = -1L;
            this.ждалТебя = false;
         }

         if (сыт >= 2.0) {
            this.сообщил = false;
         } else if (!this.сообщил && this.некуда && !who.погиб() && Поесть.выбрать(who, сыт).method_7960() && !(who.tasks().current() instanceof Поесть)) {
            this.сообщил = true;
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0433\u043e\u043b\u043e\u0434\u0435\u043d, \u0441\u044b\u0442\u043e\u0441\u0442\u044c {}, \u0435\u0434\u044b \u043d\u0435 \u0434\u043e\u0441\u0442\u0430\u0442\u044c \u2014 \u0432 \u0447\u0430\u0442",
                  String.format(Locale.ROOT, "%.1f", сыт)
               );

            for (class_3222 ты : мир.method_8503().method_3760().method_14571()) {
               ты.method_7353(class_2561.method_43471("mcfriend.hungry").method_27692(class_124.field_1061), false);
            }
         }

         if (сыт <= 0.0 && who.method_5805() && !who.погиб() && !who.method_6113() && who.method_6032() > 1.0F && who.field_6012 % 80 == 0) {
            who.method_5643(who.method_48923().method_48825(), Math.min(1.0F, who.method_6032() - 1.0F));
         }

         if (this.поелСКнопки && !(who.tasks().current() instanceof Поесть)) {
            if (!who.switched("\u0445\u043e\u0434\u0438\u0442\u044c \u0437\u0430 \u043c\u043d\u043e\u0439")) {
               this.поелСКнопки = false;
            } else {
               class_1657 ты = мир.method_8604(who.method_23317(), who.method_23318(), who.method_23321(), 8.0, кто -> !кто.method_7325() && кто.method_5805());
               if (ты != null && who.method_6057(ты)) {
                  this.поелСКнопки = false;
                  Remark.сказать(who, Lines.ЕДА_ПОЕЛ, null);
               }
            }
         }
      }
   }

   private void дали(BoryaEntity who, List<BoryaEntity.Подобрал> новое, long сейчас) {
      class_1657 от = null;
      List<BoryaEntity.Подобрал> еда = new ArrayList<>();

      for (BoryaEntity.Подобрал п : новое) {
         if (п.от() != null && !п.от().method_7325() && Поесть.можноИзРук(п.что()) && (от == null || п.от() == от)) {
            if (who.рыба().дело(п)) {
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: {} \u2014 \u0440\u044b\u0431\u0430 \u0432 \u043c\u0438\u043d\u0443\u0442\u0443 \u043f\u043e\u0441\u043b\u0435 \u00ab\u0441\u043a\u043e\u043b\u044c\u043a\u043e \u0434\u0430\u0448\u044c \u0440\u044b\u0431\u044b\u00bb, \u043f\u0440\u043e \u0435\u0434\u0443 \u043c\u043e\u043b\u0447\u0443",
                     п.что().method_7964().getString()
                  );
            } else {
               от = п.от();
               еда.add(п);
            }
         }
      }

      if (!еда.isEmpty() && this.ждётОт == null) {
         if (who.tasks().current() instanceof Поесть поесть && поесть.просит()) {
            return;
         }

         BoryaEntity.Подобрал первая = еда.get(0);
         if (this.кусочекОт != null && this.кусочекОт.equals(от.method_5667()) && первая.когда() - this.кусочекВ <= 600L) {
            this.кусочекОт = null;
            this.кусочекДали = первая;
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0442\u044b \u0434\u0430\u043b {} \u043d\u0430 \u00ab\u0434\u0430\u0448\u044c \u043e\u0442\u043a\u0443\u0441\u0438\u0442\u044c?\u00bb \u2014 \u0441\u044a\u0435\u043c \u0441\u0440\u0430\u0437\u0443 \u0438 \u0441\u043f\u0430\u0441\u0438\u0431\u043e",
                  первая.что().method_7964().getString()
               );
         } else {
            StringBuilder что = new StringBuilder();
            double прибыло = 0.0;

            for (BoryaEntity.Подобрал пx : еда) {
               что.append(что.isEmpty() ? "" : ", ").append(пx.что().method_7947()).append(' ').append(пx.что().method_7964().getString());
               if (Поесть.можноСамому(пx.что())) {
                  прибыло += Food.restores(пx.что()) * (double)пx.что().method_7947();
               }
            }

            if (!who.злится() && !who.method_6113() && !who.вОбмороке() && !Foe.рядомОпасно(who)) {
               double было = Поесть.запас(who) - прибыло;
               if (было < 10.0) {
                  who.ответить(Lines.ЕДА_БЕЗ_ПРОСЬБЫ, от);
               } else if (было >= 30.0) {
                  who.ответить(Lines.ЕДА_БЕЗ_ПРОСЬБЫ_МНОГО, от);
               }

               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0442\u044b \u0434\u0430\u043b {} \u0431\u0435\u0437 \u043f\u0440\u043e\u0441\u044c\u0431\u044b, \u0435\u0434\u044b \u0443 \u043c\u0435\u043d\u044f \u0431\u044b\u043b\u043e \u043d\u0430 {} \u2014 {}",
                     new Object[]{
                        что,
                        String.format(Locale.ROOT, "%.1f", было),
                        было < 10.0
                           ? "\u0441\u043f\u0430\u0441\u0438\u0431\u043e"
                           : (было >= 30.0 ? "\u0438 \u0442\u0430\u043a \u043c\u043d\u043e\u0433\u043e" : "\u043c\u043e\u043b\u0447\u0430")
                     }
                  );
            } else {
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0442\u044b \u0434\u0430\u043b {} \u0431\u0435\u0437 \u043f\u0440\u043e\u0441\u044c\u0431\u044b \u2014 \u043d\u0435 \u0434\u043e \u0442\u043e\u0433\u043e, \u043c\u043e\u043b\u0447\u0430",
                     что
                  );
            }
         }
      }
   }

   boolean кусочекЖдёт(long сейчас) {
      return this.кусочекОт != null && сейчас - this.кусочекВ <= 600L;
   }

   boolean можноКусочек(long сейчас) {
      return сейчас - this.кусочекВ >= 1200L;
   }

   void кусочек(UUID кому, long сейчас) {
      this.кусочекОт = кому;
      this.кусочекВ = сейчас;
   }

   BoryaEntity.Подобрал кусочекДали() {
      return this.кусочекДали;
   }

   BoryaEntity.Подобрал взятьКусочек() {
      BoryaEntity.Подобрал п = this.кусочекДали;
      this.кусочекДали = null;
      return п;
   }

   boolean можноПросить(BoryaEntity who, long сейчас) {
      return this.просилВ < 0L
         || сейчас - this.просилВ
            >= (
               who.method_5752().contains("\u0433\u043e\u043b\u043e\u0434_\u043f\u0440\u043e\u0441\u0438\u0442_\u0431\u044b\u0441\u0442\u0440\u043e")
                  ? 500L
                  : 6000L
            );
   }

   private void безТебя(BoryaEntity who, class_3218 мир) {
      long сейчас = мир.method_8510();
      if (Поесть.рядом(who, мир) == null) {
         if (this.безТебяС < 0L) {
            this.безТебяС = сейчас;
         }
      } else {
         if (this.ждалБы(who, сейчас)) {
            this.ждалТебя = true;
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0433\u043e\u043b\u043e\u0434\u0435\u043d, \u0442\u0435\u0431\u044f \u043d\u0435 \u0431\u044b\u043b\u043e {} \u0441, \u0442\u044b \u0432\u0435\u0440\u043d\u0443\u043b\u0441\u044f \u2014 \u043f\u043e\u043f\u0440\u043e\u0448\u0443 \u00ab\u043d\u0430\u043a\u043e\u043d\u0435\u0446-\u0442\u043e!\u00bb",
                  (сейчас - this.безТебяС) / 20L
               );
            безВышел(who);
         }

         this.безТебяС = -1L;
      }
   }

   private static void безВышел(BoryaEntity who) {
      if (Lines.ШАХТА_ВЫШЕЛ.equals(who.скажуКогдаПодойдёшь())) {
         who.скажуКогдаПодойдёшь(null, null, 0L);
      }
   }

   boolean ждалБы(BoryaEntity who, long сейчас) {
      return this.голоден
         && this.безТебяС >= 0L
         && сейчас - this.безТебяС
            >= (who.method_5752().contains("\u0433\u043e\u043b\u043e\u0434_\u0436\u0434\u0430\u043b_\u0431\u044b\u0441\u0442\u0440\u043e") ? 400L : 2400L);
   }

   boolean ждалТебя() {
      return this.ждалТебя;
   }

   void дождался(BoryaEntity who) {
      this.ждалТебя = false;
      this.безТебяС = -1L;
      безВышел(who);
   }

   void непросил() {
      this.просилВ = -1L;
   }

   void попросил(long сейчас) {
      this.просилВ = сейчас;
   }

   boolean сразуПросит() {
      return this.сразуПросит;
   }

   void некуда(boolean некуда) {
      this.некуда = некуда;
   }

   public boolean ждётОтвета() {
      return this.ждётОт != null;
   }

   public void ответНет(class_1657 ты) {
      if (this.ждётОт != null && this.ждётОт.equals(ты.method_5667())) {
         this.ответилНет = true;
      }
   }

   void ждать(UUID кого) {
      this.ждётОт = кого;
      this.ответилНет = false;
   }

   void неЖдать() {
      this.ждётОт = null;
      this.ответилНет = false;
   }

   boolean ответилНет() {
      return this.ответилНет;
   }

   boolean ушёлСКнопки() {
      return this.ушёлСКнопки;
   }

   void ушёлСКнопки(boolean ушёл) {
      this.ушёлСКнопки = ушёл;
   }

   void поелСКнопки(boolean поел) {
      this.поелСКнопки = поел;
   }

   boolean обошёлНедавно(long сейчас) {
      return this.обошёлВ >= 0L && сейчас - this.обошёлВ < 6000L;
   }

   void обошёл(long сейчас) {
      this.обошёлВ = сейчас;
   }

   public void save(class_2487 tag) {
      tag.method_10544("\u0413\u043e\u043b\u043e\u0434\u041f\u0440\u043e\u0441\u0438\u043b\u0412", this.просилВ);
      tag.method_10556("\u0413\u043e\u043b\u043e\u0434\u0421\u043e\u043e\u0431\u0449\u0438\u043b", this.сообщил);
      tag.method_10544("\u0413\u043e\u043b\u043e\u0434\u0411\u0435\u0437\u0422\u0435\u0431\u044f\u0421", this.безТебяС);
      tag.method_10556("\u0413\u043e\u043b\u043e\u0434\u0416\u0434\u0430\u043b\u0422\u0435\u0431\u044f", this.ждалТебя);
   }

   public void load(class_2487 tag, long сейчас) {
      this.просилВ = tag.method_10545("\u0413\u043e\u043b\u043e\u0434\u041f\u0440\u043e\u0441\u0438\u043b\u0412")
         ? Math.min(tag.method_10537("\u0413\u043e\u043b\u043e\u0434\u041f\u0440\u043e\u0441\u0438\u043b\u0412"), сейчас)
         : -1L;
      this.сообщил = tag.method_10577("\u0413\u043e\u043b\u043e\u0434\u0421\u043e\u043e\u0431\u0449\u0438\u043b");
      this.безТебяС = tag.method_10545("\u0413\u043e\u043b\u043e\u0434\u0411\u0435\u0437\u0422\u0435\u0431\u044f\u0421")
            && tag.method_10537("\u0413\u043e\u043b\u043e\u0434\u0411\u0435\u0437\u0422\u0435\u0431\u044f\u0421") >= 0L
         ? Math.min(tag.method_10537("\u0413\u043e\u043b\u043e\u0434\u0411\u0435\u0437\u0422\u0435\u0431\u044f\u0421"), сейчас)
         : -1L;
      this.ждалТебя = tag.method_10577("\u0413\u043e\u043b\u043e\u0434\u0416\u0434\u0430\u043b\u0422\u0435\u0431\u044f");
   }
}
