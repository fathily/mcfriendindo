package net.donila.friend.nodes;

import java.util.Set;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.donila.friend.place.Book;
import net.donila.friend.task.Gaze;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_3218;

final class ChestWords {
   static final String FULL = "\u043f\u043e\u043b\u043e\u043d";
   static final String UNREACHABLE = "\u043d\u0435 \u043f\u043e\u0434\u043e\u0439\u0442\u0438";
   static final double REACH = 3.5;
   static final int INNER = 1;
   static final int OUTER = 2;
   static final int DOWN = 3;
   static final int UP = 3;
   static final int GIVE_UP = 1200;
   static final int BEFORE = 12;
   static final int AFTER = 8;
   static final int SLOT_PAUSE = 6;

   private ChestWords() {
   }

   private static class_243 centre(class_2338 chest) {
      return class_243.method_24953(chest);
   }

   static class_2338 where(BoryaEntity who, class_3218 level, class_2338 chest) {
      class_2338 best = null;
      double closest = 1.7976931348623157E308;

      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            int flat = dx * dx + dz * dz;
            if (flat >= 1 && flat <= 4) {
               for (int dy = -3; dy <= 3; dy++) {
                  class_2338 spot = chest.method_10069(dx, dy, dz);
                  if (Terrain.standable(level, spot, (double)who.method_17682())) {
                     class_243 eyes = new class_243(
                        (double)spot.method_10263() + 0.5, (double)((float)spot.method_10264() + who.method_5751()), (double)spot.method_10260() + 0.5
                     );
                     if (Box.visible(level, eyes, chest)) {
                        double away = spot.method_10262(who.method_24515());
                        if (away < closest) {
                           closest = away;
                           best = spot;
                        }
                     }
                  }
               }
            }
         }
      }

      return best;
   }

   static final class Near implements Question {
      private final double within;

      Near(double within) {
         this.within = within;
      }

      @Override
      public String ask(Run run) {
         if (run.chest != null) {
            return "\u0434\u0430";
         } else {
            class_3218 level = run.level;
            Book book = Book.of(level);
            long now = level.method_8510();
            run.chest = book.nearestOwn(
               run.who.method_24515(),
               this.within,
               where -> !book.found(where, "\u043f\u043e\u043b\u043e\u043d", now)
                     && !book.found(where, "\u043d\u0435 \u043f\u043e\u0434\u043e\u0439\u0442\u0438", now)
                     && Box.at(level, where) != null
            );
            return run.chest != null ? "\u0434\u0430" : "\u043d\u0435\u0442";
         }
      }
   }

   static final class Put implements Action {
      private final Predicate<class_1799> rule;
      private ChestWords.Put.Phase phase = ChestWords.Put.Phase.OPEN;
      private class_2338 chest;
      private int waited;
      private boolean lifted;
      private boolean over;

      Put(Predicate<class_1799> rule) {
         this.rule = rule;
      }

      @Override
      public Step start(Run run) {
         this.chest = run.chest;
         this.waited = 0;
         this.over = false;
         this.phase = ChestWords.Put.Phase.OPEN;
         if (this.chest == null) {
            return Step.DONE;
         } else {
            Box.open(run.level, this.chest);
            this.lifted = true;
            return Step.RUNNING;
         }
      }

      @Override
      public Step tick(Run run) {
         if (this.over) {
            this.over = false;
            return Step.DONE;
         } else {
            BoryaEntity who = run.who;
            class_3218 level = run.level;
            switch (this.phase) {
               case OPEN:
                  Gaze.глазами(who, ChestWords.centre(this.chest));
                  if (++this.waited >= 12) {
                     this.phase = ChestWords.Put.Phase.PUT;
                  }
                  break;
               case PUT:
                  Gaze.глазами(who, ChestWords.centre(this.chest));
                  class_1263 box = Box.at(level, this.chest);
                  if (box == null) {
                     this.shut(level);
                     this.finish(run);
                  } else if (++this.waited >= 6) {
                     this.waited = 0;
                     int put = Box.moveOne(who.bag(), box, this.rule);
                     if (put > 0) {
                        who.method_6104(class_1268.field_5808);
                        McFriend.LOGGER
                           .info(
                              "\u0411\u043e\u0440\u044f: \u0443\u0431\u0440\u0430\u043b {} \u0432 \u0441\u0443\u043d\u0434\u0443\u043a {}",
                              put,
                              this.chest.method_23854()
                           );
                        if (Box.has(who.bag(), this.rule)) {
                           break;
                        }
                     } else {
                        McFriend.LOGGER
                           .info("\u0411\u043e\u0440\u044f: \u0441\u0443\u043d\u0434\u0443\u043a {} \u043f\u043e\u043b\u043e\u043d", this.chest.method_23854());
                        Book.of(level).looked(this.chest, Set.of("\u043f\u043e\u043b\u043e\u043d"), level.method_8510());
                     }

                     this.waited = 0;
                     this.phase = ChestWords.Put.Phase.CLOSE;
                  }
                  break;
               case CLOSE:
                  Gaze.глазами(who, ChestWords.centre(this.chest));
                  if (++this.waited >= 8) {
                     this.shut(level);
                     this.finish(run);
                  }
            }

            return Step.RUNNING;
         }
      }

      @Override
      public void stop(Run run) {
         if (run.level != null) {
            this.shut(run.level);
         }

         if (this.chest != null) {
            Gaze.отпустить(run.who, ChestWords.centre(this.chest));
         }
      }

      @Override
      public String doing() {
         return this.phase.said;
      }

      @Override
      public boolean gazes() {
         return true;
      }

      private void finish(Run run) {
         if (this.chest != null) {
            Gaze.отпустить(run.who, ChestWords.centre(this.chest));
         }

         run.chest = null;
         this.over = true;
      }

      private void shut(class_3218 level) {
         if (this.lifted && this.chest != null) {
            Box.close(level, this.chest);
            this.lifted = false;
         }
      }

      private static enum Phase {
         OPEN("\u043e\u0442\u043a\u0440\u044b\u0432\u0430\u0435\u0442"),
         PUT("\u0441\u043a\u043b\u0430\u0434\u044b\u0432\u0430\u0435\u0442"),
         CLOSE("\u0437\u0430\u043a\u0440\u044b\u0432\u0430\u0435\u0442");

         final String said;

         private Phase(String said) {
            this.said = said;
         }
      }
   }

   static final class Walk implements Action {
      private int trip = -1;
      private int walked;
      private boolean failed;
      private class_243 взгляд;

      Walk() {
      }

      @Override
      public Step start(Run run) {
         this.trip = -1;
         this.walked = 0;
         this.failed = false;
         return this.go(run);
      }

      @Override
      public Step tick(Run run) {
         return this.go(run);
      }

      @Override
      public void stop(Run run) {
         if (this.mine(run.who)) {
            run.who.stop();
         }

         Gaze.отпустить(run.who, this.взгляд);
      }

      @Override
      public String doing() {
         return "\u0438\u0434\u0451\u0442 \u043a \u0441\u0443\u043d\u0434\u0443\u043a\u0443";
      }

      @Override
      public boolean gazes() {
         return true;
      }

      private boolean mine(BoryaEntity who) {
         return this.trip >= 0 && who.trip() == this.trip;
      }

      private Step go(Run run) {
         if (this.failed) {
            this.failed = false;
            Gaze.отпустить(run.who, this.взгляд);
            return Step.done("\u043d\u0435 \u0434\u043e\u0448\u0451\u043b");
         } else {
            class_2338 chest = run.chest;
            BoryaEntity who = run.who;
            class_3218 level = run.level;
            if (chest == null) {
               Gaze.отпустить(who, this.взгляд);
               return Step.done("\u043d\u0435 \u0434\u043e\u0448\u0451\u043b");
            } else {
               Gaze.глазами(who, ChestWords.centre(chest));
               this.взгляд = who.eyes().точка();
               boolean close = who.method_5707(ChestWords.centre(chest)) <= 12.25;
               if (close && Box.visible(level, who.method_33571(), chest)) {
                  if (this.mine(who)) {
                     who.stop();
                  }

                  return Step.done("\u0434\u043e\u0448\u0451\u043b");
               } else if (this.mine(who)) {
                  if (++this.walked <= 1200) {
                     return Step.RUNNING;
                  } else {
                     McFriend.LOGGER
                        .info(
                           "\u0411\u043e\u0440\u044f: \u0434\u043e \u0441\u0443\u043d\u0434\u0443\u043a\u0430 \u0432 {} \u043d\u0435 \u0434\u043e\u0439\u0442\u0438",
                           chest.method_23854()
                        );
                     this.skip(run, chest);
                     return Step.RUNNING;
                  }
               } else {
                  class_2338 spot = ChestWords.where(who, level, chest);
                  if (spot == null) {
                     McFriend.LOGGER
                        .info(
                           "\u0411\u043e\u0440\u044f: \u043a \u0441\u0443\u043d\u0434\u0443\u043a\u0443 \u0432 {} \u043d\u0435 \u043f\u043e\u0434\u043e\u0439\u0442\u0438 \u0442\u0430\u043a, \u0447\u0442\u043e\u0431\u044b \u0434\u043e\u0441\u0442\u0430\u0442\u044c",
                           chest.method_23854()
                        );
                     this.skip(run, chest);
                     return Step.RUNNING;
                  } else {
                     who.sendTo(spot);
                     this.trip = who.trip();
                     this.walked = 0;
                     return Step.RUNNING;
                  }
               }
            }
         }
      }

      private void skip(Run run, class_2338 chest) {
         Book.of(run.level).looked(chest, Set.of("\u043d\u0435 \u043f\u043e\u0434\u043e\u0439\u0442\u0438"), run.level.method_8510());
         run.chest = null;
         this.failed = true;
      }
   }
}
