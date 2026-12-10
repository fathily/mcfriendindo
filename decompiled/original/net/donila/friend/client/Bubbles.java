package net.donila.friend.client;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.talk.Bubble;
import net.donila.friend.talk.Sounds;
import net.donila.friend.talk.Speaks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_5481;
import net.minecraft.class_898;
import net.minecraft.class_327.class_6415;

@Environment(EnvType.CLIENT)
public final class Bubbles {
   private static final float ВЫШЕ = 0.5F;
   private static final double ДАЛЕКО = 24.0;
   private static final double СЛЫШНО = 32.0;
   private static final int ШИРИНА = 140;
   private static final int СТРОК = 3;
   private static final int ФОН = -2147483648;
   private static final int БЕЛЫЙ = -1;
   private static final int ПУСТО = 0;
   private static final int ЯРКО = 15728880;
   private static final Map<Integer, Integer> СКАЗАННОЕ = new HashMap<>();

   private Bubbles() {
   }

   public static void draw(class_1297 who, class_4587 pose, class_4597 buffers, int light) {
      if (who instanceof Speaks говорящий && !who.method_5767()) {
         Bubble облако = говорящий.bubble();
         String текст = облако.текст();
         if (текст != null && !текст.isEmpty()) {
            class_310 игра = class_310.method_1551();
            class_898 рисует = игра.method_1561();
            if (рисует.method_23168(who) > 576.0) {
               return;
            }

            class_327 шрифт = игра.field_1772;
            List<class_5481> строки = шрифт.method_1728(class_2561.method_43470(текст), 140);
            if (строки.isEmpty()) {
               return;
            }

            int всего = Math.min(3, строки.size());
            pose.method_22903();
            pose.method_46416(0.0F, who.method_17682() + 0.5F, 0.0F);
            pose.method_22907(рисует.method_24197());
            pose.method_22905(0.025F, -0.025F, 0.025F);
            int высота = всего * 9;

            for (int i = 0; i < всего; i++) {
               class_5481 строка = строки.get(i);
               float слева = (float)(-шрифт.method_30880(строка)) / 2.0F;
               float сверху = (float)(i * 9 - высота);
               шрифт.method_22942(строка, слева, сверху, 0, false, pose.method_23760().method_23761(), buffers, class_6415.field_33993, -2147483648, 15728880);
               шрифт.method_22942(строка, слева, сверху, -1, true, pose.method_23760().method_23761(), buffers, class_6415.field_33993, 0, 15728880);
            }

            pose.method_22909();
            return;
         }

         return;
      }
   }

   public static void слушать(class_310 игра) {
      if (игра.field_1724 != null && игра.field_1687 != null) {
         for (class_1297 рядом : игра.field_1687.method_18112()) {
            if (рядом instanceof Speaks) {
               Speaks говорит = (Speaks)рядом;
               if (!(рядом.method_5858(игра.field_1724) > 1024.0)) {
                  Bubble облако = говорит.bubble();
                  int номер = облако.номер();
                  Integer было = СКАЗАННОЕ.put(рядом.method_5628(), номер);
                  if (было != null && было != номер && (!облако.текст().isEmpty() || "\u043c\u0443\u0440\u0447\u0438\u0442".equals(облако.настроение()))) {
                     Sounds.мяу(рядом, облако.настроение());
                  }
               }
            }
         }
      }
   }
}
