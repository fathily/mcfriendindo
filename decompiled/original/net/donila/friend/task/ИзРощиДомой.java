package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_3218;

final class ИзРощиДомой {
   static final int ДОЛЬШЕ = 2400;
   static final double ДОШЁЛ = 1.0;
   private int начал;
   private final Посылка посылка = new Посылка();

   ИзРощиДомой() {
   }

   void начать(BoryaEntity who) {
      this.начал = who.field_6012;
      this.посылка.сброс();
      McFriend.LOGGER
         .info(
            "\u0411\u043e\u0440\u044f: \u0440\u043e\u0449\u0430 \u2014 \u043f\u043e\u0441\u0430\u0434\u0438\u043b \u0432\u0441\u0451, \u0438\u0434\u0443 \u0434\u043e\u043c\u043e\u0439"
         );
   }

   boolean тик(class_3218 мир, BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом == null) {
         return true;
      } else if (!(ЗапасБлоков.отКраяДома(дом, who.method_23317(), who.method_23321()) <= 1.0) && who.field_6012 - this.начал <= 2400) {
         class_2338 ц = class_2338.method_49637(дом.x(), (double)дом.низ(), дом.z());
         this.посылка.к(who, ц, class_243.method_24955(ц), 2.0);
         return false;
      } else {
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0440\u043e\u0449\u0430 \u2014 {}",
               who.field_6012 - this.начал > 2400
                  ? "\u0434\u043e\u043c\u043e\u0439 \u043d\u0435 \u0434\u043e\u0448\u0451\u043b \u0437\u0430 2 \u043c\u0438\u043d\u0443\u0442\u044b"
                  : "\u0434\u043e\u043c\u0430"
            );
         this.стоп(who);
         return true;
      }
   }

   void стоп(BoryaEntity who) {
      if (this.посылка.идёт(who)) {
         who.stop();
      }
   }
}
