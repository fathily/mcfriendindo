package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.class_1268;
import net.minecraft.class_1657;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3417;
import net.minecraft.class_3419;

final class ИграетСКристаллами implements Task {
   static final int RANK = 11;
   static final int БЕГАЕТ_ТИКОВ = 160;
   static final int ИГРАЕТ_ТИКОВ = 900;
   static final int ФРАЗА_РАЗ_В = 400;
   private ИграетСКристаллами.Как как;
   private class_1657 ты;
   private int с;
   private boolean кончил;
   private int trip = -1;
   private List<class_2338> куда = List.of();
   private int шаг;
   private class_2338 кристалл;
   static final int ТРОГАЕТ_РАЗ = 3;
   private int касаний;
   private final Map<class_2338, Integer> трогал = new HashMap<>();
   static final int ПОМНИТ_ТИКОВ = 1200;
   private int тронетВ;
   static final double ДОСТАЁТ = 2.5;
   static final double ДОШЁЛ_ДОСТАЁТ = 3.0;
   static final double С_ЗАПАСОМ = 2.2;
   private boolean дошёл;
   private final Set<class_2338> недостал = new HashSet<>();
   private int фразаВ;

   ИграетСКристаллами() {
   }

   @Override
   public String name() {
      return "\u0438\u0433\u0440\u0430\u0435\u0442 \u0441 \u043a\u0440\u0438\u0441\u0442\u0430\u043b\u043b\u0430\u043c\u0438";
   }

   @Override
   public String doing() {
      return this.как == ИграетСКристаллами.Как.БЕГАЕТ
         ? "\u0431\u0435\u0433\u0430\u0435\u0442 \u043f\u043e \u043a\u0440\u0438\u0441\u0442\u0430\u043b\u043b\u0430\u043c"
         : "\u0438\u0433\u0440\u0430\u0435\u0442 \u0441 \u043a\u0440\u0438\u0441\u0442\u0430\u043b\u043b\u0430\u043c\u0438";
   }

   @Override
   public int rank() {
      return 11;
   }

   @Override
   public boolean claims(BoryaEntity who) {
      if (who.tasks().current() == this) {
         return !this.кончил;
      } else if (ПодЗемлёй.свободен(who) && !who.bubble().говорит()) {
         class_1657 ты = ПодЗемлёй.ты(who);
         return ты != null && (double)who.method_5739(ты) <= 8.0 && (who.постройки().звенеть(who) || who.постройки().играть(who));
      } else {
         return false;
      }
   }

