package net.donila.friend.task;

import java.util.HashSet;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.perception.Ears;
import net.donila.friend.perception.Weather;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Sounds;
import net.minecraft.class_1297;
import net.minecraft.class_1301;
import net.minecraft.class_1541;
import net.minecraft.class_1548;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_2244;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3486;
import net.minecraft.class_3532;
import net.minecraft.class_5712;
import net.minecraft.class_5819;
import net.minecraft.class_6908;
import net.minecraft.class_1959.class_1963;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2350.class_2353;
import net.minecraft.class_2902.class_2903;

public final class Boom implements Task {
   static final int RANK = 50;
   static final double РЯДОМ = 6.0;
   static final int МОЛНИЯ_ЗАДЕРЖКА = 3;
   static final double ПРЫЖОК_ПРОЧЬ = 0.28;
   static final double ПРЫЖОК_ВВЕРХ = 0.32;
   static final double ПРЫЖОК_ДАЛЬ = 1.6;
   static final double ФИТИЛЬ_ДАЛЬ = 8.0;
   static final double ПОДАЛЬШЕ = 15.0;
   static final double БЕЖАТЬ_ДО = 20.0;
   static final double ХОТЬ_ПОДАЛЬШЕ = 9.0;
   static final double ХОТЬ_ДО = 13.0;
   static final int ЗАМЕТИЛ = 2;
   static final int ЩУРИТСЯ = 40;
   static final int ВЗДРОГНУТЬ = 12;
   static final int ПОВЕРНУТЬСЯ = 24;
   static final int ХРАБРИТСЯ_СМОТРИТ = 60;
   static final int ХРАБРИТСЯ_МОЛЧИТ = 20;
   static final int ПРЯЧЕТСЯ_СИДИТ = 600;
   static final double ПОДОШЁЛ = 3.5;
   static final int ПОСМОТРЕЛ = 15;
   static final int НА_ТЕБЯ_НЕ_ПОЗЖЕ = 40;
   static final int КРОВАТЬ_ДАЛЬ = 12;
   static final int РЕКА_ДАЛЬ = 16;
   static final int ПОСЛЕ_СМОТРИТ = 30;
   static final int КРИПЕР_СМОТРИТ = 60;
   static final int ДОВЕРНУТЬСЯ = 30;
   static final int БЕЖАТЬ_ТИКОВ = 120;
   static final int ДОСТОЯТЬ = 30;
   private static final int ПОПЫТОК = 24;
   private Boom.Ход ход = Boom.Ход.ГОТОВО;
   private class_2960 вид;
   private class_243 где;
   private Lines.Фраза фраза;
   private String почему = "";
   private int кусок = -1;
   private int взгляд = 0;
   private int ждать;
   private int говорит;
   private boolean наТебя;
   private int trip = -1;
   private class_2338 кровать;
   private class_2338 укрытие;
   private class_1541 динамит;
   private long заметилВ;
   private class_1657 поджёг;

   public Boom() {
   }

   @Override
   public String name() {
      return "\u0433\u0440\u043e\u0445\u043e\u0442";
   }

   @Override
   public int rank() {
      return 50;
   }

   @Override
   public String doing() {
      return this.ход.словами;
   }

   @Override
   public boolean claims(BoryaEntity who) {
      long сейчас = who.method_37908().method_8510();
      return who.уши().есть(сейчас, з -> грохнуло(з, сейчас) || нашФитиль(who, з) != null);
   }

   @Override
   public void begin(BoryaEntity who) {
      this.сброс();
      long сейчас = who.method_37908().method_8510();
      Ears.Звук шипит = who.уши().взять(сейчас, з -> нашФитиль(who, з) != null);
      if (шипит != null) {
         class_1541 динамит = нашФитиль(who, шипит);
         if (динамит != null) {
            this.фитиль(who, динамит, (class_1657)шипит.кто());
            return;
         }
      }

      Ears.Звук грохот = who.уши().взять(сейчас, з -> грохнуло(з, сейчас));
      if (грохот == null) {
         this.ход = Boom.Ход.ГОТОВО;
      } else {
         this.грохнуло(who, грохот.это(class_5712.field_28178) ? Lines.ВЗРЫВ : Lines.МОЛНИЯ, грохот.где(), грохот.кто());
      }
   }

