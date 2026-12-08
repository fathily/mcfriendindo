package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.Появление;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.wheel.Wheel;
import net.minecraft.class_124;
import net.minecraft.class_1301;
import net.minecraft.class_1657;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_3218;
import net.minecraft.class_3222;

public final class СамПросится {
   static final double РЯДОМ = 16.0;
   static final long ДЕНЬ_С = 1000L;
   static final long ДЕНЬ_ДО = 11000L;
   private static final boolean НА_СТЕНДЕ = System.getProperty("fabric-api.gametest") != null;
   static final int ТОЛЬКО_ПОЯВИЛСЯ = 40;
   private long деньЖребия = -1L;
   private boolean хочетВШахту;
   private boolean просится;
   private boolean ждётОтвета;
   private long ждётОтветаС = -1L;
   private long деньВШахте = -1L;
   static final double ДРАЛИСЬ_РЯДОМ = 32.0;
   private long ночьЖребия = -1L;
   private boolean хочетДраться;
   private boolean проситсяДраться;
   private long ночьПросьбы = -1L;
   private long ночьДраки = -1L;
   static final int ОПОВЕЩЕНИЙ = 6;
   private int оповещений;
   private String оповещение = "";

   public СамПросится() {
   }

   public int оповещений() {
      return this.оповещений;
   }

   public String оповещение() {
      return this.оповещение;
   }