   @Override
   public void begin(BoryaEntity who) {
      this.ты = ПодЗемлёй.ты(who);
      this.с = who.field_6012;
      this.кончил = this.ты == null;
      this.trip = -1;
      this.шаг = 0;
      this.кристалл = null;
      this.фразаВ = -400;
      if (!this.кончил) {
         if (who.постройки().звенеть(who)) {
            this.как = ИграетСКристаллами.Как.БЕГАЕТ;
            this.звон(who, who.method_24515().method_10074(), 1.0F);
            boolean сказал = Remark.сказать(
               who,
               Lines.ШАХТА_ЖЕОДА,
               this,
               Set.of("\u0437\u0430\u0437\u0432\u0435\u043d\u0435\u043b"),
               Set.of("\u0437\u0430\u0437\u0432\u0435\u043d\u0435\u043b")
            );
            who.met().встретил(Lines.ШАХТА_ЖЕОДА);
            List<class_2338> пол = new ArrayList<>();

            for (class_2338 р : who.постройки().аметист()) {
               class_2338 ноги = р.method_10084();
               if (р.method_10262(who.method_24515()) <= 49.0 && Terrain.standable(who.method_37908(), ноги, (double)who.method_17682())) {
                  пол.add(ноги);
               }
            }

            Collections.shuffle(пол, new Random(who.method_59922().method_43055()));
            this.куда = пол.subList(0, Math.min(5, пол.size()));
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0436\u0435\u043e\u0434\u0430 \u2014 \u0437\u0430\u0437\u0432\u0435\u043d\u0435\u043b\u043e \u043f\u043e\u0434 \u043b\u0430\u043f\u043e\u0439{}, \u0431\u0435\u0433\u0430\u044e: {} \u043c\u0435\u0441\u0442",
                  сказал ? ", \u0441\u043a\u0430\u0437\u0430\u043b" : "",
                  this.куда.size()
               );
            this.дальше(who);
         } else {
            this.как = ИграетСКристаллами.Как.ИГРАЕТ;
            this.трогал.values().removeIf(т -> who.field_6012 - т > 1200 || т > who.field_6012);
            this.касаний = 0;
            this.недостал.clear();
            this.кристалл = this.следующий(who, null);
            this.кончил = this.кристалл == null;
            if (!this.кончил) {
               this.подойти(who);
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0436\u0435\u043e\u0434\u0430 \u2014 \u0442\u044b \u0441\u0442\u043e\u0438\u0448\u044c, \u0438\u0433\u0440\u0430\u044e \u0441 \u043a\u0440\u0438\u0441\u0442\u0430\u043b\u043b\u043e\u043c {}",
                     this.кристалл.method_23854()
                  );
            }
         }
      }
   }

   private void дальше(BoryaEntity who) {
      if (this.шаг >= this.куда.size()) {
         this.кончил = true;
      } else {
         who.hurry(true);
         who.sendTo(this.куда.get(this.шаг++));
         this.trip = who.trip();
      }
   }

   private class_2338 следующий(BoryaEntity who, class_2338 кроме) {
      class_2338 лучший = null;
      int когда = 2147483647;

      for (class_2338 к : who.постройки().кристаллы(who)) {
         int т = this.трогал.getOrDefault(к, -2147483648);
         if (!к.equals(кроме) && !this.недостал.contains(к) && т < когда && this.достать(who, к)) {
            когда = т;
            лучший = к;
         }
      }

      return лучший;
   }

   private boolean достать(BoryaEntity who, class_2338 к) {
      return class_243.method_24953(к).method_1022(who.method_19538()) <= 2.5 || место(who, к) != null;
   }

   private static class_2338 место(BoryaEntity who, class_2338 к) {
      class_243 середина = class_243.method_24953(к);
      return Spots.near(
         who.method_37908(),
         Spots.of(who.method_37908()),
         к,
         1,
         2,
         2,
         2,
         who.method_24515(),
         (double)who.method_17682(),
         где -> class_243.method_24955(где).method_1022(середина) <= 2.2
      );
   }

   private void перейти(BoryaEntity who) {
      this.касаний = 0;
      class_2338 другой = this.следующий(who, this.кристалл);
      if (другой != null) {
         Gaze.отпустить(who, class_243.method_24953(this.кристалл));
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0436\u0435\u043e\u0434\u0430 \u2014 \u043f\u043e\u0442\u0440\u043e\u0433\u0430\u043b {} {} \u0440\u0430\u0437\u0430, \u043a \u0434\u0440\u0443\u0433\u043e\u043c\u0443 \u043a\u0440\u0438\u0441\u0442\u0430\u043b\u043b\u0443 {}",
               new Object[]{this.кристалл.method_23854(), 3, другой.method_23854()}
            );
         this.кристалл = другой;
         who.присесть(false);
         this.подойти(who);
      }
   }

   private void подойти(BoryaEntity who) {
      this.дошёл = false;
      if (class_243.method_24953(this.кристалл).method_1022(who.method_19538()) <= 2.2) {
         who.stop();
         this.дошёл = true;
      } else {
         class_2338 к = место(who, this.кристалл);
         if (к != null && !к.equals(who.method_24515())) {
            who.hurry(false);
            who.sendTo(к);
            this.trip = who.trip();
         } else {
            who.stop();
            this.дошёл = true;
         }
      }
   }

   private void недостать(BoryaEntity who, double даль) {
      this.недостал.add(this.кристалл);
      class_2338 другой = this.следующий(who, this.кристалл);
      McFriend.LOGGER
         .info(
            "\u0411\u043e\u0440\u044f: \u0436\u0435\u043e\u0434\u0430 \u2014 \u0434\u043e \u043a\u0440\u0438\u0441\u0442\u0430\u043b\u043b\u0430 {} \u043d\u0435 \u0434\u043e\u0441\u0442\u0430\u0442\u044c, {} \u0431\u043b; {}",
            new Object[]{
               this.кристалл.method_23854(),
               String.format(Locale.ROOT, "%.2f", даль),
               другой == null
                  ? "\u0434\u0440\u0443\u0433\u0438\u0445 \u043d\u0435\u0442, \u043a\u043e\u043d\u0447\u0438\u043b"
                  : "\u043a \u0434\u0440\u0443\u0433\u043e\u043c\u0443 " + другой.method_23854()
            }
         );
      if (другой == null) {
         this.кончил = true;
      } else {
         Gaze.отпустить(who, class_243.method_24953(this.кристалл));
         this.кристалл = другой;
         this.касаний = 0;
         who.присесть(false);
         this.подойти(who);
      }
   }

   private void звон(BoryaEntity who, class_2338 где, float высота) {
      float какПриХодьбе = 0.5F + who.method_59922().method_43057() * 1.2F;
      who.method_37908().method_8396(null, где, class_3417.field_26941, class_3419.field_15245, 1.0F, 1.0F);
      who.method_37908().method_8396(null, где, class_3417.field_26980, class_3419.field_15245, 1.3F, какПриХодьбе);
      McFriend.LOGGER
         .info(
            "\u0411\u043e\u0440\u044f: \u0436\u0435\u043e\u0434\u0430 \u2014 \u0448\u0430\u0433 \u043f\u043e \u0430\u043c\u0435\u0442\u0438\u0441\u0442\u0443 \u0438 \u0437\u0432\u043e\u043d \u0432 {} ({}), \u0432\u044b\u0441\u043e\u0442\u0430 {}",
            new Object[]{
               где.method_23854(),
               this.как == ИграетСКристаллами.Как.БЕГАЕТ
                  ? "\u0431\u0435\u0433\u0430\u0435\u0442"
                  : "\u0442\u0440\u043e\u0433\u0430\u0435\u0442 \u043b\u0430\u043f\u043e\u0439",
               String.format(Locale.ROOT, "%.2f", какПриХодьбе)
            }
         );
   }

   @Override
   public void tick(BoryaEntity who) {
      if (!this.кончил && this.ты != null) {
         if (!this.ты.method_5805() || (double)who.method_5739(this.ты) > 8.0) {
            this.кончил = true;
         } else if (this.как == ИграетСКристаллами.Как.БЕГАЕТ) {
            class_2680 под = who.method_37908().method_8320(who.method_24515().method_10074());
            if (who.field_6012 % 6 == 0 && (под.method_27852(class_2246.field_27159) || под.method_27852(class_2246.field_27160))) {
               this.звон(who, who.method_24515().method_10074(), 0.6F + who.method_59922().method_43057() * 1.2F);
            }

            if (who.trip() != this.trip || who.цельХода() == null) {
               this.дальше(who);
            }

            if (who.field_6012 - this.с > 160) {
               this.кончил = true;
            }
         } else if (who.постройки().тыУЖеоды(who) && who.field_6012 - this.с <= 900 && Постройки.кристалл(who.method_37908().method_8320(this.кристалл))) {
            class_243 точка = class_243.method_24953(this.кристалл);
            Gaze.at(who, точка);
            class_243 глядит = who.eyes().точка();
            if (глядит == null || глядит.method_1025(точка) > 1.0E-4) {
               who.eyes().смотреть(точка, false);
            }

            double даль = точка.method_1022(who.method_19538());
            if (даль > 2.5) {
               if (!this.дошёл && who.trip() == this.trip && who.цельХода() != null) {
                  return;
               }

               this.дошёл = true;
               if (даль > 3.0) {
                  this.недостать(who, даль);
                  return;
               }
            }

            who.присесть(true);
            if (who.field_6012 >= this.тронетВ) {
               this.тронетВ = who.field_6012 + 25 + who.method_59922().method_43048(25);
               who.method_6104(class_1268.field_5808);
               this.звон(who, this.кристалл, 0.5F + who.method_59922().method_43057() * 1.5F);
               if (who.field_6012 - this.фразаВ >= 400 && !who.bubble().говорит()) {
                  who.смотретьПокаГоворит(точка, this);
                  if (Remark.сказать(who, Lines.ШАХТА_ЖЕОДА_ИГРАЕТ, this)) {
                     this.фразаВ = who.field_6012;
                  }
               }

               this.трогал.put(this.кристалл, who.field_6012);
               if (++this.касаний >= 3) {
                  this.перейти(who);
               }
            }
         } else {
            this.кончил = true;
         }
      }
   }

   @Override
   public void end(BoryaEntity who) {
      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
      }

      who.присесть(false);
      if (this.кристалл != null) {
         Gaze.отпустить(who, class_243.method_24953(this.кристалл));
      }

      this.trip = -1;
      this.ты = null;
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончил || this.ты == null;
   }

   private static enum Как {
      БЕГАЕТ,
      ИГРАЕТ;

      private Как() {
      }
   }
}
