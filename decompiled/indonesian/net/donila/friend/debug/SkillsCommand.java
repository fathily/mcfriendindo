package net.donila.friend.debug;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.MineProgress;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.class_2168;
import net.minecraft.class_2170;
import net.minecraft.class_2561;

public final class SkillsCommand {
   private SkillsCommand() {
   }

   public static void register() {
      CommandRegistrationCallback.EVENT
         .register(
            (CommandRegistrationCallback)(dispatcher, registry, environment) -> dispatcher.register(
                  (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247(
                                 "\u043d\u0430\u0432\u044b\u043a\u0438"
                              )
                              .requires(кто -> кто.method_9259(2)))
                           .then(
                              ((LiteralArgumentBuilder)class_2170.method_9247("\u0443\u0440\u043e\u0432\u0435\u043d\u044c")
                                    .executes(c -> уровни((class_2168)c.getSource(), 1)))
                                 .then(
                                    class_2170.method_9244("\u0441\u043a\u043e\u043b\u044c\u043a\u043e", IntegerArgumentType.integer(1, 100))
                                       .executes(
                                          c -> уровни(
                                                (class_2168)c.getSource(), IntegerArgumentType.getInteger(c, "\u0441\u043a\u043e\u043b\u044c\u043a\u043e")
                                             )
                                       )
                                 )
                           ))
                        .then(class_2170.method_9247("\u0441\u0431\u0440\u043e\u0441").executes(c -> {
                           FightProgress.сброс();
                           return сказать((class_2168)c.getSource());
                        })))
                     .then(
                        ((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247("\u0448\u0430\u0445\u0442\u0430")
                                 .then(
                                    ((LiteralArgumentBuilder)class_2170.method_9247("\u0443\u0440\u043e\u0432\u0435\u043d\u044c")
                                          .executes(c -> уровниШахты((class_2168)c.getSource(), 1)))
                                       .then(
                                          class_2170.method_9244("\u0441\u043a\u043e\u043b\u044c\u043a\u043e", IntegerArgumentType.integer(1, 100))
                                             .executes(
                                                c -> уровниШахты(
                                                      (class_2168)c.getSource(),
                                                      IntegerArgumentType.getInteger(c, "\u0441\u043a\u043e\u043b\u044c\u043a\u043e")
                                                   )
                                             )
                                       )
                                 ))
                              .then(
                                 class_2170.method_9247("\u043e\u043f\u044b\u0442")
                                    .then(
                                       class_2170.method_9244("\u0441\u043a\u043e\u043b\u044c\u043a\u043e", IntegerArgumentType.integer(1, 100000))
                                          .executes(c -> {
                                             MineProgress.добавитьОпыт(IntegerArgumentType.getInteger(c, "\u0441\u043a\u043e\u043b\u044c\u043a\u043e"));
                                             return сказатьШахта((class_2168)c.getSource());
                                          })
                                    )
                              ))
                           .then(class_2170.method_9247("\u0441\u0431\u0440\u043e\u0441").executes(c -> {
                              MineProgress.сброс();
                              return сказатьШахта((class_2168)c.getSource());
                           }))
                     )
               )
         );
   }

   private static int уровни(class_2168 откуда, int сколько) {
      for (int i = 0; i < сколько; i++) {
         FightProgress.плюсУровень();
      }

      return сказать(откуда);
   }

   private static int сказать(class_2168 откуда) {
      откуда.method_9226(
         () -> class_2561.method_43470(
               "\u0411\u043e\u0439: \u0443\u0440\u043e\u0432\u0435\u043d\u044c "
                  + FightProgress.уровень()
                  + ", \u043e\u0447\u043a\u043e\u0432 "
                  + FightProgress.очки()
            ),
         false
      );
      return 1;
   }

   private static int уровниШахты(class_2168 откуда, int сколько) {
      for (int i = 0; i < сколько; i++) {
         MineProgress.плюсУровень();
      }

      return сказатьШахта(откуда);
   }

   private static int сказатьШахта(class_2168 откуда) {
      откуда.method_9226(
         () -> class_2561.method_43470(
               "\u0428\u0430\u0445\u0442\u0430: \u0443\u0440\u043e\u0432\u0435\u043d\u044c "
                  + MineProgress.уровень()
                  + ", \u043e\u0447\u043a\u043e\u0432 "
                  + MineProgress.очки()
                  + ", \u043e\u043f\u044b\u0442 "
                  + MineProgress.опыт()
                  + " \u0438\u0437 "
                  + MineProgress.нужноОпыта()
            ),
         false
      );
      return 1;
   }
}
