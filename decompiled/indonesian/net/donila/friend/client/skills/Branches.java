package net.donila.friend.client.skills;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2960;

@Environment(EnvType.CLIENT)
final class Branches {
   static final Set<String> ЗАБАГОВАНЫ = Set.of("\u0448\u0430\u0445\u0442\u0430", "\u0434\u043e\u0431\u044b\u0447\u0430");
   static final String ЗАБАГОВАНО = "\u041f\u043e\u043a\u0430 \u043e\u0447\u0435\u043d\u044c \u0437\u0430\u0431\u0430\u0433\u043e\u0432\u0430\u043d\u043e";
   static final int ЗАБАГОВАНО_ЦВЕТ = 16733525;
   private static final String[] МАТЕРИАЛ = new String[]{
      "\u0414\u0435\u0440\u0435\u0432\u044f\u043d\u043d\u044b\u0435",
      "\u041a\u0430\u043c\u0435\u043d\u043d\u044b\u0435 \u0438 \u0437\u043e\u043b\u043e\u0442\u044b\u0435",
      "\u0416\u0435\u043b\u0435\u0437\u043d\u044b\u0435",
      "\u0410\u043b\u043c\u0430\u0437\u043d\u044b\u0435",
      "\u041d\u0435\u0437\u0435\u0440\u0438\u0442\u043e\u0432\u044b\u0435"
   };
   private static final String[] ЧЕМ = new String[]{
      "\u0434\u0435\u0440\u0435\u0432\u044f\u043d\u043d\u044b\u043c\u0438",
      "\u043a\u0430\u043c\u0435\u043d\u043d\u044b\u043c\u0438 \u0438 \u0437\u043e\u043b\u043e\u0442\u044b\u043c\u0438",
      "\u0436\u0435\u043b\u0435\u0437\u043d\u044b\u043c\u0438",
      "\u0430\u043b\u043c\u0430\u0437\u043d\u044b\u043c\u0438",
      "\u043d\u0435\u0437\u0435\u0440\u0438\u0442\u043e\u0432\u044b\u043c\u0438"
   };
   private static final class_1792[][] ИНСТРУМЕНТЫ = new class_1792[][]{
      {class_1802.field_8406, class_1802.field_8876, class_1802.field_8167},
      {class_1802.field_8062, class_1802.field_8776, class_1802.field_8431},
      {class_1802.field_8475, class_1802.field_8699, class_1802.field_8609},
      {class_1802.field_8556, class_1802.field_8250, class_1802.field_8527},
      {class_1802.field_22025, class_1802.field_22023, class_1802.field_22026}
   };
   static final Branches.Ветка БОРЯ;

   private Branches() {
   }