   @Override
   public void tick(BoryaEntity who) {
      long сейчас = who.method_37908().method_8510();
      if (this.динамит != null && this.динамит.method_5805()) {
         this.где = this.динамит.method_19538();
      }

      switch (this.ход) {
         case ФИТИЛЬ_СЛЫШИТ:
         case ФИТИЛЬ_ЗА_СТЕНОЙ:
         case ФИТИЛЬ_ЗАМЕТИЛ:
         case ФИТИЛЬ_БЕЖИТ:
         case ФИТИЛЬ_ЖДЁТ:
            if (this.бах(who, сейчас)) {
               return;
            }
            break;
         default:
            this.ещёГрохнуло(who, сейчас);
      }

      switch (this.ход) {
         case ГОВОРИТ:
            this.говорит(who);
            break;
         case ХРАБРИТСЯ_СМОТРИТ:
            if (--this.ждать <= 0) {
               class_1657 тыx = игрок(who);
               if (тыx != null) {
                  who.eyes().смотреть(тыx);
               }

               this.ход = Boom.Ход.ХРАБРИТСЯ_К_ТЕБЕ;
               this.ждать = 50;
            }
            break;
         case ХРАБРИТСЯ_К_ТЕБЕ:
            if (this.ждать > 20 && (who.eyes().наЦели() || this.ждать == 21)) {
               this.ждать = 21;
               who.eyes().выходка(10, 1.0F + this.фраза.прогон(0));
               this.взгляд = 10;
            }

            if (--this.ждать <= 0) {
               this.сказать(who, this.фраза, this.почему);
            }
            break;
         case ПРЯЧЕТСЯ_БЕЖИТ:
            if (!this.идёт(who) || --this.ждать <= 0) {
               this.стать(who);
               who.крадётся(true);
               this.ход = Boom.Ход.ПРЯЧЕТСЯ_СИДИТ;
               this.ждать = 600;
            }
            break;
         case ПРЯЧЕТСЯ_СИДИТ:
            class_1657 ты = игрок(who);
            if (ты != null && (double)ты.method_5739(who) <= 3.5) {
               who.eyes().смотреть(ты);
               this.ход = Boom.Ход.ПРЯЧЕТСЯ_НАШЁЛ;
               this.ждать = 45;
               return;
            }

            if (--this.ждать <= 0) {
               who.крадётся(false);
               this.ход = Boom.Ход.ГОТОВО;
            }
            break;
         case ПРЯЧЕТСЯ_НАШЁЛ:
            if (this.ждать > 15 && (who.eyes().наЦели() || this.ждать == 16)) {
               this.ждать = 16;
            }

            if (--this.ждать <= 0) {
               who.крадётся(false);
               this.досказать(
                  who,
                  Lines.СПРЯТАЛСЯ,
                  "\u0441\u043f\u0440\u044f\u0442\u0430\u043b\u0441\u044f \u043e\u0442 \u043c\u043e\u043b\u043d\u0438\u0438, \u0430 \u0442\u044b \u043f\u043e\u0434\u043e\u0448\u0451\u043b"
               );
            }
            break;
         case К_КРОВАТИ:
            if (!this.идёт(who) || --this.ждать <= 0) {
               this.стать(who);
               who.eyes().смотреть(class_243.method_24953(this.кровать), false);
               who.eyes().выходка(3, 3.0F);
               this.взгляд = 3;
               this.ход = Boom.Ход.У_КРОВАТИ;
               this.ждать = 30;
            }
            break;
         case У_КРОВАТИ:
            if (who.eyes().наЦели() || --this.ждать <= 0) {
               this.досказать(
                  who,
                  Lines.КРОВАТЬ,
                  "\u0445\u043e\u0442\u0435\u043b \u0441\u043f\u0440\u044f\u0442\u0430\u0442\u044c\u0441\u044f \u043f\u043e\u0434 \u043a\u0440\u043e\u0432\u0430\u0442\u044c \u043e\u0442 \u043c\u043e\u043b\u043d\u0438\u0438"
               );
            }
            break;
         case ФИТИЛЬ_СЛЫШИТ:
            if (who.eyes().наЦели() || --this.ждать <= 0) {
               if (this.видит(who)) {
                  this.заметил(who);
               } else {
                  this.ход = Boom.Ход.ФИТИЛЬ_ЗА_СТЕНОЙ;
               }
            }
            break;
         case ФИТИЛЬ_ЗА_СТЕНОЙ:
            who.eyes().смотреть(this.где, false);
            if (who.field_6012 % 40 == 0) {
               who.eyes().выходка(8, 2.5F);
            }

            if (this.видит(who)) {
               this.заметил(who);
            }
            break;
         case ФИТИЛЬ_ЗАМЕТИЛ:
            who.eyes().смотреть(this.где, false);
            if (сейчас - this.заметилВ >= 2L) {
               this.увидел(who);
            }
            break;
         case ФИТИЛЬ_БЕЖИТ:
            if (!this.идёт(who) || --this.ждать <= 0) {
               this.стать(who);
               this.ход = Boom.Ход.ФИТИЛЬ_ЖДЁТ;
            }
            break;
         case ФИТИЛЬ_ЖДЁТ:
            who.eyes().смотреть(this.где, false);
            if (this.динамит == null || this.динамит.method_31481()) {
               this.ход = Boom.Ход.ДОСТОЯТЬ;
               this.ждать = 30;
            }
            break;
         case ПОСЛЕ_ВЗРЫВА:
            if (--this.ждать <= 0) {
               if (this.поджёг != null && this.поджёг.method_5805()) {
                  who.eyes().смотреть(this.поджёг);
               }

               this.ход = Boom.Ход.ПОСЛЕ_К_ТЕБЕ;
               this.ждать = 30;
            }
            break;
         case ПОСЛЕ_К_ТЕБЕ:
            if (who.eyes().наЦели() || --this.ждать <= 0) {
               this.после(who, сейчас);
            }
            break;
         case КРИПЕР_РВАНУЛ:
            if (--this.ждать <= 0 || опасноРядом(who)) {
               this.ход = Boom.Ход.ГОТОВО;
            }
            break;
         case ДОСТОЯТЬ:
            if (--this.ждать <= 0) {
               this.ход = Boom.Ход.ГОТОВО;
            }
         case ГОТОВО:
      }
   }

   static boolean опасноРядом(BoryaEntity who) {
      Enemies враги = who.враги();
      class_1657 ты = who.method_37908()
         .method_8604(who.method_23317(), who.method_23318(), who.method_23321(), 16.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805());
      return враги.нацелился(who) != null || ты != null && враги.злыеУ(ты);
   }

