package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.class_1268;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2609;
import net.minecraft.class_3218;
import net.minecraft.class_3417;
import net.minecraft.class_3419;

final class Плавильня {
   static final double ВПЛОТНУЮ = 2.0;
   static final int ДОЙТИ = 1200;
   static final int СМОТРЕТЬ = 10;
   private final class_2338 печка;
   private Плавильня.Шаг шаг = Плавильня.Шаг.ИДТИ;
   private int тиков;
   private int trip = -1;
   private long идтиНеРаньше;
   private long дойтиДо = -1L;
   private int неВышло;
   String почему = "";

   Плавильня(class_2338 печка) {
      this.печка = печка.method_10062();
   }

   Плавильня.Шаг шаг() {
      return this.шаг;
   }

   boolean тик(BoryaEntity who, class_3218 мир, Object чья) {
      if (this.шаг != Плавильня.Шаг.ГОТОВО && this.шаг != Плавильня.Шаг.НЕ_ВЫШЛО) {
         ЗапасЖелеза ж = who.запасЖелеза();
         class_2609 печь = Печка.тут(мир, this.печка);
         if (печь == null) {
            return this.кончить(who, Плавильня.Шаг.НЕ_ВЫШЛО, "\u043f\u0435\u0447\u043a\u0438 \u043d\u0435\u0442");
         } else if (ж.долг() > 0) {
            return this.кончить(who, Плавильня.Шаг.ГОТОВО, "\u0442\u044b \u0437\u0430\u0431\u0440\u0430\u043b \u0438\u0437 \u043f\u0435\u0447\u043a\u0438");
         } else if (who.отвечает()) {
            return false;
         } else {
            class_243 центр = class_243.method_24953(this.печка);
            switch (this.шаг) {
               case ИДТИ:
                  if (this.дойтиДо < 0L) {
                     this.дойтиДо = мир.method_8510() + 1200L;
                  }

                  if (this.подойти(who, мир)) {
                     if (this.trip >= 0 && who.trip() == this.trip) {
                        who.stop();
                     }

                     this.trip = -1;
                     this.шаг = Плавильня.Шаг.ПОВЕРНУТЬСЯ;
                     this.тиков = 0;
                  } else if (this.неВышло >= 3 || мир.method_8510() > this.дойтиДо) {
                     return this.кончить(who, Плавильня.Шаг.НЕ_ВЫШЛО, "\u043d\u0435 \u0434\u043e\u0448\u0451\u043b \u0434\u043e \u043f\u0435\u0447\u043a\u0438");
                  }
                  break;
               case ПОВЕРНУТЬСЯ:
                  Gaze.глазами(who, центр);
                  if (++this.тиков >= 6 && (Gaze.вбокДо(who, центр) <= 15.0 || this.тиков >= 30)) {
                     this.шаг = Плавильня.Шаг.ПОЛОЖИТЬ;
                     this.тиков = 0;
                  }
                  break;
               case ПОЛОЖИТЬ:
                  Gaze.глазами(who, центр);
                  ж.пересчитать();
                  ЖелезныеВещи.Расклад р = ж.расклад(who, мир);
                  int кладу = Math.min(Math.max(0, р.наЦель - р.слитков - р.вПечке), р.сырья);
                  if (кладу > 0) {
                     if (ж.плавит() == null) {
                        if (!Печка.свободна(мир, this.печка)) {
                           return this.кончить(who, Плавильня.Шаг.НЕ_ВЫШЛО, "\u043f\u0435\u0447\u043a\u0430 \u0437\u0430\u043d\u044f\u0442\u0430");
                        }

                        ж.начать(мир, this.печка);
                     }

                     boolean хватит = Печка.топить(who, мир, печь, Печка.руды(печь) + кладу);
                     if (!хватит && Печка.огня(мир, печь) <= 0) {
                        if (ж.моёВПечке() <= 0) {
                           ж.кончить();
                        }

                        return this.кончить(who, Плавильня.Шаг.НЕ_ВЫШЛО, "\u0442\u043e\u043f\u0438\u0442\u044c \u043d\u0435\u0447\u0435\u043c");
                     }

                     int легло = Печка.положитьРуду(who, печь, кладу);
                     ж.положилРуды(мир, легло);
                     who.method_6104(class_1268.field_5808);
                     мир.method_8396(null, this.печка, class_3417.field_14574, class_3419.field_15245, 0.5F, 1.3F);
                     McFriend.LOGGER
                        .info(
                           "\u0411\u043e\u0440\u044f: \u0436\u0435\u043b\u0435\u0437\u043e \u2014 \u043f\u043e\u043b\u043e\u0436\u0438\u043b \u0432 \u043f\u0435\u0447\u043a\u0443 {} \u0441\u044b\u0440\u044c\u044f {} (\u0445\u043e\u0442\u0435\u043b {}), \u043e\u0433\u043d\u044f \u0445\u0432\u0430\u0442\u0430\u0435\u0442: {}",
                           new Object[]{this.печка.method_23854(), легло, кладу, хватит}
                        );
                  }

                  if (ж.плавит() == null) {
                     return this.кончить(who, Плавильня.Шаг.ГОТОВО, "\u043f\u043b\u0430\u0432\u0438\u0442\u044c \u043d\u0435\u0447\u0435\u0433\u043e");
                  }

                  this.шаг = Плавильня.Шаг.СТОЯТЬ;
                  this.тиков = 0;
                  break;
               case СТОЯТЬ:
                  Gaze.глазами(who, центр);
                  this.тиков++;
                  if (this.тиков == 30 && !ж.сказалУПечки()) {
                     ж.сказалУПечки(true);
                     Remark.сказать(who, Lines.ПЕЧКА_ЖДЁТ, чья);
                  }

                  if (this.тиков % 10 != 0) {
                     return false;
                  }

                  if (ж.топливаЗабрали() > 0) {
                     int было = Печка.огня(мир, печь);
                     boolean хватит = Печка.топить(who, мир, печь, Печка.руды(печь));
                     boolean подложил = Печка.огня(мир, печь) > было;
                     if (подложил) {
                        Remark.сказать(who, Lines.ПЕЧКА_ТОПЛИВО, чья);
                        who.method_6104(class_1268.field_5808);
                        if (хватит) {
                           ж.топливоПодложил();
                        }
                     } else if (хватит) {
                        ж.топливоПодложил();
                     } else if (Печка.огня(мир, печь) <= 0) {
                        ж.долгЗаТопливо();
                        return this.кончить(
                           who,
                           Плавильня.Шаг.ГОТОВО,
                           "\u0442\u043e\u043f\u043b\u0438\u0432\u043e \u0437\u0430\u0431\u0440\u0430\u043b\u0438, \u0442\u043e\u043f\u0438\u0442\u044c \u043d\u0435\u0447\u0435\u043c"
                        );
                     }
                  }

                  int руды = Печка.руды(печь);
                  int готово = Math.min(Печка.слитков(печь), ж.моёВПечке());
                  if (руды > 0 && Печка.огня(мир, печь) <= 0 && !Печка.топить(who, мир, печь, руды) && Печка.огня(мир, печь) <= 0 && готово <= 0) {
                     return this.кончить(
                        who,
                        Плавильня.Шаг.НЕ_ВЫШЛО,
                        "\u043e\u0433\u043e\u043d\u044c \u043f\u043e\u0433\u0430\u0441, \u0442\u043e\u043f\u0438\u0442\u044c \u043d\u0435\u0447\u0435\u043c"
                     );
                  }

                  ЖелезныеВещи.Расклад рx = ж.расклад(who, мир);
                  boolean хватает = рx.первойЖдёт > 0 && готово + рx.слитковПодНеё >= рx.первойЖдёт;
                  boolean всё = руды <= 0 || ж.моёВПечке() <= готово;
                  if (готово > 0 && (хватает || всё)) {
                     int взял = Печка.взятьСлитки(who, печь, готово);
                     ж.забралСлитки(мир, взял);
                     who.method_6104(class_1268.field_5808);
                     мир.method_8396(null, who.method_24515(), class_3417.field_15197, class_3419.field_15254, 0.3F, 1.2F);
                     McFriend.LOGGER
                        .info(
                           "\u0411\u043e\u0440\u044f: \u0436\u0435\u043b\u0435\u0437\u043e \u2014 \u0432\u0437\u044f\u043b \u0438\u0437 \u043f\u0435\u0447\u043a\u0438 {} \u0441\u043b\u0438\u0442\u043a\u043e\u0432, \u0432 \u043f\u0435\u0447\u043a\u0435 \u043c\u043e\u0435\u0433\u043e \u0435\u0449\u0451 {}",
                           взял,
                           ж.моёВПечке()
                        );
                     return this.кончить(who, Плавильня.Шаг.ГОТОВО, "");
                  }

                  if (готово <= 0 && всё) {
                     ж.кончить();
                     return this.кончить(who, Плавильня.Шаг.ГОТОВО, "\u0432 \u043f\u0435\u0447\u043a\u0435 \u043c\u043e\u0435\u0433\u043e \u043d\u0435\u0442");
                  }

                  if (рx.естьСейчас()) {
                     return this.кончить(who, Плавильня.Шаг.ГОТОВО, "");
                  }
            }

            return false;
         }
      } else {
         return true;
      }
   }

