package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_3218;

public final class ЗапасДерева {
   static final int СЧИТАТЬ = 20;
   static final long НЕТ_ДЕРЕВЬЕВ = 12000L;
   private final List<ДеревянныеВещи.Заказ> нужны = new ArrayList<>();
   private long камняНетДо = -1L;
   static final long НЕТ_КАМНЯ = 12000L;
   private boolean камняПросил;
   private int копатьКамня;
   private boolean камняРядом;
   private class_2338 лесенка;
   private class_2350 лесенкаКуда = class_2350.field_11043;
   private int лесенкаГлубже;
   final List<class_2338> безКамня = new ArrayList<>();
   private class_1657 тыСтоишь;
   private class_243 тыГде;
   private long тыСтоишьС;
   private class_243 рядомПустоГде;
   private BoryaEntity.Подобрал видел;
   private long нетДеревьевДо = -1L;
   private boolean просилДерево;
   private class_2338 уличныйВерстак;
   String вопрос = "";
   String ответ = "";
   public static final String ВЕРСТАК = "\u0432\u0435\u0440\u0441\u0442\u0430\u043a";
   public static final String ПОКАЖУ = "\u043f\u043e\u043a\u0430\u0436\u0443";
   public static final String ГДЕ_ХОЧЕШЬ = "\u0433\u0434\u0435 \u0445\u043e\u0447\u0435\u0448\u044c";
   private UUID показывает;
   private class_2338 показано;
   private int вОкне;
   private int перемен;
   private boolean делатьРядом;
   private static final double ТЫ_РЯДОМ = 16.0;

   public ЗапасДерева() {
   }

   public boolean камняНет(class_3218 мир) {
      return мир.method_8510() < this.камняНетДо;
   }

   public void камняНетРядом(class_3218 мир) {
      this.камняНетДо = мир.method_8510() + 12000L;
      McFriend.LOGGER
         .info(
            "\u0411\u043e\u0440\u044f: \u0434\u043e\u0431\u044b\u0447\u0430 \u2014 \u043a\u0430\u043c\u043d\u044f \u0434\u043e 64 \u0431\u043b\u043e\u043a\u043e\u0432 \u043e\u0442 \u0434\u043e\u043c\u0430 \u043d\u0435\u0442, \u043d\u0435 \u0438\u0449\u0443 \u0434\u043e {}",
            this.камняНетДо
         );
   }

   boolean камняПросил() {
      return this.камняПросил;
   }

   void попросилКамень() {
      this.камняПросил = true;
   }

   int копатьКамня() {
      return this.копатьКамня;
   }

   void копатьКамня(int сколько) {
      this.копатьКамня = Math.max(0, сколько);
   }

   boolean камняРядом() {
      return this.камняРядом;
   }

   void камняРядомПусто() {
      this.рядомПустоГде = this.тыГде;
      this.камняРядом = false;
   }

   void камняРядомХватит() {
      this.камняРядом = false;
   }

   class_1657 тыСтоишь() {
      return this.тыСтоишь;
   }

   class_2338 лесенка() {
      return this.лесенка;
   }

   class_2350 лесенкаКуда() {
      return this.лесенкаКуда;
   }

   int лесенкаГлубже() {
      return this.лесенкаГлубже;
   }

   void лесенка(class_2338 верх, class_2350 куда, int глубже) {
      this.лесенка = верх == null ? null : верх.method_10062();
      this.лесенкаКуда = куда;
      this.лесенкаГлубже = глубже;
   }

   public boolean ждётПоказа(UUID кто) {
      return кто != null && кто.equals(this.показывает) && this.показано == null;
   }

   public boolean показЖдёт() {
      return this.показывает != null && this.показано == null
         || "\u0432\u0435\u0440\u0441\u0442\u0430\u043a".equals(this.вопрос) && "\u043f\u043e\u043a\u0430\u0436\u0443".equals(this.ответ);
   }

   void ждатьПоказа(UUID кто) {
      this.показывает = кто;
      this.показано = null;
   }

   public void показал(class_2338 где) {
      this.показано = где.method_10062();
   }

   class_2338 показано() {
      return this.показано;
   }

   void показКончен() {
      this.показывает = null;
      this.показано = null;
   }

   public List<ДеревянныеВещи.Заказ> нужны() {
      return this.нужны;
   }

   public int вещиВОкне() {
      return this.вОкне;
   }

   private static int маска(List<ДеревянныеВещи.Заказ> вещи) {
      int маска = 0;

      for (ДеревянныеВещи.Заказ в : вещи) {
         маска |= в.бит();
      }

      return маска;
   }

   public int перемен() {
      return this.перемен;
   }

