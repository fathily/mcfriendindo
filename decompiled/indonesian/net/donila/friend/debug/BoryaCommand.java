package net.donila.friend.debug;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.task.Burrow;
import net.donila.friend.task.Spots;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1304;
import net.minecraft.class_1308;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2168;
import net.minecraft.class_2170;
import net.minecraft.class_2321;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_3138;
import net.minecraft.class_3218;
import net.minecraft.class_3532;
import net.minecraft.class_5819;
import net.minecraft.class_7733;
import net.minecraft.class_7924;
import net.minecraft.class_9300;
import net.minecraft.class_9334;
import net.minecraft.class_6880.class_6883;

public final class BoryaCommand {
   private static final int ДАЛЬ_НЕ_БОЛЬШЕ = 64;
   private static final int ПО_ВЫСОТЕ = 12;
   private static final float РАЗБРОС_ГРАДУСОВ = 30.0F;
   private static final int РАЗБРОС_БЛОКОВ = 3;
   private static final int ЖРЕБИЕВ = 24;
   private static final double НЕ_ВПЛОТНУЮ = 1.5;
   private static final boolean ДЛЯ_РЕБЯТ = BoryaCommand.class.getClassLoader().getResource("mcfriend-dlya-rebyat.txt") != null;

   private BoryaCommand() {
   }

