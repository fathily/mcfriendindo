package net.donila.friend.debug;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Placed;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.КопаетКамень;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1304;
import net.minecraft.class_1542;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2244;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2680;
import net.minecraft.class_2742;
import net.minecraft.class_3218;
import net.minecraft.class_5218;
import net.minecraft.class_2902.class_2903;

final class ПроверкаКамень {
   static final class_2338 ДОМ = ПроверкаДерево.ДОМ;
   static final int R = 3;
   static final int ПОЛЕ_X = 4491;
   static final int ПОЛЕ_Z = -3002;
   private static final Map<class_2338, class_2680> ВЫКОПАЛ = new LinkedHashMap<>();
   private static final String[][] ВСЕ = new String[][]{
      {"borya", "\u0434\u043e\u0431\u044b\u0447\u0430"},
      {"borya", "\u04381"},
      {"borya", "\u04382"},
      {"fight", "\u043c1"},
      {"fight", "\u043c2"},
      {"mine", "\u043a1"},
      {"mine", "\u043a2"},
      {"mine", "\u043a3"},
      {"mine", "\u043a4"},
      {"mine", "\u043a5"}
   };
   static final List<Проверка.Пункт> ПУНКТЫ = List.of(
      new Проверка.Пункт(
         "\u041a\u0430\u043c\u0435\u043d\u044c: \u0438\u0437 \u0441\u0443\u043d\u0434\u0443\u043a\u0430",
         "\u0422\u044b \u0432 \u0434\u043e\u043c\u0438\u043a\u0435 \u0443 \u0432\u0445\u043e\u0434\u0430. \u041e\u0442\u043a\u0440\u043e\u0439 H. \u0412\u0441\u0435 \u043d\u0430\u0432\u044b\u043a\u0438 \u043d\u0430 \u043a\u0430\u043c\u0435\u043d\u043d\u044b\u0435 \u043e\u0442\u043a\u0440\u044b\u0442\u044b, \u0443 \u0411\u043e\u0440\u0438 \u0432\u0441\u0435 \u043f\u044f\u0442\u044c \u0434\u0435\u0440\u0435\u0432\u044f\u043d\u043d\u044b\u0445, \u0432 \u0441\u0443\u043d\u0434\u0443\u043a\u0435 \u0431\u0443\u043b\u044b\u0436\u043d\u0438\u043a. \u0421\u0442\u043e\u0439 \u0438 \u0441\u043c\u043e\u0442\u0440\u0438.",
         "\u0412 H \u00ab\u0411\u0435\u0440\u0451\u0442 \u0431\u0443\u043b\u044b\u0436\u043d\u0438\u043a \u0438\u0437 \u0441\u0443\u043d\u0434\u0443\u043a\u0430\u00bb, \u043f\u043e\u0442\u043e\u043c \u0443 \u0432\u0435\u0440\u0441\u0442\u0430\u043a\u0430 \u0434\u0435\u043b\u0430\u0435\u0442 \u043a\u0430\u043c\u0435\u043d\u043d\u044b\u0435 \u043c\u0435\u0447, \u043a\u0438\u0440\u043a\u0443, \u0442\u043e\u043f\u043e\u0440, \u043b\u043e\u043f\u0430\u0442\u0443, \u043c\u043e\u0442\u044b\u0433\u0443, \u0432 H \u0437\u043d\u0430\u0447\u043e\u043a \u043a\u0430\u043c\u0435\u043d\u043d\u043e\u0439 \u0432\u0435\u0449\u0438. \u00ab\u0421\u0434\u0435\u043b\u0430\u043b\u00bb \u0433\u043e\u0432\u043e\u0440\u0438\u0442 \u043e\u0434\u0438\u043d \u0440\u0430\u0437. \u0414\u0435\u0440\u0435\u0432\u044f\u043d\u043d\u044b\u0435 \u043e\u0441\u0442\u0430\u044e\u0442\u0441\u044f \u0443 \u043d\u0435\u0433\u043e \u0432 \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u0435, \u0432 \u0437\u0430\u043f\u0430\u0441\u043d\u044b\u0445 \u044f\u0447\u0435\u0439\u043a\u0430\u0445.",
         с -> дома(
               основа(с, "\u0434\u043e\u0431\u044b\u0447\u0430", "\u04381", "\u04382", "\u043c1", "\u043c2", "\u043a1", "\u043a2"),
               8,
               16,
               вещь(class_1802.field_8091),
               вещь(class_1802.field_8647),
               вещь(class_1802.field_8406),
               вещь(class_1802.field_8876),
               вещь(class_1802.field_8167)
            )
      ),
      new Проверка.Пункт(
         "\u041a\u0430\u043c\u0435\u043d\u044c: \u0438\u043d\u0441\u0442\u0440\u0443\u043c\u0435\u043d\u0442\u044b \u0435\u0441\u0442\u044c, \u043a\u0438\u0440\u043a\u0438 \u0438 \u0431\u043e\u044f \u043d\u0435\u0442",
         "\u0422\u044b \u0432 \u0434\u043e\u043c\u0438\u043a\u0435 \u0443 \u0432\u0445\u043e\u0434\u0430, \u0432 \u0440\u0443\u043a\u0435 6 \u0431\u0443\u043b\u044b\u0436\u043d\u0438\u043a\u043e\u0432. \u041e\u0442\u043a\u0440\u043e\u0439 H. \u041e\u0442\u043a\u0440\u044b\u0442\u044b \u00ab\u0414\u043e\u0431\u044b\u0447\u0430\u00bb \u0438 \u043a\u0430\u043c\u0435\u043d\u043d\u044b\u0435 \u0438\u043d\u0441\u0442\u0440\u0443\u043c\u0435\u043d\u0442\u044b, \u043a\u0438\u0440\u043a\u0438 \u0438 \u0431\u043e\u044f \u043d\u0435\u0442. \u041a\u043e\u0433\u0434\u0430 \u0411\u043e\u0440\u044f \u043f\u043e\u043f\u0440\u043e\u0441\u0438\u0442 \u0431\u0443\u043b\u044b\u0436\u043d\u0438\u043a, \u043a\u0438\u043d\u044c \u0435\u043c\u0443 \u0432\u0441\u0435 (Ctrl+Q).",
         "\u0414\u0435\u043b\u0430\u0435\u0442 \u0434\u0435\u0440\u0435\u0432\u044f\u043d\u043d\u044b\u0435 \u0442\u043e\u043f\u043e\u0440, \u043b\u043e\u043f\u0430\u0442\u0443 \u0438 \u043c\u043e\u0442\u044b\u0433\u0443. \u041a\u0438\u0440\u043a\u0443 \u0438 \u043c\u0435\u0447 \u043d\u0435 \u0434\u0435\u043b\u0430\u0435\u0442, \u0432 H \u0438\u0445 \u0437\u043d\u0430\u0447\u043a\u043e\u0432 \u043d\u0435\u0442. \u041f\u0440\u043e\u0441\u0438\u0442 \u0431\u0443\u043b\u044b\u0436\u043d\u0438\u043a \u043e\u0434\u0438\u043d \u0440\u0430\u0437. \u0422\u044b \u043a\u0438\u043d\u0443\u043b: \u0433\u043e\u0432\u043e\u0440\u0438\u0442 \u0441\u043f\u0430\u0441\u0438\u0431\u043e \u0438 \u0434\u0435\u043b\u0430\u0435\u0442 \u043a\u0430\u043c\u0435\u043d\u043d\u044b\u0435 \u0442\u043e\u043f\u043e\u0440, \u043b\u043e\u043f\u0430\u0442\u0443, \u043c\u043e\u0442\u044b\u0433\u0443.",
         с -> дома(основа(с, "\u0434\u043e\u0431\u044b\u0447\u0430", "\u04381", "\u04382"), 8, 0)
               .через(1, б -> с.ты.method_31548().method_5447(с.ты.method_31548().field_7545, new class_1799(class_1802.field_20412, 6)))
      ),
      new Проверка.Пункт(
         "\u041a\u0430\u043c\u0435\u043d\u044c: \u043a\u043e\u043f\u0430\u0435\u0442 \u0441\u0430\u043c",
         "\u0422\u044b \u0432 \u0434\u043e\u043c\u0438\u043a\u0435 \u0443 \u0432\u0445\u043e\u0434\u0430. \u041e\u0442\u043a\u0440\u043e\u0439 H. \u0423 \u0411\u043e\u0440\u0438 \u0434\u0435\u0440\u0435\u0432\u044f\u043d\u043d\u044b\u0435 \u043a\u0438\u0440\u043a\u0430, \u0442\u043e\u043f\u043e\u0440, \u043b\u043e\u043f\u0430\u0442\u0430, \u043c\u043e\u0442\u044b\u0433\u0430; \u0432 \u0441\u0443\u043d\u0434\u0443\u043a\u0435 \u043a\u0430\u043c\u043d\u044f \u043d\u0435\u0442. \u0421\u0442\u043e\u0439, \u043f\u043e\u0442\u043e\u043c \u0432\u044b\u0439\u0434\u0438 \u0438 \u0441\u043c\u043e\u0442\u0440\u0438, \u043a\u0443\u0434\u0430 \u043e\u043d \u0443\u0448\u0451\u043b.",
         "\u0423\u0445\u043e\u0434\u0438\u0442, \u0443\u0436\u0435 \u043d\u0430 \u0431\u0435\u0433\u0443 \u0433\u043e\u0432\u043e\u0440\u0438\u0442, \u0447\u0442\u043e \u0438\u0434\u0451\u0442 \u0437\u0430 \u043a\u0430\u043c\u043d\u0435\u043c. \u0412 H \u00ab\u0418\u0434\u0451\u0442 \u0437\u0430 \u043a\u0430\u043c\u043d\u0435\u043c\u00bb, \u043f\u043e\u0442\u043e\u043c \u00ab\u041a\u043e\u043f\u0430\u0435\u0442 \u0441\u0435\u0431\u0435 \u043a\u0430\u043c\u0435\u043d\u044c\u00bb: \u043d\u0430 \u0441\u0432\u043e\u0451\u043c \u043c\u0435\u0441\u0442\u0435 \u0437\u0430 \u0434\u043e\u043c\u043e\u043c \u043a\u043e\u043f\u0430\u0435\u0442 \u043b\u0435\u0441\u0435\u043d\u043a\u0443 \u0432\u043d\u0438\u0437 \u0434\u043e \u043a\u0430\u043c\u043d\u044f, \u043d\u0435\u0433\u043b\u0443\u0431\u043e\u043a\u043e. \u0412\u043e\u0437\u0432\u0440\u0430\u0449\u0430\u0435\u0442\u0441\u044f \u0438 \u0434\u0435\u043b\u0430\u0435\u0442 \u043a\u0430\u043c\u0435\u043d\u043d\u044b\u0435 \u0442\u043e\u043f\u043e\u0440, \u043b\u043e\u043f\u0430\u0442\u0443, \u043c\u043e\u0442\u044b\u0433\u0443.",
         с -> дома(
               основа(с, "\u0434\u043e\u0431\u044b\u0447\u0430", "\u04381", "\u04382", "\u043a1"),
               8,
               0,
               вещь(class_1802.field_8647),
               вещь(class_1802.field_8406),
               вещь(class_1802.field_8876),
               вещь(class_1802.field_8167)
            )
      ),
      new Проверка.Пункт(
         "\u041a\u0430\u043c\u0435\u043d\u044c: \u0431\u0435\u0437 \u0434\u043e\u043c\u0430, \u0440\u044f\u0434\u043e\u043c \u0441 \u0442\u043e\u0431\u043e\u0439",
         "\u0414\u043e\u043c\u0430 \u043d\u0435\u0442, \u00ab\u0418\u0434\u0438 \u0437\u0430 \u043c\u043d\u043e\u0439\u00bb \u043d\u0430\u0436\u0430\u0442\u0430. \u0423 \u0411\u043e\u0440\u0438 \u0434\u0435\u0440\u0435\u0432\u044f\u043d\u043d\u044b\u0435 \u043a\u0438\u0440\u043a\u0430, \u0442\u043e\u043f\u043e\u0440, \u043b\u043e\u043f\u0430\u0442\u0430, \u043c\u043e\u0442\u044b\u0433\u0430 \u0438 8 \u0431\u0440\u0451\u0432\u0435\u043d. \u0421\u0442\u043e\u0439 \u0440\u044f\u0434\u043e\u043c. \u041a\u043e\u0433\u0434\u0430 \u043e\u043d \u043d\u0430\u0447\u043d\u0451\u0442 \u043a\u043e\u043f\u0430\u0442\u044c, \u043f\u043e\u0445\u043e\u0434\u0438 \u0440\u044f\u0434\u043e\u043c \u0441 \u044f\u043c\u043e\u0439 \u0438 \u043f\u043e\u0434\u043e\u0439\u0434\u0438 \u043a \u043d\u0435\u0439 \u043f\u043e\u0441\u043c\u043e\u0442\u0440\u0435\u0442\u044c. \u041f\u043e\u0442\u043e\u043c \u043e\u0442\u043e\u0439\u0434\u0438 \u043d\u0430 15 \u0431\u043b\u043e\u043a\u043e\u0432 \u0438 \u0441\u043d\u043e\u0432\u0430 \u0441\u0442\u043e\u0439.",
         "\u041f\u043e\u0441\u0442\u043e\u044f\u043b \u0442\u044b: \u0433\u043e\u0432\u043e\u0440\u0438\u0442, \u0447\u0442\u043e \u043d\u0430\u043a\u043e\u043f\u0430\u0435\u0442 \u043a\u0430\u043c\u043d\u044f, \u043a\u043e\u043f\u0430\u0435\u0442 \u0440\u044f\u0434\u043e\u043c \u043b\u0435\u0441\u0435\u043d\u043a\u0443 \u0432\u043d\u0438\u0437. \u0425\u043e\u0434\u0438\u0448\u044c \u0440\u044f\u0434\u043e\u043c, \u043f\u043e\u0434\u0445\u043e\u0434\u0438\u0448\u044c \u043a \u044f\u043c\u0435: \u043a\u043e\u043f\u0430\u0435\u0442 \u0434\u0430\u043b\u044c\u0448\u0435. \u0422\u044b \u0443\u0448\u0451\u043b \u043d\u0430 15: \u0431\u0440\u043e\u0441\u0430\u0435\u0442, \u0433\u043e\u0432\u043e\u0440\u0438\u0442 \u0441\u0432\u043e\u0451 \u0438 \u0438\u0434\u0451\u0442 \u0437\u0430 \u0442\u043e\u0431\u043e\u0439, \u044f\u043c\u043a\u0430 \u043e\u0441\u0442\u0430\u0451\u0442\u0441\u044f. \u0422\u044b \u0432\u0441\u0442\u0430\u043b: \u043a\u043e\u043f\u0430\u0435\u0442 \u0441\u043d\u043e\u0432\u0430 \u0440\u044f\u0434\u043e\u043c, \u043f\u043e\u0442\u043e\u043c \u0441\u0442\u0430\u0432\u0438\u0442 \u0432\u0435\u0440\u0441\u0442\u0430\u043a, \u0434\u0435\u043b\u0430\u0435\u0442 \u043a\u0430\u043c\u0435\u043d\u043d\u044b\u0435 \u0432\u0435\u0449\u0438 \u0438 \u0437\u0430\u0431\u0438\u0440\u0430\u0435\u0442 \u0432\u0435\u0440\u0441\u0442\u0430\u043a.",
         с -> {
            основа(с, "\u0434\u043e\u0431\u044b\u0447\u0430", "\u04381", "\u04382", "\u043a1");
            int y = земля(с.мир, 4491, -3002);
            с.наМесте(new class_2338(4491, y, -3002), 0.0F);
            с.заТобой();
            с.потом(
               б -> {
                  инвентарь(
                     б,
                     вещь(class_1802.field_8647),
                     вещь(class_1802.field_8406),
                     вещь(class_1802.field_8876),
                     вещь(class_1802.field_8167),
                     new class_1799(class_1802.field_8583, 8)
                  );
                  б.method_5859(4493.5, (double)земля(с.мир, 4493, -3002), -3001.5);
               }
            );
         }
      ),
      new Проверка.Пункт(
         "\u041a\u0430\u043c\u0435\u043d\u044c: \u043a\u0438\u0440\u043a\u0430 \u0441\u043b\u043e\u043c\u0430\u043b\u0430\u0441\u044c",
         "\u0423 \u0411\u043e\u0440\u0438 \u0434\u0435\u0440\u0435\u0432\u044f\u043d\u043d\u0430\u044f \u043a\u0438\u0440\u043a\u0430, \u0435\u0439 \u043e\u0441\u0442\u0430\u043b\u043e\u0441\u044c 5 \u0443\u0434\u0430\u0440\u043e\u0432, \u0432\u0435\u0440\u0441\u0442\u0430\u043a \u0438 \u043f\u0430\u043b\u043a\u0438 \u0441 \u0441\u043e\u0431\u043e\u0439, \u043a\u0430\u043c\u043d\u044f \u043d\u0435\u0442, \u043d\u0430\u0432\u044b\u043a \u00ab\u0428\u0430\u0445\u0442\u0430\u00bb \u043e\u0442\u043a\u0440\u044b\u0442. \u041e\u0442\u043a\u0440\u043e\u0439 H, \u0438\u0434\u0438 \u0437\u0430 \u043d\u0438\u043c \u0438 \u0441\u0442\u043e\u0439 \u0443 \u0435\u0433\u043e \u043b\u0435\u0441\u0435\u043d\u043a\u0438, \u043f\u043e\u043a\u0430 \u043e\u043d \u043a\u043e\u043f\u0430\u0435\u0442 \u043a\u0430\u043c\u0435\u043d\u044c.",
         "\u041f\u044f\u0442\u044b\u0439 \u043a\u0430\u043c\u0435\u043d\u044c \u043b\u043e\u043c\u0430\u0435\u0442 \u043a\u0438\u0440\u043a\u0443. \u0421\u0442\u0430\u0432\u0438\u0442 \u0432\u0435\u0440\u0441\u0442\u0430\u043a \u0440\u044f\u0434\u043e\u043c, \u0433\u043e\u0432\u043e\u0440\u0438\u0442 \u043f\u0440\u043e \u043a\u0438\u0440\u043a\u0443, \u0434\u0435\u043b\u0430\u0435\u0442 \u043d\u043e\u0432\u0443\u044e \u043a\u0430\u043c\u0435\u043d\u043d\u0443\u044e, \u0432\u0435\u0440\u0441\u0442\u0430\u043a \u0437\u0430\u0431\u0438\u0440\u0430\u0435\u0442 \u0438 \u043a\u043e\u043f\u0430\u0435\u0442 \u0434\u0430\u043b\u044c\u0448\u0435. \u0422\u044b \u0441\u0442\u043e\u0438\u0448\u044c \u0443 \u043b\u0435\u0441\u0435\u043d\u043a\u0438: \u043e\u043d \u043a\u043e\u043f\u0430\u0435\u0442, \u043a \u0442\u0435\u0431\u0435 \u0442\u0443\u0434\u0430-\u0441\u044e\u0434\u0430 \u043d\u0435 \u0445\u043e\u0434\u0438\u0442. \u041f\u043e\u0442\u043e\u043c \u0434\u043e\u043c\u0430 \u0434\u0435\u043b\u0430\u0435\u0442 \u043a\u0430\u043c\u0435\u043d\u043d\u044b\u0435 \u0442\u043e\u043f\u043e\u0440, \u043b\u043e\u043f\u0430\u0442\u0443, \u043c\u043e\u0442\u044b\u0433\u0443.",
         с -> {
            дома(
               основа(с, "\u0434\u043e\u0431\u044b\u0447\u0430", "\u04381", "\u04382", "\u043a1", "\u043a2"),
               8,
               0,
               кирка(class_1802.field_8647, 5),
               вещь(class_1802.field_8406),
               вещь(class_1802.field_8876),
               вещь(class_1802.field_8167),
               вещь(class_1802.field_8465),
               new class_1799(class_1802.field_8600, 2)
            );
            открытьЕщё(с.мир, "borya", "\u0448\u0430\u0445\u0442\u0430");
         }
      ),
      new Проверка.Пункт(
         "\u041a\u0430\u043c\u0435\u043d\u044c: \u0441 \u043d\u0443\u043b\u044f",
         "\u0422\u044b \u0432 \u0434\u043e\u043c\u0438\u043a\u0435 \u0443 \u0432\u0445\u043e\u0434\u0430. \u041e\u0442\u043a\u0440\u043e\u0439 H. \u0412\u0441\u0435 \u043d\u0430\u0432\u044b\u043a\u0438 \u043d\u0430 \u043a\u0430\u043c\u0435\u043d\u043d\u044b\u0435 \u043e\u0442\u043a\u0440\u044b\u0442\u044b, \u0443 \u0411\u043e\u0440\u0438 \u043d\u0435\u0442 \u043d\u0438 \u043e\u0434\u043d\u043e\u0439 \u0432\u0435\u0449\u0438, \u0441\u0443\u043d\u0434\u0443\u043a \u043f\u0443\u0441\u0442. \u0418\u0434\u0438 \u0437\u0430 \u043d\u0438\u043c \u0438 \u0441\u043c\u043e\u0442\u0440\u0438.",
         "\u0423\u0445\u043e\u0434\u0438\u0442 \u0432 \u0440\u043e\u0449\u0443 \u0438 \u0440\u0443\u0431\u0438\u0442 \u0440\u0443\u043a\u0430\u043c\u0438, \u0442\u043e\u043f\u043e\u0440 \u0442\u0430\u043c \u043d\u0435 \u0434\u0435\u043b\u0430\u0435\u0442. \u0414\u043e\u043c\u0430 \u0434\u0435\u043b\u0430\u0435\u0442 \u043e\u0434\u043d\u0443 \u0434\u0435\u0440\u0435\u0432\u044f\u043d\u043d\u0443\u044e \u043a\u0438\u0440\u043a\u0443. \u0423\u0445\u043e\u0434\u0438\u0442 \u0437\u0430 \u043a\u0430\u043c\u043d\u0435\u043c, \u043a\u043e\u043f\u0430\u0435\u0442 \u0435\u0433\u043e \u0438 \u0434\u043e\u043c\u0430 \u0434\u0435\u043b\u0430\u0435\u0442 \u043a\u0430\u043c\u0435\u043d\u043d\u044b\u0435 \u043c\u0435\u0447, \u043a\u0438\u0440\u043a\u0443, \u0442\u043e\u043f\u043e\u0440, \u043b\u043e\u043f\u0430\u0442\u0443, \u043c\u043e\u0442\u044b\u0433\u0443. \u0414\u0435\u0440\u0435\u0432\u044f\u043d\u043d\u044b\u0445 \u043c\u0435\u0447\u0430, \u0442\u043e\u043f\u043e\u0440\u0430, \u043b\u043e\u043f\u0430\u0442\u044b \u0438 \u043c\u043e\u0442\u044b\u0433\u0438 \u043d\u0435 \u0434\u0435\u043b\u0430\u0435\u0442. \u0421\u0434\u0435\u043b\u0430\u043b \u043a\u0430\u043c\u0435\u043d\u043d\u0443\u044e \u043a\u0438\u0440\u043a\u0443: \u0432 H \u0432 \u044f\u0447\u0435\u0439\u043a\u0435 \u043a\u0438\u0440\u043a\u0438 \u0441\u0440\u0430\u0437\u0443 \u043e\u043d\u0430, \u043d\u0435 \u0434\u0435\u0440\u0435\u0432\u044f\u043d\u043d\u0430\u044f.",
         с -> {
            for (int[] д : ПроверкаДерево.РОЩА) {
               с.деревоНаЗемле(д[0], д[1]);
            }

            дома(основа(с, "\u0434\u043e\u0431\u044b\u0447\u0430", "\u04381", "\u04382", "\u043c1", "\u043c2", "\u043a1", "\u043a2"), 0, 0);
         }
      )
   );