   public boolean ждётОтвета() {
      return "\u0432\u0435\u0440\u0441\u0442\u0430\u043a".equals(this.вопрос);
   }

   public boolean ждётТвоегоОтвета() {
      return "\u0432\u0435\u0440\u0441\u0442\u0430\u043a".equals(this.вопрос) && this.ответ.isEmpty();
   }

   public void ответил(String что) {
      if (this.ждётОтвета()) {
         this.ответ = что;
      }
   }

   public boolean просит(BoryaEntity who, class_1799 s) {
      if (!this.нужны.isEmpty() && ДеревянныеВещи.добыча()) {
         for (ДеревянныеВещи.Заказ з : this.нужны) {
            if (ДеревянныеВещи.годна(з.вещь(), s) && (з.ступень() == ДеревянныеВещи.Ступень.ДЕРЕВО || !ДеревянныеВещи.хуже(з.вещь(), List.of(s), з.ступень()))) {
               return true;
            }
         }

         return ДеревянныеВещи.камень(s)
            ? ДеревянныеВещи.камняУНего(who) < ДеревянныеВещи.камняНа(ДеревянныеВещи.каменные(this.нужны))
            : ДеревянныеВещи.дерево(s) && !ДеревянныеВещи.хватит(ДеревянныеВещи.вМешке(who), this.нужны, false);
      } else {
         return false;
      }
   }

   boolean деревьевНет(class_3218 мир) {
      return мир.method_8510() < this.нетДеревьевДо;
   }

   public void нетДеревьев(class_3218 мир) {
      this.нетДеревьевДо = мир.method_8510() + 12000L;
      McFriend.LOGGER
         .info(
            "\u0411\u043e\u0440\u044f: \u0434\u043e\u0431\u044b\u0447\u0430 \u2014 \u0434\u0435\u0440\u0435\u0432\u044c\u0435\u0432 \u043d\u0435\u0442, \u0432 \u043f\u043e\u0445\u043e\u0434 \u043d\u0435 \u0440\u0430\u043d\u044c\u0448\u0435 {}",
            this.нетДеревьевДо
         );
   }

   boolean просилДерево() {
      return this.просилДерево;
   }

   void попросилДерево() {
      this.просилДерево = true;
   }

   class_2338 уличныйВерстак() {
      return this.уличныйВерстак;
   }

   void уличныйВерстак(class_2338 где) {
      this.уличныйВерстак = где == null ? null : где.method_10062();
   }

   public void тик(BoryaEntity who) {
      if (who.method_37908() instanceof class_3218 мир) {
         List<ДеревянныеВещи.Заказ> теперь = who.field_6012 % 20 == 0 ? ДеревянныеВещи.нужныВсегда(who) : null;
         if (теперь != null) {
            this.вОкне = маска(теперь);
         }

         if (!ДеревянныеВещи.добыча()) {
            this.нужны.clear();
            this.вопрос = "";
            this.ответ = "";
         } else {
            BoryaEntity.Подобрал п = who.подобрал();
            if (п != null && п != this.видел) {
               this.видел = п;
               this.подарок(who, п);
               if (п.от() != null && (ДеревянныеВещи.дерево(п.что()) || ДеревянныеВещи.камень(п.что()) || ДеревянныеВещи.Вещь.из(п.что()) != null)) {
                  this.перемен++;
               }
            }

            if (теперь != null) {
               if (!теперь.equals(this.нужны)) {
                  McFriend.LOGGER
                     .info(
                        "\u0411\u043e\u0440\u044f: \u0434\u043e\u0431\u044b\u0447\u0430 \u2014 \u043d\u0443\u0436\u043d\u043e {} (\u0431\u044b\u043b\u043e {})",
                        теперь,
                        this.нужны
                     );
                  this.нужны.clear();
                  this.нужны.addAll(теперь);
                  this.перемен++;
               }

               if (!this.деревьевНет(мир)) {
                  this.просилДерево = false;
               }

               if (ДеревянныеВещи.каменные(this.нужны).isEmpty()
                  || ДеревянныеВещи.камняУНего(who) >= ДеревянныеВещи.камняНа(ДеревянныеВещи.каменные(this.нужны))) {
                  this.камняПросил = false;
                  this.копатьКамня = 0;
               }

               this.тыСтоишь(мир, who);
               this.камняРядом = this.считатьКамняРядом(мир, who);
               this.делатьРядом = !this.камняРядом && this.считатьДелатьРядом(мир, who);
            }
         }
      }
   }

   boolean делатьРядом() {
      return this.делатьРядом;
   }

