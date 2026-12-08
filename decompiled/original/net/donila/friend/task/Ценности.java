package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Drops;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2960;

public final class Ценности {
   public static final long ПЕРЕРЫВ = 1200L;
   static final long ЖДАТЬ_СВОБОДЫ = 600L;
   static final String ЗОЛОТОЕ = "\u0437\u043e\u043b\u043e\u0442\u043e\u0435 \u044f\u0431\u043b\u043e\u043a\u043e";
   private final Deque<Ценности.Подарок> ждут = new ArrayDeque<>();
   private final Map<String, Long> фразаВ = new HashMap<>();

   public Ценности() {
   }

   public static String метка(class_1799 s) {
      if (s.method_7960()) {
         return null;
      } else if (s.method_31574(class_1802.field_8367)) {
         return "\u0437\u0430\u0447\u0430\u0440\u043e\u0432\u0430\u043d\u043d\u043e\u0435 \u044f\u0431\u043b\u043e\u043a\u043e";
      } else if (s.method_31574(class_1802.field_8463)) {
         return "\u0437\u043e\u043b\u043e\u0442\u043e\u0435 \u044f\u0431\u043b\u043e\u043a\u043e";
      } else if (s.method_31574(class_1802.field_8477)) {
         return "\u0430\u043b\u043c\u0430\u0437";
      } else if (s.method_31574(class_1802.field_8687)) {
         return "\u0438\u0437\u0443\u043c\u0440\u0443\u0434";
      } else if (s.method_31574(class_1802.field_22020)) {
         return "\u043d\u0435\u0437\u0435\u0440\u0438\u0442";
      } else if (s.method_31574(class_1802.field_8288)) {
         return "\u0442\u043e\u0442\u0435\u043c";
      } else {
         return s.method_31574(class_1802.field_8833) ? "\u044d\u043b\u0438\u0442\u0440\u044b" : null;
      }
   }

   public void подобрал(BoryaEntity who, Drops.Taken взято) {
      String метка = метка(взято.what());
      if (метка != null && взято.from() != null) {
         boolean яблоко = взято.what().method_31574(class_1802.field_8463) || взято.what().method_31574(class_1802.field_8367);
         if (!яблоко || !who.голод().ждётОтвета() && (!(who.tasks().current() instanceof Поесть п) || !п.просит())) {
            long сейчас = who.method_37908().method_8510();
            if (Цветы.беда(who) || Инструменты.молча(who)) {
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0446\u0435\u043d\u043d\u043e\u0435 {} \u043e\u0442 \u0442\u0435\u0431\u044f \u2014 \u043c\u043e\u043b\u0447\u0430, \u0431\u0435\u0434\u0430",
                     метка
                  );
            } else if (this.наПерерыве(метка, сейчас)) {
               who.eyes().выходка(9, 1.5F);
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0446\u0435\u043d\u043d\u043e\u0435 {} \u043e\u0442 \u0442\u0435\u0431\u044f \u2014 \u043f\u0435\u0440\u0435\u0440\u044b\u0432, \u043c\u043e\u043b\u0447\u0430 \u0438 \u0441 \u0443\u043b\u044b\u0431\u043a\u043e\u0439",
                     метка
                  );
            } else {
               this.ждут.add(new Ценности.Подарок(взято.what().method_46651(1), метка, взято.from(), сейчас));
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0446\u0435\u043d\u043d\u043e\u0435 {} \u043e\u0442 \u0442\u0435\u0431\u044f \u2014 \u043f\u043e\u0434\u043d\u044f\u043b, \u0441\u043a\u0430\u0436\u0443",
                     метка
                  );
            }
         }
      }
   }

   Ценности.Подарок первый(BoryaEntity who) {
      long сейчас = who.method_37908().method_8510();

      while (!this.ждут.isEmpty()) {
         Ценности.Подарок п = this.ждут.peek();
         if (сейчас - п.когда() <= 600L && !this.наПерерыве(п.метка(), сейчас) && п.от() != null && п.от().method_5805()) {
            return п;
         }

         this.ждут.poll();
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u0446\u0435\u043d\u043d\u043e\u0435 {} \u2014 \u0442\u0430\u043a \u0438 \u043d\u0435 \u0441\u043a\u0430\u0437\u0430\u043b, \u043c\u043e\u043b\u0447\u0430",
               п.метка()
            );
      }

      return null;
   }

   void сказал(Ценности.Подарок п, long сейчас) {
      this.ждут.remove(п);
      this.фразаВ.put(п.метка(), сейчас);
   }

   void забыть(Ценности.Подарок п) {
      this.ждут.remove(п);
   }

   static class_2960 вид(Ценности.Подарок п) {
      return "\u0437\u043e\u043b\u043e\u0442\u043e\u0435 \u044f\u0431\u043b\u043e\u043a\u043e".equals(п.метка()) ? Lines.ЕДА_ЗОЛОТО : Lines.ЦЕННОЕ;
   }

   static Set<String> метки(Ценности.Подарок п) {
      return "\u0437\u043e\u043b\u043e\u0442\u043e\u0435 \u044f\u0431\u043b\u043e\u043a\u043e".equals(п.метка()) ? Set.of() : Set.of(п.метка());
   }

   private boolean наПерерыве(String метка, long сейчас) {
      Long было = this.фразаВ.get(метка);
      return было != null && сейчас - было < 1200L;
   }

   public void безПерерыва() {
      this.фразаВ.clear();
      this.ждут.clear();
   }

   static record Подарок(class_1799 вещь, String метка, class_1657 от, long когда) {
   }
}
