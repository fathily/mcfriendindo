package net.donila.friend.item;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.debug.RouteReport;
import net.donila.friend.debug.Slice;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.move.Breaking;
import net.donila.friend.move.Move;
import net.donila.friend.move.Moves;
import net.donila.friend.move.Route;
import net.donila.friend.move.Router;
import net.donila.friend.move.Terrain;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents.ModifyEntries;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1271;
import net.minecraft.class_1657;
import net.minecraft.class_1761;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1838;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2378;
import net.minecraft.class_238;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_3222;
import net.minecraft.class_5134;
import net.minecraft.class_5321;
import net.minecraft.class_7923;
import net.minecraft.class_7924;
import net.minecraft.class_1792.class_1793;
import net.minecraft.server.MinecraftServer;

public class ModItems {
   public static final class_1792 WAND = (class_1792)class_2378.method_10230(
      class_7923.field_41178, McFriend.id("wand"), new ModItems.Wand(new class_1793().method_7889(1))
   );
   private static final class_5321<class_1761> TOOLS = class_5321.method_29179(class_7924.field_44688, class_2960.method_60656("tools_and_utilities"));
   public static final class_1792 MARKER = (class_1792)class_2378.method_10230(
      class_7923.field_41178, McFriend.id("marker"), new Marker(new class_1793().method_7889(1))
   );
   public static final class_1792 GAUGE = (class_1792)class_2378.method_10230(
      class_7923.field_41178, McFriend.id("gauge"), new Gauge(new class_1793().method_7889(1))
   );
   public static final class_1792 CHISEL = (class_1792)class_2378.method_10230(
      class_7923.field_41178, McFriend.id("chisel"), new Chisel(new class_1793().method_7889(1))
   );
   public static final class_1792 FRAME = (class_1792)class_2378.method_10230(
      class_7923.field_41178, McFriend.id("frame"), new Frame(new class_1793().method_7889(1))
   );
   public static final class_1792 STAMP = (class_1792)class_2378.method_10230(
      class_7923.field_41178, McFriend.id("stamp"), new Stamp(new class_1793().method_7889(1))
   );
   public static final class_1792 CALL = (class_1792)class_2378.method_10230(
      class_7923.field_41178, McFriend.id("call"), new Call(new class_1793().method_7889(1))
   );
   public static final class_1792 EXIT = (class_1792)class_2378.method_10230(
      class_7923.field_41178, McFriend.id("exit"), new Exit(new class_1793().method_7889(1))
   );
   public static final class_1792 RECORDER = (class_1792)class_2378.method_10230(
      class_7923.field_41178, McFriend.id("recorder"), new Recorder(new class_1793().method_7889(1))
   );

   public ModItems() {
   }

   public static void register() {
      ItemGroupEvents.modifyEntriesEvent(TOOLS).register((ModifyEntries)entries -> {
         entries.method_45421(WAND);
         entries.method_45421(MARKER);
         entries.method_45421(GAUGE);
         entries.method_45421(CHISEL);
         entries.method_45421(CALL);
         entries.method_45421(EXIT);
         entries.method_45421(RECORDER);
         entries.method_45421(STAMP);
         entries.method_45421(FRAME);
      });
   }

   public static class Wand extends class_1792 {
      private static final double SEARCH = 256.0;
      private static final int LOG_MOVES = 80;
      private static final Map<UUID, class_2338> STARTS = new HashMap<>();
      private static final Map<UUID, ModItems.Wand.Plan> PLANS = new HashMap<>();
      private static float millis;
      private static int cells;

      public static class_2338[] lastPair(class_1657 player) {
         ModItems.Wand.Plan plan = PLANS.get(player.method_5667());
         return plan == null ? null : new class_2338[]{plan.from(), plan.to()};
      }

      public static void watchTools(MinecraftServer server) {
         for (class_3222 player : server.method_3760().method_14571()) {
            ModItems.Wand.Plan plan = PLANS.get(player.method_5667());
            if (plan != null) {
               class_1799 now = player.method_6079();
               double mining = player.method_45325(class_5134.field_51581);
               if (now.method_7909() != plan.tool() || !(Math.abs(mining - plan.mining()) < 1.0E-6)) {
                  replan(player, plan.from(), plan.to());
               }
            }
         }
      }

