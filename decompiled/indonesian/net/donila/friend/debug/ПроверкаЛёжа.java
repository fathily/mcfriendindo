package net.donila.friend.debug;

import java.util.List;
import net.donila.friend.McFriend;
import net.minecraft.class_1299;
import net.minecraft.class_1429;
import net.minecraft.class_1576;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_3218;
import net.minecraft.class_2902.class_2903;

final class ПроверкаЛёжа {
   static final int X = -48;
   static final int Z = -240;
   static final List<Проверка.Пункт> ПУНКТЫ = List.of(
      new Проверка.Пункт(
         "\u0411\u0435\u0437 \u0441\u043e\u0437\u043d\u0430\u043d\u0438\u044f: \u043b\u0435\u0436\u0438\u0442, \u043a\u0430\u043a \u0443\u043f\u0430\u043b",
         "\u0411\u043e\u0440\u044f \u0431\u0435\u0437 \u0441\u043e\u0437\u043d\u0430\u043d\u0438\u044f \u0443 \u0442\u0435\u0431\u044f \u043f\u043e\u0434 \u043d\u043e\u0433\u0430\u043c\u0438, \u0432 10 \u0431\u043b\u043e\u043a\u0430\u0445 \u0437\u0430 \u043d\u0438\u043c \u0441\u0442\u043e\u0438\u0442 \u043a\u0430\u0434\u0430\u0432\u0440: \u044d\u0442\u043e \u043e\u043d \u0435\u0433\u043e \u0443\u043b\u043e\u0436\u0438\u043b. \u0423 \u0442\u0435\u0431\u044f \u0432 \u0440\u0443\u043a\u0435 3 \u0430\u043b\u043c\u0430\u0437\u0430 \u0438 \u0434\u043e\u0441\u043a\u0438. \u0411\u0440\u043e\u0441\u044c \u0411\u043e\u0440\u0435 \u0430\u043b\u043c\u0430\u0437 \u0438 \u043f\u0430\u0440\u0443 \u0434\u043e\u0441\u043e\u043a, \u0443\u0434\u0430\u0440\u044c \u0435\u0433\u043e \u043f\u0430\u0440\u0443 \u0440\u0430\u0437, \u043f\u043e\u0445\u043e\u0434\u0438 \u0432\u043e\u043a\u0440\u0443\u0433. \u041f\u043e\u0442\u043e\u043c \u043d\u0430\u043f\u0438\u0448\u0438 /\u0431\u043e\u0440\u044f \u043e\u0447\u043d\u0438\u0441\u044c.",
         "\u041f\u043e\u043a\u0430 \u043b\u0435\u0436\u0438\u0442, \u0442\u0435\u043b\u043e \u0438 \u0433\u043e\u043b\u043e\u0432\u0430 \u043d\u0435 \u043f\u043e\u0432\u043e\u0440\u0430\u0447\u0438\u0432\u0430\u044e\u0442\u0441\u044f \u043d\u0438 \u043a \u043a\u0430\u0434\u0430\u0432\u0440\u0443, \u043d\u0438 \u043d\u0430 \u0431\u0440\u043e\u0448\u0435\u043d\u043d\u043e\u0435, \u043d\u0438 \u043d\u0430 \u0442\u0435\u0431\u044f. \u0420\u0443\u043a\u0438 \u0438 \u043d\u043e\u0433\u0438 \u043d\u0435 \u043f\u043e\u043a\u0430\u0447\u0438\u0432\u0430\u044e\u0442\u0441\u044f. \u0410\u043b\u043c\u0430\u0437 \u0438 \u0434\u043e\u0441\u043a\u0438 \u043b\u0435\u0436\u0430\u0442 \u0440\u044f\u0434\u043e\u043c, \u043e\u043d \u0438\u0445 \u043d\u0435 \u043f\u043e\u0434\u0431\u0438\u0440\u0430\u0435\u0442. \u041e\u0447\u043d\u0443\u043b\u0441\u044f: \u043a\u0430\u0434\u0430\u0432\u0440 \u043f\u0440\u043e\u043f\u0430\u0434\u0430\u0435\u0442, \u0411\u043e\u0440\u044f \u0432\u0441\u0442\u0430\u0451\u0442, \u043e\u0433\u043b\u044f\u0434\u044b\u0432\u0430\u0435\u0442\u0441\u044f \u043a\u0430\u043a \u043e\u0431\u044b\u0447\u043d\u043e \u0438 \u043f\u043e\u0434\u0431\u0438\u0440\u0430\u0435\u0442 \u0430\u043b\u043c\u0430\u0437.",
         ПроверкаЛёжа::лёжа
      )
   );

   private ПроверкаЛёжа() {
   }

   private static int земля(class_3218 мир, int x, int z) {
      мир.method_8497(x >> 4, z >> 4);
      return мир.method_8624(class_2903.field_13203, x, z);
   }

   private static Проверка.Сцена лёжа(Проверка.Сцена с) {
      class_3218 мир = с.мир;
      int y = земля(мир, -45, -240);
      с.наМесте(new class_2338(-45, y, -240), 90.0F);

      for (class_1429 зверь : мир.method_18467(class_1429.class, new class_238(-72.0, (double)(y - 16), -264.0, -24.0, (double)(y + 16), -216.0))) {
         зверь.method_31472();
      }

      с.ты.method_31548().method_5447(с.ты.method_31548().field_7545, new class_1799(class_1802.field_8477, 3));
      с.ты.method_31548().method_7394(new class_1799(class_1802.field_8118, 16));
      class_1576[] кадавры = new class_1576[]{null};
      return с.потом(б -> б.method_5859(-47.5, (double)земля(мир, -48, -240), -239.5))
         .когда(
            б -> кадавры[0] != null && !б.погиб(),
            б -> {
               кадавры[0].method_31472();
               McFriend.LOGGER
                  .info(
                     "\u041f\u0420\u041e\u0412\u0415\u0420\u041a\u0410 | \u043b\u0451\u0436\u0430: \u043e\u0447\u043d\u0443\u043b\u0441\u044f \u2014 \u043a\u0430\u0434\u0430\u0432\u0440 \u043f\u0440\u043e\u0447\u044c"
                  );
            }
         )
         .через(
            20,
            б -> {
               class_1576 кадавр = (class_1576)class_1299.field_6071.method_5883(мир);
               if (кадавр != null) {
                  кадавры[0] = кадавр;
                  кадавр.method_5808(-57.5, (double)земля(мир, -58, -240), -239.5, 270.0F, 0.0F);
                  кадавр.method_5977(true);
                  кадавр.method_5803(true);
                  мир.method_8649(кадавр);
                  б.method_6033(1.0F);
                  б.method_5643(б.method_48923().method_48812(кадавр), 100.0F);
                  McFriend.LOGGER
                     .info(
                        "\u041f\u0420\u041e\u0412\u0415\u0420\u041a\u0410 | \u043b\u0451\u0436\u0430: \u043a\u0430\u0434\u0430\u0432\u0440 \u0443\u043b\u043e\u0436\u0438\u043b \u0411\u043e\u0440\u044e, \u0431\u0435\u0437 \u0441\u043e\u0437\u043d\u0430\u043d\u0438\u044f {}",
                        б.погиб()
                     );
               }
            }
         );
   }
}
