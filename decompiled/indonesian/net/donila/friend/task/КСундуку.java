package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_3218;

final class КСундуку {
   static final int ДОЙТИ_ДОЛЬШЕ = 1200;
   static final int У_СУНДУКА = 10;
   static final int СУНДУКОВ = 4;
   private final double даль;
   private class_2338 сундук;
   private class_2338 открыт;
   private boolean уСундука;
   private boolean переложил;
   private long паузаДо;
   private long шагС;
   private int trip = -1;
   private class_2338 послан;
   private long идтиНеРаньше;
   private int неВышло;
   private double дальПослал = 1.7976931348623157E308;
   private int сундуков;
   int положено;

   КСундуку(double даль) {
      this.даль = даль;
   }

   void начать(BoryaEntity who, class_2338 сундук, long сейчас) {
      this.сундук = сундук;
      this.шагС = сейчас;
      this.уСундука = false;
      this.переложил = false;
      this.trip = -1;
      this.послан = null;
      this.идтиНеРаньше = 0L;
      this.неВышло = 0;
      this.дальПослал = 1.7976931348623157E308;
      this.сундуков = 1;
      this.положено = 0;
   }

   class_2338 сундук() {
      return this.сундук;
   }

   КСундуку.Итог тик(BoryaEntity who, class_3218 мир, long сейчас) {
      if (!Лишнее.цел(мир, this.сундук)) {
         return this.следующий(who, мир, сейчас) ? КСундуку.Итог.ИДЁТ : КСундуку.Итог.ГОТОВО;
      } else if (!this.уСундука) {
         if (!this.подойти(who, this.сундук, 1.8)) {
            if (сейчас - this.шагС <= 1200L && this.неВышло < 3) {
               return КСундуку.Итог.ИДЁТ;
            } else {
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u044c \u2014 \u0434\u043e \u0441\u0443\u043d\u0434\u0443\u043a\u0430 {} \u043d\u0435 \u0434\u043e\u0448\u0451\u043b",
                     this.сундук.method_23854()
                  );
               return КСундуку.Итог.НЕ_ДОШЁЛ;
            }
         } else {
            this.стоп(who);
            Box.open(мир, this.сундук);
            this.открыт = this.сундук;
            Gaze.глазами(who, class_243.method_24953(this.сундук));
            this.уСундука = true;
            this.паузаДо = сейчас + 10L;
            return КСундуку.Итог.ИДЁТ;
         }
      } else {
         Gaze.глазами(who, class_243.method_24953(this.сундук));
         if (сейчас < this.паузаДо) {
            return КСундуку.Итог.ИДЁТ;
         } else if (!this.переложил) {
            class_1263 ящик = Box.at(мир, this.сундук);
            int n = ящик == null ? 0 : Лишнее.положить(who, ящик);
            this.положено += n;
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u044c \u2014 \u043f\u043e\u043b\u043e\u0436\u0438\u043b \u043b\u0438\u0448\u043d\u0435\u0435 \u0432 \u0441\u0443\u043d\u0434\u0443\u043a {}: {} \u0448\u0442., \u043b\u0438\u0448\u043d\u0435\u0433\u043e \u043e\u0441\u0442\u0430\u043b\u043e\u0441\u044c \u043c\u0435\u0441\u0442 {}",
                  new Object[]{this.сундук.method_23854(), n, Лишнее.мест(who)}
               );
            who.method_6104(class_1268.field_5808);
            this.переложил = true;
            this.паузаДо = сейчас + 10L;
            return КСундуку.Итог.ИДЁТ;
         } else {
            this.закрыть(мир);
            return this.следующий(who, мир, сейчас) ? КСундуку.Итог.ИДЁТ : КСундуку.Итог.ГОТОВО;
         }
      }
   }

   private boolean следующий(BoryaEntity who, class_3218 мир, long сейчас) {
      if (this.сундуков < 4 && Лишнее.мест(who) != 0) {
         class_2338 другой = Лишнее.сундук(who, мир, this.даль);
         if (другой == null) {
            return false;
         } else {
            int было = this.сундуков;
            int положено = this.положено;
            this.начать(who, другой, сейчас);
            this.сундуков = было + 1;
            this.положено = положено;
            return true;
         }
      } else {
         return false;
      }
   }

   boolean подойти(BoryaEntity who, class_2338 куда, double близко) {
      double dx = who.method_23317() - ((double)куда.method_10263() + 0.5);
      double dz = who.method_23321() - ((double)куда.method_10260() + 0.5);
      if (Math.hypot(dx, dz) <= близко && Math.abs(who.method_23318() - (double)куда.method_10264()) < 2.5) {
         return true;
      } else {
         boolean идёт = this.trip >= 0 && who.trip() == this.trip;
         boolean ушла = this.послан == null || this.послан.method_10262(куда) > 9.0;
         long сейчас = who.method_37908().method_8510();
         if ((!идёт || ушла) && сейчас >= this.идтиНеРаньше) {
            double даль = Math.hypot(dx, dz);
            if (!идёт && !ушла && this.trip >= 0 && даль > this.дальПослал - 1.0) {
               this.неВышло++;
            }

            if (who.sendTo(куда)) {
               this.trip = who.trip();
               this.послан = куда.method_10062();
            } else {
               this.неВышло++;
            }

            this.дальПослал = даль;
            this.идтиНеРаньше = сейчас + 20L;
         }

         return false;
      }
   }

   void заново(long сейчас) {
      this.trip = -1;
      this.послан = null;
      this.идтиНеРаньше = 0L;
      this.неВышло = 0;
      this.дальПослал = 1.7976931348623157E308;
      this.шагС = сейчас;
   }

   boolean неВышло(long сейчас) {
      return сейчас - this.шагС > 1200L || this.неВышло >= 3;
   }

   void стоп(BoryaEntity who) {
      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
      }

      this.trip = -1;
   }

   void закрыть(class_3218 мир) {
      if (this.открыт != null) {
         Box.close(мир, this.открыт);
         this.открыт = null;
      }
   }

   static enum Итог {
      ИДЁТ,
      ГОТОВО,
      НЕ_ДОШЁЛ;

      private Итог() {
      }
   }
}