   private boolean кончить(BoryaEntity who, Плавильня.Шаг чем, String почему) {
      this.почему = почему;
      this.шаг = чем;
      this.бросить(who);
      if (!почему.isEmpty()) {
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0436\u0435\u043b\u0435\u0437\u043e \u2014 \u0443 \u043f\u0435\u0447\u043a\u0438 {}: {}",
               this.печка.method_23854(),
               почему
            );
      }

      return true;
   }

   void бросить(BoryaEntity who) {
      Gaze.отпустить(who, class_243.method_24953(this.печка));
      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
      }

      this.trip = -1;
   }

   private boolean подойти(BoryaEntity who, class_3218 мир) {
      double dx = who.method_23317() - ((double)this.печка.method_10263() + 0.5);
      double dz = who.method_23321() - ((double)this.печка.method_10260() + 0.5);
      if (Math.hypot(dx, dz) <= 2.0 && Math.abs(who.method_23318() - (double)this.печка.method_10264()) < 2.5) {
         return true;
      } else {
         long сейчас = мир.method_8510();
         boolean идёт = this.trip >= 0 && who.trip() == this.trip;
         if (!идёт && сейчас >= this.идтиНеРаньше) {
            class_2338 куда = ДеревянныеВещи.гдеВстать(мир, who, this.печка);
            if (куда != null && who.sendTo(куда)) {
               this.trip = who.trip();
            } else {
               this.неВышло++;
            }

            this.идтиНеРаньше = сейчас + 20L;
         }

         return false;
      }
   }

   static enum Шаг {
      ИДТИ,
      ПОВЕРНУТЬСЯ,
      ПОЛОЖИТЬ,
      СТОЯТЬ,
      ГОТОВО,
      НЕ_ВЫШЛО;

      private Шаг() {
      }
   }
}
