package net.donila.friend.task;

import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.minecraft.class_1277;
import net.minecraft.class_1301;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2487;
import net.minecraft.class_3218;

public final class Инвентарь {
   public static final double С_КНОПКОЙ = 32.0;
   public static final double БЕЗ_КНОПКИ = 64.0;
   public static final double ТЫ_БЛИЖЕ = 10.0;
   static final long ВЫКИНУЛ_ПЕРЕРЫВ = 1200L;
   static final long НЕ_ДОШЁЛ_ПЕРЕРЫВ = 2400L;
   static final int СМОТРЕТЬ_КАЖДЫЕ = 40;
   private Инвентарь.Запрос запрос;
   private boolean предупредил;
   private long выкинулФразаВ = -4611686018427387904L;
   private long неДошёлДо = -4611686018427387904L;
   private long смотрелВ = -4611686018427387904L;
   private class_1542 некудаПро;
   private long некудаДо;
   static final int НЕКУДА_ПЕРЕРЫВ = 100;

   public Инвентарь() {
   }

   public Инвентарь.Запрос запрос() {
      return this.запрос;
   }

   void снятьЗапрос() {
      this.запрос = null;
   }

   void разгрузился() {
      this.предупредил = false;
   }

   void неДошёл(long сейчас) {
      this.неДошёлДо = сейчас + 2400L;
   }

   class_2338 сундук(BoryaEntity who, class_3218 мир, double даль) {
      return мир.method_8510() < this.неДошёлДо ? null : Лишнее.сундук(who, мир, даль);
   }

   public static class_1657 ты(BoryaEntity who) {
      return who.method_37908()
         .method_8604(who.method_23317(), who.method_23318(), who.method_23321(), 10.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805());
   }

   public void подбор(BoryaEntity who, class_238 коробка, Predicate<class_1542> берёт) {
      if (who.method_37908() instanceof class_3218 мир && who.bag() instanceof class_1277 мешок && Лишнее.забит(who)) {
         long сейчас = мир.method_8510();
         this.предупредить(who, мир, сейчас);
         if (this.запрос != null && сейчас - this.запрос.когда() <= 40L) {
            return;
         }

         for (class_1542 e : мир.method_8390(class_1542.class, коробка, ex -> ex.method_5805() && берёт.test(ex) && !мешок.method_27070(ex.method_6983()))) {
            if (e != this.некудаПро || сейчас >= this.некудаДо) {
               boolean подарок = e.method_24921() instanceof class_1657;
               if (подарок || Лишнее.нужнаДелу(who, e)) {
                  this.неВлезло(who, мир, e, подарок, сейчас);
                  return;
               }
            }
         }

         return;
      }
   }

