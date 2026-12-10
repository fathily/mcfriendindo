package net.donila.friend.task;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_3218;

public final class ЗаСаженцами implements Task {
   static final int RANK = 1;
   public static final String ИМЯ = "\u0441\u043e\u0431\u0438\u0440\u0430\u0435\u0442 \u0441\u0430\u0436\u0435\u043d\u0446\u044b";
   static final int СМОТРЕТЬ_КАЖДЫЕ = 40;
   static final int СОБИРАТЬ = 1200;
   static final int ЕЩЁ_ДЕРЕВО = 600;
   static final int СОБИРАТЬ_ДОЛЬШЕ = 3600;
   private List<Роща.Срубленное> решено = List.of();
   private List<Роща.Срубленное> цель = List.of();
   private ЗаСаженцами.Шаг шаг = ЗаСаженцами.Шаг.СОБИРАТЬ;
   private long смотрелВ = -4611686018427387904L;
   private boolean кончил;
   private int начал;
   private int собирать;
   private final Посылка посылка = new Посылка();
   private final Сажалка сажалка = new Сажалка();
   private final ИзРощиДомой домой = new ИзРощиДомой();

   public ЗаСаженцами() {
   }

   @Override
   public String name() {
      return switch (this.шаг) {
         case САЖАТЬ -> "\u0441\u0430\u0436\u0430\u0435\u0442 \u0440\u043e\u0449\u0443";
         case ДОМОЙ -> "\u0438\u0434\u0451\u0442 \u0434\u043e\u043c\u043e\u0439";
         default -> "\u0441\u043e\u0431\u0438\u0440\u0430\u0435\u0442 \u0441\u0430\u0436\u0435\u043d\u0446\u044b";
      };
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
            if (сейчас - this.смотрелВ < 40L) {
               return !this.решено.isEmpty();
            }

            this.смотрелВ = сейчас;
            this.решено = List.of();
            HomeMemory.Дом дом = who.дом().дом();
            if (дом != null && Роща.можноИдти(мир, who) && Роща.сундукСМестом(мир, who, дом) != null) {
               List<Роща.Срубленное> к = who.роща().заход(мир, who);
               if (к.stream().anyMatch(с -> Роща.льёт(мир, с.низ()))) {
                  return false;
               }

               this.решено = к;
               return !this.решено.isEmpty();
            }

            return false;
         }