   public static void register() {
      CommandRegistrationCallback.EVENT
         .register(
            (CommandRegistrationCallback)(dispatcher, registry, environment) -> dispatcher.register(
                  (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247("\u0431\u043e\u0440\u044f")
                           .requires(кто -> ДЛЯ_РЕБЯТ || кто.method_9259(2)))
                        .then(class_2170.method_9247("\u043e\u0447\u043d\u0438\u0441\u044c").executes(c -> очнись((class_2168)c.getSource()))))
                     .then(
                        ((LiteralArgumentBuilder)class_2170.method_9247("\u043c\u043e\u0431").requires(кто -> кто.method_9259(2)))
                           .then(
                              ((RequiredArgumentBuilder)((RequiredArgumentBuilder)места(
                                       class_2170.method_9244("\u043a\u0442\u043e", class_7733.method_45603(registry, class_7924.field_41266))
                                          .suggests(class_2321.field_10935),
                                       false
                                    ))
                                    .then(слово("\u0434\u043e\u043c\u0430", false, BoryaCommand.Где.ДОМА)))
                                 .then(места(class_2170.method_9244("\u0431\u043b\u043e\u043a\u043e\u0432", IntegerArgumentType.integer(1, 64)), true))
                           )
                     )
               )
         );
   }

   private static <T extends ArgumentBuilder<class_2168, T>> T места(T узел, boolean сЧислом) {
      return (T)узел.executes(c -> моб(c, сЧислом, BoryaCommand.Где.ПЕРЕД, false))
         .then(class_2170.method_9247("\u0448\u043b\u0435\u043c").executes(c -> моб(c, сЧислом, BoryaCommand.Где.ПЕРЕД, true)))
         .then(слово("\u0441\u0437\u0430\u0434\u0438", сЧислом, BoryaCommand.Где.СЗАДИ))
         .then(class_2170.method_9247("\u043e\u0442").then(слово("\u0442\u0435\u0431\u044f", сЧислом, BoryaCommand.Где.ОТ_ТЕБЯ)))
         .then(class_2170.method_9247("\u0437\u0430").then(слово("\u0442\u043e\u0431\u043e\u0439", сЧислом, BoryaCommand.Где.ЗА_ТОБОЙ)))
         .then(class_2170.method_9247("\u0443").then(слово("\u0442\u0435\u0431\u044f", сЧислом, BoryaCommand.Где.У_ТЕБЯ)));
   }

   private static LiteralArgumentBuilder<class_2168> слово(String слово, boolean сЧислом, BoryaCommand.Где где) {
      return (LiteralArgumentBuilder<class_2168>)((LiteralArgumentBuilder)class_2170.method_9247(слово).executes(c -> моб(c, сЧислом, где, false)))
         .then(class_2170.method_9247("\u0448\u043b\u0435\u043c").executes(c -> моб(c, сЧислом, где, true)));
   }

   private static int очнись(class_2168 откуда) {
      int сколько = 0;

      for (class_3218 мир : откуда.method_9211().method_3738()) {
         for (BoryaEntity боря : мир.method_18198(ModEntities.BORYA, BoryaEntity::погиб)) {
            боря.очнуться();
            сколько++;
         }
      }

      int всего = сколько;
      откуда.method_9226(
         () -> class_2561.method_43470(
               всего == 0
                  ? "\u0411\u043e\u0440\u044f \u0438 \u0442\u0430\u043a \u0432 \u0441\u043e\u0437\u043d\u0430\u043d\u0438\u0438"
                  : "\u0411\u043e\u0440\u044f \u043e\u0447\u043d\u0443\u043b\u0441\u044f"
            ),
         false
      );
      return всего;
   }

   private static int моб(CommandContext<class_2168> c, boolean сЧислом, BoryaCommand.Где где, boolean шлем) throws CommandSyntaxException {
      class_2168 откуда = (class_2168)c.getSource();
      class_6883<class_1299<?>> кто = class_7733.method_45610(c, "\u043a\u0442\u043e");
      int блоков = сЧислом ? IntegerArgumentType.getInteger(c, "\u0431\u043b\u043e\u043a\u043e\u0432") : где.даль;
      class_3218 мир = откуда.method_9225();
      class_243 я = откуда.method_9222();
      BoryaEntity боря = null;

      for (BoryaEntity любой : мир.method_18198(ModEntities.BORYA, всякий -> true)) {
         if (боря == null || любой.method_5707(я) < боря.method_5707(я)) {
            боря = любой;
         }
      }

      if (боря == null) {
         откуда.method_9213(class_2561.method_43470("\u0411\u043e\u0440\u0438 \u0432 \u044d\u0442\u043e\u043c \u043c\u0438\u0440\u0435 \u043d\u0435\u0442"));
         return 0;
      } else if (где == BoryaCommand.Где.ДОМА && боря.дом().дом() == null) {
         откуда.method_9213(class_2561.method_43470("\u0423 \u0411\u043e\u0440\u0438 \u043d\u0435\u0442 \u0434\u043e\u043c\u0430"));
         return 0;
      } else {
         double рост = (double)((class_1299)кто.comp_349()).method_18386().comp_2186();
         class_5819 жребий = мир.method_8409();
         class_2338 ноги = где == BoryaCommand.Где.ДОМА ? вДоме(мир, боря, рост, жребий) : снаружи(откуда, боря, где, блоков, рост, жребий);
         if (ноги == null) {
            откуда.method_9213(
               class_2561.method_43470(
                  где == BoryaCommand.Где.ДОМА
                     ? "\u0412 \u0434\u043e\u043c\u0435 \u0411\u043e\u0440\u0438 \u043d\u0435\u0433\u0434\u0435 \u0432\u0441\u0442\u0430\u0442\u044c"
                     : "\u0422\u0430\u043c \u043d\u0435\u0433\u0434\u0435 \u0432\u0441\u0442\u0430\u0442\u044c: \u043f\u043e\u0432\u0435\u0440\u043d\u0438 \u0411\u043e\u0440\u044e \u0438\u043b\u0438 \u043f\u043e\u0441\u0442\u0430\u0432\u044c \u0431\u043b\u0438\u0436\u0435"
               )
            );
            return 0;
         } else {
            class_1297 моб = class_3138.method_48758(откуда, кто, class_243.method_24955(ноги), new class_2487(), true);
            boolean вШлеме = шлем && моб instanceof class_1308;
            if (вШлеме) {
               class_1799 каска = new class_1799(class_1802.field_8267);
               каска.method_57379(class_9334.field_49630, new class_9300(false));
               ((class_1308)моб).method_5673(class_1304.field_6169, каска);
               ((class_1308)моб).method_5946(class_1304.field_6169, 0.0F);
            }

            class_243 от = где.отТебя() ? я : боря.method_19538();
            long вышло = Math.round(Math.hypot(моб.method_23317() - от.field_1352, моб.method_23321() - от.field_1350));
            String сказать = (где == BoryaCommand.Где.ДОМА ? ", " : ", " + вышло + " \u0431\u043b. ")
               + где.словами
               + (вШлеме ? ", \u0432 \u0448\u043b\u0435\u043c\u0435" : "");
            откуда.method_9226(
               () -> class_2561.method_43470("\u041f\u043e\u0441\u0442\u0430\u0432\u0438\u043b: ").method_10852(моб.method_5476()).method_27693(сказать), false
            );
            return 1;
         }
      }
   }

   private static class_2338 снаружи(class_2168 откуда, BoryaEntity боря, BoryaCommand.Где где, int блоков, double рост, class_5819 жребий) {
      class_3218 мир = откуда.method_9225();
      class_243 я = откуда.method_9222();
      class_243 середина = где.отТебя() ? я : боря.method_19538();

      float курс = switch (где) {
         case СЗАДИ -> боря.field_6283 + 180.0F;
         case ОТ_ТЕБЯ -> Math.hypot(боря.method_23317() - я.field_1352, боря.method_23321() - я.field_1350) < 0.5
         ? боря.field_6283
         : (float)Math.toDegrees(Math.atan2(-(боря.method_23317() - я.field_1352), боря.method_23321() - я.field_1350));
         case ЗА_ТОБОЙ -> откуда.method_9210().field_1342 + 180.0F;
         case У_ТЕБЯ -> жребий.method_43057() * 360.0F;
         default -> боря.field_6283;
      };
      int разброс = Math.min(3, блоков / 3);

      for (int раз = 0; раз < 24; раз++) {
         float угол = где == BoryaCommand.Где.У_ТЕБЯ ? жребий.method_43057() * 360.0F : курс + (жребий.method_43057() * 2.0F - 1.0F) * 30.0F;
         int даль = Math.max(1, блоков + жребий.method_43048(2 * разброс + 1) - разброс);
         class_2338 ноги = встать(мир, середина, угол, даль, рост);
         if (ноги != null && неВплотную(ноги, боря, я)) {
            return ноги;
         }
      }

      for (int даль = блоков - 1; даль >= Math.max(1, (блоков + 1) / 2); даль--) {
         class_2338 ноги = встать(мир, середина, курс, даль, рост);
         if (ноги != null && неВплотную(ноги, боря, я)) {
            return ноги;
         }
      }

      return null;
   }

   private static class_2338 встать(class_3218 мир, class_243 середина, float курс, int даль, double рост) {
      float угол = курс * 0.017453292F;
      return Spots.ground(
         мир,
         class_3532.method_15357(середина.field_1352 - (double)(class_3532.method_15374(угол) * (float)даль)),
         class_3532.method_15357(середина.field_1350 + (double)(class_3532.method_15362(угол) * (float)даль)),
         class_3532.method_15357(середина.field_1351),
         12,
         12,
         рост
      );
   }

   private static boolean неВплотную(class_2338 ноги, BoryaEntity боря, class_243 я) {
      class_243 тут = class_243.method_24955(ноги);
      return Math.hypot(тут.field_1352 - боря.method_23317(), тут.field_1350 - боря.method_23321()) >= 1.5
         && Math.hypot(тут.field_1352 - я.field_1352, тут.field_1350 - я.field_1350) >= 1.5;
   }

   private static class_2338 вДоме(class_3218 мир, BoryaEntity боря, double рост, class_5819 жребий) {
      List<class_2338> места = new ArrayList<>(Burrow.местаДома(боря, мир, 1.7976931348623157E308));
      места.removeIf(
         p -> Math.hypot((double)p.method_10263() + 0.5 - боря.method_23317(), (double)p.method_10260() + 0.5 - боря.method_23321()) < 1.5
               || Spots.ground(мир, p.method_10263(), p.method_10260(), p.method_10264(), 0, 0, рост) == null
      );
      return места.isEmpty() ? null : места.get(жребий.method_43048(места.size()));
   }

   private static enum Где {
      ПЕРЕД("\u043f\u0435\u0440\u0435\u0434 \u0411\u043e\u0440\u0435\u0439", 20),
      СЗАДИ("\u0437\u0430 \u0441\u043f\u0438\u043d\u043e\u0439 \u0443 \u0411\u043e\u0440\u0438", 20),
      ОТ_ТЕБЯ(
         "\u0437\u0430 \u0411\u043e\u0440\u0435\u0439, \u0441 \u0434\u0430\u043b\u044c\u043d\u0435\u0439 \u043e\u0442 \u0442\u0435\u0431\u044f \u0441\u0442\u043e\u0440\u043e\u043d\u044b",
         10
      ),
      ЗА_ТОБОЙ("\u0443 \u0442\u0435\u0431\u044f \u0437\u0430 \u0441\u043f\u0438\u043d\u043e\u0439", 10),
      У_ТЕБЯ("\u0440\u044f\u0434\u043e\u043c \u0441 \u0442\u043e\u0431\u043e\u0439", 3),
      ДОМА("\u0432 \u0434\u043e\u043c\u0435 \u0411\u043e\u0440\u0438", 0);

      final String словами;
      final int даль;

      private Где(String словами, int даль) {
         this.словами = словами;
         this.даль = даль;
      }

      boolean отТебя() {
         return this == ЗА_ТОБОЙ || this == У_ТЕБЯ;
      }
   }
}
