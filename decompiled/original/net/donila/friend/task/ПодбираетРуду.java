package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1542;

public final class ПодбираетРуду implements Task {
   static final int RANK = 11;
   static final int ДОЛЬШЕ = 300;
   private class_1542 что;
   private int с;
   private final Посылка посылка = new Посылка();

   public ПодбираетРуду() {
   }

   @Override
   public String name() {
      return "\u043f\u043e\u0434\u0431\u0438\u0440\u0430\u0435\u0442 \u0442\u0432\u043e\u044e \u0440\u0443\u0434\u0443";
   }

   @Override
   public String doing() {
      return "\u0438\u0434\u0451\u0442 \u0437\u0430 \u0440\u0443\u0434\u043e\u0439";
   }

   @Override
   public int rank() {
      return 11;
   }

   @Override
   public boolean claims(BoryaEntity who) {
      return who.tasks().current() == this ? this.что != null && this.что.method_5805() : who.подЗемлёй().обронил() != null && ПодЗемлёй.свободен(who);
   }

   @Override
   public void begin(BoryaEntity who) {
      this.что = who.подЗемлёй().обронил();
      this.с = who.field_6012;
      this.посылка.сброс();
      if (this.что != null) {
         class_1542 вещь = this.что;
         who.хочу("\u0442\u0432\u043e\u044f \u0440\u0443\u0434\u0430", лежит -> лежит == вещь, who.method_37908().method_8510() + 300L + 40L);
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u043f\u043e\u0434 \u0437\u0435\u043c\u043b\u0451\u0439 \u2014 \u0442\u044b \u043e\u0431\u0440\u043e\u043d\u0438\u043b \u0440\u0443\u0434\u0443 ({}), \u043f\u043e\u0434\u0431\u0435\u0440\u0443: {}",
               вещь.method_6983().method_7964().getString(),
               вещь.method_24515().method_23854()
            );
      }
   }

   @Override
   public void tick(BoryaEntity who) {
      if (this.что != null && this.что.method_5805()) {
         Gaze.глазами(who, this.что);
         if (Pickup.достаёт(who, this.что)) {
            who.stop();
         } else {
            this.посылка.к(who, this.что.method_24515(), this.что.method_19538(), 1.5);
         }
      }
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.что == null || !this.что.method_5805() || who.field_6012 - this.с > 300;
   }

   @Override
   public void end(BoryaEntity who) {
      who.stop();
      who.неХочу("\u0442\u0432\u043e\u044f \u0440\u0443\u0434\u0430");
      if (this.что != null) {
         Gaze.отпустить(who, this.что);
         if (this.что.method_5805() && who.field_6012 - this.с > 300) {
            who.подЗемлёй().недостал(this.что);
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u043f\u043e\u0434 \u0437\u0435\u043c\u043b\u0451\u0439 \u2014 \u0442\u0432\u043e\u044e \u0440\u0443\u0434\u0443 \u043d\u0435 \u0434\u043e\u0441\u0442\u0430\u0442\u044c, \u043e\u0441\u0442\u0430\u0432\u043b\u044f\u044e: {}",
                  this.что.method_24515().method_23854()
               );
         }
      }

      this.что = null;
   }
}
