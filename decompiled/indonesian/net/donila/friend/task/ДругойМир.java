package net.donila.friend.task;

import java.util.HashSet;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents.AfterPlayerChange;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.Unload;
import net.minecraft.class_1510;
import net.minecraft.class_1657;
import net.minecraft.class_1923;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2487;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_7134;
import net.minecraft.class_1297.class_5529;

public final class ДругойМир {
   static final double ДОГНАЛ = 10.0;
   static final double ДОШЁЛ = 5.0;
   static final int ДЕРЖАТЬ = 1;
   private boolean домойПешком;
   private class_2338 куда;
   private boolean тыВернулся;
   private final Set<Long> держу = new HashSet<>();
   private boolean драконПобеждён;
   public static boolean ТЫ_ВНЕ_ДЛЯ_СТЕНДА;

   public ДругойМир() {
   }

   public boolean домойПешком() {
      return this.домойПешком;
   }

   public class_2338 куда() {
      return this.куда;
   }

   public static boolean верхний(class_1937 мир) {
      return ДругойМир.Мир.какой(мир) == ДругойМир.Мир.ВЕРХ;
   }

   public static void подключить() {
      ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((AfterPlayerChange)(ты, откуда, куда) -> {
         for (class_3218 мир : ты.field_13995.method_3738()) {
            if (верхний(мир)) {
               for (BoryaEntity боря : мир.method_18198(ModEntities.BORYA, б -> б.method_5805())) {
                  боря.другойМир().тыПерешёл(боря, ДругойМир.Мир.какой(откуда), ДругойМир.Мир.какой(куда));
               }
            }
         }
      });
      ServerEntityEvents.ENTITY_UNLOAD
         .register(
            (Unload)(кто, край) -> {
               if (кто instanceof class_1510
                  && кто.method_35049() == class_5529.field_26998
                  && ДругойМир.Мир.какой(край) == ДругойМир.Мир.КРАЙ
                  && !край.method_18456().isEmpty()) {
                  for (class_3218 мир : край.method_8503().method_3738()) {
                     if (верхний(мир)) {
                        for (BoryaEntity боря : мир.method_18198(ModEntities.BORYA, б -> б.method_5805())) {
                           if (боря.met().встреч(Lines.ШАХТА_ДРАКОН) == 0) {
                              боря.другойМир().драконПобеждён = true;
                              McFriend.LOGGER
                                 .info(
                                    "\u0411\u043e\u0440\u044f: \u0434\u0440\u0430\u043a\u043e\u043d \u0432 \u041a\u0440\u0430\u0435 \u0443\u0431\u0438\u0442, \u043f\u043e\u043a\u0430 \u0442\u044b \u0442\u0430\u043c \u2014 \u043f\u0440\u0438 \u0432\u0441\u0442\u0440\u0435\u0447\u0435 \u043f\u043e\u0440\u0430\u0434\u0443\u044e\u0441\u044c"
                                 );
                           }
                        }
                     }
                  }
               }
            }
         );
   }

