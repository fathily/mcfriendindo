package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.minecraft.class_1308;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_243;

public final class Прислушивается implements Task {
   static final int RANK = 11;
   static final int ДОЛЬШЕ = 120;
   static final int ЗАМИРАЕТ = 25;
   static final int СЛУШАЕТ_ОТ = 20;
   static final int СЛУШАЕТ_ДО = 40;
   private int сказатьВ;
   private boolean сказал;
   static final double ТЫ_ПОШЁЛ = 0.6;
   static final double МЕЖДУ = 1.5;
   static final double ЖМЁТСЯ = 1.2;
   private class_1308 моб;
   private class_243 звук;
   private class_1657 ты;
   private boolean небоится;
   private boolean кончил;
   private int с;
   private class_243 тыГде;
   private int тыПошёлВ;
   private int trip = -1;
   private boolean наМесте;

   public Прислушивается() {
   }

   @Override
   public String name() {
      return "\u043f\u0440\u0438\u0441\u043b\u0443\u0448\u0438\u0432\u0430\u0435\u0442\u0441\u044f";
   }

   @Override
   public String doing() {
      return this.небоится
         ? "\u0432\u0441\u0442\u0430\u043b \u043c\u0435\u0436\u0434\u0443 \u0442\u043e\u0431\u043e\u0439 \u0438 \u0437\u0432\u0443\u043a\u043e\u043c"
         : "\u0436\u043c\u0451\u0442\u0441\u044f \u043a \u0442\u0435\u0431\u0435";
   }

   @Override
   public int rank() {
      return 11;
   }

   @Override
   public boolean claims(BoryaEntity who) {
      return who.tasks().current() == this ? !this.кончил : who.подЗемлёй().услышал(who) != null;
   }

   @Override
   public void begin(BoryaEntity who) {
      this.моб = who.подЗемлёй().взятьУслышанного();
      this.ты = ПодЗемлёй.ты(who);
      this.с = who.field_6012;
      this.кончил = this.моб == null || this.ты == null;
      this.trip = -1;
      this.наМесте = false;
      this.тыПошёлВ = -1;
      if (!this.кончил) {
         who.подЗемлёй().слушает(who, this.моб);
         who.враги().оглянулся(this.моб);
         this.звук = this.моб.method_33571();
         this.небоится = ПодЗемлёй.небоится(who, this.моб);
         this.тыГде = this.ты.method_19538();
         who.stop();
         who.eyes().смотреть(this.звук, false);
         this.сказал = false;
         this.сказатьВ = this.с + 20 + who.method_59922().method_43048(21);
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u043f\u043e\u0434 \u0437\u0435\u043c\u043b\u0451\u0439 \u0441\u043b\u044b\u0448\u0443 \u0437\u043b\u043e\u0433\u043e, \u043d\u0435 \u0432\u0438\u0436\u0443 \u2014 {} \u0432 {} \u0431\u043b: {}",
               new Object[]{
                  this.моб.method_5864().method_5897().getString(),
                  String.format(Locale.ROOT, "%.1f", this.моб.method_5739(who)),
                  this.небоится
                     ? "\u0432\u0441\u0442\u0430\u044e \u043c\u0435\u0436\u0434\u0443 \u0442\u043e\u0431\u043e\u0439 \u0438 \u0437\u0432\u0443\u043a\u043e\u043c"
                     : "\u0436\u043c\u0443\u0441\u044c \u043a \u0442\u0435\u0431\u0435"
               }
            );
      }
   }

   @Override
   public void tick(BoryaEntity who) {
      if (!this.кончил && this.ты != null) {
         who.eyes().бой(this.небоится ? 10 : 15);
         Gaze.at(who, this.звук);
         boolean пошёл = this.ты.method_19538().method_1022(this.тыГде) > 0.6;
         if (пошёл && this.тыПошёлВ < 0) {
            this.тыПошёлВ = who.field_6012;
         }

         if (!this.сказал && (who.field_6012 >= this.сказатьВ || this.тыПошёлВ >= 0 && who.field_6012 - this.тыПошёлВ >= 25)) {
            this.сказал = true;
            long рано = who.подЗемлёй().проВидРано(who, this.моб);
            boolean сказано = рано < 0L && ПодЗемлёй.сказатьПроЗлого(who, this.моб, this, false, this.небоится);
            if (сказано) {
               who.подЗемлёй().проВидСказал(who, this.моб);
            }

            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0434\u043e\u0441\u043b\u0443\u0448\u0430\u043b \u2014 \u0441\u043b\u044b\u0448\u043d\u043e \u0437\u043b\u044b\u0445, \u043d\u0435 \u0432\u0438\u0434\u043d\u044b\u0445: {}{}",
                  who.враги().слышноНевидных(),
                  сказано
                     ? ""
                     : (
                        рано >= 0L
                           ? ", \u043f\u0440\u043e\u043c\u043e\u043b\u0447\u0430\u043b: \u043f\u0440\u043e \u044d\u0442\u043e\u0442 \u0432\u0438\u0434 \u0433\u043e\u0432\u043e\u0440\u0438\u043b "
                              + рано
                              + " \u0441 \u043d\u0430\u0437\u0430\u0434"
                           : ", \u043f\u0440\u043e\u043c\u043e\u043b\u0447\u0430\u043b"
                     )
               );
         }

         if (пошёл) {
            if (who.field_6012 - this.тыПошёлВ >= 25) {
               this.кончил = true;
            }
         } else {
            if (this.trip < 0 && !this.наМесте && who.field_6012 - this.с >= 10) {
               class_2338 место = this.место(who);
               if (место != null && !(who.method_19538().method_1022(class_243.method_24955(место)) <= 0.8)) {
                  who.sendTo(место);
                  this.trip = who.trip();
               } else {
                  this.наМесте = true;
               }
            }
         }
      }
   }

   private class_2338 место(BoryaEntity who) {
      class_243 т = this.ты.method_19538();
      class_243 кЗвуку = this.звук.method_1020(т).method_18805(1.0, 0.0, 1.0);
      if (кЗвуку.method_1033() < 0.001) {
         кЗвуку = who.method_19538().method_1020(т).method_18805(1.0, 0.0, 1.0);
      }

      if (кЗвуку.method_1033() < 0.001) {
         return null;
      } else {
         class_243 точка = т.method_1019(кЗвуку.method_1029().method_1021(this.небоится ? 1.5 : -1.2));
         class_2338 ц = class_2338.method_49638(точка);
         class_2338 лучшая = null;
         double ближе = 1.7976931348623157E308;

         for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
               for (int dz = -1; dz <= 1; dz++) {
                  class_2338 к = ц.method_10069(dx, dy, dz);
                  if (!к.equals(this.ты.method_24515()) && Terrain.standable(who.method_37908(), к, (double)who.method_17682())) {
                     double даль = class_243.method_24955(к).method_1025(точка);
                     if (даль < ближе) {
                        ближе = даль;
                        лучшая = к;
                     }
                  }
               }
            }
         }

         return лучшая;
      }
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончил || this.ты == null || !this.ты.method_5805() || this.моб == null || who.field_6012 - this.с > 120 || who.враги().видит(this.моб);
   }

   @Override
   public void end(BoryaEntity who) {
      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
      }

      if (this.звук != null) {
         Gaze.отпустить(who, this.звук);
      }

      this.моб = null;
      this.ты = null;
      this.trip = -1;
   }
}
