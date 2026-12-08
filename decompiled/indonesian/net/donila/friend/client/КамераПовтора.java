package net.donila.friend.client;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.class_1297;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public final class КамераПовтора {
   private static boolean вкл;
   private static double даль = 6.0;

   private КамераПовтора() {
   }

   public static void init() {
      ClientCommandRegistrationCallback.EVENT
         .register(
            (ClientCommandRegistrationCallback)(команды, среда) -> команды.register(
                  (LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommandManager.literal("\u043a\u0430\u043c\u0435\u0440\u0430")
                        .executes(
                           с -> {
                              вкл = !вкл;
                              ((FabricClientCommandSource)с.getSource())
                                 .sendFeedback(
                                    class_2561.method_43470(
                                       вкл
                                          ? "\u041a\u0430\u043c\u0435\u0440\u0430 \u0437\u0430 \u0425\u043e\u0434\u043e\u043a\u043e\u043c: \u0432\u043a\u043b, "
                                             + (int)даль
                                             + " \u0431\u043b. \u0420\u0435\u0436\u0438\u043c \u043d\u0430\u0431\u043b\u044e\u0434\u0430\u0442\u0435\u043b\u044f: /gamemode spectator"
                                          : "\u041a\u0430\u043c\u0435\u0440\u0430 \u0437\u0430 \u0425\u043e\u0434\u043e\u043a\u043e\u043c: \u0432\u044b\u043a\u043b"
                                    )
                                 );
                              return 1;
                           }
                        ))
                     .then(
                        ClientCommandManager.argument("\u0434\u0430\u043b\u044c", DoubleArgumentType.doubleArg(2.0, 40.0))
                           .executes(
                              с -> {
                                 даль = DoubleArgumentType.getDouble(с, "\u0434\u0430\u043b\u044c");
                                 вкл = true;
                                 ((FabricClientCommandSource)с.getSource())
                                    .sendFeedback(
                                       class_2561.method_43470(
                                          "\u041a\u0430\u043c\u0435\u0440\u0430 \u0437\u0430 \u0425\u043e\u0434\u043e\u043a\u043e\u043c: \u0432\u043a\u043b, "
                                             + (int)даль
                                             + " \u0431\u043b"
                                       )
                                    );
                                 return 1;
                              }
                           )
                     )
               )
         );
      ClientTickEvents.END_CLIENT_TICK.register(КамераПовтора::тик);
   }

   private static void тик(class_310 mc) {
      if (вкл && mc.field_1724 != null && mc.field_1687 != null) {
         class_1297 актёр = null;
         double ближе = 1.7976931348623157E308;

         for (class_1297 e : mc.field_1687.method_18112()) {
            if (e instanceof WalkerEntity && !(e instanceof BoryaEntity)) {
               double д = e.method_5858(mc.field_1724);
               if (д < ближе) {
                  ближе = д;
                  актёр = e;
               }
            }
         }

         if (актёр != null) {
            class_243 середина = актёр.method_19538().method_1031(0.0, (double)актёр.method_17682() * 0.8, 0.0);
            class_243 глаза = середина.method_1020(mc.field_1724.method_5720().method_1021(даль));
            mc.field_1724.method_5814(глаза.field_1352, глаза.field_1351 - (double)mc.field_1724.method_5751(), глаза.field_1350);
            mc.field_1724.method_18799(class_243.field_1353);
         }
      }
   }
}