   public static boolean смотритНаВзрыв(BoryaEntity who) {
      if (who.tasks().current() instanceof Boom дело && дело.ход == Boom.Ход.КРИПЕР_РВАНУЛ) {
         return true;
      }

      return who.уши().есть(who.method_37908().method_8510(), з -> з.это(class_5712.field_28178));
   }

   @Override
   public void end(BoryaEntity who) {
      if (this.идёт(who)) {
         who.stop();
      }

      who.удирает(false);
      who.безЛопаты(false);
      who.крадётся(false);
      who.eyes().отпустить();
      if (this.взгляд != 0) {
         who.eyes().погасить(this.взгляд);
      }

      this.сброс();
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.ход == Boom.Ход.ГОТОВО;
   }

   private void сброс() {
      this.ход = Boom.Ход.ГОТОВО;
      this.вид = null;
      this.где = null;
      this.фраза = null;
      this.почему = "";
      this.кусок = -1;
      this.взгляд = 0;
      this.ждать = 0;
      this.говорит = 0;
      this.наТебя = false;
      this.trip = -1;
      this.кровать = null;
      this.укрытие = null;
      this.динамит = null;
      this.поджёг = null;
   }

   private static boolean грохнуло(Ears.Звук з, long сейчас) {
      return з.это(class_5712.field_28178) && !Fight.ждалВзрыва(з.кто(), з.когда()) || з.это(class_5712.field_28152) && сейчас - з.когда() >= 3L;
   }