   private void неВлезло(BoryaEntity who, class_3218 мир, class_1542 e, boolean подарок, long сейчас) {
      boolean кнопка = who.switched("\u0445\u043e\u0434\u0438\u0442\u044c \u0437\u0430 \u043c\u043d\u043e\u0439");
      double даль = кнопка ? 32.0 : 64.0;
      class_2338 сундук = this.сундук(who, мир, даль);
      String что = e.method_6983().method_7964().getString();
      if (сундук == null || !кнопка && подарок) {
         if (сундук != null) {
            this.некудаПро = e;
            this.некудаДо = сейчас + 100L;
         } else {
            class_1799 выкинул = Лишнее.выкинуть(who);
            if (выкинул.method_7960()) {
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u044c \u0437\u0430\u0431\u0438\u0442, {} \u043d\u0435 \u0432\u043b\u0435\u0437\u0430\u0435\u0442, \u0432\u044b\u043a\u0438\u043d\u0443\u0442\u044c \u043d\u0435\u0447\u0435\u0433\u043e \u2014 \u043b\u0435\u0436\u0438\u0442",
                     что
                  );
               this.некудаПро = e;
               this.некудаДо = сейчас + 100L;
            } else {
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u044c \u0437\u0430\u0431\u0438\u0442, \u0434\u043e \u0441\u0443\u043d\u0434\u0443\u043a\u0430 \u043d\u0435 \u0434\u043e\u0439\u0442\u0438 \u2014 \u0432\u044b\u043a\u0438\u043d\u0443\u043b {} \u00d7{}, \u0431\u0435\u0440\u0443 {}",
                     new Object[]{выкинул.method_7964().getString(), выкинул.method_7947(), что}
                  );
               who.притянуть(e);
               class_1657 ты = ты(who);
               if (ты != null && сейчас - this.выкинулФразаВ >= 1200L && !who.злится() && who.ответить(Lines.ИНВ_ВЫКИНУЛ, ты)) {
                  this.выкинулФразаВ = сейчас;
               }
            }
         }
      } else {
         this.запрос = new Инвентарь.Запрос(e, сейчас, даль, кнопка);
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u044c \u0437\u0430\u0431\u0438\u0442, {} \u043d\u0435 \u0432\u043b\u0435\u0437\u0430\u0435\u0442 \u2014 \u0441\u0445\u043e\u0436\u0443 \u0440\u0430\u0437\u0433\u0440\u0443\u0437\u0438\u0442\u044c\u0441\u044f \u0432 \u0441\u0443\u043d\u0434\u0443\u043a {}{}",
               new Object[]{
                  что,
                  сундук.method_23854(),
                  кнопка ? " (\u0441 \u00ab\u0418\u0434\u0438 \u0437\u0430 \u043c\u043d\u043e\u0439\u00bb, \u0434\u043e\u0433\u043e\u043d\u044e)" : ""
               }
            );
      }
   }

   private void предупредить(BoryaEntity who, class_3218 мир, long сейчас) {
      if (!this.предупредил
         && who.switched("\u0445\u043e\u0434\u0438\u0442\u044c \u0437\u0430 \u043c\u043d\u043e\u0439")
         && сейчас - this.смотрелВ >= 40L
         && !who.злится()) {
         Task дело = who.tasks().current();
         if (дело == null || дело instanceof Follow) {
            this.смотрелВ = сейчас;
            class_1657 ты = ты(who);
            if (ты != null && Лишнее.мест(who) != 0 && this.сундук(who, мир, 32.0) == null) {
               if (who.ответить(Lines.ИНВ_ЗАБИТ, ты)) {
                  this.предупредил = true;
                  McFriend.LOGGER
                     .info(
                        "\u0411\u043e\u0440\u044f: \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u044c \u0437\u0430\u0431\u0438\u0442, \u0434\u043e\u043c \u0434\u0430\u043b\u0435\u043a\u043e \u2014 \u0441\u043a\u0430\u0437\u0430\u043b \u0442\u0435\u0431\u0435, \u0447\u0442\u043e \u043d\u0435\u043f\u043b\u043e\u0445\u043e \u0431\u044b \u0434\u043e\u043c\u043e\u0439 \u0440\u0430\u0437\u0433\u0440\u0443\u0437\u0438\u0442\u044c\u0441\u044f"
                     );
               }
            }
         }
      }
   }

   public class_2487 save() {
      class_2487 t = new class_2487();
      t.method_10556("\u041f\u0440\u0435\u0434\u0443\u043f\u0440\u0435\u0434\u0438\u043b", this.предупредил);
      t.method_10544("\u0412\u044b\u043a\u0438\u043d\u0443\u043b\u0424\u0440\u0430\u0437\u0430", this.выкинулФразаВ);
      t.method_10544("\u041d\u0435\u0414\u043e\u0448\u0451\u043b\u0414\u043e", this.неДошёлДо);
      return t;
   }

   public void load(class_2487 t) {
      this.предупредил = t.method_10577("\u041f\u0440\u0435\u0434\u0443\u043f\u0440\u0435\u0434\u0438\u043b");
      this.выкинулФразаВ = t.method_10545("\u0412\u044b\u043a\u0438\u043d\u0443\u043b\u0424\u0440\u0430\u0437\u0430")
         ? t.method_10537("\u0412\u044b\u043a\u0438\u043d\u0443\u043b\u0424\u0440\u0430\u0437\u0430")
         : -4611686018427387904L;
      this.неДошёлДо = t.method_10545("\u041d\u0435\u0414\u043e\u0448\u0451\u043b\u0414\u043e")
         ? t.method_10537("\u041d\u0435\u0414\u043e\u0448\u0451\u043b\u0414\u043e")
         : -4611686018427387904L;
   }

   public static record Запрос(class_1542 вещь, long когда, double даль, boolean кнопка) {
   }
}
