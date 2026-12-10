package net.donila.friend.talk;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.task.Постройки;
import net.minecraft.class_1297;
import net.minecraft.class_2378;
import net.minecraft.class_2960;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_7923;

public final class Sounds {
   private static final Map<String, List<class_3414>> ГОЛОСА = new LinkedHashMap<>();
   private static final Map<String, Integer> ПРОШЛЫЙ = new LinkedHashMap<>();
   private static final Map<String, String> ПОКА = Map.of("\u0437\u043b\u043e\u0439", "\u0432\u043e\u0440\u0447\u0438\u0442");
   public static final String УРОН = "\u0443\u0440\u043e\u043d";
   public static final String МУРЧИТ = "\u043c\u0443\u0440\u0447\u0438\u0442";

   private Sounds() {
   }

   public static void register() {
      завести("\u0441\u043f\u043e\u043a\u043e\u0439\u043d\u043e", "calm", 6);
      завести("\u0440\u0430\u0434\u043e\u0441\u0442\u044c", "joy", 0);
      завести("\u0438\u0441\u043f\u0443\u0433", "fear", 0);
      завести("\u0432\u043e\u043f\u0440\u043e\u0441", "ask", 0);
      завести("\u0432\u043e\u0440\u0447\u0438\u0442", "mad", 5);
      завести("\u0437\u043b\u043e\u0439", "angry", 0);
   }

   private static String какое(String настроение) {
      if (есть(настроение)) {
         return настроение;
      } else {
         String замена = ПОКА.get(настроение);
         return замена != null && есть(замена) ? замена : "\u0441\u043f\u043e\u043a\u043e\u0439\u043d\u043e";
      }
   }

   private static boolean есть(String настроение) {
      return ГОЛОСА.containsKey(настроение) && !ГОЛОСА.get(настроение).isEmpty();
   }

   public static void ай(class_1297 who) {
      who.method_37908().method_43129(null, who, class_3417.field_14867, class_3419.field_15254, Постройки.тише(who), 1.0F);
   }

   public static void голосом(class_1297 who, String настроение) {
      if ("\u0443\u0440\u043e\u043d".equals(настроение)) {
         ай(who);
      } else {
         List<class_3414> голоса = ГОЛОСА.get(какое(настроение));
         if (голоса != null && !голоса.isEmpty()) {
            who.method_37908()
               .method_43129(null, who, голоса.get(who.method_59922().method_43048(голоса.size())), class_3419.field_15254, Постройки.тише(who), 1.0F);
         }
      }
   }

   public static boolean знаю(String настроение) {
      return "\u0443\u0440\u043e\u043d".equals(настроение) || ГОЛОСА.containsKey(настроение);
   }

   private static void завести(String настроение, String файл, int сколько) {
      List<class_3414> голоса = new ArrayList<>();

      for (int номер = 1; номер <= сколько; номер++) {
         class_2960 имя = McFriend.id(файл + номер);
         голоса.add((class_3414)class_2378.method_10230(class_7923.field_41172, имя, class_3414.method_47908(имя)));
      }

      ГОЛОСА.put(настроение, голоса);
   }

   public static void мяу(class_1297 who, String настроение) {
      float громкость = Постройки.тише(who);
      if ("\u0443\u0440\u043e\u043d".equals(настроение)) {
         who.method_37908().method_55116(who, class_3417.field_14867, class_3419.field_15254, громкость, 1.0F);
      } else if ("\u043c\u0443\u0440\u0447\u0438\u0442".equals(настроение)) {
         who.method_37908().method_55116(who, class_3417.field_14741, class_3419.field_15254, громкость, 1.0F);
      } else {
         String какое = какое(настроение);
         List<class_3414> голоса = ГОЛОСА.get(какое);
         if (голоса != null && !голоса.isEmpty()) {
            who.method_37908().method_55116(who, выбрать(какое, голоса), class_3419.field_15254, громкость, 1.0F);
         }
      }
   }

   private static class_3414 выбрать(String настроение, List<class_3414> голоса) {
      if (голоса.size() == 1) {
         return голоса.get(0);
      } else {
         Integer прошлый = ПРОШЛЫЙ.get(настроение);
         int взят = (int)(Math.random() * (double)(голоса.size() - (прошлый == null ? 0 : 1)));
         if (прошлый != null && взят >= прошлый) {
            взят++;
         }

         ПРОШЛЫЙ.put(настроение, взят);
         return голоса.get(взят);
      }
   }
}