   static {
      List<Branches.Узел> узлы = new ArrayList<>();

      for (int i = 0; i < 5; i++) {
         class_1792[] и = ИНСТРУМЕНТЫ[i];
         узлы.add(
            new Branches.Узел(
               "\u0438" + (i + 1),
               0,
               i + 1,
               Branches.Вид.МОЖНО,
               new class_1799(и[0]),
               -1.0F,
               -2.0F,
               -11.0F,
               13.0F,
               List.of(new Branches.Веер(new class_1799(и[1]), -38.0F), new Branches.Веер(new class_1799(и[2]), 38.0F)),
               true,
               Branches.Знак.НИЧЕГО,
               МАТЕРИАЛ[i] + " \u0438\u043d\u0441\u0442\u0440\u0443\u043c\u0435\u043d\u0442\u044b",
               "\u0420\u0430\u0431\u043e\u0442\u0430\u0435\u0442 "
                  + ЧЕМ[i]
                  + " \u0438\u043d\u0441\u0442\u0440\u0443\u043c\u0435\u043d\u0442\u0430\u043c\u0438."
            )
         );
      }

      узлы.add(
         new Branches.Узел(
            "\u0431\u043e\u0439",
            1,
            1,
            Branches.Вид.МОЖНО,
            new class_1799(class_1802.field_8371),
            -1.0F,
            -2.0F,
            -11.0F,
            13.0F,
            List.of(),
            true,
            Branches.Знак.НИЧЕГО,
            "\u0411\u043e\u0439",
            "\u0423\u0447\u0438\u0442\u0441\u044f \u0434\u0440\u0430\u0442\u044c\u0441\u044f. \u041e\u0442\u043a\u0440\u044b\u0432\u0430\u0435\u0442 \u0432\u0435\u0442\u043a\u0443 \u0431\u043e\u044f."
         )
      );
      узлы.add(
         new Branches.Узел(
            "\u0448\u0430\u0445\u0442\u0430",
            1,
            2,
            Branches.Вид.МОЖНО,
            new class_1799(class_1802.field_16539),
            -1.0F,
            -2.0F,
            -11.0F,
            13.0F,
            List.of(),
            true,
            Branches.Знак.НИЧЕГО,
            "\u0428\u0430\u0445\u0442\u0430",
            "\u0425\u043e\u0434\u0438\u0442 \u0441 \u0442\u043e\u0431\u043e\u0439 \u0432 \u0448\u0430\u0445\u0442\u0443."
         )
      );
      узлы.add(
         new Branches.Узел(
            "\u0434\u043e\u0431\u044b\u0447\u0430",
            1,
            4,
            Branches.Вид.МОЖНО,
            new class_1799(class_1802.field_8465),
            -1.0F,
            -2.0F,
            -11.0F,
            13.0F,
            List.of(),
            true,
            Branches.Знак.НИЧЕГО,
            "\u0414\u043e\u0431\u044b\u0447\u0430",
            "\u0421\u0430\u043c \u0434\u0435\u043b\u0430\u0435\u0442 \u0441\u0435\u0431\u0435 \u0432\u0435\u0449\u0438."
         )
      );
      int[][] пустые = new int[][]{{1, 5}, {2, 1}, {2, 3}, {2, 5}, {3, 2}, {3, 3}, {3, 5}};

      for (int[] п : пустые) {
         узлы.add(
            new Branches.Узел(
               "?" + п[0] + п[1], п[0], п[1], Branches.Вид.ПУСТО, class_1799.field_8037, 0.0F, 0.0F, 0.0F, 0.0F, List.of(), true, Branches.Знак.НИЧЕГО, "", ""
            )
         );
      }

      БОРЯ = new Branches.Ветка(
         "borya",
         "\u0411\u043e\u0440\u044f",
         McFriend.id("textures/gui/skills/branch_borya.png"),
         List.copyOf(узлы),
         List.of(
            "\u0418\u043d\u0441\u0442\u0440\u0443\u043c\u0435\u043d\u0442\u044b",
            "\u041b\u043e\u0432\u043a\u043e\u0441\u0442\u044c",
            "\u0412\u044b\u043d\u043e\u0441\u043b\u0438\u0432\u043e\u0441\u0442\u044c",
            "\u041c\u0435\u0448\u043e\u043a"
         ),
         Set.of()
      );
   }

   @Environment(EnvType.CLIENT)
   static record Веер(class_1799 что, float угол) {
   }

   @Environment(EnvType.CLIENT)
   static record Ветка(String id, String название, class_2960 окно, List<Branches.Узел> узлы, List<String> ряды, Set<Integer> безСвязей) {
   }

   @Environment(EnvType.CLIENT)
   static enum Вид {
      ЕСТЬ,
      МОЖНО,
      ПУСТО;

      private Вид() {
      }
   }

   @Environment(EnvType.CLIENT)
   static enum Знак {
      НИЧЕГО,
      КРИТ,
      ВЗМАХ;

      private Знак() {
      }
   }

   @Environment(EnvType.CLIENT)
   static record Узел(
      String id,
      int ряд,
      int ст,
      Branches.Вид вид,
      class_1799 значок,
      float sx,
      float sy,
      float рукX,
      float рукY,
      List<Branches.Веер> веер,
      boolean место,
      Branches.Знак знак,
      String имя,
      String что
   ) {
   }
}