   private void грохнуло(BoryaEntity who, class_2960 вид, class_243 где, class_1297 кто) {
      long сейчас = who.method_37908().method_8510();
      this.вид = вид;
      this.где = где;
      Set<String> есть = this.обстановка(who, вид, где);
      boolean ждал = кто instanceof class_1548 && who.враги().помнит(кто.method_5667());
      this.почему = (
            Lines.ВЗРЫВ.equals(вид)
               ? "\u0440\u044f\u0434\u043e\u043c \u0432\u0437\u043e\u0440\u0432\u0430\u043b\u043e\u0441\u044c"
               : "\u0440\u044f\u0434\u043e\u043c \u0443\u0434\u0430\u0440\u0438\u043b\u0430 \u043c\u043e\u043b\u043d\u0438\u044f"
         )
         + (ждал ? ", \u043a\u0440\u0438\u043f\u0435\u0440, \u043a\u043e\u0442\u043e\u0440\u043e\u0433\u043e \u0432\u0438\u0434\u0435\u043b" : "")
         + (есть.contains("\u0440\u044f\u0434\u043e\u043c") ? ", \u0441\u043e\u0432\u0441\u0435\u043c \u0431\u043b\u0438\u0437\u043a\u043e" : "")
         + (
            есть.contains("\u0432\u0438\u0434\u0435\u043b")
               ? ", \u043f\u0440\u044f\u043c\u043e \u043f\u0435\u0440\u0435\u0434 \u0433\u043b\u0430\u0437\u0430\u043c\u0438"
               : ""
         );
      Lines.Фраза фраза = null;
      if (!ждал && who.said().можно(вид, сейчас)) {
         фраза = Lines.про(вид, who, who.met(), who.method_59922(), есть);
         if (фраза.пусто()) {
            фраза = null;
         }
      }

      this.вздрогнуть(who, где, фраза);
      if (Lines.МОЛНИЯ.equals(вид) && близко(who, где)) {
         this.отпрыгнуть(who, где);
      }

      if (фраза == null) {
         who.diary()
            .write(
               сейчас,
               "\u0432\u0437\u0434\u0440\u043e\u0433\u043d\u0443\u043b",
               Lines.ВЗРЫВ.equals(вид) ? "\u043e\u0442 \u0432\u0437\u0440\u044b\u0432\u0430" : "\u043e\u0442 \u043c\u043e\u043b\u043d\u0438\u0438",
               "",
               1,
               this.name(),
               this.почему
            );
         who.eyes().смотреть(где, false);
         this.ход = ждал ? Boom.Ход.КРИПЕР_РВАНУЛ : Boom.Ход.ДОСТОЯТЬ;
         this.ждать = ждал ? 60 : 30;
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0433\u0440\u043e\u0445\u043e\u0442 \u2014 {} \u2014 \u0432\u0437\u0434\u0440\u043e\u0433\u043d\u0443\u043b \u043c\u043e\u043b\u0447\u0430{}",
               вид.method_12832(),
               ждал
                  ? ", \u0441\u043c\u043e\u0442\u0440\u044e, \u0433\u0434\u0435 \u0440\u0432\u0430\u043d\u0443\u043b \u043a\u0440\u0438\u043f\u0435\u0440"
                  : ""
            );
      } else {
         who.said().сказал(вид, сейчас);
         who.met().встретил(вид);
         who.eyes().смотреть(где, false);
         if (фраза.храбрится()) {
            this.фраза = фраза;
            who.eyes().выходка(5, 3.0F);
            this.взгляд = 5;
            this.ход = Boom.Ход.ХРАБРИТСЯ_СМОТРИТ;
            this.ждать = 60;
         } else {
            this.сказать(who, фраза, this.почему);
         }
      }
   }

   private void вздрогнуть(BoryaEntity who, class_243 где, Lines.Фраза фраза) {
      who.eyes().вздрогнуть(где, 12);
      who.eyes().выходка(5, 1.0F);
      this.взгляд = 5;
      boolean айВРеплике = фраза != null
         && !фраза.куски().isEmpty()
         && фраза.куски().get(0).пауза() == 0
         && "\u0443\u0440\u043e\u043d".equals(фраза.куски().get(0).голос());
      if (!айВРеплике) {
         Sounds.ай(who);
      }
   }

   static void вздрогнутьВБою(BoryaEntity who, class_243 где) {
      who.eyes().вздрогнуть(где, 12);
      who.eyes().выходка(5, 1.0F);
      Sounds.ай(who);
      who.diary()
         .write(
            who.method_37908().method_8510(),
            "\u0432\u0437\u0434\u0440\u043e\u0433\u043d\u0443\u043b",
            "\u043e\u0442 \u0432\u0437\u0440\u044b\u0432\u0430",
            "",
            1,
            "\u0432\u0440\u0430\u0433 \u0430\u0442\u0430\u043a\u0443\u0435\u0442",
            "\u0440\u044f\u0434\u043e\u043c \u0432\u0437\u043e\u0440\u0432\u0430\u043b\u043e\u0441\u044c, \u0432 \u0431\u043e\u044e"
         );
   }

   private void отпрыгнуть(BoryaEntity who, class_243 от) {
      if (who.method_24828() && !who.method_5799() && !who.method_5771()) {
         double прочьX = who.method_23317() - от.field_1352;
         double прочьZ = who.method_23321() - от.field_1350;
         double длина = Math.hypot(прочьX, прочьZ);
         if (длина < 0.01) {
            class_243 взгляд = who.method_5828(1.0F);
            прочьX = -взгляд.field_1352;
            прочьZ = -взгляд.field_1350;
            длина = Math.max(0.01, Math.hypot(прочьX, прочьZ));
         }

         прочьX /= длина;
         прочьZ /= длина;
         int x = class_3532.method_15357(who.method_23317() + прочьX * 1.6);
         int z = class_3532.method_15357(who.method_23321() + прочьZ * 1.6);
         if (Spots.ground(who.method_37908(), x, z, who.method_31478(), 1, 1, (double)who.method_17682()) == null) {
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0433\u0440\u043e\u0445\u043e\u0442 \u2014 \u043e\u0442\u043f\u0440\u044b\u0433\u043d\u0443\u0442\u044c \u043d\u0435\u043a\u0443\u0434\u0430"
               );
         } else {
            who.method_18800(прочьX * 0.28, 0.32, прочьZ * 0.28);
            who.field_6007 = true;
         }
      }
   }

   private void ещёГрохнуло(BoryaEntity who, long сейчас) {
      Ears.Звук ещё = who.уши().взять(сейчас, з -> грохнуло(з, сейчас));
      if (ещё != null) {
         who.eyes().вздрогнуть(ещё.где(), 12);
         Sounds.ай(who);
         if (!who.bubble().говорит()) {
            who.eyes().выходка(5, 1.0F);
            this.взгляд = 5;
         }

         if (ещё.это(class_5712.field_28152) && близко(who, ещё.где()) && this.стоит()) {
            this.отпрыгнуть(who, ещё.где());
         }
      }
   }

   private static boolean близко(BoryaEntity who, class_243 где) {
      return who.method_19538().method_1022(где) <= 16.0;
   }

   private boolean стоит() {
      return switch (this.ход) {
         case ГОВОРИТ, ХРАБРИТСЯ_СМОТРИТ, ХРАБРИТСЯ_К_ТЕБЕ, У_КРОВАТИ, ПОСЛЕ_ВЗРЫВА, ПОСЛЕ_К_ТЕБЕ, КРИПЕР_РВАНУЛ, ДОСТОЯТЬ -> true;
         default -> false;
      };
   }

   private Set<String> обстановка(BoryaEntity who, class_2960 вид, class_243 где) {
      Set<String> есть = new HashSet<>();
      if (who.method_19538().method_1022(где) <= 16.0) {
         есть.add("\u0431\u043b\u0438\u0437\u043a\u043e");
      }

      if (Lines.МОЛНИЯ.equals(вид)) {
         if (who.method_19538().method_1022(где) <= 6.0) {
            есть.add("\u0440\u044f\u0434\u043e\u043c");
         }

         if (Sights.видитТочку(who, где)) {
            есть.add("\u0432\u0438\u0434\u0435\u043b");
         }
      }

      if (уРеки(who)) {
         есть.add("\u0443 \u0440\u0435\u043a\u0438");
      }

      this.кровать = кровать(who);
      есть.add(
         this.кровать != null
            ? "\u0435\u0441\u0442\u044c \u043a\u0440\u043e\u0432\u0430\u0442\u044c"
            : "\u043d\u0435\u0442 \u043a\u0440\u043e\u0432\u0430\u0442\u0438"
      );
      if (who.method_37908() instanceof class_3218 мир) {
         есть.add(
            Where.подКрышей(мир, who.method_24515())
               ? "\u043f\u043e\u0434 \u043a\u0440\u044b\u0448\u0435\u0439"
               : "\u043d\u0435 \u043f\u043e\u0434 \u043a\u0440\u044b\u0448\u0435\u0439"
         );
      }

      if (Lines.МОЛНИЯ.equals(вид)) {
         this.укрытие = this.найтиУкрытие(who);
         if (this.укрытие != null) {
            есть.add("\u0435\u0441\u0442\u044c \u0443\u043a\u0440\u044b\u0442\u0438\u0435");
         }
      }

      return есть;
   }

   private static boolean уРеки(BoryaEntity who) {
      class_1937 мир = who.method_37908();
      class_2339 клетка = new class_2339();

      for (int dx = -16; dx <= 16; dx += 2) {
         for (int dz = -16; dz <= 16; dz += 2) {
            int x = who.method_31477() + dx;
            int z = who.method_31479() + dz;
            if (мир.method_8393(x >> 4, z >> 4)) {
               клетка.method_10103(x, мир.method_8624(class_2903.field_13202, x, z) - 1, z);
               if (мир.method_8316(клетка).method_15767(class_3486.field_15517) && мир.method_23753(клетка).method_40220(class_6908.field_36511)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static class_2338 кровать(BoryaEntity who) {
      class_2338 где = who.method_24515();
      class_2338 ближняя = null;
      double ближе = 1.7976931348623157E308;

      for (class_2338 клетка : class_2338.method_10097(где.method_10069(-12, -3, -12), где.method_10069(12, 3, 12))) {
         if (who.method_37908().method_8320(клетка).method_26204() instanceof class_2244) {
            double даль = клетка.method_10262(где);
            if (даль < ближе) {
               ближе = даль;
               ближняя = клетка.method_10062();
            }
         }
      }

      return ближняя;
   }

   private void сказать(BoryaEntity who, Lines.Фраза фраза, String почему) {
      long сейчас = who.method_37908().method_8510();
      this.фраза = фраза;
      this.кусок = -1;
      this.говорит = 0;
      this.наТебя = false;
      this.ход = Boom.Ход.ГОВОРИТ;
      who.bubble().сказать(фраза, this);
      this.лицоНаВсю(who, фраза, 0);
      who.diary()
         .write(
            сейчас,
            фраза.тебе()
               ? "\u0441\u043a\u0430\u0437\u0430\u043b \u0438\u0433\u0440\u043e\u043a\u0443"
               : "\u0441\u043a\u0430\u0437\u0430\u043b \u043f\u0440\u043e \u0433\u0440\u043e\u0445\u043e\u0442",
            "\u00ab" + фраза.текст() + "\u00bb",
            "",
            1,
            this.name(),
            почему
         );
      McFriend.LOGGER.info("\u0411\u043e\u0440\u044f: \u0433\u0440\u043e\u0445\u043e\u0442 \u2014 \u00ab{}\u00bb ({})", фраза.текст(), почему);
   }

   private void досказать(BoryaEntity who, class_2960 что, String почему) {
      long сейчас = who.method_37908().method_8510();
      Lines.Фраза фраза = Lines.про(что, who, who.met(), who.method_59922());
      if (фраза.пусто()) {
         this.ход = Boom.Ход.ДОСТОЯТЬ;
         this.ждать = 30;
      } else {
         who.said().сказал(что, сейчас);
         who.met().встретил(что);
         this.сказать(who, фраза, почему);
         this.фраза = new Lines.Фраза(фраза.куски(), фраза.взгляд(), фраза.голос());
      }
   }

   private void говорит(BoryaEntity who) {
      this.говорит++;
      this.лицоПоКуску(who);
      if (!this.наТебя && this.фраза.тебе() && this.поджёг == null && this.говорит >= 12 && (who.eyes().наЦели() || this.говорит >= 40)) {
         class_1657 ты = игрок(who);
         if (ты != null) {
            who.eyes().смотреть(ты);
         }

         this.наТебя = true;
      }

      if (!who.bubble().говорит()) {
         if (this.фраза.прячется()) {
            this.прятаться(who);
         } else if (this.фраза.подКровать() && this.кровать != null) {
            this.кКровати(who);
         } else {
            this.ход = Boom.Ход.ДОСТОЯТЬ;
            this.ждать = 30;
         }
      }
   }

   private void лицоПоКуску(BoryaEntity who) {
      int сейчас = who.bubble().чья() == this ? who.bubble().кусок() : -1;
      if (this.фраза != null && сейчас >= 0 && сейчас != this.кусок) {
         this.кусок = сейчас;
         if (сейчас < this.фраза.куски().size() && this.фраза.куски().get(сейчас).моргнуть()) {
            who.eyes().моргнутьСейчас();
         }

         if (this.фраза.взглядКуска(сейчас) != this.взгляд) {
            this.лицоНаВсю(who, this.фраза, сейчас);
         }
      }
   }

   private void лицоНаВсю(BoryaEntity who, Lines.Фраза фраза, int с) {
      int лицо = фраза.взглядКуска(с);
      if (лицо == 0) {
         this.взгляд = лицо;
      } else {
         if (who.eyes().выходкаСейчас() == лицо) {
            who.eyes().продлить(лицо, фраза.держать(с));
         } else {
            who.eyes().выходка(лицо, фраза.держать(с));
         }

         this.взгляд = лицо;
      }
   }

   private void прятаться(BoryaEntity who) {
      class_2338 куда = this.найтиУкрытие(who);
      if (куда == null) {
         куда = this.укрытие;
      }

      this.ход = Boom.Ход.ПРЯЧЕТСЯ_БЕЖИТ;
      this.ждать = 120;
      if (куда == null) {
         this.trip = -1;
      } else {
         who.безЛопаты(true);
         who.удирает(true);
         who.eyes().отпустить();
         who.sendTo(куда);
         this.trip = who.trip();
      }
   }

   private class_2338 найтиУкрытие(BoryaEntity who) {
      Spots.Columns колонны = Spots.of(who.method_37908());
      class_1657 ты = игрок(who);
      if (ты == null) {
         return null;
      } else {
         double отТебя = Math.atan2(who.method_23321() - ты.method_23321(), who.method_23317() - ты.method_23317());

         for (int даль = 2; даль <= 10; даль++) {
            for (int шаг = 0; шаг < 24; шаг++) {
               double угол = отТебя + Math.toRadians(15.0 * (double)((шаг + 1) / 2) * (double)(шаг % 2 == 0 ? 1 : -1));
               int x = class_3532.method_15357(who.method_23317() + Math.cos(угол) * (double)даль);
               int z = class_3532.method_15357(who.method_23321() + Math.sin(угол) * (double)даль);
               if (колонны.loaded(x, z)) {
                  class_2338 клетка = Spots.ground(who.method_37908(), x, z, who.method_31478(), 3, 3, (double)who.method_17682());
                  if (клетка != null && !Sights.видноОттуда(who, клетка, ты) && !подДождём(who, клетка)) {
                     return клетка;
                  }
               }
            }
         }

         return null;
      }
   }

   private static boolean подДождём(BoryaEntity who, class_2338 клетка) {
      class_1937 мир = who.method_37908();
      return Weather.падает(мир, клетка) == class_1963.field_9382 || Weather.падает(мир, клетка.method_10084()) == class_1963.field_9382;
   }

   private void кКровати(BoryaEntity who) {
      this.ход = Boom.Ход.К_КРОВАТИ;
      this.ждать = 120;
      class_2338 рядом = null;

      for (class_2350 сторона : class_2353.field_11062) {
         class_2338 клетка = Spots.ground(
            who.method_37908(),
            this.кровать.method_10263() + сторона.method_10148(),
            this.кровать.method_10260() + сторона.method_10165(),
            this.кровать.method_10264(),
            2,
            2,
            (double)who.method_17682()
         );
         if (клетка != null) {
            рядом = клетка;
            break;
         }
      }

      if (рядом == null) {
         this.trip = -1;
      } else {
         who.удирает(true);
         who.sendTo(рядом);
         this.trip = who.trip();
      }
   }

   private static class_1541 нашФитиль(BoryaEntity who, Ears.Звук з) {
      if (з.это(class_5712.field_28727) && з.кто() instanceof class_1657 игрок) {
         for (class_1541 динамит : who.method_37908()
            .method_8390(
               class_1541.class,
               new class_238(class_2338.method_49638(з.где())).method_1014(1.5),
               динамитx -> динамитx.method_5805() && динамитx.method_6970() == игрок
            )) {
            if ((double)динамит.method_5739(who) <= 8.0) {
               return динамит;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private void фитиль(BoryaEntity who, class_1541 динамит, class_1657 поджёг) {
      this.динамит = динамит;
      this.поджёг = поджёг;
      this.где = динамит.method_19538();
      this.вид = Lines.ФИТИЛЬ;
      if (this.видит(who)) {
         this.заметил(who);
      } else {
         who.eyes().вздрогнуть(this.где, 24);
         who.eyes().смотреть(this.где, false);
         who.eyes().выходка(8, 2.5F);
         this.взгляд = 8;
         this.ход = Boom.Ход.ФИТИЛЬ_СЛЫШИТ;
         this.ждать = 24;
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0433\u0440\u043e\u0445\u043e\u0442 \u2014 \u0448\u0438\u043f\u0438\u0442 \u0437\u0430 \u0441\u043f\u0438\u043d\u043e\u0439, \u043f\u043e\u0432\u043e\u0440\u0430\u0447\u0438\u0432\u0430\u044e\u0441\u044c"
            );
      }
   }

   private boolean видит(BoryaEntity who) {
      return this.динамит != null && this.динамит.method_5805() && Sights.видитЧасть(who, this.динамит);
   }

   private void заметил(BoryaEntity who) {
      who.eyes().смотреть(this.где, false);
      this.ход = Boom.Ход.ФИТИЛЬ_ЗАМЕТИЛ;
      this.заметилВ = who.method_37908().method_8510();
   }

   private void увидел(BoryaEntity who) {
      long сейчас = who.method_37908().method_8510();
      this.почему = "\u0438\u0433\u0440\u043e\u043a \u043f\u043e\u0434\u0436\u0451\u0433 \u0434\u0438\u043d\u0430\u043c\u0438\u0442 \u0440\u044f\u0434\u043e\u043c \u0441\u043e \u043c\u043d\u043e\u0439";
      Sounds.ай(who);
      who.eyes().вздрогнуть(this.где, 6);
      who.eyes().выходка(5, 2.0F);
      this.взгляд = 5;
      who.diary()
         .write(
            сейчас,
            "\u0438\u0433\u0440\u043e\u043a \u043f\u043e\u0434\u0436\u0451\u0433 \u0434\u0438\u043d\u0430\u043c\u0438\u0442",
            "\u0443\u0432\u0438\u0434\u0435\u043b \u0433\u043e\u0440\u044f\u0449\u0438\u0439 \u0434\u0438\u043d\u0430\u043c\u0438\u0442 \u0438 \u0443\u0431\u0435\u0436\u0430\u043b",
            "",
            1,
            this.name(),
            this.почему
         );
      if (who.said().можно(Lines.ФИТИЛЬ, сейчас)) {
         Lines.Фраза крик = Lines.про(Lines.ФИТИЛЬ, who, who.met(), who.method_59922());
         if (!крик.пусто()) {
            who.said().сказал(Lines.ФИТИЛЬ, сейчас);
            who.met().встретил(Lines.ФИТИЛЬ);
            who.bubble().сказать(крик, this);
            this.лицоНаВсю(who, крик, 0);
            who.diary()
               .write(
                  сейчас,
                  крик.тебе()
                     ? "\u0441\u043a\u0430\u0437\u0430\u043b \u0438\u0433\u0440\u043e\u043a\u0443"
                     : "\u0441\u043a\u0430\u0437\u0430\u043b \u043f\u0440\u043e \u0433\u0440\u043e\u0445\u043e\u0442",
                  "\u00ab" + крик.текст() + "\u00bb",
                  "",
                  1,
                  this.name(),
                  this.почему
               );
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0433\u0440\u043e\u0445\u043e\u0442 \u2014 \u0434\u0438\u043d\u0430\u043c\u0438\u0442! \u00ab{}\u00bb",
                  крик.текст()
               );
         }
      }

      class_2338 куда = this.прочь(who);
      this.ждать = 120;
      if (куда == null) {
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0433\u0440\u043e\u0445\u043e\u0442 \u2014 \u0431\u0435\u0436\u0430\u0442\u044c \u043e\u0442 \u0434\u0438\u043d\u0430\u043c\u0438\u0442\u0430 \u043d\u0435\u043a\u0443\u0434\u0430"
            );
         this.ход = Boom.Ход.ФИТИЛЬ_ЖДЁТ;
      } else {
         who.безЛопаты(true);
         who.удирает(true);
         who.eyes().отпустить();
         who.sendTo(куда);
         this.trip = who.trip();
         this.ход = Boom.Ход.ФИТИЛЬ_БЕЖИТ;
      }
   }

   private class_2338 прочь(BoryaEntity who) {
      class_2338 куда = this.прочь(who, 15.0, 20.0);
      return куда != null ? куда : this.прочь(who, 9.0, 13.0);
   }

   private class_2338 прочь(BoryaEntity who, double отДинамита, double доДинамита) {
      class_5819 жребий = who.method_59922();
      Spots.Columns колонны = Spots.of(who.method_37908());
      double прочьX = who.method_23317() - this.где.field_1352;
      double прочьZ = who.method_23321() - this.где.field_1350;
      double прочь = Math.hypot(прочьX, прочьZ) < 0.01 ? жребий.method_43058() * 3.141592653589793 * 2.0 : Math.atan2(прочьZ, прочьX);
      class_2338 лучшая = null;
      double лучше = 0.0;

      for (int попытка = 0; попытка < 24; попытка++) {
         double угол = прочь + (жребий.method_43058() - 0.5) * 3.141592653589793;
         double даль = отДинамита + жребий.method_43058() * (доДинамита - отДинамита);
         int x = class_3532.method_15357(this.где.field_1352 + Math.cos(угол) * даль);
         int z = class_3532.method_15357(this.где.field_1350 + Math.sin(угол) * даль);
         if (колонны.loaded(x, z)) {
            class_2338 клетка = Spots.ground(who.method_37908(), x, z, who.method_31478(), 3, 3, (double)who.method_17682());
            if (клетка != null) {
               double оттуда = class_243.method_24955(клетка).method_1022(this.где);
               if (оттуда >= отДинамита) {
                  double путь = клетка.method_19770(who.method_19538());
                  if (лучшая == null || путь < лучше) {
                     лучшая = клетка;
                     лучше = путь;
                  }
               }
            }
         }
      }

      return лучшая;
   }

   private boolean бах(BoryaEntity who, long сейчас) {
      Ears.Звук бах = who.уши().взять(сейчас, з -> з.это(class_5712.field_28178) && з.где().method_1022(this.где) < 3.0);
      if (бах == null) {
         return false;
      } else if (this.ход != Boom.Ход.ФИТИЛЬ_СЛЫШИТ && this.ход != Boom.Ход.ФИТИЛЬ_ЗА_СТЕНОЙ && this.ход != Boom.Ход.ФИТИЛЬ_ЗАМЕТИЛ) {
         if (this.идёт(who)) {
            who.stop();
         }

         this.стать(who);
         Sounds.ай(who);
         who.eyes().вздрогнуть(бах.где(), 12);
         who.eyes().выходка(5, 1.0F);
         who.eyes().смотреть(бах.где(), false);
         this.взгляд = 5;
         this.где = бах.где();
         this.ход = Boom.Ход.ПОСЛЕ_ВЗРЫВА;
         this.ждать = 30;
         return true;
      } else {
         this.динамит = null;
         this.поджёг = null;
         this.грохнуло(who, Lines.ВЗРЫВ, бах.где(), null);
         return true;
      }
   }

   private void после(BoryaEntity who, long сейчас) {
      if (!who.said().можно(Lines.ПОСЛЕ_ФИТИЛЯ, сейчас)) {
         this.прищуриться(who);
      } else {
         Lines.Фраза фраза = Lines.про(Lines.ПОСЛЕ_ФИТИЛЯ, who, who.met(), who.method_59922());
         if (фраза.пусто()) {
            this.прищуриться(who);
         } else {
            who.said().сказал(Lines.ПОСЛЕ_ФИТИЛЯ, сейчас);
            who.met().встретил(Lines.ПОСЛЕ_ФИТИЛЯ);
            this.сказать(
               who,
               фраза,
               "\u0438\u0433\u0440\u043e\u043a \u043f\u043e\u0434\u0436\u0451\u0433 \u0434\u0438\u043d\u0430\u043c\u0438\u0442 \u0440\u044f\u0434\u043e\u043c \u0441\u043e \u043c\u043d\u043e\u0439"
            );
         }
      }
   }

   private void прищуриться(BoryaEntity who) {
      who.eyes().выходка(3, 2.0F);
      this.взгляд = 3;
      Sounds.голосом(who, "\u0437\u043b\u043e\u0439");
      this.ход = Boom.Ход.ДОСТОЯТЬ;
      this.ждать = 40;
      McFriend.LOGGER
         .info(
            "\u0411\u043e\u0440\u044f: \u0433\u0440\u043e\u0445\u043e\u0442 \u2014 \u043c\u043e\u043b\u0447\u0430 \u0449\u0443\u0440\u0438\u0442\u0441\u044f \u043d\u0430 \u0442\u0435\u0431\u044f"
         );
   }

   private boolean идёт(BoryaEntity who) {
      return this.trip >= 0 && who.trip() == this.trip;
   }

   private void стать(BoryaEntity who) {
      this.trip = -1;
      who.удирает(false);
      who.безЛопаты(false);
   }

   static class_1657 игрок(BoryaEntity who) {
      return who.method_37908()
         .method_8604(who.method_23317(), who.method_23318(), who.method_23321(), 64.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805());
   }

   public String ход() {
      return this.ход.name();
   }

   public Lines.Фраза фраза() {
      return this.фраза;
   }

   public class_2960 вид() {
      return this.вид;
   }

   static boolean горит(class_1297 кто) {
      if (кто instanceof class_1541 динамит && динамит.method_5805()) {
         return true;
      }

      return false;
   }

   private static enum Ход {
      ГОВОРИТ("\u0433\u043e\u0432\u043e\u0440\u0438\u0442"),
      ХРАБРИТСЯ_СМОТРИТ("\u0441\u043c\u043e\u0442\u0440\u0438\u0442 \u043d\u0430 \u043c\u0435\u0441\u0442\u043e \u0432\u0437\u0440\u044b\u0432\u0430"),
      ХРАБРИТСЯ_К_ТЕБЕ("\u0445\u0440\u0430\u0431\u0440\u0438\u0442\u0441\u044f"),
      ПРЯЧЕТСЯ_БЕЖИТ("\u0431\u0435\u0436\u0438\u0442 \u043f\u0440\u044f\u0442\u0430\u0442\u044c\u0441\u044f"),
      ПРЯЧЕТСЯ_СИДИТ("\u043f\u0440\u044f\u0447\u0435\u0442\u0441\u044f"),
      ПРЯЧЕТСЯ_НАШЁЛ(
         "\u0435\u0433\u043e \u043d\u0430\u0448\u043b\u0438 \u2014 \u0441\u043c\u043e\u0442\u0440\u0438\u0442 \u043d\u0430 \u0442\u0435\u0431\u044f"
      ),
      К_КРОВАТИ("\u0431\u0435\u0436\u0438\u0442 \u043a \u043a\u0440\u043e\u0432\u0430\u0442\u0438"),
      У_КРОВАТИ("\u0441\u043c\u043e\u0442\u0440\u0438\u0442 \u043d\u0430 \u043a\u0440\u043e\u0432\u0430\u0442\u044c"),
      ФИТИЛЬ_СЛЫШИТ("\u0441\u043b\u044b\u0448\u0438\u0442 \u0448\u0438\u043f\u0435\u043d\u0438\u0435"),
      ФИТИЛЬ_ЗА_СТЕНОЙ("\u0441\u043c\u043e\u0442\u0440\u0438\u0442, \u0447\u0442\u043e \u0448\u0438\u043f\u0438\u0442"),
      ФИТИЛЬ_ЗАМЕТИЛ("\u0437\u0430\u043c\u0435\u0442\u0438\u043b \u0434\u0438\u043d\u0430\u043c\u0438\u0442"),
      ФИТИЛЬ_БЕЖИТ("\u0431\u0435\u0436\u0438\u0442 \u043e\u0442 \u0434\u0438\u043d\u0430\u043c\u0438\u0442\u0430"),
      ФИТИЛЬ_ЖДЁТ("\u0436\u0434\u0451\u0442 \u0432\u0437\u0440\u044b\u0432\u0430"),
      ПОСЛЕ_ВЗРЫВА("\u0441\u043c\u043e\u0442\u0440\u0438\u0442 \u043d\u0430 \u043c\u0435\u0441\u0442\u043e \u0432\u0437\u0440\u044b\u0432\u0430"),
      ПОСЛЕ_К_ТЕБЕ("\u043f\u043e\u0432\u043e\u0440\u0430\u0447\u0438\u0432\u0430\u0435\u0442\u0441\u044f \u043a \u0442\u0435\u0431\u0435"),
      КРИПЕР_РВАНУЛ("\u0441\u043c\u043e\u0442\u0440\u0438\u0442, \u0433\u0434\u0435 \u0440\u0432\u0430\u043d\u0443\u043b \u043a\u0440\u0438\u043f\u0435\u0440"),
      ДОСТОЯТЬ("\u0441\u0442\u043e\u0438\u0442"),
      ГОТОВО("");

      final String словами;

      private Ход(String словами) {
         this.словами = словами;
      }
   }
}
