package net.donila.friend.talk;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.class_124;
import net.minecraft.class_2168;
import net.minecraft.class_2170;
import net.minecraft.class_2561;
import net.minecraft.class_3222;

public final class TalkCommand {
   private static final double NEAR = 32.0;

   private TalkCommand() {
   }

   public static void register() {
      CommandRegistrationCallback.EVENT
         .register(
            (CommandRegistrationCallback)(dispatcher, registry, environment) -> dispatcher.register(
                  (LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247("mcfriend")
                        .then(
                           class_2170.method_9247("answer")
                              .then(
                                 class_2170.method_9244("line", LongArgumentType.longArg(1L))
                                    .then(class_2170.method_9244("index", IntegerArgumentType.integer(-1)).executes(TalkCommand::answer))
                              )
                        ))
                     .then(class_2170.method_9247("talk").executes(TalkCommand::test))
               )
         );
   }

   private static int answer(CommandContext<class_2168> context) throws CommandSyntaxException {
      class_3222 player = ((class_2168)context.getSource()).method_9207();
      Talk.Reply reply = Talk.answer(LongArgumentType.getLong(context, "line"), IntegerArgumentType.getInteger(context, "index"), player);
      player.method_43496(class_2561.method_43470(reply.taken() ? "\u2192 " + reply.text() : "(" + reply.text() + ")").method_27692(class_124.field_1080));
      return reply.taken() ? 1 : 0;
   }

   private static int test(CommandContext<class_2168> context) throws CommandSyntaxException {
      class_3222 player = ((class_2168)context.getSource()).method_9207();
      BoryaEntity who = null;
      double best = 1024.0;

      for (BoryaEntity one : player.method_51469().method_18467(BoryaEntity.class, player.method_5829().method_1014(32.0))) {
         double distance = one.method_5858(player);
         if (distance < best) {
            best = distance;
            who = one;
         }
      }

      if (who == null) {
         player.method_43496(
            class_2561.method_43470("(\u0411\u043e\u0440\u0438 \u0440\u044f\u0434\u043e\u043c \u043d\u0435\u0442)").method_27692(class_124.field_1080)
         );
         return 0;
      } else {
         BoryaEntity speaker = who;
         Talk.Line line = Talk.begin(
            speaker,
            player,
            "\u043f\u0440\u043e\u0432\u0435\u0440\u043a\u0430",
            "\u041f\u0440\u043e\u0432\u0435\u0440\u043a\u0430 \u0440\u0430\u0437\u0433\u043e\u0432\u043e\u0440\u0430. \u0412\u044b\u0431\u0435\u0440\u0438 \u043e\u0442\u0432\u0435\u0442 \u0438\u043b\u0438 \u043f\u0440\u043e\u043c\u043e\u043b\u0447\u0438.",
            List.of("\u0434\u0430", "\u043d\u0435\u0442", "\u043d\u0435 \u0437\u043d\u0430\u044e"),
            true,
            20,
            speaker.switched("\u0433\u043e\u0432\u043e\u0440\u0438\u0442\u044c \u0447\u0435\u0440\u0435\u0437 \u041b\u041b\u041c"),
            null
         );
         line.then = answer -> player.method_43496(
               class_2561.method_43470("<" + speaker.method_5477().getString() + "> \u043f\u043e\u043d\u044f\u043b: \u00ab" + answer + "\u00bb")
            );
         return 1;
      }
   }
}
