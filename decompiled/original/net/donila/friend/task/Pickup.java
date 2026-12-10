package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mind.Settings;
import net.minecraft.class_1542;
import net.minecraft.class_2338;

public final class Pickup implements Task {
   static final int RANK = 3;
   static final double ДАЛЬ = 8.0;
   static final int ДОЛЬШЕ = 200;
   static final int ПЕРЕПОСЛАТЬ = 20;
   private class_1542 что;
   private int с;
   private int послалВ;
   private boolean дотянулся;
   private class_2338 куда;

   public Pickup() {
   }

   @Override
   public String name() {
      return "\u043f\u043e\u0434\u043d\u0438\u043c\u0430\u0435\u0442, \u0447\u0442\u043e \u0442\u044b \u0431\u0440\u043e\u0441\u0438\u043b";
   }

   @Override
   public int rank() {
      return 3;
   }

   @Override
   public boolean claims(BoryaEntity who) {
      class_1542 e = who.брошеноМне();
      return e != null && лежит(e) && !достаёт(who, e) && (double)e.method_5739(who) <= 8.0 && !who.method_6113() && !who.цветокМусор(e);
   }

   @Override
   public void begin(BoryaEntity who) {
      this.что = who.брошеноМне();
      this.с = who.field_6012;
      this.послалВ = -1073741824;
      this.дотянулся = false;
      this.куда = null;
   }

   @Override
   public void tick(BoryaEntity who) {
      if (this.что != null && this.что.method_5805()) {
         Gaze.глазами(who, this.что);
         if (достаёт(who, this.что)) {
            if (!this.дотянулся) {
               this.дотянулся = true;
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0434\u043e\u0442\u044f\u043d\u0443\u043b\u0441\u044f \u0434\u043e {} \u2014 \u0436\u0434\u0443, \u043a\u043e\u0433\u0434\u0430 \u043c\u043e\u0436\u043d\u043e \u043f\u043e\u0434\u043d\u044f\u0442\u044c",
                     this.что.method_6983().method_7964().getString()
                  );
            }

            who.stop();
         } else {
            if (who.field_6012 - this.послалВ >= 20 && (who.цельХода() == null || this.куда == null || this.что.method_24515().method_10262(this.куда) > 2.25)) {
               this.куда = this.что.method_24515();
               boolean пошёл = who.sendTo(this.куда);
               this.послалВ = who.field_6012;
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0438\u0434\u0443 \u0437\u0430 {}, \u0434\u043e \u043d\u0435\u0451 {} \u0431\u043b{}",
                     new Object[]{
                        this.что.method_6983().method_7964().getString(),
                        String.format(Locale.ROOT, "%.1f", this.что.method_5739(who)),
                        пошёл ? "" : " \u2014 \u043d\u043e\u0433\u0438 \u043d\u0435 \u043f\u043e\u0448\u043b\u0438"
                     }
                  );
            }
         }
      }
   }

   @Override
   public void end(BoryaEntity who) {
      who.stop();
      Gaze.отпустить(who, this.что);
      if (this.что != null && this.что.method_5805() && who.field_6012 - this.с > 200) {
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0437\u0430 {} \u043d\u0435 \u0434\u043e\u0448\u0451\u043b \u0437\u0430 10 \u0441 (\u0434\u043e \u043d\u0435\u0451 {} \u0431\u043b{}), \u0431\u0440\u043e\u0441\u0430\u044e",
               new Object[]{
                  this.что.method_6983().method_7964().getString(),
                  String.format(Locale.ROOT, "%.1f", this.что.method_5739(who)),
                  this.дотянулся ? ", \u0434\u043e\u0442\u044f\u0433\u0438\u0432\u0430\u043b\u0441\u044f" : ""
               }
            );
         who.броски().недойти(this.что);
      }

      this.что = null;
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.что == null || !this.что.method_5805() || who.field_6012 - this.с > 200 || (double)this.что.method_5739(who) > 12.0;
   }

   @Override
   public String doing() {
      return "\u0438\u0434\u0451\u0442 \u0437\u0430 \u0432\u0435\u0449\u044c\u044e";
   }

   static boolean лежит(class_1542 e) {
      return e.method_24828() || e.method_18798().method_1027() < 0.01;
   }

   static boolean достаёт(BoryaEntity who, class_1542 e) {
      double рука = Settings.get().pickupReach();
      return who.method_5829().method_1009(рука, 0.5, рука).method_994(e.method_5829());
   }
}
