package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_243;
import net.minecraft.class_4050;

public final class Fallen implements Task {
   static final int RANK = 100;

   public Fallen() {
   }

   @Override
   public String name() {
      return "\u0431\u0435\u0437 \u0441\u043e\u0437\u043d\u0430\u043d\u0438\u044f";
   }

   @Override
   public int rank() {
      return 100;
   }

   @Override
   public String doing() {
      return "\u043b\u0435\u0436\u0438\u0442, \u0437\u0434\u043e\u0440\u043e\u0432\u044c\u0435 \u043a\u043e\u043d\u0447\u0438\u043b\u043e\u0441\u044c";
   }

   @Override
   public boolean claims(BoryaEntity who) {
      return who.погиб();
   }

   @Override
   public void begin(BoryaEntity who) {
      who.stop();
      who.bubble().спит(true);
      who.eyes().отпустить();
      who.method_18380(class_4050.field_18078);
   }

   @Override
   public void tick(BoryaEntity who) {
      if (!who.method_41328(class_4050.field_18078)) {
         who.method_18380(class_4050.field_18078);
      }

      class_243 v = who.method_18798();
      who.method_18800(0.0, v.field_1351, 0.0);
      who.method_5646();
      who.method_5855(who.method_5748());
   }

   @Override
   public void end(BoryaEntity who) {
      if (!who.погиб()) {
         who.method_18380(class_4050.field_18076);
         who.bubble().спит(false);
      }
   }

   @Override
   public boolean done(BoryaEntity who) {
      return !who.погиб();
   }
}
