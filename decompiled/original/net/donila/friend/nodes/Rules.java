package net.donila.friend.nodes;

import java.util.function.Predicate;
import net.minecraft.class_1291;
import net.minecraft.class_1766;
import net.minecraft.class_1799;
import net.minecraft.class_1820;
import net.minecraft.class_1829;
import net.minecraft.class_4174;
import net.minecraft.class_9334;
import net.minecraft.class_4174.class_9423;

final class Rules {
   static final String ЛИШНЕЕ = "\u043b\u0438\u0448\u043d\u0435\u0435";
   static final String ЕДА = "\u0435\u0434\u0430";
   static final String СЪЕДОБНАЯ_ЕДА = "\u0441\u044a\u0435\u0434\u043e\u0431\u043d\u0430\u044f \u0435\u0434\u0430";
   static final String ОТРАВА = "\u043e\u0442\u0440\u0430\u0432\u0430";
   static final String ИНСТРУМЕНТ = "\u0438\u043d\u0441\u0442\u0440\u0443\u043c\u0435\u043d\u0442";
   static final String ЧТО_НИБУДЬ = "\u0447\u0442\u043e-\u043d\u0438\u0431\u0443\u0434\u044c";

   private Rules() {
   }

   static Predicate<class_1799> of(String name) {
      return switch (name) {
         case "\u043b\u0438\u0448\u043d\u0435\u0435" -> stack -> !mine(stack);
         case "\u0435\u0434\u0430" -> stack -> stack.method_57826(class_9334.field_50075);
         case "\u0441\u044a\u0435\u0434\u043e\u0431\u043d\u0430\u044f \u0435\u0434\u0430" -> stack -> stack.method_57826(class_9334.field_50075)
            && !poisons(stack);
         case "\u043e\u0442\u0440\u0430\u0432\u0430" -> Rules::poisons;
         case "\u0438\u043d\u0441\u0442\u0440\u0443\u043c\u0435\u043d\u0442" -> Rules::tool;
         case "\u0447\u0442\u043e-\u043d\u0438\u0431\u0443\u0434\u044c" -> stack -> !stack.method_7960();
         default -> throw new IllegalArgumentException(
         "\u043f\u0440\u0430\u0432\u0438\u043b\u0430 \u00ab" + name + "\u00bb \u043c\u043e\u0434 \u043d\u0435 \u0437\u043d\u0430\u0435\u0442"
      );
      };
   }

   private static boolean poisons(class_1799 stack) {
      class_4174 food = (class_4174)stack.method_57824(class_9334.field_50075);
      if (food == null) {
         return false;
      } else {
         for (class_9423 chance : food.comp_2495()) {
            if (!((class_1291)chance.comp_2496().method_5579().comp_349()).method_5573()) {
               return true;
            }
         }

         return false;
      }
   }

   private static boolean tool(class_1799 stack) {
      return stack.method_7909() instanceof class_1766 || stack.method_7909() instanceof class_1829 || stack.method_7909() instanceof class_1820;
   }

   private static boolean mine(class_1799 stack) {
      return tool(stack) || stack.method_57826(class_9334.field_50075);
   }
}