         return false;
      }
   }

   @Override
   public void begin(BoryaEntity who) {
      this.цель = this.решено;
      this.решено = List.of();
      this.кончил = this.цель.isEmpty();
      this.шаг = ЗаСаженцами.Шаг.СОБИРАТЬ;
      this.начал = who.field_6012;
      this.собирать = Math.min(3600, 1200 + Math.max(0, this.цель.size() - 1) * 600);
      this.посылка.сброс();
      this.сажалка.сброс();
      if (!this.кончил && who.method_37908() instanceof class_3218 мир) {
         who.роща().отпустить();
         List var5 = this.цель.stream().map(Роща.Срубленное::рамка).toList();
         who.хочу(
            "\u0441\u043e\u0431\u0438\u0440\u0430\u0435\u0442 \u0441\u0430\u0436\u0435\u043d\u0446\u044b",
            e -> var5.stream().anyMatch(р -> р.method_1006(e.method_19538()))
                  && Wood.упавшееСДерева(e.method_6983())
                  && !(e.method_24921() instanceof class_1657),
            мир.method_8510() + (long)this.собирать + 200L
         );
         boolean ещёРаз = this.цель.stream().allMatch(с -> с.заходов() > 0);
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0440\u043e\u0449\u0430 \u2014 \u0438\u0434\u0443 \u0437\u0430 \u0441\u0430\u0436\u0435\u043d\u0446\u0430\u043c\u0438 \u043a \u0434\u0435\u0440\u0435\u0432\u044c\u044f\u043c ({}): {}{}{}",
               new Object[]{
                  this.цель.size(),
                  this.цель.stream().map(с -> с.низ().method_23854()).collect(Collectors.joining("; ")),
                  ещёРаз ? ", \u0435\u0449\u0451 \u0440\u0430\u0437: \u043d\u0430\u043f\u0430\u0434\u0430\u043b\u043e \u043f\u043e\u0441\u043b\u0435" : "",
                  this.цель.stream().anyMatch(Роща.Срубленное::вРоще) ? " (\u0435\u0441\u0442\u044c \u0432 \u0440\u043e\u0449\u0435)" : ""
               }
            );
         if (!ещёРаз && Роща.тыРядом(who)) {
            Remark.сказать(who, Lines.САЖЕНЦЫ_ИДУ, this, who.роща().метки());
         }
      }
   }

   @Override
   public void tick(BoryaEntity who) {
      if (!this.кончил && who.method_37908() instanceof class_3218 мир) {
         switch (this.шаг) {
            case САЖАТЬ:
               if (this.сажалка.тик(мир, who, who.роща())) {
                  McFriend.LOGGER
                     .info(
                        "\u0411\u043e\u0440\u044f: \u0440\u043e\u0449\u0430 \u2014 \u043f\u043e\u0441\u0430\u0434\u0438\u043b \u0443 \u0441\u0440\u0443\u0431\u043b\u0435\u043d\u043d\u043e\u0433\u043e {}, \u0441\u0430\u0436\u0435\u043d\u0446\u0435\u0432 \u0441 \u0441\u043e\u0431\u043e\u0439 {}",
                        this.сажалка.посадил(),
                        Роща.вМешке(who)
                     );
                  this.дальше(мир, who);
               }
               break;
            case ДОМОЙ:
               if (this.домой.тик(мир, who)) {
                  this.кончил = true;
               }
               break;
            default:
               List<class_1542> лежит = this.цель.stream().flatMap(с -> Роща.лежит(мир, с).stream()).distinct().toList();
               if (!лежит.isEmpty() && who.field_6012 - this.начал <= this.собирать) {
                  class_1542 ближе = лежит.stream().min(Comparator.comparingDouble(who::method_5858)).orElseThrow();
                  this.посылка.к(who, ближе.method_24515(), ближе.method_19538(), 1.5);
                  return;
               }

               who.неХочу("\u0441\u043e\u0431\u0438\u0440\u0430\u0435\u0442 \u0441\u0430\u0436\u0435\u043d\u0446\u044b");
               who.роща().собрал(this.цель);
               if (this.посылка.идёт(who)) {
                  who.stop();
               }

               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0440\u043e\u0449\u0430 \u2014 \u0441\u043e\u0431\u0440\u0430\u043b \u0443 \u0434\u0435\u0440\u0435\u0432\u044c\u0435\u0432 ({}), \u0441\u0430\u0436\u0435\u043d\u0446\u0435\u0432 \u0441 \u0441\u043e\u0431\u043e\u0439 {}{}",
                     new Object[]{
                        this.цель.size(),
                        Роща.вМешке(who),
                        лежит.isEmpty() ? "" : ", \u043e\u0441\u0442\u0430\u043b\u044c\u043d\u043e\u0435 \u043d\u0435 \u0434\u043e\u0441\u0442\u0430\u043b"
                     }
                  );
               if (this.цель.stream().anyMatch(Роща.Срубленное::вРоще) && Роща.вМешке(who) > 0) {
                  this.сажалка.начать(мир, who, who.роща());
                  if (!this.сажалка.пусто()) {
                     this.шаг = ЗаСаженцами.Шаг.САЖАТЬ;
                     return;
                  }
               }

               this.дальше(мир, who);
         }
      }
   }

   private void дальше(class_3218 мир, BoryaEntity who) {
      if (Роща.вМешке(who) > 0) {
         who.роща().держать(мир.method_8510());
         this.кончил = true;
      } else if (this.шаг == ЗаСаженцами.Шаг.САЖАТЬ && !who.запасБлоков().уСвоегоДома(who)) {
         this.шаг = ЗаСаженцами.Шаг.ДОМОЙ;
         this.домой.начать(who);
      } else {
         this.кончил = true;
      }
   }

   @Override
   public boolean done(BoryaEntity who) {
      if (this.кончил || !(who.method_37908() instanceof class_3218 мир)) {
         return true;
      } else {
         return this.шаг == ЗаСаженцами.Шаг.ДОМОЙ ? false : Роща.пораБросить(мир, who) || Роща.льёт(мир, who.method_24515());
      }
   }

   @Override
   public void end(BoryaEntity who) {
      who.неХочу("\u0441\u043e\u0431\u0438\u0440\u0430\u0435\u0442 \u0441\u0430\u0436\u0435\u043d\u0446\u044b");
      if (this.посылка.идёт(who)) {
         who.stop();
      }

      this.сажалка.стоп(who);
      this.сажалка.сброс();
      this.домой.стоп(who);
      if (who.method_37908() instanceof class_3218 мир) {
         if (!this.кончил && Роща.льёт(мир, who.method_24515())) {
            who.роща().держать(мир.method_8510());
         }

         this.смотрелВ = мир.method_8510();
      }

      this.цель = List.of();
      this.шаг = ЗаСаженцами.Шаг.СОБИРАТЬ;
      this.кончил = false;
   }

   @Override
   public String doing() {
      return switch (this.шаг) {
         case САЖАТЬ -> "\u0441\u0430\u0436\u0430\u0435\u0442 \u0443 \u0441\u0440\u0443\u0431\u043b\u0435\u043d\u043d\u043e\u0433\u043e";
         case ДОМОЙ -> "\u0434\u043e\u043c\u043e\u0439";
         default -> this.цель.isEmpty() ? "" : "\u043a \u0434\u0435\u0440\u0435\u0432\u044c\u044f\u043c " + this.цель.size();
      };
   }

   private static enum Шаг {
      СОБИРАТЬ,
      САЖАТЬ,
      ДОМОЙ;

      private Шаг() {
      }
   }
}