      private static void replan(class_3222 player, class_2338 from, class_2338 to) {
         long began = System.nanoTime();
         ModItems.Wand.Found found = plan(player, from, to);
         double ms = (double)(System.nanoTime() - began) / 1000000.0;
         Route route = found.route();
         remember(player, from, to);
         draw(player, from, to, route);
         class_1799 tool = player.method_6079();
         player.method_7353(
            class_2561.method_43470(
               String.format(
                  "[%s \u00b7 %s] %d \u0445\u043e\u0434\u043e\u0432, \u0446\u0435\u043d\u0430 %.0f \u0442\u0438\u043a\u043e\u0432",
                  tool.method_7960() ? "\u0440\u0443\u043a\u043e\u0439" : tool.method_7964().getString(),
                  found.run() ? "\u0431\u0435\u0433\u043e\u043c" : "\u0448\u0430\u0433\u043e\u043c",
                  route.size(),
                  route.cost()
               )
            ),
            true
         );
         McFriend.LOGGER
            .info(
               "\u0423\u043a\u0430\u0437\u043a\u0430: \u043f\u0435\u0440\u0435\u043b\u043e\u0436\u0438\u043b\u0430 \u043c\u0430\u0440\u0448\u0440\u0443\u0442 \u043f\u043e\u0434 \u00ab{}\u00bb {} \u2014 {} \u0445\u043e\u0434\u043e\u0432, \u0446\u0435\u043d\u0430 {}, {} \u043c\u0441",
               new Object[]{
                  tool.method_7960() ? "\u0440\u0443\u043a\u043e\u0439" : tool.method_7964().getString(),
                  found.run() ? "\u0411\u0415\u0413\u041e\u041c" : "\u0428\u0410\u0413\u041e\u041c",
                  route.size(),
                  String.format("%.1f", route.cost()),
                  String.format("%.1f", ms)
               }
            );
      }

      private static void remember(class_1657 player, class_2338 from, class_2338 to) {
         PLANS.put(player.method_5667(), new ModItems.Wand.Plan(from, to, player.method_6079().method_7909(), player.method_45325(class_5134.field_51581)));
      }

      public Wand(class_1793 properties) {
         super(properties);
      }

      public class_1269 method_7884(class_1838 context) {
         class_1937 level = context.method_8045();
         if (level.field_9236) {
            return class_1269.field_5812;
         } else {
            class_1657 player = context.method_8036();
            class_2338 spot = Terrain.footing(level, context.method_8037().method_10093(context.method_8038()), 1.8);
            return player != null && player.method_5715() ? this.plan(context, player, spot) : this.send(context, player, spot);
         }
      }

      public class_1271<class_1799> method_7836(class_1937 level, class_1657 player, class_1268 hand) {
         class_1799 held = player.method_5998(hand);
         if (level.field_9236) {
            return class_1271.method_22427(held);
         } else if (!player.method_5715()) {
            return class_1271.method_22430(held);
         } else {
            List<WalkerEntity> walkers = level.method_18467(WalkerEntity.class, player.method_5829().method_1014(256.0));
            if (walkers.isEmpty()) {
               player.method_7353(
                  class_2561.method_43470(
                     "[\u0445\u043e\u0434\u043e\u043a] \u0425\u043e\u0434\u043e\u043a\u0430 \u0440\u044f\u0434\u043e\u043c \u043d\u0435\u0442"
                  ),
                  true
               );
               return class_1271.method_22431(held);
            } else {
               walkers.sort(Comparator.comparingDouble(player::method_5858));
               WalkerEntity.Mode became = walkers.get(0).flipMode();
               player.method_7353(class_2561.method_43470("[\u0445\u043e\u0434\u043e\u043a] \u041f\u043e\u0438\u0441\u043a: " + became.label()), true);
               return class_1271.method_22427(held);
            }
         }
      }

      private class_1269 plan(class_1838 context, class_1657 player, class_2338 spot) {
         class_2338 start = STARTS.remove(player.method_5667());
         if (start == null) {
            STARTS.put(player.method_5667(), spot);
            say(
               context,
               "\u041d\u0430\u0447\u0430\u043b\u043e: "
                  + spot.method_23854()
                  + ". \u0422\u043a\u043d\u0438 \u0441 \u0448\u0438\u0444\u0442\u043e\u043c \u0435\u0449\u0451 \u0440\u0430\u0437 \u2014 \u043a\u043e\u043d\u0435\u0446"
            );
            clear(player);
            return class_1269.field_21466;
         } else {
            long began = System.nanoTime();
            ModItems.Wand.Found found = plan(player, start, spot);
            double ms = (double)(System.nanoTime() - began) / 1000000.0;
            Route route = found.route();
            describe(context.method_8045(), start, spot, route, found.body(), ms);
            remember(player, start, spot);
            draw(player, start, spot, route);
            say(
               context,
               route.reached()
                  ? String.format(
                     "\u041c\u0430\u0440\u0448\u0440\u0443\u0442 %s: %d \u0445\u043e\u0434\u043e\u0432, \u0446\u0435\u043d\u0430 %.1f",
                     found.run() ? "\u0431\u0435\u0433\u043e\u043c" : "\u0448\u0430\u0433\u043e\u043c",
                     route.size(),
                     route.cost()
                  )
                  : "\u0414\u043e \u043a\u043e\u043d\u0446\u0430 \u0434\u043e\u0440\u043e\u0433\u0438 \u043d\u0435\u0442. \u0414\u043e\u0442\u044f\u043d\u0443\u043b\u0441\u044f \u043d\u0430 "
                     + route.size()
                     + " \u0445\u043e\u0434\u043e\u0432"
            );
            return class_1269.field_21466;
         }
      }

