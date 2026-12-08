package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.minecraft.class_2338;
import net.minecraft.class_3218;

public final class СаженцыВСундук implements Task {
   static final int RANK = 1;
   public static final String ИМЯ = "\u043a\u043b\u0430\u0434\u0451\u0442 \u0441\u0430\u0436\u0435\u043d\u0446\u044b \u0432 \u0441\u0443\u043d\u0434\u0443\u043a";
   static final int СМОТРЕТЬ_КАЖДЫЕ = 40;
   private class_2338 решено;
   private boolean кончил;
   private long смотрелВ = -4611686018427387904L;
   private final ДоСундука сундук = new ДоСундука();

   public СаженцыВСундук() {
   }

   @Override
   public String name() {
      return "\u043a\u043b\u0430\u0434\u0451\u0442 \u0441\u0430\u0436\u0435\u043d\u0446\u044b \u0432 \u0441\u0443\u043d\u0434\u0443\u043a";
   }

   @Override
   public int rank() {
      return 1;
   }

   @Override
   public boolean claims(BoryaEntity who) {
      if (who.tasks().current() == this) {
         return !this.кончил;
      } else {
         if (who.method_37908() instanceof class_3218 мир && Роща.свободен(who)) {
            long сейчас = мир.method_8510();
            Роща роща = who.роща();
            boolean следом = роща.держит(сейчас);
            if (сейчас - this.смотрелВ < 40L && !следом) {
               return this.решено != null;
            }

            this.смотрелВ = сейчас;
            this.решено = null;
            HomeMemory.Дом дом = who.дом().дом();
            if (дом != null && Роща.вМешке(who) != 0 && (следом || who.запасБлоков().уСвоегоДома(who))) {
               if (!роща.досадитьЕщё(мир) && !роща.пораСажать(мир, who)) {
                  this.решено = Роща.сундукСМестом(мир, who, дом);
                  return this.решено != null;
               }

               return false;
            }

            return false;
         }

         return false;
      }
   }

   @Override
   public void begin(BoryaEntity who) {
      this.кончил = this.решено == null;
      who.роща().отпустить();
      if (!this.кончил) {
         this.сундук.начать(who, this.решено);
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0440\u043e\u0449\u0430 \u2014 \u043d\u0435\u0441\u0443 {} \u0441\u0430\u0436\u0435\u043d\u0446\u0435\u0432 \u0432 \u0441\u0443\u043d\u0434\u0443\u043a {}",
               Роща.вМешке(who),
               this.решено.method_23854()
            );
      }

      this.решено = null;
   }

   @Override
   public void tick(BoryaEntity who) {
      if (!this.кончил && who.method_37908() instanceof class_3218 мир) {
         ДоСундука.Итог итог = this.сундук.тик(мир, who, ящик -> Box.move(who.bag(), ящик, Роща::саженец, 2147483647));
         if (итог != ДоСундука.Итог.ИДЁТ) {
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0440\u043e\u0449\u0430 \u2014 \u0441\u0430\u0436\u0435\u043d\u0446\u044b \u0432 \u0441\u0443\u043d\u0434\u0443\u043a: {}, \u0441 \u0441\u043e\u0431\u043e\u0439 \u043e\u0441\u0442\u0430\u043b\u043e\u0441\u044c {}",
                  итог == ДоСундука.Итог.ГОТОВО ? "\u043f\u043e\u043b\u043e\u0436\u0438\u043b" : "\u043d\u0435 \u0434\u043e\u0448\u0451\u043b",
                  Роща.вМешке(who)
               );
            this.кончил = true;
         }
      }
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончил;
   }

   @Override
   public void end(BoryaEntity who) {
      if (who.method_37908() instanceof class_3218 мир) {
         this.сундук.закрыть(мир);
         this.смотрелВ = мир.method_8510();
      }

      this.сундук.стоп(who);
      this.кончил = false;
   }

   @Override
   public String doing() {
      return this.сундук.сундук() == null ? "" : "\u043a \u0441\u0443\u043d\u0434\u0443\u043a\u0443 " + this.сундук.сундук().method_23854();
   }
}
