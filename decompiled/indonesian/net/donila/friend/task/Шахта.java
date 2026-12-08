package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.class_1301;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_3218;

public final class Шахта {
   private static final int КАЖДЫЕ = 10;
   private static final int СПУСТИЛСЯ_ЧЕРЕЗ = 2;
   private static final int ВЫШЕЛ_ЧЕРЕЗ = 6;
   private static final long ПОДОЖДАТЬ = 600L;
   public static final int ГЛУБЖЕ = 15;
   public static final int ГЛУБЖЕ_ПРОСИТСЯ = 10;
   public static final int ГЛУБОКО = 20;
   private static final int ЗЕМЛЯ_НЕ_НИЖЕ = 3;
   private static final int ЗЕМЛЯ_НЕ_ВЫШЕ = 2;
   private static final double ОПОВЕСТИТЬ_БЛИЖЕ = 64.0;
   private static final double СКАЗАТЬ_БЛИЖЕ = 32.0;
   private static final long ОПОВЕЩАТЬ_НЕ_ЧАЩЕ = 1200L;
   private static final long ДОЛГО = 600L;
   private static final long ВСТРЕТИТЬ_ПОМНИТ = 24000L;
   private boolean внизу;
   private boolean онПодЗемлёй;
   private boolean онГлубоко;
   private int подряд;
   private class_2338 вход;
   private long спустилсяВ;
   private long ждатьДо = -1L;
   private boolean рядомПриСпуске;
   private boolean занятПриСпуске;
   private long прыгнутьДо = -1L;
   private long оповестилВ = -4611686018427387904L;
   private long встретитьДо = -1L;
   private boolean вместе;
   private boolean просится;
   private boolean ждётОтвета;
   private long непроситьДо = -1L;
   public static final long НЕ_ПРОСИТЬ = 6000L;
   private final СамПросится сам = new СамПросится();
   private long ждётОтветаС = -1L;
   static final long НЕ_ОТВЕТИЛ_ЗА = 400L;

   public Шахта() {
   }

   public СамПросится сам() {
      return this.сам;
   }

   public boolean заперта() {
      return this.вместе;
   }

   public boolean нельзяЗаТобой() {
      return this.внизу;
   }

   public boolean просится() {
      return this.просится && this.внизу && OpenSkills.шахта();
   }

   public boolean ждётОтвета() {
      return this.просится() && this.ждётОтвета || this.сам.ждётОтветаВШахту();
   }

   public void попросился() {
      this.ждётОтвета = true;
      this.ждётОтветаС = -1L;
   }

   public boolean ждётДолго(long сейчас) {
      if (!this.ждётОтвета) {
         return false;
      } else {
         if (this.ждётОтветаС < 0L) {
            this.ждётОтветаС = сейчас;
         }

         return сейчас - this.ждётОтветаС >= 400L;
      }
   }

   public void проситьСнова() {
      this.ждётОтвета = false;
   }

   public boolean непросит(BoryaEntity who) {
      return who.method_37908().method_8510() < this.непроситьДо;
   }

   public void недавноОтказал(BoryaEntity who) {
      this.непроситьДо = who.method_37908().method_8510() + 6000L;
   }