   private boolean считатьДелатьРядом(class_3218 мир, BoryaEntity who) {
      if (who.дом().дом() == null
         && !this.нужны.isEmpty()
         && this.тыСтоишь != null
         && мир.method_8510() - this.тыСтоишьС >= 60L
         && !who.ordered()
         && !who.method_6113()
         && !who.method_5799()
         && !who.вОбмороке()
         && !who.злится()
         && !((double)who.method_5739(this.тыСтоишь) > 16.0)) {
         if (who.tasks().current() instanceof Follow за && за.стоитРядом(who)) {
            List<ДеревянныеВещи.Заказ> делать = ДеревянныеВещи.сделаетИз(who, мир, this.нужны, ДеревянныеВещи.камняУНего(who));
            boolean верстак = ДеревянныеВещи.верстакВМешке(who) || ДеревянныеВещи.верстакРядом(мир, who.method_24515()) != null;
            return !делать.isEmpty() && ДеревянныеВещи.хватит(ДеревянныеВещи.вМешке(who), делать, !верстак);
         }

         return false;
      } else {
         return false;
      }
   }

   private void тыСтоишь(class_3218 мир, BoryaEntity who) {
      class_1657 ты = мир.method_18460(who, 16.0);
      if (ты != null && !ты.method_7325()) {
         if (ты != this.тыСтоишь || this.тыГде == null || ты.method_19538().method_1022(this.тыГде) > 1.0) {
            this.тыСтоишь = ты;
            this.тыГде = ты.method_19538();
            this.тыСтоишьС = мир.method_8510();
         }
      } else {
         this.тыСтоишь = null;
         this.тыГде = null;
      }
   }

   private boolean считатьКамняРядом(class_3218 мир, BoryaEntity who) {
      if (who.дом().дом() != null
         || this.тыСтоишь == null
         || мир.method_8510() - this.тыСтоишьС < 60L
         || this.тыГде == this.рядомПустоГде
         || who.запасБлоков().отпущен()) {
         return false;
      } else if (who.ordered()
         || who.method_6113()
         || who.method_5799()
         || who.вОбмороке()
         || who.злится()
         || (double)who.method_5739(this.тыСтоишь) > 16.0
         || Кирка.ступеньКирки() < 1
         || !who.естьКирка()) {
         return false;
      } else if (ЗапасБлоков.днём(мир)
         && !Sleep.тыЛёг(мир, who)
         && !(who.meters().value("\u044d\u043d\u0435\u0440\u0433\u0438\u044f") < 5.0)
         && (!мир.method_8419() || !мир.method_8520(this.тыСтоишь.method_24515().method_10084()))) {
         Task дело = who.tasks().current();
         return дело == null || дело instanceof NothingToDo || дело instanceof КопаетКамень || дело instanceof Follow за && за.стоитРядом(who)
            ? !ДеревянныеВещи.ждутКамня(this.нужны, ДеревянныеВещи.камняУНего(who)).isEmpty()
            : false;
      } else {
         return false;
      }
   }