      private static void describe(class_1937 level, class_2338 start, class_2338 goal, Route route, Moves.Body body, double ms) {
         McFriend.LOGGER.info("=== \u041c\u0410\u0420\u0428\u0420\u0423\u0422 {} -> {} ===", start.method_23854(), goal.method_23854());
         Moves.Digging digs = body.digging();
         McFriend.LOGGER
            .info(
               "\u0442\u0435\u043b\u043e: \u0448\u0430\u0433 \u0431\u043b\u043e\u043a\u0430 {} \u0442\u0438\u043a\u043e\u0432, \u043f\u0435\u0440\u0435\u0441\u0442\u0443\u043f\u0430\u0435\u0442 {}, \u0440\u043e\u0441\u0442 {}, \u043f\u0440\u044b\u0436\u043e\u043a={}, \u043a\u043e\u043f\u0430\u0435\u0442 {}",
               new Object[]{
                  String.format("%.2f", body.walkCost()),
                  String.format("%.2f", body.stepHeight()),
                  String.format("%.2f", body.height()),
                  body.canJump(),
                  !digs.allowed()
                     ? "\u041d\u0415\u0422"
                     : (digs.tool().method_7960() ? "\u0420\u0423\u041a\u041e\u0419" : digs.tool().method_7964().getString())
               }
            );
         if (route.isEmpty()) {
            McFriend.LOGGER
               .info(
                  "\u0445\u043e\u0434\u043e\u0432 \u043d\u0435\u0442 \u0432\u043e\u043e\u0431\u0449\u0435. {} | \u043f\u0440\u043e\u0441\u043c\u043e\u0442\u0440\u0435\u043d\u043e {} | \u0437\u0430 {} \u043c\u0441",
                  new Object[]{route.why(), route.visited(), String.format("%.1f", ms)}
               );
         } else {
            int shown = Math.min(route.size(), 80);

            for (int i = 0; i < shown; i++) {
               Move move = route.moves().get(i);
               McFriend.LOGGER
                  .info(
                     "{}. {} -> {}  {}  {} \u0442\u0438\u043a\u043e\u0432",
                     new Object[]{i + 1, move.from().method_23854(), move.to().method_23854(), name(move.kind()), String.format("%.2f", move.cost())}
                  );
               if (move.kind() == Move.Kind.JUMP) {
                  McFriend.LOGGER.info(Slice.overJump(level, move.from(), move.to(), body));
               }
            }

            if (route.size() > shown) {
               McFriend.LOGGER.info("... \u0438 \u0435\u0449\u0451 {} \u0445\u043e\u0434\u043e\u0432", route.size() - shown);
            }

            McFriend.LOGGER
               .info(
                  "\u0438\u0442\u043e\u0433\u043e: {} \u0445\u043e\u0434\u043e\u0432, \u0446\u0435\u043d\u0430 {} \u0442\u0438\u043a\u043e\u0432, \u043f\u043e\u0441\u0447\u0438\u0442\u0430\u043b \u0437\u0430 {} \u043c\u0441",
                  new Object[]{route.size(), String.format("%.1f", route.cost()), String.format("%.1f", ms)}
               );
            McFriend.LOGGER
               .info(
                  "\u041f\u041e\u0427\u0415\u041c\u0423 \u0417\u0410\u041a\u041e\u041d\u0427\u0418\u041b: {} | \u043f\u0440\u043e\u0441\u043c\u043e\u0442\u0440\u0435\u043d\u043e \u043a\u043b\u0435\u0442\u043e\u043a {} | \u0437\u0430 \u0440\u0430\u0434\u0438\u0443\u0441\u043e\u043c {}",
                  new Object[]{route.why(), route.visited(), route.clipped()}
               );
         }
      }