   public void тыПерешёл(BoryaEntity who, ДругойМир.Мир откуда, ДругойМир.Мир куда) {
      if (куда == ДругойМир.Мир.ВЕРХ) {
         if (this.домойПешком && откуда != ДругойМир.Мир.ВЕРХ) {
            this.тыВернулся = true;
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0442\u044b \u0432\u0435\u0440\u043d\u0443\u043b\u0441\u044f \u0438\u0437 {}, \u044f \u0438\u0434\u0443 \u0434\u043e\u043c\u043e\u0439 \u2014 \u0434\u043e\u0433\u043e\u043d\u0438\u0448\u044c, \u043f\u043e\u0439\u0434\u0443 \u0441 \u0442\u043e\u0431\u043e\u0439",
                  откуда == ДругойМир.Мир.АД ? "\u0430\u0434\u0430" : "\u041a\u0440\u0430\u044f"
               );
         }
      } else if (откуда == ДругойМир.Мир.ВЕРХ) {
         boolean кнопка = who.switched("\u0445\u043e\u0434\u0438\u0442\u044c \u0437\u0430 \u043c\u043d\u043e\u0439");
         boolean вместеВШахте = who.шахта().заперта();
         boolean провожали = who.проводить() != BoryaEntity.Проводить.НЕТ && Теснота.подЗемлёй(who.method_37908(), who.method_24515());
         if (кнопка) {
            who.flip("\u0445\u043e\u0434\u0438\u0442\u044c \u0437\u0430 \u043c\u043d\u043e\u0439", false);
         }

         class_2338 домой = this.домой(who);
         if (куда == ДругойМир.Мир.КРАЙ) {
            this.домойПешком = false;
            this.тыВернулся = false;
            boolean перенёс = Teleport.вМир(
               who,
               домой,
               "\u0442\u044b \u0443\u0448\u0451\u043b \u0432 \u041a\u0440\u0430\u0439 \u2014 \u0441\u0440\u0430\u0437\u0443 "
                  + (
                     who.дом().дом() != null
                        ? "\u0434\u043e\u043c\u043e\u0439"
                        : "\u043a \u0442\u043e\u0447\u043a\u0435 \u043f\u043e\u044f\u0432\u043b\u0435\u043d\u0438\u044f \u043c\u0438\u0440\u0430"
                  )
            );
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0442\u044b \u0432 \u041a\u0440\u0430\u0435 \u2014 \u043a\u043d\u043e\u043f\u043a\u0430 {}, {}",
                  кнопка ? "\u043f\u043e\u0433\u0430\u0441\u043b\u0430" : "\u043d\u0435 \u0431\u044b\u043b\u0430",
                  перенёс
                     ? "\u043f\u0435\u0440\u0435\u043d\u0451\u0441\u0441\u044f"
                     : "\u043f\u0435\u0440\u0435\u043d\u0435\u0441\u0442\u0438\u0441\u044c \u043d\u0435 \u0432\u044b\u0448\u043b\u043e"
               );
            this.держатьСразу(who);
         } else {
            if (!кнопка && !вместеВШахте && !провожали) {
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0442\u044b \u0443\u0448\u0451\u043b \u0432 \u0430\u0434 \u2014 \u0436\u0438\u0432\u0443, \u043a\u0430\u043a \u0436\u0438\u043b"
                  );
            } else {
               this.домойПешком = true;
               this.куда = домой;
               this.тыВернулся = false;
               who.проводить(BoryaEntity.Проводить.НЕТ);
               who.stop();
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0442\u044b \u0443\u0448\u0451\u043b \u0432 \u0430\u0434 ({}) \u2014 \u0438\u0434\u0443 {} \u043f\u0435\u0448\u043a\u043e\u043c, {}",
                     new Object[]{
                        кнопка
                           ? "\u0441 \u043a\u043d\u043e\u043f\u043a\u043e\u0439"
                           : (
                              вместеВШахте
                                 ? "\u0448\u0430\u0445\u0442\u0430 \u0432\u043c\u0435\u0441\u0442\u0435"
                                 : "\u043f\u0440\u043e\u0432\u043e\u0434\u044b"
                           ),
                        who.дом().дом() != null
                           ? "\u0434\u043e\u043c\u043e\u0439"
                           : "\u043a \u0442\u043e\u0447\u043a\u0435 \u043f\u043e\u044f\u0432\u043b\u0435\u043d\u0438\u044f",
                        домой.method_23854()
                     }
                  );
            }

            this.держатьСразу(who);
         }
      }
   }

   private void держатьСразу(BoryaEntity who) {
      if (who.method_37908() instanceof class_3218 мир) {
         this.держать(мир, who);
      }
   }

   private class_2338 домой(BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      return дом != null ? class_2338.method_49637(дом.x(), (double)дом.низ(), дом.z()) : who.method_37908().method_43126();
   }

   public void tick(BoryaEntity who) {
      if (who.method_37908() instanceof class_3218 мир) {
         if (who.field_6012 % 10 == 0 && this.домойПешком) {
            this.дорогаДомой(мир, who);
         }

         if (who.field_6012 % 20 == 0) {
            this.держать(мир, who);
            this.радоватьсяПобеде(мир, who);
         }
      }
   }

   private void радоватьсяПобеде(class_3218 мир, BoryaEntity who) {
      if (this.драконПобеждён) {
         if (who.met().встреч(Lines.ШАХТА_ДРАКОН) > 0) {
            this.драконПобеждён = false;
         } else if (!who.method_6113() && !who.вОбмороке()) {
            class_1657 ты = мир.method_18460(who, 10.0);
            if (ты != null && !ты.method_7325() && ты.method_5805() && who.method_6057(ты)) {
               if (Remark.сказать(who, Lines.ШАХТА_ДРАКОН, null)) {
                  who.met().встретил(Lines.ШАХТА_ДРАКОН);
                  this.драконПобеждён = false;
                  McFriend.LOGGER
                     .info(
                        "\u0411\u043e\u0440\u044f: \u0442\u044b \u0432\u0435\u0440\u043d\u0443\u043b\u0441\u044f \u0438\u0437 \u041a\u0440\u0430\u044f \u0441 \u043f\u043e\u0431\u0435\u0434\u043e\u0439 \u2014 \u0440\u0430\u0434\u0443\u044e\u0441\u044c"
                     );
               }
            }
         }
      }
   }

   private void дорогаДомой(class_3218 мир, BoryaEntity who) {
      if (this.куда == null) {
         this.домойПешком = false;
      } else {
         double dx = (double)this.куда.method_10263() + 0.5 - who.method_23317();
         double dz = (double)this.куда.method_10260() + 0.5 - who.method_23321();
         if (Math.sqrt(dx * dx + dz * dz) <= 5.0) {
            this.домойПешком = false;
            this.тыВернулся = false;
            who.stop();
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0434\u043e\u0448\u0451\u043b {} \u043f\u0435\u0448\u043a\u043e\u043c",
                  who.дом().дом() != null
                     ? "\u0434\u043e\u043c\u043e\u0439"
                     : "\u0434\u043e \u0442\u043e\u0447\u043a\u0438 \u043f\u043e\u044f\u0432\u043b\u0435\u043d\u0438\u044f"
               );
         } else if (this.тыВернулся) {
            class_1657 ты = мир.method_18460(who, 10.0);
            if (ты != null && !ты.method_7325() && ты.method_5805() && who.method_6057(ты)) {
               this.домойПешком = false;
               this.тыВернулся = false;
               who.stop();
               who.flip("\u0445\u043e\u0434\u0438\u0442\u044c \u0437\u0430 \u043c\u043d\u043e\u0439", true);
               who.заМнойОтсюда(ты.method_24515(), мир.method_8510());
               boolean сказал = Remark.сказать(who, Lines.ШАХТА_ВЕРНУЛСЯ, null);
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u0442\u044b \u0434\u043e\u0433\u043d\u0430\u043b \u043c\u0435\u043d\u044f \u043f\u043e \u0434\u043e\u0440\u043e\u0433\u0435 \u0434\u043e\u043c\u043e\u0439 \u2014 \u0441\u043d\u043e\u0432\u0430 \u00ab\u0438\u0434\u0438 \u0437\u0430 \u043c\u043d\u043e\u0439\u00bb{}",
                     сказал ? ", \u0440\u0430\u0434" : ""
                  );
            }
         }
      }
   }

   private void держать(class_3218 мир, BoryaEntity who) {
      boolean надо = this.домойПешком;

      for (class_3222 игрок : мир.method_8503().method_3760().method_14571()) {
         if (!верхний(игрок.method_37908())) {
            надо = true;
         }
      }

      if (ТЫ_ВНЕ_ДЛЯ_СТЕНДА) {
         надо = true;
      }

      Set<Long> куски = new HashSet<>();
      if (надо && верхний(мир)) {
         class_1923 ц = who.method_31476();

         for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
               куски.add(class_1923.method_8331(ц.field_9181 + dx, ц.field_9180 + dz));
            }
         }
      }

      for (long к : куски) {
         if (!this.держу.contains(к) && !мир.method_17984().contains(к)) {
            мир.method_17988(class_1923.method_8325(к), class_1923.method_8332(к), true);
            this.держу.add(к);
         }
      }

      for (long кx : Set.copyOf(this.держу)) {
         if (!куски.contains(кx)) {
            мир.method_17988(class_1923.method_8325(кx), class_1923.method_8332(кx), false);
            this.держу.remove(кx);
         }
      }
   }

   public void отпустить(BoryaEntity who) {
      if (who.method_37908() instanceof class_3218 мир) {
         for (long к : this.держу) {
            мир.method_17988(class_1923.method_8325(к), class_1923.method_8332(к), false);
         }

         this.держу.clear();
      }
   }

   public int держим() {
      return this.держу.size();
   }

   public void save(class_2487 tag) {
      class_2487 моё = new class_2487();
      моё.method_10556("\u0434\u043e\u043c\u043e\u0439\u041f\u0435\u0448\u043a\u043e\u043c", this.домойПешком);
      моё.method_10556("\u0442\u044b\u0412\u0435\u0440\u043d\u0443\u043b\u0441\u044f", this.тыВернулся);
      моё.method_10556("\u0434\u0440\u0430\u043a\u043e\u043d\u041f\u043e\u0431\u0435\u0436\u0434\u0451\u043d", this.драконПобеждён);
      if (this.куда != null) {
         моё.method_10544("\u043a\u0443\u0434\u0430", this.куда.method_10063());
      }

      моё.method_10564("\u0434\u0435\u0440\u0436\u0443", this.держу.stream().mapToLong(Long::longValue).toArray());
      tag.method_10566("mcfriend_\u0434\u0440\u0443\u0433\u043e\u0439_\u043c\u0438\u0440", моё);
   }

   public void load(class_2487 tag) {
      if (tag.method_10545("mcfriend_\u0434\u0440\u0443\u0433\u043e\u0439_\u043c\u0438\u0440")) {
         class_2487 моё = tag.method_10562("mcfriend_\u0434\u0440\u0443\u0433\u043e\u0439_\u043c\u0438\u0440");
         this.домойПешком = моё.method_10577("\u0434\u043e\u043c\u043e\u0439\u041f\u0435\u0448\u043a\u043e\u043c");
         this.тыВернулся = моё.method_10577("\u0442\u044b\u0412\u0435\u0440\u043d\u0443\u043b\u0441\u044f");
         this.драконПобеждён = моё.method_10577("\u0434\u0440\u0430\u043a\u043e\u043d\u041f\u043e\u0431\u0435\u0436\u0434\u0451\u043d");
         this.куда = моё.method_10545("\u043a\u0443\u0434\u0430") ? class_2338.method_10092(моё.method_10537("\u043a\u0443\u0434\u0430")) : null;
         this.держу.clear();

         for (long к : моё.method_10565("\u0434\u0435\u0440\u0436\u0443")) {
            this.держу.add(к);
         }
      }
   }

   public static enum Мир {
      ВЕРХ,
      АД,
      КРАЙ;

      private Мир() {
      }

      public static ДругойМир.Мир какой(class_1937 мир) {
         return мир.method_40134().method_40225(class_7134.field_37667) ? АД : (мир.method_40134().method_40225(class_7134.field_37668) ? КРАЙ : ВЕРХ);
      }
   }
}
