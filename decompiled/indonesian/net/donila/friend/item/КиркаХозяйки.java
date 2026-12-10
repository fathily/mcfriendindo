package net.donila.friend.item;

import java.util.List;
import net.donila.friend.skills.MineProgress;
import net.minecraft.class_124;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_9279;
import net.minecraft.class_9290;
import net.minecraft.class_9334;

public final class КиркаХозяйки {
   private static final String МЕТКА = "mcfriend_kirka_hozyaiki";
   public static final int БЛОКОВ = 40;
   public static final int ТРЕЩИТ = 5;

   private КиркаХозяйки() {
   }

   public static class_1799 новая() {
      class_1799 s = new class_1799(class_1802.field_8647);
      s.method_57379(
         class_9334.field_50239,
         class_2561.method_43470("\u041a\u0438\u0440\u043a\u0430 \u043f\u0440\u0435\u0436\u043d\u0435\u0439 \u0445\u043e\u0437\u044f\u0439\u043a\u0438")
      );
      s.method_57379(
         class_9334.field_49632,
         new class_9290(
            List.of(
               class_2561.method_43470(
                     "\u0414\u043e\u0441\u0442\u0430\u043b\u0430\u0441\u044c \u0411\u043e\u0440\u0435 \u043e\u0442 \u043f\u0440\u0435\u0436\u043d\u0435\u0439 \u0445\u043e\u0437\u044f\u0439\u043a\u0438. \u0421\u043e\u0432\u0441\u0435\u043c \u0441\u0442\u0430\u0440\u0430\u044f."
                  )
                  .method_27694(стиль -> стиль.method_10977(class_124.field_1080).method_10978(false))
            )
         )
      );
      class_2487 метка = new class_2487();
      метка.method_10556("mcfriend_kirka_hozyaiki", true);
      s.method_57379(class_9334.field_49628, class_9279.method_57456(метка));
      s.method_7974(Math.max(0, s.method_7936() - 40));
      return s;
   }

   public static boolean она(class_1799 s) {
      if (!s.method_7960() && s.method_31574(class_1802.field_8647)) {
         class_9279 д = (class_9279)s.method_57824(class_9334.field_49628);
         return д != null && д.method_57461().method_10577("mcfriend_kirka_hozyaiki");
      } else {
         return false;
      }
   }

   public static boolean спрятана(class_1799 s) {
      return она(s) && !MineProgress.взят("\u043a1");
   }

   public static int осталось(class_1799 s) {
      return s.method_7936() - s.method_7919();
   }
}
