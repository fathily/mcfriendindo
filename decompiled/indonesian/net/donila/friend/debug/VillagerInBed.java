package net.donila.friend.debug;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Comparator;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.class_1299;
import net.minecraft.class_1309;
import net.minecraft.class_1646;
import net.minecraft.class_2168;
import net.minecraft.class_2170;
import net.minecraft.class_2244;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_2742;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3965;
import net.minecraft.class_4140;
import net.minecraft.class_4208;
import net.minecraft.class_7477;
import net.minecraft.class_239.class_240;

public final class VillagerInBed {
   private static final double БОРЯ_БЛИЖЕ = 64.0;
   private static final double ПРИЦЕЛ = 6.0;

   private VillagerInBed() {
   }

   public static void register() {
      CommandRegistrationCallback.EVENT
         .register(
            (CommandRegistrationCallback)(dispatcher, registry, environment) -> dispatcher.register(
                  (LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247("\u0436\u0438\u0442\u0435\u043b\u044c")
                        .requires(кто -> кто.method_9259(2)))
                     .executes(c -> положить((class_2168)c.getSource()))
               )
         );
   }

   private static int положить(class_2168 откуда) throws CommandSyntaxException {
      class_3222 ты = откуда.method_9207();
      class_3218 мир = ты.method_51469();
      class_2338 кровать = подПрицелом(мир, ты);
      boolean смотришь = кровать != null;
      if (кровать == null) {
         BoryaEntity боря = мир.method_8390(BoryaEntity.class, ты.method_5829().method_1014(64.0), class_1309::method_5805)
            .stream()
            .min(Comparator.comparingDouble(ты::method_5858))
            .orElse(null);
         if (боря == null) {
            откуда.method_9213(
               class_2561.method_43470(
                  "\u0411\u043e\u0440\u0438 \u0440\u044f\u0434\u043e\u043c \u043d\u0435\u0442 (\u0438\u043b\u0438 \u043f\u043e\u0441\u043c\u043e\u0442\u0440\u0438 \u043d\u0430 \u043a\u0440\u043e\u0432\u0430\u0442\u044c)"
               )
            );
            return 0;
         }

         кровать = боря.кровать().где();
         if (кровать == null) {
            откуда.method_9213(
               class_2561.method_43470(
                  "\u0423 \u0411\u043e\u0440\u0438 \u043d\u0435\u0442 \u0441\u0432\u043e\u0435\u0439 \u043a\u0440\u043e\u0432\u0430\u0442\u0438 \u2014 \u043d\u0430\u0437\u043d\u0430\u0447\u044c \u043a\u043e\u043b\u0435\u0441\u043e\u043c \u00ab\u042d\u0442\u043e \u0442\u0432\u043e\u044f \u043a\u0440\u043e\u0432\u0430\u0442\u044c\u00bb \u0438\u043b\u0438 \u043f\u043e\u0441\u043c\u043e\u0442\u0440\u0438 \u043d\u0430 \u043a\u0440\u043e\u0432\u0430\u0442\u044c"
               )
            );
            return 0;
         }
      }

      class_2680 s = мир.method_8320(кровать);
      if (s.method_26204() instanceof class_2244 && !(Boolean)s.method_11654(class_2244.field_9968)) {
         class_1646 житель = (class_1646)class_1299.field_6077.method_5883(мир);
         if (житель == null) {
            return 0;
         } else {
            житель.method_5808((double)кровать.method_10263() + 0.5, (double)кровать.method_10264(), (double)кровать.method_10260() + 0.5, 0.0F, 0.0F);
            мир.method_8649(житель);
            class_2338 место = кровать;
            мир.method_19494().method_19126(тип -> тип.method_40225(class_7477.field_39291), (тип, где) -> где.equals(место), место, 1);
            житель.method_18868().method_18878(class_4140.field_18438, class_4208.method_19443(мир.method_27983(), кровать));
            житель.method_18403(кровать);
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: /\u0436\u0438\u0442\u0435\u043b\u044c \u2014 \u0436\u0438\u0442\u0435\u043b\u044c \u043b\u0451\u0433 \u0432 {} {}",
                  смотришь
                     ? "\u043a\u0440\u043e\u0432\u0430\u0442\u044c \u043f\u043e\u0434 \u043f\u0440\u0438\u0446\u0435\u043b\u043e\u043c"
                     : "\u043a\u0440\u043e\u0432\u0430\u0442\u044c \u0411\u043e\u0440\u0438",
                  кровать.method_23854()
               );
            откуда.method_9226(
               () -> class_2561.method_43470(
                     смотришь
                        ? "\u0416\u0438\u0442\u0435\u043b\u044c \u043b\u0451\u0433 \u0432 \u044d\u0442\u0443 \u043a\u0440\u043e\u0432\u0430\u0442\u044c."
                        : "\u0416\u0438\u0442\u0435\u043b\u044c \u043b\u0451\u0433 \u0432 \u043a\u0440\u043e\u0432\u0430\u0442\u044c \u0411\u043e\u0440\u0438. \u041d\u043e\u0447\u044c\u044e \u0411\u043e\u0440\u044f \u043f\u0440\u0438\u0434\u0451\u0442 \u0438 \u043f\u0440\u043e\u0433\u043e\u043d\u0438\u0442 \u0435\u0433\u043e."
                  ),
               false
            );
            return 1;
         }
      } else {
         откуда.method_9213(
            class_2561.method_43470(
               смотришь
                  ? "\u042d\u0442\u0430 \u043a\u0440\u043e\u0432\u0430\u0442\u044c \u0437\u0430\u043d\u044f\u0442\u0430"
                  : "\u041a\u0440\u043e\u0432\u0430\u0442\u044c \u0411\u043e\u0440\u0438 \u0437\u0430\u043d\u044f\u0442\u0430 \u0438\u043b\u0438 \u0435\u0451 \u043d\u0435\u0442"
            )
         );
         return 0;
      }
   }

   private static class_2338 подПрицелом(class_3218 мир, class_3222 ты) {
      if (ты.method_5745(6.0, 1.0F, false) instanceof class_3965 попал && попал.method_17783() == class_240.field_1332) {
         class_2338 где = попал.method_17777();
         class_2680 s = мир.method_8320(где);
         if (!(s.method_26204() instanceof class_2244)) {
            return null;
         }

         return s.method_11654(class_2244.field_9967) == class_2742.field_12560 ? где : где.method_10093((class_2350)s.method_11654(class_2244.field_11177));
      }

      return null;
   }
}