      private static String name(Move.Kind kind) {
         return switch (kind) {
            case WALK -> "\u0448\u0430\u0433     ";
            case DIAGONAL -> "\u043d\u0430\u0438\u0441\u043a\u043e\u0441\u044c";
            case ASCEND -> "\u043f\u043e\u0434\u044a\u0451\u043c  ";
            case DESCEND -> "\u0441\u043f\u0443\u0441\u043a   ";
            case JUMP -> "\u041f\u0420\u042b\u0416\u041e\u041a  ";
            case DROP -> "\u0421\u0425\u041e\u0414    ";
            case DIG -> "\u041f\u0420\u041e\u041a\u041e\u041f\u0410\u0422\u042c";
            case DOOR -> "\u0414\u0412\u0415\u0420\u042c";
            case LADDER -> "\u041b\u0415\u0421\u0422\u041d\u0418\u0426\u0410";
            case SWIM -> "\u041b\u0418\u0424\u0422    ";
            case BRIDGE -> "\u041c\u041e\u0421\u0422    ";
            case PILLAR -> "\u0421\u0422\u041e\u041b\u0411   ";
            case STEP_OUT -> "\u0418\u0417 \u0412\u041e\u0414\u042b ";
            case DRY_SHAFT -> "\u0421\u0423\u0425\u0410\u042f \u0428\u0410\u0425\u0422\u0410";
         };
      }

      private static void draw(class_1657 player, class_2338 start, class_2338 goal, Route route) {
         if (player instanceof class_3222 server) {
            List<class_2338> steps = route.isEmpty() ? List.of(start) : route.positions();
            List<Integer> kinds = new ArrayList<>(route.size());

            for (Move move : route.moves()) {
               kinds.add(move.kind().ordinal());
            }

            ServerPlayNetworking.send(server, new RouteReport(player.method_5628(), steps, kinds, -1, goal, 1, millis, cells));
         }
      }

      private static void clear(class_1657 player) {
         if (player instanceof class_3222 server) {
            ServerPlayNetworking.send(server, new RouteReport(player.method_5628(), List.of(), List.of(), -1, null, 1));
         }
      }

      private static ModItems.Wand.Found plan(class_1657 player, class_2338 from, class_2338 to) {
         double far = Math.sqrt(from.method_10262(to));
         boolean run = WalkerEntity.runsFrom(far);
         Moves.Body body = bodyOf(player, run);
         long began = System.nanoTime();
         Route route = Router.find(player.method_37908(), from, to, body);
         if (!run && !WalkerEntity.walkFits(route, far, body)) {
            Moves.Body faster = bodyOf(player, true);
            Route again = Router.find(player.method_37908(), from, to, faster);
            millis = (float)((double)(System.nanoTime() - began) / 1000000.0);
            cells = again.visited();
            return new ModItems.Wand.Found(again, faster, true);
         } else {
            millis = (float)((double)(System.nanoTime() - began) / 1000000.0);
            cells = route.visited();
            return new ModItems.Wand.Found(route, body, run);
         }
      }

      public static Moves.Body bodyFor(class_1657 player, boolean run) {
         return bodyOf(player, run);
      }

      private static Moves.Body bodyOf(class_1657 player, boolean run) {
         List<WalkerEntity> walkers = player.method_37908().method_18467(WalkerEntity.class, player.method_5829().method_1014(256.0));
         Moves.Digging digs = new Moves.Digging(true, player.method_6079(), Breaking.mining(player), Breaking.haste(player));
         return (walkers.isEmpty() ? WalkerEntity.defaultBody(run) : walkers.get(0).body(run)).jumping().honestly().digging(digs);
      }

      private class_1269 send(class_1838 context, class_1657 player, class_2338 destination) {
         class_238 around = player != null ? player.method_5829().method_1014(256.0) : new class_238(context.method_8037()).method_1014(256.0);
         List<WalkerEntity> walkers = context.method_8045().method_18467(WalkerEntity.class, around);
         if (walkers.isEmpty()) {
            say(context, "\u0425\u043e\u0434\u043e\u043a\u0430 \u0440\u044f\u0434\u043e\u043c \u043d\u0435\u0442");
            return class_1269.field_5814;
         } else {
            walkers.sort(
               Comparator.comparingDouble(
                  walkerx -> walkerx.method_5649((double)destination.method_10263(), (double)destination.method_10264(), (double)destination.method_10260())
               )
            );
            WalkerEntity walker = walkers.get(0);
            walker.sendTo(destination, context.method_8036());
            say(context, "\u0414\u0443\u043c\u0430\u044e, \u043a\u0430\u043a \u0434\u043e\u0439\u0442\u0438 \u0434\u043e " + destination.method_23854());
            return class_1269.field_21466;
         }
      }

      private static void say(class_1838 context, String text) {
         if (context.method_8036() != null) {
            context.method_8036().method_7353(class_2561.method_43470("[\u0445\u043e\u0434\u043e\u043a] " + text), true);
         }
      }

      private static record Found(Route route, Moves.Body body, boolean run) {
      }

      private static record Plan(class_2338 from, class_2338 to, class_1792 tool, double mining) {
      }
   }
}