   private ПроверкаКамень() {
   }

   static void безСледов(class_3218 мир) {
      Path файл = файлНавыков(мир);
      if (Files.exists(файл)) {
         try {
            for (String строка : Files.readAllLines(файл)) {
               String[] вк = строка.strip().split(" ");
               if (вк.length == 2 && OpenSkills.открыт(вк[0], вк[1])) {
                  OpenSkills.переключить(вк[0], вк[1]);
               }
            }

            Files.delete(файл);
         } catch (IOException var7) {
            McFriend.LOGGER
               .warn(
                  "\u041f\u0420\u041e\u0412\u0415\u0420\u041a\u0410 | \u043a\u0430\u043c\u0435\u043d\u044c: \u043d\u0430\u0432\u044b\u043a\u0438 \u043d\u0435 \u0432\u0435\u0440\u043d\u0443\u043b",
                  var7
               );
         }
      }

      КопаетКамень.копнул = null;
      List<Entry<class_2338, class_2680>> было = new ArrayList<>(ВЫКОПАЛ.entrySet());
      Collections.reverse(было);

      for (Entry<class_2338, class_2680> к : было) {
         мир.method_22350(к.getKey());
         мир.method_8652(к.getKey(), к.getValue(), 18);
      }

      for (class_2338 p : ВЫКОПАЛ.keySet()) {
         for (class_1542 e : мир.method_18467(class_1542.class, new class_238(p).method_1014(4.0))) {
            e.method_31472();
         }

         for (class_2338 в : class_2338.method_10097(p.method_10069(-3, -2, -3), p.method_10069(3, 3, 3))) {
            if (мир.method_8320(в).method_27852(class_2246.field_9980)) {
               мир.method_8652(в, class_2246.field_10124.method_9564(), 2);
            }
         }
      }

      if (!ВЫКОПАЛ.isEmpty()) {
         McFriend.LOGGER
            .info(
               "\u041f\u0420\u041e\u0412\u0415\u0420\u041a\u0410 | \u043a\u0430\u043c\u0435\u043d\u044c: \u0437\u0430\u0441\u044b\u043f\u0430\u043b {} \u043a\u043b\u0435\u0442\u043e\u043a \u043b\u0435\u0441\u0435\u043d\u043a\u0438",
               ВЫКОПАЛ.size()
            );
      }

      ВЫКОПАЛ.clear();
      int y = ПроверкаДерево.рельеф(мир, 4491, -3002);

      for (class_2338 p : class_2338.method_10094(4467, y - 4, -3026, 4515, y + 10, -2978)) {
         if (мир.method_8320(p).method_27852(class_2246.field_9980)) {
            мир.method_8652(p, class_2246.field_10124.method_9564(), 2);
         }
      }

      for (class_1542 e : мир.method_18467(class_1542.class, new class_238(4465.0, (double)(y - 8), -3028.0, 4517.0, (double)(y + 20), -2976.0))) {
         e.method_31472();
      }
   }