   public void ответ(BoryaEntity who, boolean пошли) {
      if (this.сам.ждётОтветаВШахту()) {
         this.сам.ответ(who, пошли);
      } else if (this.ждётОтвета()) {
         long сейчас = who.method_37908().method_8510();
         this.просится = false;
         this.ждётОтвета = false;
         if (пошли) {
            this.позвал(who);
            who.flip("\u0445\u043e\u0434\u0438\u0442\u044c \u0437\u0430 \u043c\u043d\u043e\u0439", true);
            Remark.сказать(who, Lines.ШАХТА_ПОШЛИ, null);
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u043a\u043e\u043b\u0435\u0441\u043e \u2014 \u00ab\u041f\u043e\u0448\u043b\u0438\u00bb: \u0438\u0434\u0443 \u0441 \u0442\u043e\u0431\u043e\u0439 \u0432 \u0448\u0430\u0445\u0442\u0443, \u043a\u043d\u043e\u043f\u043a\u0430 \u0437\u0430\u043f\u0435\u0440\u0442\u0430, \u043f\u043e\u043a\u0430 \u043e\u0431\u0430 \u043d\u0435 \u0432\u044b\u0439\u0434\u0435\u043c"
               );
         } else {
            this.непроситьДо = сейчас + 6000L;
            this.ждатьДо = сейчас + 600L;
            Remark.сказать(who, Lines.ШАХТА_НЕ_ВЗЯЛ, null);
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u043a\u043e\u043b\u0435\u0441\u043e \u2014 \u00ab\u041d\u0435\u0442\u00bb: \u043f\u043e\u0434\u043d\u0438\u043c\u0430\u044e\u0441\u044c, \u0436\u0434\u0443 \u0443 \u0432\u0445\u043e\u0434\u0430; 5 \u043c\u0438\u043d\u0443\u0442 \u043d\u0435 \u043f\u0440\u043e\u0448\u0443\u0441\u044c"
               );
         }
      }
   }

   public void промолчал(BoryaEntity who) {
      if (this.просится) {
         boolean сказал = Remark.сказать(who, Lines.ШАХТА_НЕ_ВЗЯЛ, null);
         this.отказ(
            who,
            "\u043d\u0435 \u043e\u0442\u0432\u0435\u0442\u0438\u043b \u0437\u0430 20 \u0441\u0435\u043a\u0443\u043d\u0434",
            сказал
               ? "\u0444\u0440\u0430\u0437\u0430, \u043a\u0430\u043a \u043d\u0430 \u00ab\u041d\u0435\u0442\u00bb"
               : "\u0444\u0440\u0430\u0437\u0443 \u0441\u043a\u0430\u0437\u0430\u0442\u044c \u043d\u0435 \u0432\u044b\u0448\u043b\u043e"
         );
      }
   }

   public void неОтветил(BoryaEntity who, String почему) {
      this.отказ(who, почему, "\u043c\u043e\u043b\u0447\u0430");
   }

   private void отказ(BoryaEntity who, String почему, String как) {
      if (this.просится) {
         long сейчас = who.method_37908().method_8510();
         this.просится = false;
         this.ждётОтвета = false;
         this.непроситьДо = сейчас + 6000L;
         this.ждатьДо = сейчас + 600L;
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u043f\u0440\u043e\u0441\u0438\u043b\u0441\u044f \u2014 {}: \u043a\u0430\u043a \u00ab\u041d\u0435\u0442\u00bb, {}; \u043f\u043e\u0434\u043d\u0438\u043c\u0430\u044e\u0441\u044c, \u0436\u0434\u0443 \u0443 \u0432\u0445\u043e\u0434\u0430; 5 \u043c\u0438\u043d\u0443\u0442 \u043d\u0435 \u043f\u0440\u043e\u0448\u0443\u0441\u044c",
               почему,
               как
            );
      }
   }

   public void позвал(BoryaEntity who) {
      if (this.внизу && OpenSkills.шахта()) {
         this.внизу = false;
         this.вместе = true;
         this.просится = false;
         this.ждётОтвета = false;
         this.подряд = 0;
         this.ждатьДо = -1L;
         this.встретитьДо = -1L;
         this.прыгнутьДо = -1L;
         if (Lines.ШАХТА_ВЫШЕЛ.equals(who.скажуКогдаПодойдёшь())) {
            who.скажуКогдаПодойдёшь(null, null, 0L);
         }

         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0442\u044b \u043f\u043e\u0437\u0432\u0430\u043b \u00ab\u0418\u0434\u0438 \u0437\u0430 \u043c\u043d\u043e\u0439\u00bb, \u0430 \u0442\u044b \u0443\u0436\u0435 \u043f\u043e\u0434 \u0437\u0435\u043c\u043b\u0451\u0439 \u2014 \u0438\u0434\u0443 \u043a \u0442\u0435\u0431\u0435, \u043a\u043d\u043e\u043f\u043a\u0430 \u0437\u0430\u043f\u0435\u0440\u0442\u0430, \u043f\u043e\u043a\u0430 \u043e\u0431\u0430 \u043d\u0435 \u0432\u044b\u0439\u0434\u0435\u043c"
            );
      }
   }

   public boolean тыНедоступен() {
      return this.нельзяЗаТобой() && !this.онГлубоко;
   }

   public boolean можноТуда(BoryaEntity who, class_2338 куда) {
      if (Теснота.подЗемлёй(who.method_37908(), who.method_24515()) && Теснота.подСталактитом(who.method_37908(), куда)) {
         return false;
      } else if (this.онГлубоко || !(who.method_37908() instanceof class_3218 мир) || !Where.вШахте(мир, куда)) {
         return true;
      } else {
         return !this.вместе && !this.просится ? this.онПодЗемлёй && !this.ниже(куда) : true;
      }
   }

   public boolean глубоко(BoryaEntity who) {
      if (who.method_37908() instanceof class_3218 мир) {
         class_2338 var4 = who.method_24515();
         if (!Where.вШахте(мир, var4)) {
            return false;
         } else {
            return this.вход != null ? this.ниже(var4, 20) : Where.нижеРельефа(мир, var4) >= 20;
         }
      } else {
         return false;
      }
   }

   private boolean ниже(class_2338 где) {
      return this.ниже(где, 15);
   }

   private boolean ниже(class_2338 где, int порог) {
      return this.вход != null && this.вход.method_10264() - где.method_10264() >= порог;
   }

   private static boolean наЗемле(class_3218 мир, class_1657 ты, class_2338 ноги) {
      int ниже = Where.нижеРельефа(мир, ноги);
      return ты.method_24828() && ниже <= 3 && ниже >= -2 && !Where.подКрышей(мир, ноги);
   }

   public class_2338 вход() {
      return this.вход;
   }

   public boolean можноПрыгнуть(BoryaEntity who) {
      return this.прыгнутьДо >= 0L && !this.внизу && who.method_37908().method_8510() <= this.прыгнутьДо;
   }

   public boolean онГлубоко() {
      return this.онГлубоко;
   }

   public boolean пораДомой(BoryaEntity who) {
      return this.нельзяЗаТобой() && who.method_37908().method_8510() >= this.ждатьДо;
   }

   public boolean ждётУВхода(BoryaEntity who) {
      return this.нельзяЗаТобой() && this.вход != null && !who.уДома() && (who.дом().дом() == null || !this.пораДомой(who));
   }

   public boolean встретить(BoryaEntity who) {
      return this.встретитьДо >= 0L && !this.внизу && who.method_37908().method_8510() <= this.встретитьДо;
   }

   public void tick(BoryaEntity who) {
      if (who.field_6012 % 10 == 0 && who.method_37908() instanceof class_3218 мир) {
         this.сам.tick(who, this.вместе);
         if (!OpenSkills.шахта() && (this.вместе || this.просится)) {
            this.вместе = false;
            this.просится = false;
            this.ждётОтвета = false;
         }

         class_1657 ты = мир.method_8604(
            who.method_23317(), who.method_23318(), who.method_23321(), -1.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805()
         );
         if (ты != null) {
            class_2338 ноги = ты.method_24515();
            boolean подЗемлёй = Where.вШахте(мир, ноги) && !вДоме(who, ноги);
            class_2338 я = who.method_24515();
            this.онПодЗемлёй = Where.вШахте(мир, я);
            this.онГлубоко = this.онПодЗемлёй && this.ниже(я);
            if (!подЗемлёй && наЗемле(мир, ты, ноги)) {
               this.вход = ноги;
            }

            if (this.вместе) {
               boolean оба = !подЗемлёй && (!this.онПодЗемлёй || вДоме(who, я));
               if (!оба) {
                  this.подряд = 0;
               } else if (++this.подряд >= 6) {
                  this.подряд = 0;
                  this.вместе = false;
                  who.заМнойОтсюда(ты.method_24515(), мир.method_8510());
                  McFriend.LOGGER
                     .info(
                        "\u0411\u043e\u0440\u044f: \u043c\u044b \u043e\u0431\u0430 \u0432\u044b\u0448\u043b\u0438 \u0438\u0437-\u043f\u043e\u0434 \u0437\u0435\u043c\u043b\u0438 \u2014 \u00ab\u0418\u0434\u0438 \u0437\u0430 \u043c\u043d\u043e\u0439\u00bb \u0441\u043d\u043e\u0432\u0430 \u043c\u043e\u0436\u043d\u043e \u0432\u044b\u043a\u043b\u044e\u0447\u0438\u0442\u044c"
                     );
               }
            } else {
               boolean кнопка = кнопка(who);
               int порог = OpenSkills.шахта() && !кнопка ? 10 : 15;
               boolean глубоко = this.ниже(ноги, порог)
                  || this.вход == null && Where.нижеРельефа(мир, ноги) >= 15 && (OpenSkills.шахта() && кнопка || !this.онПодЗемлёй);
               boolean другое = this.внизу ? !подЗемлёй : подЗемлёй && глубоко;
               if (!другое) {
                  this.подряд = 0;
               } else if (++this.подряд >= (this.внизу ? 6 : 2)) {
                  this.подряд = 0;
                  if (this.внизу) {
                     this.вышел(who, мир, ты);
                  } else if (OpenSkills.шахта() && кнопка) {
                     this.спустилсяВместе(ты);
                  } else {
                     this.спустился(who, мир, ты);
                  }
               }

               if (this.внизу && who.switched("\u0445\u043e\u0434\u0438\u0442\u044c \u0437\u0430 \u043c\u043d\u043e\u0439")) {
                  who.flip("\u0445\u043e\u0434\u0438\u0442\u044c \u0437\u0430 \u043c\u043d\u043e\u0439", false);
               }

               if (this.встретитьДо >= 0L && (мир.method_8510() > this.встретитьДо || (double)ты.method_5739(who) <= 5.0)) {
                  this.встретитьДо = -1L;
               }

               if (this.прыгнутьДо >= 0L && (мир.method_8510() > this.прыгнутьДо || (double)ты.method_5739(who) <= 60.0)) {
                  this.прыгнутьДо = -1L;
               }
            }
         }
      }
   }

   static boolean кнопка(BoryaEntity who) {
      return who.switched("\u0445\u043e\u0434\u0438\u0442\u044c \u0437\u0430 \u043c\u043d\u043e\u0439")
         || who.дрова() != null && who.дрова().заМной
         || who.найдиЕды() != null && who.найдиЕдыЗаМной();
   }

   private static boolean вДоме(BoryaEntity who, class_2338 ноги) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом != null && ноги.method_10264() >= дом.низ() - 2 && ноги.method_10264() <= дом.верх() + 2) {
         float[] х = дом.углыX();
         float[] з = дом.углыZ();
         if (х != null && з != null && х.length != 0 && з.length != 0) {
            float лево = 3.4028235E38F;
            float право = -3.4028235E38F;
            float низ = 3.4028235E38F;
            float верх = -3.4028235E38F;

            for (float к : х) {
               лево = Math.min(лево, к);
               право = Math.max(право, к);
            }

            for (float к : з) {
               низ = Math.min(низ, к);
               верх = Math.max(верх, к);
            }

            return (float)ноги.method_10263() >= лево - 2.0F
               && (float)ноги.method_10263() <= право + 2.0F
               && (float)ноги.method_10260() >= низ - 2.0F
               && (float)ноги.method_10260() <= верх + 2.0F;
         } else {
            return Math.hypot((double)ноги.method_10263() - дом.x(), (double)ноги.method_10260() - дом.z()) <= 8.0;
         }
      } else {
         return false;
      }
   }

   private void спустилсяВместе(class_1657 ты) {
      this.вместе = true;
      this.встретитьДо = -1L;
      this.прыгнутьДо = -1L;
      McFriend.LOGGER
         .info(
            "\u0411\u043e\u0440\u044f: \u0442\u044b \u0441\u043f\u0443\u0441\u0442\u0438\u043b\u0441\u044f \u043f\u043e\u0434 \u0437\u0435\u043c\u043b\u044e \u0441 \u00ab\u0418\u0434\u0438 \u0437\u0430 \u043c\u043d\u043e\u0439\u00bb, {} \u2014 \u0438\u0434\u0443 \u0441 \u0442\u043e\u0431\u043e\u0439, \u043a\u043d\u043e\u043f\u043a\u0430 \u0437\u0430\u043f\u0435\u0440\u0442\u0430, \u043f\u043e\u043a\u0430 \u043e\u0431\u0430 \u043d\u0435 \u0432\u044b\u0439\u0434\u0435\u043c",
            ты.method_24515().method_23854()
         );
   }

   private void спустился(BoryaEntity who, class_3218 мир, class_1657 ты) {
      long сейчас = мир.method_8510();
      double даль = (double)ты.method_5739(who);
      this.внизу = true;
      this.спустилсяВ = сейчас;
      this.встретитьДо = -1L;
      this.ждатьДо = даль <= 32.0 ? сейчас + 600L : -1L;
      this.рядомПриСпуске = даль <= 64.0;
      this.прыгнутьДо = -1L;
      if (Lines.ШАХТА_ВЫШЕЛ.equals(who.скажуКогдаПодойдёшь())) {
         who.скажуКогдаПодойдёшь(null, null, 0L);
      }

      boolean домЕсть = who.дом().дом() != null;
      Task дело = who.tasks().current();
      boolean свободен = дело == null || дело instanceof NothingToDo || дело instanceof Follow || дело instanceof HomeIdle;
      this.занятПриСпуске = !свободен;
      if (OpenSkills.шахта()) {
         who.flip("\u0445\u043e\u0434\u0438\u0442\u044c \u0437\u0430 \u043c\u043d\u043e\u0439", false);
         if (свободен && даль <= 32.0 && !who.method_6113() && !who.вОбмороке() && !Tiredness.безСил(who) && !who.злится() && сейчас >= this.непроситьДо) {
            this.просится = true;
            this.ждётОтвета = false;
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0442\u044b \u0441\u043f\u0443\u0441\u0442\u0438\u043b\u0441\u044f \u043f\u043e\u0434 \u0437\u0435\u043c\u043b\u044e, {}, \u0442\u044b \u0432 {} \u0431\u043b \u2014 \u043d\u0430\u0432\u044b\u043a \u0448\u0430\u0445\u0442\u044b \u0435\u0441\u0442\u044c, \u043a\u043d\u043e\u043f\u043a\u0438 \u043d\u0435\u0442: \u0441\u043f\u0443\u0441\u043a\u0430\u044e\u0441\u044c \u043a \u0442\u0435\u0431\u0435, \u043f\u043e\u043f\u0440\u043e\u0448\u0443\u0441\u044c \u0441 \u0442\u043e\u0431\u043e\u0439",
                  ты.method_24515().method_23854(),
                  String.format(Locale.ROOT, "%.0f", даль)
               );
         } else {
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0442\u044b \u0441\u043f\u0443\u0441\u0442\u0438\u043b\u0441\u044f \u043f\u043e\u0434 \u0437\u0435\u043c\u043b\u044e, {}, \u0442\u044b \u0432 {} \u0431\u043b \u2014 \u043d\u0430\u0432\u044b\u043a \u0448\u0430\u0445\u0442\u044b \u0435\u0441\u0442\u044c, \u043a\u043d\u043e\u043f\u043a\u0438 \u043d\u0435\u0442: \u0431\u0435\u0437 \u0442\u0435\u0431\u044f \u043d\u0435 \u0438\u0434\u0443, \u0436\u0434\u0443 \u0443 \u0432\u0445\u043e\u0434\u0430 {}",
                  new Object[]{ты.method_24515().method_23854(), String.format(Locale.ROOT, "%.0f", даль), this.вход == null ? "?" : this.вход.method_23854()}
               );
         }
      } else {
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0442\u044b \u0441\u043f\u0443\u0441\u0442\u0438\u043b\u0441\u044f \u043f\u043e\u0434 \u0437\u0435\u043c\u043b\u044e, {}, \u0442\u044b \u0432 {} \u0431\u043b \u2014 \u043d\u0430\u0432\u044b\u043a\u0430 \u0448\u0430\u0445\u0442\u044b \u043d\u0435\u0442, \u043d\u0435 \u043b\u0435\u0437\u0443: {}",
               new Object[]{
                  ты.method_24515().method_23854(),
                  String.format(Locale.ROOT, "%.0f", даль),
                  домЕсть
                     ? "\u0434\u043e\u043c\u043e\u0439"
                     : "\u0436\u0434\u0443 \u0443 \u0432\u0445\u043e\u0434\u0430 " + (this.вход == null ? "?" : this.вход.method_23854())
               }
            );
         if (даль <= 64.0 && сейчас - this.оповестилВ >= 1200L) {
            this.оповестилВ = сейчас;
            ты.method_7353(class_2561.method_43471(Wood.отдастКогдаВылезешь(who) ? "mcfriend.follow.mine.wood" : "mcfriend.follow.mine"), false);
         }

         who.flip("\u0445\u043e\u0434\u0438\u0442\u044c \u0437\u0430 \u043c\u043d\u043e\u0439", false);
         if (свободен && даль <= 32.0 && !who.method_6113()) {
            Remark.сказать(who, домЕсть ? Lines.ШАХТА_ДОМОЙ : Lines.ШАХТА_НЕ_ПОЛЕЗУ, null);
         }
      }
   }

   private void вышел(BoryaEntity who, class_3218 мир, class_1657 ты) {
      long сейчас = мир.method_8510();
      long пробыл = сейчас - this.спустилсяВ;
      this.внизу = false;
      this.прыгнутьДо = !this.рядомПриСпуске && !this.занятПриСпуске ? -1L : сейчас + 24000L;
      if (this.просится) {
         this.просится = false;
         this.ждётОтвета = false;
         this.непроситьДо = сейчас + 6000L;
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u043f\u0440\u043e\u0441\u0438\u043b\u0441\u044f, \u0430 \u0442\u044b \u0432\u044b\u0448\u0435\u043b, \u043d\u0435 \u043e\u0442\u0432\u0435\u0442\u0438\u0432 \u2014 \u043a\u0430\u043a \u00ab\u041d\u0435\u0442\u00bb; 5 \u043c\u0438\u043d\u0443\u0442 \u043d\u0435 \u043f\u0440\u043e\u0448\u0443\u0441\u044c"
            );
      }

      McFriend.LOGGER
         .info(
            "\u0411\u043e\u0440\u044f: \u0442\u044b \u0432\u044b\u0448\u0435\u043b \u0438\u0437-\u043f\u043e\u0434 \u0437\u0435\u043c\u043b\u0438, {}, \u0431\u044b\u043b \u0432\u043d\u0438\u0437\u0443 {} \u0441, \u0442\u044b \u0432 {} \u0431\u043b",
            new Object[]{ты.method_24515().method_23854(), пробыл / 20L, String.format(Locale.ROOT, "%.0f", ты.method_5739(who))}
         );
      if (пробыл >= 600L) {
         this.встретитьДо = сейчас + 24000L;
         if (who.дрова() == null && !who.голод().ждалБы(who, сейчас)) {
            who.скажуКогдаПодойдёшь(Lines.ШАХТА_ВЫШЕЛ, ты, 24000L);
         }
      }
   }

   public void save(class_2487 tag) {
      tag.method_10556("\u0428\u0430\u0445\u0442\u0430\u0412\u043d\u0438\u0437\u0443", this.внизу);
      tag.method_10544("\u0428\u0430\u0445\u0442\u0430\u0421\u043f\u0443\u0441\u0442\u0438\u043b\u0441\u044f\u0412", this.спустилсяВ);
      tag.method_10544("\u0428\u0430\u0445\u0442\u0430\u0416\u0434\u0430\u0442\u044c\u0414\u043e", this.ждатьДо);
      tag.method_10556(
         "\u0428\u0430\u0445\u0442\u0430\u0420\u044f\u0434\u043e\u043c\u041f\u0440\u0438\u0421\u043f\u0443\u0441\u043a\u0435", this.рядомПриСпуске
      );
      tag.method_10556(
         "\u0428\u0430\u0445\u0442\u0430\u0417\u0430\u043d\u044f\u0442\u041f\u0440\u0438\u0421\u043f\u0443\u0441\u043a\u0435", this.занятПриСпуске
      );
      tag.method_10544("\u0428\u0430\u0445\u0442\u0430\u041f\u0440\u044b\u0433\u043d\u0443\u0442\u044c\u0414\u043e", this.прыгнутьДо);
      tag.method_10544("\u0428\u0430\u0445\u0442\u0430\u0412\u0441\u0442\u0440\u0435\u0442\u0438\u0442\u044c\u0414\u043e", this.встретитьДо);
      tag.method_10556("\u0428\u0430\u0445\u0442\u0430\u0412\u043c\u0435\u0441\u0442\u0435", this.вместе);
      tag.method_10556("\u0428\u0430\u0445\u0442\u0430\u041f\u0440\u043e\u0441\u0438\u0442\u0441\u044f", this.просится);
      tag.method_10556("\u0428\u0430\u0445\u0442\u0430\u0416\u0434\u0451\u0442\u041e\u0442\u0432\u0435\u0442\u0430", this.ждётОтвета);
      tag.method_10544("\u0428\u0430\u0445\u0442\u0430\u041d\u0435\u041f\u0440\u043e\u0441\u0438\u0442\u044c\u0414\u043e", this.непроситьДо);
      this.сам.save(tag);
      if (this.вход != null) {
         tag.method_10544("\u0428\u0430\u0445\u0442\u0430\u0412\u0445\u043e\u0434", this.вход.method_10063());
      }
   }

   public void load(class_2487 tag) {
      this.внизу = tag.method_10577("\u0428\u0430\u0445\u0442\u0430\u0412\u043d\u0438\u0437\u0443");
      this.спустилсяВ = tag.method_10537("\u0428\u0430\u0445\u0442\u0430\u0421\u043f\u0443\u0441\u0442\u0438\u043b\u0441\u044f\u0412");
      this.ждатьДо = tag.method_10545("\u0428\u0430\u0445\u0442\u0430\u0416\u0434\u0430\u0442\u044c\u0414\u043e")
         ? tag.method_10537("\u0428\u0430\u0445\u0442\u0430\u0416\u0434\u0430\u0442\u044c\u0414\u043e")
         : -1L;
      this.рядомПриСпуске = tag.method_10577(
         "\u0428\u0430\u0445\u0442\u0430\u0420\u044f\u0434\u043e\u043c\u041f\u0440\u0438\u0421\u043f\u0443\u0441\u043a\u0435"
      );
      this.занятПриСпуске = tag.method_10577(
         "\u0428\u0430\u0445\u0442\u0430\u0417\u0430\u043d\u044f\u0442\u041f\u0440\u0438\u0421\u043f\u0443\u0441\u043a\u0435"
      );
      this.прыгнутьДо = tag.method_10545("\u0428\u0430\u0445\u0442\u0430\u041f\u0440\u044b\u0433\u043d\u0443\u0442\u044c\u0414\u043e")
         ? tag.method_10537("\u0428\u0430\u0445\u0442\u0430\u041f\u0440\u044b\u0433\u043d\u0443\u0442\u044c\u0414\u043e")
         : -1L;
      this.встретитьДо = tag.method_10545("\u0428\u0430\u0445\u0442\u0430\u0412\u0441\u0442\u0440\u0435\u0442\u0438\u0442\u044c\u0414\u043e")
         ? tag.method_10537("\u0428\u0430\u0445\u0442\u0430\u0412\u0441\u0442\u0440\u0435\u0442\u0438\u0442\u044c\u0414\u043e")
         : -1L;
      this.вместе = tag.method_10577("\u0428\u0430\u0445\u0442\u0430\u0412\u043c\u0435\u0441\u0442\u0435");
      this.просится = tag.method_10577("\u0428\u0430\u0445\u0442\u0430\u041f\u0440\u043e\u0441\u0438\u0442\u0441\u044f");
      this.ждётОтвета = tag.method_10577("\u0428\u0430\u0445\u0442\u0430\u0416\u0434\u0451\u0442\u041e\u0442\u0432\u0435\u0442\u0430");
      this.непроситьДо = tag.method_10545("\u0428\u0430\u0445\u0442\u0430\u041d\u0435\u041f\u0440\u043e\u0441\u0438\u0442\u044c\u0414\u043e")
         ? tag.method_10537("\u0428\u0430\u0445\u0442\u0430\u041d\u0435\u041f\u0440\u043e\u0441\u0438\u0442\u044c\u0414\u043e")
         : -1L;
      this.сам.load(tag);
      this.вход = tag.method_10545("\u0428\u0430\u0445\u0442\u0430\u0412\u0445\u043e\u0434")
         ? class_2338.method_10092(tag.method_10537("\u0428\u0430\u0445\u0442\u0430\u0412\u0445\u043e\u0434"))
         : null;
   }
}
