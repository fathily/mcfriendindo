package net.donila.friend.debug;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopping;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.After;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Join;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1269;
import net.minecraft.class_1271;
import net.minecraft.class_1799;
import net.minecraft.class_2168;
import net.minecraft.class_2170;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2561;
import net.minecraft.class_3222;
import net.minecraft.class_3486;
import net.minecraft.class_7923;
import net.minecraft.server.MinecraftServer;

public final class PlayerTrace {
   private static final DateTimeFormatter ИМЯ = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
   private static final DateTimeFormatter ЧАСЫ = DateTimeFormatter.ofPattern("HH:mm:ss");
   private static final Map<UUID, BufferedWriter> ПИШЕМ = new HashMap<>();

   private PlayerTrace() {
   }

   public static void register() {
      CommandRegistrationCallback.EVENT
         .register(
            (CommandRegistrationCallback)(dispatcher, registry, environment) -> dispatcher.register(
                  (LiteralArgumentBuilder)class_2170.method_9247("\u0437\u0430\u043f\u0438\u0441\u044c").executes(c -> {
                     class_3222 кто = ((class_2168)c.getSource()).method_9207();
                     ((class_2168)c.getSource()).method_9226(() -> class_2561.method_43470(переключить(кто)), false);
                     return 1;
                  })
               )
         );
      ServerTickEvents.END_SERVER_TICK.register(PlayerTrace::тик);
      ServerLifecycleEvents.SERVER_STOPPING.register((ServerStopping)сервер -> закрытьВсё());
      ServerPlayConnectionEvents.JOIN.register((Join)(связь, отправитель, сервер) -> {
         if (!ПИШЕМ.containsKey(связь.method_32311().method_5667())) {
            начать(связь.method_32311());
         }
      });
      ServerPlayConnectionEvents.DISCONNECT.register((Disconnect)(связь, сервер) -> {
         BufferedWriter был = ПИШЕМ.remove(связь.method_32311().method_5667());
         if (был != null) {
            закрыть(был);
         }
      });
      PlayerBlockBreakEvents.AFTER
         .register(
            (After)(мир, игрок, где, что, блок) -> {
               if (игрок instanceof class_3222 кто) {
                  строка(
                     кто,
                     String.format(
                        Locale.ROOT,
                        "\u043b\u043e\u043c\u0430\u0435\u0442 %d %d %d %d %s",
                        кто.method_51469().method_8510(),
                        где.method_10263(),
                        где.method_10264(),
                        где.method_10260(),
                        имя(что.method_26204())
                     )
                  );
               }
            }
         );
      UseBlockCallback.EVENT
         .register(
            (UseBlockCallback)(игрок, мир, рука, удар) -> {
               if (!мир.field_9236 && игрок instanceof class_3222 кто) {
                  class_2338 где = удар.method_17777();
                  строка(
                     кто,
                     String.format(
                        Locale.ROOT,
                        "\u0441\u0442\u0430\u0432\u0438\u0442 %d %s | \u043d\u0430\u0436\u0430\u043b %d %d %d %s | \u0442\u0430\u043c %s",
                        кто.method_51469().method_8510(),
                        предмет(игрок.method_5998(рука)),
                        где.method_10263(),
                        где.method_10264(),
                        где.method_10260(),
                        удар.method_17780().method_10151(),
                        имя(мир.method_8320(где).method_26204())
                     )
                  );
               }

               return class_1269.field_5811;
            }
         );
      UseItemCallback.EVENT.register((UseItemCallback)(игрок, мир, рука) -> {
         if (!мир.field_9236 && игрок instanceof class_3222 кто) {
            строка(кто, String.format(Locale.ROOT, "\u0436\u043c\u0451\u0442 %d %s", кто.method_51469().method_8510(), предмет(игрок.method_5998(рука))));
         }

         return class_1271.method_22430(игрок.method_5998(рука));
      });
   }

   private static String переключить(class_3222 кто) {
      BufferedWriter был = ПИШЕМ.remove(кто.method_5667());
      if (был != null) {
         закрыть(был);
         return "\u0417\u0430\u043f\u0438\u0441\u044c \u0432\u044b\u043a\u043b\u044e\u0447\u0435\u043d\u0430.";
      } else {
         String файл = начать(кто);
         return файл.startsWith("\u041d\u0435 \u0432\u044b\u0448\u043b\u043e")
            ? файл
            : "\u0417\u0430\u043f\u0438\u0441\u044c \u0432\u043a\u043b\u044e\u0447\u0435\u043d\u0430: "
               + файл
               + ". \u0412\u044b\u043a\u043b\u044e\u0447\u0438\u0442\u044c \u2014 /\u0437\u0430\u043f\u0438\u0441\u044c.";
      }
   }

