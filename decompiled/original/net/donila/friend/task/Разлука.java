package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.class_1301;
import net.minecraft.class_1657;
import net.minecraft.class_2487;

public final class Разлука {
   static final double ВРОЗЬ = 60.0;
   static final long ДОЛГО = 12000L;
   static final double ВСТРЕТИЛИСЬ = 8.0;
   static final long ЖДАТЬ_ВСТРЕЧИ = 3600L;
   static final int РАЗ_В = 20;
   private long врозь;
   private long рядомС = -1L;

   public Разлука() {
   }

   public long врозь() {
      return this.врозь;
   }

   public void врозь(long тиков) {
      this.врозь = тиков;
      this.рядомС = -1L;
   }

   public void tick(BoryaEntity who) {
      if (!who.method_37908().method_8608() && who.field_6012 % 20 == 0) {
         class_1657 ты = who.method_37908()
            .method_8604(who.method_23317(), who.method_23318(), who.method_23321(), -1.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805());
         if (ты != null) {
            double даль = (double)who.method_5739(ты);
            long сейчас = who.method_37908().method_8510();
            if (даль > 60.0) {
               this.рядомС = -1L;
               if (!ждёт(who)) {
                  this.врозь += 20L;
               }
            } else if (this.врозь < 12000L) {
               this.врозь = 0L;
               this.рядомС = -1L;
            } else {
               if (this.рядомС < 0L) {
                  this.рядомС = сейчас;
               }

               if (даль <= 8.0 && !who.method_6113() && !who.вОбмороке() && Sights.видитТебя(who, ты)) {
                  long минут = this.врозь / 1200L;
                  if (Remark.сказать(who, Lines.ДОЛГИЙ_ПУТЬ, null)) {
                     McFriend.LOGGER
                        .info(
                           "\u0411\u043e\u0440\u044f: \u0434\u043e\u043b\u0433\u043e \u0448\u0451\u043b \u043a \u0442\u0435\u0431\u0435 \u2014 {} \u043c\u0438\u043d \u0432\u0440\u043e\u0437\u044c, \u0434\u043e\u0448\u0451\u043b: \u0440\u0430\u0434\u0443\u044e\u0441\u044c",
                           минут
                        );
                     this.врозь = 0L;
                     this.рядомС = -1L;
                  }
               } else {
                  if (сейчас - this.рядомС > 3600L) {
                     McFriend.LOGGER
                        .info(
                           "\u0411\u043e\u0440\u044f: \u0434\u043e\u043b\u0433\u0430\u044f \u0440\u0430\u0437\u043b\u0443\u043a\u0430 \u2014 \u043f\u0440\u0438\u0448\u0451\u043b \u0431\u043b\u0438\u0436\u0435 {} \u0431\u043b, \u0430 \u0432\u0441\u0442\u0440\u0435\u0447\u0438 \u043d\u0435\u0442 3 \u043c\u0438\u043d: \u0437\u0430\u0431\u044b\u043b",
                           60
                        );
                     this.врозь = 0L;
                     this.рядомС = -1L;
                  }
               }
            }
         }
      }
   }

   static boolean ждёт(BoryaEntity who) {
      return who.уДома() || who.шахта().нельзяЗаТобой() || who.method_6113();
   }

   public void save(class_2487 tag) {
      tag.method_10544("\u0420\u0430\u0437\u043b\u0443\u043a\u0430\u0412\u0440\u043e\u0437\u044c", this.врозь);
   }

   public void load(class_2487 tag) {
      this.врозь = tag.method_10537("\u0420\u0430\u0437\u043b\u0443\u043a\u0430\u0412\u0440\u043e\u0437\u044c");
      this.рядомС = -1L;
   }
}
