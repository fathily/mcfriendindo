package net.donila.friend.task;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1935;
import net.minecraft.class_2338;
import net.minecraft.class_3218;

public final class РудуТебе implements Task {
   static final int RANK = 12;
   static final double БЛИЖЕ = 2.5;
   static final int ДОЛЬШЕ = 300;
   static final long ПРОСЬБА_ЖИВЁТ = 600L;
   private class_1657 ты;
   private int с;
   private final Посылка посылка = new Посылка();
   private int trip = -1;
   private boolean кончил;

   public РудуТебе() {
   }

   @Override
   public String name() {
      return "\u043e\u0442\u0434\u0430\u0451\u0442 \u0441\u0432\u043e\u044e \u0440\u0443\u0434\u0443";
   }

   @Override
   public String doing() {
      return "\u043d\u0435\u0441\u0451\u0442 \u0442\u0435\u0431\u0435 \u0441\u0432\u043e\u044e \u0440\u0443\u0434\u0443";
   }

   @Override
   public int rank() {
      return 12;
   }

   @Override
   public boolean claims(BoryaEntity who) {
      if (who.tasks().current() == this) {
         return !this.кончил;
      } else {
         Кирка к = who.кирка();
         return к.рудуТебеВ >= 0L
            && who.method_37908().method_8510() - к.рудуТебеВ <= 600L
            && !who.method_6113()
            && !who.вОбмороке()
            && к.рудуТебе(who) != null;
      }
   }

   @Override
   public void begin(BoryaEntity who) {
      this.ты = who.кирка().рудуТебе(who);
      this.с = who.field_6012;
      this.посылка.сброс();
      this.trip = -1;
      this.кончил = this.ты == null || who.кирка().своя(who).isEmpty();
      who.кирка().рудуТебеВ = -1L;
      if (!this.кончил) {
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u00ab\u041e\u0442\u0434\u0430\u0439 \u043c\u043d\u0435 \u0440\u0443\u0434\u0443\u00bb \u2014 \u043d\u0435\u0441\u0443 \u0442\u0435\u0431\u0435 \u0441\u0432\u043e\u044e \u0440\u0443\u0434\u0443: {}",
               who.кирка().своя(who)
            );
      }
   }

   @Override
   public void tick(BoryaEntity who) {
      if (!this.кончил && this.ты != null) {
         boolean долго = who.field_6012 - this.с > 300;
         if (!((double)who.method_5739(this.ты) <= 2.5) && (!долго || !((double)who.method_5739(this.ты) <= 5.0))) {
            if (долго) {
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u00ab\u041e\u0442\u0434\u0430\u0439 \u043c\u043d\u0435 \u0440\u0443\u0434\u0443\u00bb \u2014 \u0434\u043e \u0442\u0435\u0431\u044f \u043d\u0435 \u0434\u043e\u0448\u0451\u043b, \u0440\u0443\u0434\u0430 \u043f\u043e\u043a\u0430 \u0443 \u043c\u0435\u043d\u044f"
                  );
               this.кончил = true;
            } else {
               if (this.посылка.пора(who, this.ты.method_19538(), 2.0)) {
                  class_2338 к = Spots.near(
                     who.method_37908(), Spots.of(who.method_37908()), this.ты.method_24515(), 1, 2, 2, 2, who.method_24515(), (double)who.method_17682()
                  );
                  this.посылка.кТебе(who, к != null ? к : this.ты.method_24515(), this.ты.method_19538(), 2.0);
                  this.trip = who.trip();
               }
            }
         } else {
            who.stop();
            Gaze.at(who, this.ты.method_33571());
            this.кинуть(who);
            this.кончил = true;
         }
      }
   }

   private void кинуть(BoryaEntity who) {
      Кирка к = who.кирка();
      int кинул = 0;
      Map<class_1792, Integer> отдаёт = new LinkedHashMap<>(к.своя(who));
      int себе = ЖелезныеВещи.оставитьСебе(who, отдаёт);

      for (Entry<class_1792, Integer> е : отдаёт.entrySet()) {
         int осталось = е.getValue();

         while (осталось > 0) {
            class_1799 взял = Toss.take(who.bag(), new class_1799((class_1935)е.getKey()), Math.min(осталось, е.getKey().method_7882()));
            if (взял.method_7960()) {
               break;
            }

            осталось -= взял.method_7947();
            кинул += взял.method_7947();
            к.отдал(е.getKey(), взял.method_7947());
            Toss.подНоги(who, взял, this.ты.method_19538());
         }
      }

      if (кинул > 0) {
         Remark.сказать(who, Lines.ШАХТА_ОТДАЛ_РУДУ, null);
      }

      if (себе > 0) {
         Remark.сказать(who, Lines.ШАХТА_ОСТАВИЛ_СЕБЕ, null);
      }

      McFriend.LOGGER
         .info(
            "\u0411\u043e\u0440\u044f: \u00ab\u041e\u0442\u0434\u0430\u0439 \u043c\u043d\u0435 \u0440\u0443\u0434\u0443\u00bb \u2014 \u043a\u0438\u043d\u0443\u043b \u0442\u0435\u0431\u0435 {} \u0448\u0442., \u0441\u0435\u0431\u0435 \u043e\u0441\u0442\u0430\u0432\u0438\u043b {}",
            кинул,
            себе
         );
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончил || this.ты == null || !this.ты.method_5805();
   }

   @Override
   public void end(BoryaEntity who) {
      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
      }

      Gaze.отпустить(who, this.ты != null ? this.ты.method_33571() : null);
      this.ты = null;
      this.trip = -1;
   }

   public static void нажал(BoryaEntity who, class_1657 ты) {
      if (who.method_37908() instanceof class_3218 мир) {
         who.кирка().рудуТебеВ = мир.method_8510();
         who.кирка().рудуТебеКому = ты.method_5667();
      }
   }
}
