package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.minecraft.class_1657;
import net.minecraft.class_2338;

public final class Ashore implements Task {
   static final int RANK = 20;
   static final int INNER = 1;
   static final int OUTER = 3;
   static final int DOWN = 4;
   static final int UP = 3;
   static final double ПОДОШЁЛ = 3.5;
   static final int ИДТИ = 160;
   private Lines.Фраза фраза;
   private class_1657 ты;
   private int trip = -1;
   private int ждать;

   public Ashore() {
   }

   @Override
   public String name() {
      return "\u0432\u044b\u043b\u0435\u0437 \u0438\u0437 \u0432\u043e\u0434\u044b";
   }

   @Override
   public int rank() {
      return 20;
   }

   @Override
   public String doing() {
      return this.фраза == null ? "" : "\u043f\u043e\u0434\u0445\u043e\u0434\u0438\u0442 \u043a \u0442\u0435\u0431\u0435";
   }

   @Override
   public boolean claims(BoryaEntity who) {
      return who.вода().ждётПодойти() && !who.method_5799();
   }

   @Override
   public void begin(BoryaEntity who) {
      this.ты = who.вода().кому();
      this.фраза = who.вода().взятьПодойти();
      this.trip = -1;
      this.ждать = 160;
      if (this.ты != null && this.фраза != null) {
         class_2338 куда = who.шахта().нельзяЗаТобой()
            ? null
            : Spots.near(who.method_37908(), Spots.of(who.method_37908()), this.ты.method_24515(), 1, 3, 4, 3, who.method_24515(), (double)who.method_17682());
         if (куда != null) {
            who.hurry(false);
            who.вплавь(false);
            who.безЛопаты(true);
            who.sendTo(куда);
            this.trip = who.trip();
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0432\u044b\u043b\u0435\u0437 \u0438\u0437 \u0432\u043e\u0434\u044b \u2014 \u043f\u043e\u0434\u0445\u043e\u0436\u0443 \u043a \u0442\u0435\u0431\u0435, \u0442\u044b \u0432 {} \u0431\u043b",
                  String.format(Locale.ROOT, "%.1f", who.method_5739(this.ты))
               );
         }
      } else {
         this.фраза = null;
      }
   }

   @Override
   public void tick(BoryaEntity who) {
      if (this.фраза != null) {
         boolean подошёл = (double)who.method_5739(this.ты) <= 3.5;
         if (подошёл || !this.идёт(who) || --this.ждать <= 0) {
            if (this.идёт(who)) {
               who.stop();
            }

            this.trip = -1;
            who.вода()
               .сказатьНаБерегу(
                  who,
                  this.фраза,
                  this.ты,
                  подошёл
                     ? "\u043f\u043e\u0434\u043e\u0448\u0451\u043b \u043a \u0442\u0435\u0431\u0435"
                     : "\u043d\u0435 \u0434\u043e\u0448\u0451\u043b \u0434\u043e \u0442\u0435\u0431\u044f"
               );
            this.фраза = null;
         }
      }
   }

   @Override
   public void end(BoryaEntity who) {
      if (this.идёт(who)) {
         who.stop();
      }

      who.безЛопаты(false);
      this.фраза = null;
      this.ты = null;
      this.trip = -1;
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.фраза == null;
   }

   private boolean идёт(BoryaEntity who) {
      return this.trip >= 0 && who.trip() == this.trip;
   }
}