   private static Path файлНавыков(class_3218 мир) {
      return мир.method_8503().method_27050(class_5218.field_24188).resolve("\u043a\u0430\u043c\u0435\u043d\u044c-\u043d\u0430\u0432\u044b\u043a\u0438.txt");
   }

   private static void открытьЕщё(class_3218 мир, String ветка, String узел) {
      if (!OpenSkills.открыт(ветка, узел)) {
         OpenSkills.открыть(ветка, узел);

         try {
            Files.write(файлНавыков(мир), List.of(ветка + " " + узел), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
         } catch (IOException var4) {
            McFriend.LOGGER
               .warn(
                  "\u041f\u0420\u041e\u0412\u0415\u0420\u041a\u0410 | \u043a\u0430\u043c\u0435\u043d\u044c: \u043d\u0430\u0432\u044b\u043a {} \u043d\u0435 \u0437\u0430\u043f\u0438\u0441\u0430\u043b",
                  узел,
                  var4
               );
         }
      }
   }

   private static void навыки(class_3218 мир, String... ид) {
      List<String> открыл = new ArrayList<>();
      List<String> нужны = List.of(ид);

      for (String[] вк : ВСЕ) {
         boolean нужен = нужны.contains(вк[1]);
         if (нужен && !OpenSkills.открыт(вк[0], вк[1])) {
            OpenSkills.открыть(вк[0], вк[1]);
            открыл.add(вк[0] + " " + вк[1]);
         } else if (!нужен && OpenSkills.открыт(вк[0], вк[1])) {
            OpenSkills.переключить(вк[0], вк[1]);
         }
      }

      try {
         Files.write(файлНавыков(мир), открыл);
      } catch (IOException var9) {
         McFriend.LOGGER
            .warn(
               "\u041f\u0420\u041e\u0412\u0415\u0420\u041a\u0410 | \u043a\u0430\u043c\u0435\u043d\u044c: \u0441\u043f\u0438\u0441\u043e\u043a \u043d\u0430\u0432\u044b\u043a\u043e\u0432 \u043d\u0435 \u0437\u0430\u043f\u0438\u0441\u0430\u043b",
               var9
            );
      }
   }

   private static int земля(class_3218 мир, int x, int z) {
      мир.method_8497(x >> 4, z >> 4);
      return мир.method_8624(class_2903.field_13203, x, z);
   }

   private static Проверка.Сцена основа(Проверка.Сцена с, String... навыки) {
      навыки(с.мир, навыки);
      КопаетКамень.копнул = (где, что) -> ВЫКОПАЛ.putIfAbsent(где, что);
      return с;
   }

   private static void инвентарь(BoryaEntity б, class_1799... вещи) {
      б.bag().method_5448();
      б.bag().method_5447(35, new class_1799(class_1802.field_8831, 64));
      б.bag().method_5447(36, new class_1799(class_1802.field_8831, 64));

      for (class_1799 s : вещи) {
         class_1799 остаток = б.stow(s);
         if (!остаток.method_7960()) {
            McFriend.LOGGER
               .warn(
                  "\u041f\u0420\u041e\u0412\u0415\u0420\u041a\u0410 | \u043a\u0430\u043c\u0435\u043d\u044c: \u0432 \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u044c \u043d\u0435 \u0432\u043b\u0435\u0437\u043b\u043e {}",
                  остаток
               );
         }
      }

      б.method_6122(class_1268.field_5808, class_1799.field_8037);
      б.method_5673(class_1304.field_6171, class_1799.field_8037);
      б.flip("\u0445\u043e\u0434\u0438\u0442\u044c \u0437\u0430 \u043c\u043d\u043e\u0439", false);
   }

   private static Проверка.Сцена дома(Проверка.Сцена с, int брёвен, int камня, class_1799... вещи) {
      class_3218 мир = с.мир;
      int x = ДОМ.method_10263();
      int z = ДОМ.method_10260();
      int y = ПроверкаДерево.рельеф(мир, x, z);
      class_2338 сундук = new class_2338(x + 2, y, z - 2);
      Placed.ставитНачал();

      try {
         с.домик(ДОМ, 3, true);
         мир.method_8652(new class_2338(x, y + 1, z + 3), class_2246.field_10033.method_9564(), 2);
         мир.method_8652(new class_2338(x, y, z + 3), class_2246.field_10161.method_9564(), 2);
         мир.method_8652(new class_2338(x - 3, y + 1, z), class_2246.field_10124.method_9564(), 2);
         мир.method_8652(new class_2338(x - 3, y, z), class_2246.field_10124.method_9564(), 2);
         class_2680 кровать = (class_2680)class_2246.field_10069.method_9564().method_11657(class_2244.field_11177, class_2350.field_11043);
         мир.method_8652(new class_2338(x - 2, y, z - 1), (class_2680)кровать.method_11657(class_2244.field_9967, class_2742.field_12557), 2);
         мир.method_8652(new class_2338(x - 2, y, z - 2), (class_2680)кровать.method_11657(class_2244.field_9967, class_2742.field_12560), 2);
         мир.method_8652(сундук, class_2246.field_10034.method_9564(), 2);
         мир.method_8652(new class_2338(x + 2, y, z + 2), class_2246.field_9980.method_9564(), 2);
      } finally {
         Placed.ставитКончил();
      }

      class_1263 ящик = Box.at(мир, сундук);
      if (ящик != null) {
         if (брёвен > 0) {
            ящик.method_5447(0, new class_1799(class_1802.field_8583, брёвен));
         }

         if (камня > 0) {
            ящик.method_5447(1, new class_1799(class_1802.field_20412, камня));
         }
      }

      с.наМесте(new class_2338(x - 1, y, z + 1), -135.0F);
      class_2338 кроватьБори = new class_2338(x - 2, y, z - 2);
      return с.потом(б -> {
         инвентарь(б, вещи);
         б.method_5859((double)x + 0.5, (double)y, (double)z + 0.5);
         б.кровать().назначить(б, кроватьБори);
      });
   }

   private static class_1799 вещь(class_1792 что) {
      return new class_1799(что);
   }

   private static class_1799 кирка(class_1792 какая, int ударов) {
      class_1799 к = new class_1799(какая);
      к.method_7974(к.method_7936() - ударов);
      return к;
   }
}