   private void подарок(BoryaEntity who, BoryaEntity.Подобрал п) {
      if (п.от() != null && !this.нужны.isEmpty()) {
         if (ДеревянныеВещи.камень(п.что())) {
            if (камняНеХватало(who, п, this.нужны)) {
               who.ответить(Lines.КАМЕНЬ_СПАСИБО, п.от());
            }

            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0434\u043e\u0431\u044b\u0447\u0430 \u2014 \u0442\u044b \u0434\u0430\u043b \u043a\u0430\u043c\u043d\u044f {} {}, \u0443 \u043c\u0435\u043d\u044f \u0442\u0435\u043f\u0435\u0440\u044c {}",
                  new Object[]{п.что().method_7947(), п.что().method_7909(), ДеревянныеВещи.камняУНего(who)}
               );
         } else if (ДеревянныеВещи.дерево(п.что())) {
            ДеревянныеВещи.Дерево сейчас = ДеревянныеВещи.вМешке(who);
            int было = Math.max(0, сейчас.вДосках() - вДосках(п.что()));
            if (было < ДеревянныеВещи.досокНа(this.нужны, false, сейчас.палок())) {
               who.ответить(Lines.ИНСТР_СПАСИБО, п.от());
            }

            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0434\u043e\u0431\u044b\u0447\u0430 \u2014 \u0442\u044b \u0434\u0430\u043b {} {}, \u0434\u043e\u0441\u043e\u043a \u0431\u044b\u043b\u043e {}",
                  new Object[]{п.что().method_7947(), п.что().method_7909(), было}
               );
         }
      }
   }

   static boolean камняНеХватало(BoryaEntity who, BoryaEntity.Подобрал п, List<ДеревянныеВещи.Заказ> нужны) {
      if (ДеревянныеВещи.добыча() && ДеревянныеВещи.камень(п.что())) {
         int было = Math.max(0, ДеревянныеВещи.камняУНего(who) - п.что().method_7947());
         return было < ДеревянныеВещи.камняНа(ДеревянныеВещи.каменные(нужны));
      } else {
         return false;
      }
   }

   private static int вДосках(class_1799 s) {
      if (ДеревянныеВещи.бревно(s)) {
         return s.method_7947() * 4;
      } else {
         return ДеревянныеВещи.доска(s) ? s.method_7947() : 0;
      }
   }

   public void сохранить(class_2487 t) {
      t.method_10544("\u0414\u0435\u0440\u0435\u0432\u043e\u041d\u0435\u0442\u0414\u043e", this.нетДеревьевДо);
      t.method_10556("\u0414\u0435\u0440\u0435\u0432\u043e\u041f\u0440\u043e\u0441\u0438\u043b", this.просилДерево);
      if (this.уличныйВерстак != null) {
         t.method_10544(
            "\u0414\u0435\u0440\u0435\u0432\u043e\u0423\u043b\u0438\u0447\u043d\u044b\u0439\u0412\u0435\u0440\u0441\u0442\u0430\u043a",
            this.уличныйВерстак.method_10063()
         );
      }

      t.method_10544("\u041a\u0430\u043c\u0435\u043d\u044c\u041d\u0435\u0442\u0414\u043e", this.камняНетДо);
      t.method_10556("\u041a\u0430\u043c\u0435\u043d\u044c\u041f\u0440\u043e\u0441\u0438\u043b", this.камняПросил);
      if (this.лесенка != null) {
         t.method_10544("\u041a\u0430\u043c\u0435\u043d\u044c\u041b\u0435\u0441\u0435\u043d\u043a\u0430", this.лесенка.method_10063());
         t.method_10569(
            "\u041a\u0430\u043c\u0435\u043d\u044c\u041b\u0435\u0441\u0435\u043d\u043a\u0430\u041a\u0443\u0434\u0430", this.лесенкаКуда.method_10161()
         );
         t.method_10569(
            "\u041a\u0430\u043c\u0435\u043d\u044c\u041b\u0435\u0441\u0435\u043d\u043a\u0430\u0413\u043b\u0443\u0431\u0436\u0435", this.лесенкаГлубже
         );
      }
   }

   public void прочитать(class_2487 t, long сейчас) {
      this.нетДеревьевДо = t.method_10545("\u0414\u0435\u0440\u0435\u0432\u043e\u041d\u0435\u0442\u0414\u043e")
         ? Math.min(t.method_10537("\u0414\u0435\u0440\u0435\u0432\u043e\u041d\u0435\u0442\u0414\u043e"), сейчас + 12000L)
         : -1L;
      this.просилДерево = t.method_10577("\u0414\u0435\u0440\u0435\u0432\u043e\u041f\u0440\u043e\u0441\u0438\u043b");
      this.уличныйВерстак = t.method_10545(
            "\u0414\u0435\u0440\u0435\u0432\u043e\u0423\u043b\u0438\u0447\u043d\u044b\u0439\u0412\u0435\u0440\u0441\u0442\u0430\u043a"
         )
         ? class_2338.method_10092(
            t.method_10537("\u0414\u0435\u0440\u0435\u0432\u043e\u0423\u043b\u0438\u0447\u043d\u044b\u0439\u0412\u0435\u0440\u0441\u0442\u0430\u043a")
         )
         : null;
      this.камняНетДо = t.method_10545("\u041a\u0430\u043c\u0435\u043d\u044c\u041d\u0435\u0442\u0414\u043e")
         ? Math.min(t.method_10537("\u041a\u0430\u043c\u0435\u043d\u044c\u041d\u0435\u0442\u0414\u043e"), сейчас + 12000L)
         : -1L;
      this.камняПросил = t.method_10577("\u041a\u0430\u043c\u0435\u043d\u044c\u041f\u0440\u043e\u0441\u0438\u043b");
      this.лесенка = t.method_10545("\u041a\u0430\u043c\u0435\u043d\u044c\u041b\u0435\u0441\u0435\u043d\u043a\u0430")
         ? class_2338.method_10092(t.method_10537("\u041a\u0430\u043c\u0435\u043d\u044c\u041b\u0435\u0441\u0435\u043d\u043a\u0430"))
         : null;
      this.лесенкаКуда = class_2350.method_10139(
         t.method_10550("\u041a\u0430\u043c\u0435\u043d\u044c\u041b\u0435\u0441\u0435\u043d\u043a\u0430\u041a\u0443\u0434\u0430")
      );
      this.лесенкаГлубже = t.method_10550("\u041a\u0430\u043c\u0435\u043d\u044c\u041b\u0435\u0441\u0435\u043d\u043a\u0430\u0413\u043b\u0443\u0431\u0436\u0435");
   }
}