   private static String начать(class_3222 кто) {
      try {
         Path папка = FabricLoader.getInstance().getGameDir().resolve("mcfriend").resolve("\u0438\u0433\u0440\u043e\u043a");
         Files.createDirectories(папка);
         Path файл = папка.resolve(LocalDateTime.now().format(ИМЯ) + ".txt");
         BufferedWriter в = Files.newBufferedWriter(файл, StandardCharsets.UTF_8);
         в.write(
            "# \u0437\u0430\u043f\u0438\u0441\u044c \u0438\u0433\u0440\u043e\u043a\u0430 "
               + кто.method_5477().getString()
               + ", \u043c\u0438\u0440 "
               + кто.method_51469().method_27983().method_29177()
               + ", \u043d\u0430\u0447\u0430\u043b\u043e "
               + LocalDateTime.now()
               + "\n"
         );
         ПИШЕМ.put(кто.method_5667(), в);
         McFriend.LOGGER.info("\u0417\u0430\u043f\u0438\u0441\u044c \u0438\u0433\u0440\u043e\u043a\u0430: {}", файл);
         return файл.getFileName().toString();
      } catch (IOException var4) {
         return "\u041d\u0435 \u0432\u044b\u0448\u043b\u043e \u0437\u0430\u0432\u0435\u0441\u0442\u0438 \u0444\u0430\u0439\u043b \u0437\u0430\u043f\u0438\u0441\u0438: "
            + var4.getMessage();
      }
   }

   private static void тик(MinecraftServer сервер) {
      if (!ПИШЕМ.isEmpty() && сервер.method_3780() % 2 == 0) {
         for (class_3222 кто : сервер.method_3760().method_14571()) {
            if (ПИШЕМ.containsKey(кто.method_5667())) {
               строка(
                  кто,
                  String.format(
                     Locale.ROOT,
                     "\u0442 %d %.2f %.2f %.2f %.0f %.0f | \u0432\u043e\u0434\u0430 %s \u0433\u043e\u043b\u043e\u0432\u0430 %s \u0432\u043e\u0437\u0434\u0443\u0445 %d \u0437\u0435\u043c\u043b\u044f %s \u043a\u0440\u0430\u0434\u0451\u0442\u0441\u044f %s \u0431\u0435\u0436\u0438\u0442 %s \u043f\u043b\u044b\u0432\u0451\u0442 %s | \u0445\u043f %.1f | %s",
                     кто.method_51469().method_8510(),
                     кто.method_23317(),
                     кто.method_23318(),
                     кто.method_23321(),
                     кто.method_36454(),
                     кто.method_36455(),
                     да(кто.method_5799()),
                     да(кто.method_5777(class_3486.field_15517)),
                     кто.method_5669(),
                     да(кто.method_24828()),
                     да(кто.method_5715()),
                     да(кто.method_5624()),
                     да(кто.method_5681()),
                     кто.method_6032(),
                     предмет(кто.method_6047())
                  )
               );
            }
         }
      }
   }

   private static void строка(class_3222 кто, String текст) {
      BufferedWriter в = ПИШЕМ.get(кто.method_5667());
      if (в != null) {
         try {
            в.write(LocalTime.now().format(ЧАСЫ));
            в.write(32);
            в.write(текст);
            в.write(10);
            в.flush();
         } catch (IOException var4) {
            ПИШЕМ.remove(кто.method_5667());
            закрыть(в);
         }
      }
   }

   private static void закрытьВсё() {
      for (BufferedWriter в : ПИШЕМ.values()) {
         закрыть(в);
      }

      ПИШЕМ.clear();
   }

   private static void закрыть(BufferedWriter в) {
      try {
         в.close();
      } catch (IOException var2) {
      }
   }

   private static String да(boolean б) {
      return б ? "\u0434\u0430" : "\u043d\u0435\u0442";
   }

   private static String имя(class_2248 блок) {
      return class_7923.field_41175.method_10221(блок).method_12832();
   }

   private static String предмет(class_1799 что) {
      return что.method_7960()
         ? "\u043f\u0443\u0441\u0442\u043e"
         : class_7923.field_41178.method_10221(что.method_7909()).method_12832() + "\u00d7" + что.method_7947();
   }
}