   void оповестить(BoryaEntity who, class_1657 ты, String какое) {
      if (ты instanceof class_3222 игрок) {
         int n = 1 + who.method_59922().method_43048(6);
         if (("mcfriend.ask." + какое + "." + n).equals(this.оповещение)) {
            n = n % 6 + 1;
         }

         this.оповещение = "mcfriend.ask." + какое + "." + n;
         this.оповещений++;
         игрок.method_7353(
            class_2561.method_43469(this.оповещение, new Object[]{class_2561.method_43472("key.mcfriend.wheel")}).method_27692(class_124.field_1060), false
         );
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u043e\u043f\u043e\u0432\u0435\u0449\u0435\u043d\u0438\u0435 \u0442\u0435\u0431\u0435 \u0432 \u0447\u0430\u0442 \u2014 {}",
               this.оповещение
            );
      }
   }

   static long день(class_3218 мир) {
      return мир.method_8532() / 24000L;
   }

   void tick(BoryaEntity who, boolean вместеВШахте) {
      if (who.method_37908() instanceof class_3218 мир) {
         if (вместеВШахте) {
            this.деньВШахте = день(мир);
         }

         if (Sleep.ночь(мир)
            && who.tasks().current() instanceof Fight
            && this.ночьДраки != день(мир)
            && who.method_37908()
                  .method_8604(who.method_23317(), who.method_23318(), who.method_23321(), 32.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805())
               != null) {
            this.ночьДраки = день(мир);
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u043d\u043e\u0447\u044c\u044e \u0434\u0435\u0440\u0443\u0441\u044c, \u0430 \u0442\u044b \u0440\u044f\u0434\u043e\u043c \u2014 \u0434\u0440\u0430\u043b\u0438\u0441\u044c \u0432\u043c\u0435\u0441\u0442\u0435: \u044d\u0442\u043e\u0439 \u0438 \u0441\u043b\u0435\u0434\u0443\u044e\u0449\u0435\u0439 \u043d\u043e\u0447\u044c\u044e \u0442\u0440\u0435\u043d\u0438\u0440\u043e\u0432\u0430\u0442\u044c\u0441\u044f \u043d\u0435 \u043f\u0440\u043e\u0448\u0443\u0441\u044c"
               );
         }
      }
   }

   public boolean проситсяДраться() {
      return this.проситсяДраться;
   }

   boolean пораДраться(BoryaEntity who) {
      if (who.method_37908() instanceof class_3218 мир && who.field_6012 >= 40 && OpenSkills.бой() && !FightProgress.взят("\u043c3") && Sleep.ночь(мир)) {
         long ночь = день(мир);
         if (this.ночьЖребия != ночь) {
            this.ночьЖребия = ночь;
            this.хочетДраться = !НА_СТЕНДЕ && who.method_59922().method_43056();
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0436\u0440\u0435\u0431\u0438\u0439 \u043d\u043e\u0447\u0438 {} \u2014 \u0442\u0440\u0435\u043d\u0438\u0440\u043e\u0432\u0430\u0442\u044c\u0441\u044f \u0434\u0440\u0430\u0442\u044c\u0441\u044f {}",
                  ночь,
                  this.хочетДраться ? "\u043f\u043e\u043f\u0440\u043e\u0448\u0443\u0441\u044c" : "\u043d\u0435 \u043f\u0440\u043e\u0448\u0443\u0441\u044c"
               );
         }

         if (this.хочетДраться && (this.ночьДраки < 0L || this.ночьДраки < ночь - 1L)) {
            if (!who.method_6113()
               && !who.вОбмороке()
               && !who.погиб()
               && !who.ordered()
               && безДела(who)
               && !(who.meters().value("\u0441\u044b\u0442\u043e\u0441\u0442\u044c") < 5.0)
               && !Tiredness.устал(who)
               && !who.шахта().нельзяЗаТобой()
               && !who.шахта().заперта()
               && !Wheel.ждётОтвета(who)) {
               class_1657 ты = тыРядом(who);
               return ты != null && !Where.подЗемлёй(мир, who.method_24515()) && !Where.подЗемлёй(мир, ты.method_24515());
            }

            return false;
         }

         return false;
      }

      return false;
   }

   void началНочью() {
      this.проситсяДраться = true;
   }

   void попросилсяНочью(BoryaEntity who) {
      this.проситсяДраться = false;
      this.хочетДраться = false;
      if (who.method_37908() instanceof class_3218 мир) {
         this.ночьПросьбы = день(мир);
      }
   }

   void неПопросилсяНочью(BoryaEntity who, String почему) {
      this.проситсяДраться = false;
      this.хочетДраться = false;
      McFriend.LOGGER
         .info(
            "\u0411\u043e\u0440\u044f: \u0448\u0451\u043b \u043f\u0440\u043e\u0441\u0438\u0442\u044c\u0441\u044f \u0442\u0440\u0435\u043d\u0438\u0440\u043e\u0432\u0430\u0442\u044c\u0441\u044f \u2014 {}: \u044d\u0442\u043e\u0439 \u043d\u043e\u0447\u044c\u044e \u043d\u0435 \u043f\u0440\u043e\u0448\u0443\u0441\u044c",
            почему
         );
   }

   void проситьНочьюСнова() {
      this.проситсяДраться = false;
   }

   public boolean тренировочнаяНочь(BoryaEntity who) {
      return this.ночьПросьбы >= 0L && who.method_37908() instanceof class_3218 мир && this.ночьПросьбы == день(мир) && Sleep.ночь(мир);
   }

   public boolean хотелДраться(BoryaEntity who) {
      return this.тренировочнаяНочь(who) && this.ночьДраки != this.ночьПросьбы;
   }

   public void жребийНочи(BoryaEntity who, boolean выпал) {
      if (who.method_37908() instanceof class_3218 мир) {
         this.ночьЖребия = день(мир);
         this.хочетДраться = выпал;
         this.проситсяДраться = false;
         this.ночьПросьбы = -1L;
         this.ночьДраки = -1L;
      }
   }

   public void прошлойНочьюДрались(BoryaEntity who) {
      if (who.method_37908() instanceof class_3218 мир) {
         this.ночьДраки = день(мир) - 1L;
      }
   }

   public boolean дралисьЭтойНочью(BoryaEntity who) {
      return this.ночьДраки >= 0L && who.method_37908() instanceof class_3218 мир && this.ночьДраки == день(мир);
   }

   public boolean проситсяВШахту() {
      return this.просится;
   }

   public boolean ждётОтветаВШахту() {
      return this.просится && this.ждётОтвета;
   }

   private static class_1657 тыРядом(BoryaEntity who) {
      class_1657 ты = who.method_37908()
         .method_8604(who.method_23317(), who.method_23318(), who.method_23321(), 16.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805());
      return ты != null && !ты.method_6113() ? ты : null;
   }

   private static boolean безДела(BoryaEntity who) {
      Task сейчас = who.tasks().current();
      if (сейчас == null || сейчас instanceof NothingToDo) {
         return true;
      } else {
         if (сейчас instanceof Follow за && за.стоитРядом(who)) {
            return true;
         }

         return false;
      }
   }

   boolean пораВШахту(BoryaEntity who) {
      if (who.method_37908() instanceof class_3218 мир
         && who.field_6012 >= 40
         && OpenSkills.шахта()
         && !MineProgress.взят("\u0441\u0430\u043c")
         && !Появление.первыеДни(мир)) {
         long сегодня = день(мир);
         if (this.деньЖребия != сегодня) {
            this.деньЖребия = сегодня;
            this.хочетВШахту = !НА_СТЕНДЕ && who.method_59922().method_43056();
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0436\u0440\u0435\u0431\u0438\u0439 \u0434\u043d\u044f {} \u2014 \u0432 \u0448\u0430\u0445\u0442\u0443 \u0441\u0435\u0433\u043e\u0434\u043d\u044f {}",
                  сегодня,
                  this.хочетВШахту ? "\u043f\u043e\u043f\u0440\u043e\u0448\u0443\u0441\u044c" : "\u043d\u0435 \u043f\u0440\u043e\u0448\u0443\u0441\u044c"
               );
         }

         if (!this.хочетВШахту) {
            return false;
         }

         long час = мир.method_8532() % 24000L;
         if (час >= 1000L && час < 11000L && (this.деньВШахте < сегодня - 1L || this.деньВШахте < 0L)) {
            if (!who.method_6113()
               && !who.вОбмороке()
               && !who.погиб()
               && !who.ordered()
               && безДела(who)
               && !who.погода().снаружиДождь()
               && !(who.meters().value("\u0441\u044b\u0442\u043e\u0441\u0442\u044c") < 5.0)
               && !Tiredness.шагом(who)
               && !who.шахта().нельзяЗаТобой()
               && !who.шахта().заперта()
               && !Wheel.ждётОтвета(who)) {
               class_1657 ты = тыРядом(who);
               return ты != null && !Where.подЗемлёй(мир, who.method_24515()) && !Where.подЗемлёй(мир, ты.method_24515());
            }

            return false;
         }

         return false;
      }

      return false;
   }

   void начал() {
      this.просится = true;
      this.ждётОтвета = false;
      this.ждётОтветаС = -1L;
   }

   void попросился() {
      this.ждётОтвета = true;
      this.ждётОтветаС = -1L;
   }

   void проситьСнова() {
      this.просится = false;
      this.ждётОтвета = false;
      this.ждётОтветаС = -1L;
   }

   boolean ждётДолго(long сейчас) {
      if (!this.ждётОтвета) {
         return false;
      } else {
         if (this.ждётОтветаС < 0L) {
            this.ждётОтветаС = сейчас;
         }

         return сейчас - this.ждётОтветаС >= 400L;
      }
   }

   private void кончил() {
      this.просится = false;
      this.ждётОтвета = false;
      this.ждётОтветаС = -1L;
      this.хочетВШахту = false;
   }

   void ответ(BoryaEntity who, boolean пошли) {
      if (this.ждётОтветаВШахту()) {
         this.кончил();
         if (пошли) {
            who.flip("\u0445\u043e\u0434\u0438\u0442\u044c \u0437\u0430 \u043c\u043d\u043e\u0439", true);
            Remark.сказать(who, Lines.ШАХТА_ДНЁМ_ПОШЛИ, null);
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u043a\u043e\u043b\u0435\u0441\u043e \u2014 \u00ab\u041f\u043e\u0448\u043b\u0438\u00bb: \u00ab\u0418\u0434\u0438 \u0437\u0430 \u043c\u043d\u043e\u0439\u00bb \u0432\u043a\u043b\u044e\u0447\u0435\u043d\u0430, \u0438\u0434\u0451\u043c \u0432 \u0448\u0430\u0445\u0442\u0443"
               );
         } else {
            Remark.сказать(who, Lines.ШАХТА_ДНЁМ_НЕТ, null);
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u043a\u043e\u043b\u0435\u0441\u043e \u2014 \u00ab\u041d\u0435\u0442\u00bb: \u0432 \u0448\u0430\u0445\u0442\u0443 \u0441\u0435\u0433\u043e\u0434\u043d\u044f \u0431\u043e\u043b\u044c\u0448\u0435 \u043d\u0435 \u043f\u0440\u043e\u0448\u0443\u0441\u044c"
               );
         }
      }
   }

   void промолчал(BoryaEntity who) {
      if (this.просится) {
         boolean сказал = Remark.сказать(who, Lines.ШАХТА_ДНЁМ_НЕТ, null);
         this.кончил();
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u043f\u0440\u043e\u0441\u0438\u043b\u0441\u044f \u0432 \u0448\u0430\u0445\u0442\u0443 \u2014 \u043d\u0435 \u043e\u0442\u0432\u0435\u0442\u0438\u043b \u0437\u0430 {} \u0441\u0435\u043a\u0443\u043d\u0434: \u043a\u0430\u043a \u00ab\u041d\u0435\u0442\u00bb, {}; \u0441\u0435\u0433\u043e\u0434\u043d\u044f \u0431\u043e\u043b\u044c\u0448\u0435 \u043d\u0435 \u043f\u0440\u043e\u0448\u0443\u0441\u044c",
               20L,
               сказал
                  ? "\u0444\u0440\u0430\u0437\u0430, \u043a\u0430\u043a \u043d\u0430 \u00ab\u041d\u0435\u0442\u00bb"
                  : "\u0444\u0440\u0430\u0437\u0443 \u0441\u043a\u0430\u0437\u0430\u0442\u044c \u043d\u0435 \u0432\u044b\u0448\u043b\u043e"
            );
      }
   }

   void неОтветил(BoryaEntity who, String почему) {
      if (this.просится) {
         this.кончил();
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u043f\u0440\u043e\u0441\u0438\u043b\u0441\u044f \u0432 \u0448\u0430\u0445\u0442\u0443 \u2014 {}: \u043a\u0430\u043a \u00ab\u041d\u0435\u0442\u00bb, \u043c\u043e\u043b\u0447\u0430; \u0441\u0435\u0433\u043e\u0434\u043d\u044f \u0431\u043e\u043b\u044c\u0448\u0435 \u043d\u0435 \u043f\u0440\u043e\u0448\u0443\u0441\u044c",
               почему
            );
      }
   }

   public void жребий(BoryaEntity who, boolean выпал) {
      if (who.method_37908() instanceof class_3218 мир) {
         this.деньЖребия = день(мир);
         this.хочетВШахту = выпал;
         this.просится = false;
         this.ждётОтвета = false;
         this.ждётОтветаС = -1L;
         this.деньВШахте = -1L;
      }
   }

   public void вчераВШахте(BoryaEntity who) {
      if (who.method_37908() instanceof class_3218 мир) {
         this.деньВШахте = день(мир) - 1L;
      }
   }

   public boolean хочетВШахту() {
      return this.хочетВШахту;
   }

   void save(class_2487 tag) {
      tag.method_10544("\u0421\u0430\u043c\u0414\u0435\u043d\u044c\u0416\u0440\u0435\u0431\u0438\u044f", this.деньЖребия);
      tag.method_10556("\u0421\u0430\u043c\u0425\u043e\u0447\u0435\u0442\u0412\u0428\u0430\u0445\u0442\u0443", this.хочетВШахту);
      tag.method_10544("\u0421\u0430\u043c\u0414\u0435\u043d\u044c\u0412\u0428\u0430\u0445\u0442\u0435", this.деньВШахте);
      tag.method_10544("\u0421\u0430\u043c\u041d\u043e\u0447\u044c\u0416\u0440\u0435\u0431\u0438\u044f", this.ночьЖребия);
      tag.method_10556("\u0421\u0430\u043c\u0425\u043e\u0447\u0435\u0442\u0414\u0440\u0430\u0442\u044c\u0441\u044f", this.хочетДраться);
      tag.method_10544("\u0421\u0430\u043c\u041d\u043e\u0447\u044c\u041f\u0440\u043e\u0441\u044c\u0431\u044b", this.ночьПросьбы);
      tag.method_10544("\u0421\u0430\u043c\u041d\u043e\u0447\u044c\u0414\u0440\u0430\u043a\u0438", this.ночьДраки);
   }

   void load(class_2487 tag) {
      this.деньЖребия = tag.method_10545("\u0421\u0430\u043c\u0414\u0435\u043d\u044c\u0416\u0440\u0435\u0431\u0438\u044f")
         ? tag.method_10537("\u0421\u0430\u043c\u0414\u0435\u043d\u044c\u0416\u0440\u0435\u0431\u0438\u044f")
         : -1L;
      this.хочетВШахту = tag.method_10577("\u0421\u0430\u043c\u0425\u043e\u0447\u0435\u0442\u0412\u0428\u0430\u0445\u0442\u0443");
      this.деньВШахте = tag.method_10545("\u0421\u0430\u043c\u0414\u0435\u043d\u044c\u0412\u0428\u0430\u0445\u0442\u0435")
         ? tag.method_10537("\u0421\u0430\u043c\u0414\u0435\u043d\u044c\u0412\u0428\u0430\u0445\u0442\u0435")
         : -1L;
      this.ночьЖребия = tag.method_10545("\u0421\u0430\u043c\u041d\u043e\u0447\u044c\u0416\u0440\u0435\u0431\u0438\u044f")
         ? tag.method_10537("\u0421\u0430\u043c\u041d\u043e\u0447\u044c\u0416\u0440\u0435\u0431\u0438\u044f")
         : -1L;
      this.хочетДраться = tag.method_10577("\u0421\u0430\u043c\u0425\u043e\u0447\u0435\u0442\u0414\u0440\u0430\u0442\u044c\u0441\u044f");
      this.ночьПросьбы = tag.method_10545("\u0421\u0430\u043c\u041d\u043e\u0447\u044c\u041f\u0440\u043e\u0441\u044c\u0431\u044b")
         ? tag.method_10537("\u0421\u0430\u043c\u041d\u043e\u0447\u044c\u041f\u0440\u043e\u0441\u044c\u0431\u044b")
         : -1L;
      this.ночьДраки = tag.method_10545("\u0421\u0430\u043c\u041d\u043e\u0447\u044c\u0414\u0440\u0430\u043a\u0438")
         ? tag.method_10537("\u0421\u0430\u043c\u041d\u043e\u0447\u044c\u0414\u0440\u0430\u043a\u0438")
         : -1L;
      this.проситсяДраться = false;
      this.просится = false;
      this.ждётОтвета = false;
      this.ждётОтветаС = -1L;
   }
}
