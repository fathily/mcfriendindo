package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_243;
import net.minecraft.class_3218;

public final class ГрустьОКирке implements Task {
   static final int RANK = 12;
   static final long НЕ_МЕНЬШЕ = 60L;
   static final long НЕ_ДОЛЬШЕ = 120L;
   private long с;
   private boolean кончил;
   private class_243 рука;

   public ГрустьОКирке() {
   }

   @Override
   public String name() {
      return "\u0433\u0440\u0443\u0441\u0442\u0438\u0442 \u043e \u043a\u0438\u0440\u043a\u0435 \u0445\u043e\u0437\u044f\u0439\u043a\u0438";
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
         if (who.method_37908() instanceof class_3218 мир && who.кирка().грустьДо > мир.method_8510() && !who.method_5799()) {
            return true;
         }

         return false;
      }
   }

   @Override
   public void begin(BoryaEntity who) {
      this.с = who.method_37908().method_8510();
      this.кончил = false;
      who.stop();
      this.рука = УчитсяКопать.гдеРука(who);
      who.eyes().смотреть(this.рука, false);
      McFriend.LOGGER
         .info(
            "\u0411\u043e\u0440\u044f: \u043a\u0438\u0440\u043a\u0430 \u0445\u043e\u0437\u044f\u0439\u043a\u0438 \u0441\u043b\u043e\u043c\u0430\u043b\u0430\u0441\u044c \u2014 \u0441\u0442\u043e\u044e, \u0433\u0440\u0443\u0449\u0443"
         );
   }

   @Override
   public void tick(BoryaEntity who) {
      long сейчас = who.method_37908().method_8510();
      who.stop();
      who.eyes().смотреть(this.рука, false);
      if (сейчас >= who.кирка().грустьДо && (!who.bubble().говорит() || сейчас - this.с >= 120L)) {
         this.кончил = true;
      }
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончил;
   }

   @Override
   public void end(BoryaEntity who) {
      who.кирка().грустьДо = -1L;
      if (this.рука != null) {
         Gaze.отпустить(who, this.рука);
      }

      this.рука = null;
      McFriend.LOGGER
         .info(
            "\u0411\u043e\u0440\u044f: \u043f\u043e\u0433\u0440\u0443\u0441\u0442\u0438\u043b \u043e \u043a\u0438\u0440\u043a\u0435 \u0445\u043e\u0437\u044f\u0439\u043a\u0438 {} \u0441",
            (who.method_37908().method_8510() - this.с) / 20L
         );
   }
}
