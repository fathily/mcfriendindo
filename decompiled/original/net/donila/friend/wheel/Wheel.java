package net.donila.friend.wheel;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.Появление;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Wood;
import net.donila.friend.task.Кирка;
import net.donila.friend.task.РудуТебе;
import net.donila.friend.task.СвояШахта;
import net.donila.friend.wood.Axes;
import net.donila.friend.wood.Chops;
import net.donila.friend.wood.Request;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.class_2244;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_2742;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;

public final class Wheel {
   public static final String ИДИ = "\u0438\u0434\u0438";
   public static final String НЕ_ХОДИ = "\u043d\u0435_\u0445\u043e\u0434\u0438";
   public static final String ДОМОЙ = "\u0434\u043e\u043c\u043e\u0439";
   public static final String КРОВАТЬ = "\u043a\u0440\u043e\u0432\u0430\u0442\u044c";
   public static final String РАЗБУДИТЬ = "\u0440\u0430\u0437\u0431\u0443\u0434\u0438\u0442\u044c";
   public static final String ДЕРЕВО = "\u0434\u0435\u0440\u0435\u0432\u043e";
   public static final String ЕДЫ = "\u0435\u0434\u044b";
   public static final String ПРОВОЖУ = "\u043f\u0440\u043e\u0432\u043e\u0436\u0443";
   public static final String НЕ_ПРОВОЖУ = "\u043d\u0435_\u043f\u0440\u043e\u0432\u043e\u0436\u0443";
   public static final String ШАХТА_ПОШЛИ = "\u0448\u0430\u0445\u0442\u0430_\u043f\u043e\u0448\u043b\u0438";
   public static final String ШАХТА_НЕТ = "\u0448\u0430\u0445\u0442\u0430_\u043d\u0435\u0442";
   public static final String ОТДАЙ_РУДУ = "\u043e\u0442\u0434\u0430\u0439_\u0440\u0443\u0434\u0443";
   public static final String В_ШАХТУ = "\u0432_\u0448\u0430\u0445\u0442\u0443";
   public static final String ПОПРОСИТЬ = "Ask\u2026";
   public static final double РАЗБУДИТЬ_РЯДОМ = 4.0;
   public static final double БОРЯ_ДАЛЬШЕ = 128.0;
   public static final double РУКА = 6.0;
   static final String ПОКАЖИ_МЕСТО = "Show me the spot first";
   public static final String ВЕРСТАК_ПОКАЖУ = "\u0432\u0435\u0440\u0441\u0442\u0430\u043a_\u043f\u043e\u043a\u0430\u0436\u0443";
   public static final String ВЕРСТАК_ГДЕ_ХОЧЕШЬ = "\u0432\u0435\u0440\u0441\u0442\u0430\u043a_\u0433\u0434\u0435_\u0445\u043e\u0447\u0435\u0448\u044c";
   public static final String ПОКА_ТАК = "\u0441\u043d\u0430\u0440\u044f\u0436\u0435\u043d\u0438\u0435_\u043f\u043e\u043a\u0430";
   public static final String ЕДА_НЕТ = "\u0435\u0434\u0430_\u043d\u0435\u0442";
   public static final String ЭТО_ТЕБЕ = "\u044d\u0442\u043e_\u0442\u0435\u0431\u0435";
   public static final String ХВАТИТ = "\u0434\u0440\u043e\u0432\u0430_\u0445\u0432\u0430\u0442\u0438\u0442";
   public static final String РУКАМИ = "\u0434\u0440\u043e\u0432\u0430_\u0440\u0443\u043a\u0430\u043c\u0438";
   public static final String МОЖНО = "\u0434\u0440\u043e\u0432\u0430_\u043c\u043e\u0436\u043d\u043e";
   public static final String НЕЛЬЗЯ = "\u0434\u0440\u043e\u0432\u0430_\u043d\u0435\u043b\u044c\u0437\u044f";
   public static final String ОТДАЙ = "\u0434\u0440\u043e\u0432\u0430_\u043e\u0442\u0434\u0430\u0439";
   public static final String ПУСТЬ = "\u0434\u0440\u043e\u0432\u0430_\u043f\u0443\u0441\u0442\u044c";
   public static final String НЕ_НАДО = "\u0434\u0440\u043e\u0432\u0430_\u043d\u0435_\u043d\u0430\u0434\u043e";
   static final String В_ШАХТУ_УЖЕ = "Borya is already doing that";
   static final String В_ШАХТУ_ПОСЛЕ_ДОЖДЯ = "He'll go after the rain";
   static final String В_ШАХТУ_РАНЕН = "Borya is hurt";
   static final String ЕДЫ_УЖЕ = "Borya is already doing that";
   private static final String ПРОВОДЫ_ОТВЕТЬ = "Answer Borya first";
   static final String ШАХТА_ЗАПЕРТА = "Leave the mine first";
   static final String ДАЛЕКО_ОТ_ДОМА = "Go back to the house first";
   static final long ПРОСЬБЫ_ПОСЛЕ = 3600L;
   static final String[] ПРОСЬБЫ_РАНО = new String[]{
      "Do something yourself first",
      "You just got here and you're already asking?",
      "Play on your own for a couple of minutes",
      "Start on your own, requests can wait",
      "Borya will watch how you do on your own first",
      "You're the boss here, so you start",
      "Got hands? Then get started",
      "Show me what you can do first",
      "First prove you're not lazy",
      "A couple of minutes without requests, please",
      "You first, then Borya"
   };
   public static boolean первыеМинутыНаСтенде;
   private static final boolean НА_СТЕНДЕ = System.getProperty("fabric-api.gametest") != null;
   static final String ГЛУБОКО_В_ШАХТЕ = "We're deep in the mine";

   private Wheel() {
   }

   public static BoryaEntity ближний(class_3222 игрок) {
      return игрок.method_51469()
         .method_18198(ModEntities.BORYA, б -> б.method_5805() && б.method_5858(игрок) <= 16384.0)
         .stream()
         .min(Comparator.comparingDouble(игрок::method_5858))
         .orElse(null);
   }

   public static class_2338 кровать(class_3222 игрок, long смотрю) {
      if (смотрю == -9223372036854775808L) {
         return null;
      } else {
         class_2338 где = class_2338.method_10092(смотрю);
         class_3218 мир = игрок.method_51469();
         if (мир.method_8477(где) && !(игрок.method_33571().method_1022(где.method_46558()) > 6.0)) {
            class_2680 s = мир.method_8320(где);
            if (!(s.method_26204() instanceof class_2244)) {
               return null;
            } else {
               return s.method_11654(class_2244.field_9967) == class_2742.field_12560
                  ? где
                  : где.method_10093((class_2350)s.method_11654(class_2244.field_11177));
            }
         } else {
            return null;
         }
      }
   }

   public static List<WheelShow.Ответ> ответы(class_3222 игрок, BoryaEntity боря, class_2338 кровать) {
      List<WheelShow.Ответ> ответы = new ArrayList<>();
      String ждёшь = ждёшь(боря);
      if (боря.switched("\u0445\u043e\u0434\u0438\u0442\u044c \u0437\u0430 \u043c\u043d\u043e\u0439")) {
         boolean заперта = боря.шахта().заперта();
         boolean далеко = боря.заМнойДалеко();
         if (далеко) {
            boolean спит = боря.method_6113();
            boolean обморок = боря.вОбмороке();
            boolean замурован = боря.замуровал() != null;
            ответы.add(
               new WheelShow.Ответ(
                  "\u0434\u043e\u043c\u043e\u0439",
                  "Go home",
                  !заперта && !спит && !обморок && !замурован && ждёшь.isEmpty(),
                  заперта ? "Leave the mine first" : (замурован ? "Borya is walled in" : (обморок ? "Borya has fainted" : (спит ? "Borya is asleep" : ждёшь)))
               )
            );
         } else {
            ответы.add(
               new WheelShow.Ответ(
                  "\u043d\u0435_\u0445\u043e\u0434\u0438", "You don't have to follow me", !заперта && ждёшь.isEmpty(), заперта ? "Leave the mine first" : ждёшь
               )
            );
         }
      } else if (!Появление.первыеДни(боря.method_37908())) {
         boolean спит = боря.method_6113();
         boolean обморок = боря.вОбмороке();
         boolean отказал = Tiredness.отдыхает(боря) && боря.усталость().отказалЗаМной() && Sleep.естьГдеЛечь(боря);
         boolean злой = боря.злится() && боря.злойОтказал();
         boolean провожаешь = боря.проводить() == BoryaEntity.Проводить.ПРОВОЖАЮТ;
         boolean просит = !ждёшь.isEmpty();
         boolean замурован = боря.замуровал() != null;
         ответы.add(
            new WheelShow.Ответ(
               "\u0438\u0434\u0438",
               "Follow me",
               !спит && !обморок && !отказал && !злой && !провожаешь && !просит && !замурован,
               замурован
                  ? "Borya is walled in"
                  : (
                     обморок
                        ? "Borya has fainted"
                        : (
                           спит
                              ? "Borya is asleep"
                              : (злой ? "Borya is angry" : (отказал ? "Borya is out of energy" : (провожаешь ? "Borya is already next to you" : ждёшь)))
                        )
                  )
            )
         );
      }

      if (Кирка.умеет() && боря.шахта().заперта()) {
         boolean есть = !боря.кирка().своя(боря).isEmpty();
         boolean спит = боря.method_6113();
         boolean обморок = боря.вОбмороке();
         ответы.add(
            new WheelShow.Ответ(
               "\u043e\u0442\u0434\u0430\u0439_\u0440\u0443\u0434\u0443",
               "Give me the ore",
               есть && !спит && !обморок && ждёшь.isEmpty(),
               обморок ? "Borya has fainted" : (спит ? "Borya is asleep" : (!есть ? "Borya has no ore" : ждёшь))
            )
         );
      }

      if (боря.method_6113()) {
         String нельзя = (double)игрок.method_5739(боря) > 4.0 ? "Go up to him" : ждёшь;
         ответы.add(new WheelShow.Ответ("\u0440\u0430\u0437\u0431\u0443\u0434\u0438\u0442\u044c", "Wake Borya", нельзя.isEmpty(), нельзя));
      }

      if (кровать != null) {
         HomeMemory.Дом дом = боря.дом().дом();
         String нельзя = "";
         if (дом == null) {
            нельзя = "No home";
         } else if (!BoryaBed.вДоме(дом, кровать)) {
            нельзя = "The bed isn't in the house";
         } else if (кровать.equals(боря.кровать().где())) {
            нельзя = "It's already his";
         } else {
            нельзя = ждёшь;
         }

         ответы.add(new WheelShow.Ответ("\u043a\u0440\u043e\u0432\u0430\u0442\u044c", "This is your bed", нельзя.isEmpty(), нельзя));
      }

      String пойти = боря.дом().дом() != null ? "I'll escort you" : "Let's go";
      if (боря.шахта().ждётОтвета()) {
         ответы.add(new WheelShow.Ответ("\u0448\u0430\u0445\u0442\u0430_\u043f\u043e\u0448\u043b\u0438", "Let's go", true, ""));
         ответы.add(new WheelShow.Ответ("\u0448\u0430\u0445\u0442\u0430_\u043d\u0435\u0442", "No", true, ""));
      }

      if (боря.проводить() == BoryaEntity.Проводить.ПРОСИТ) {
         ответы.add(new WheelShow.Ответ("\u043f\u0440\u043e\u0432\u043e\u0436\u0443", пойти, true, ""));
         ответы.add(new WheelShow.Ответ("\u043d\u0435_\u043f\u0440\u043e\u0432\u043e\u0436\u0443", "No", true, ""));
      } else if (Foe.вНоре(боря) && игрок.method_37908().method_23886() && (double)игрок.method_5739(боря) <= 6.0) {
         ответы.add(new WheelShow.Ответ("\u043f\u0440\u043e\u0432\u043e\u0436\u0443", пойти, ждёшь.isEmpty(), ждёшь));
      }

      if (боря.снаряжение().ждёт()) {
         ответы.add(
            new WheelShow.Ответ(
               "\u0441\u043d\u0430\u0440\u044f\u0436\u0435\u043d\u0438\u0435_\u043f\u043e\u043a\u0430",
               боря.снаряжение().ждётБроню() ? "Fine for now" : "Fists for now",
               true,
               ""
            )
         );
      }

      if (боря.голод().ждётОтвета()) {
         ответы.add(new WheelShow.Ответ("\u0435\u0434\u0430_\u043d\u0435\u0442", "No", true, ""));
      }

      if (боря.запасДерева().ждётТвоегоОтвета()) {
         ответы.add(new WheelShow.Ответ("\u0432\u0435\u0440\u0441\u0442\u0430\u043a_\u043f\u043e\u043a\u0430\u0436\u0443", "I'll show you now", true, ""));
         ответы.add(
            new WheelShow.Ответ(
               "\u0432\u0435\u0440\u0441\u0442\u0430\u043a_\u0433\u0434\u0435_\u0445\u043e\u0447\u0435\u0448\u044c", "Place it wherever you like", true, ""
            )
         );
      }

      if (боря.броски().мусорРядом(игрок, боря)) {
         ответы.add(new WheelShow.Ответ("\u044d\u0442\u043e_\u0442\u0435\u0431\u0435", "This is for you", ждёшь.isEmpty(), ждёшь));
      }

      дрова(боря, ответы, ждёшь);
      return ответы;
   }

   static String ждёшь(BoryaEntity боря) {
      return ждётОтвета(боря) ? "Answer Borya first" : (боря.запасДерева().показЖдёт() ? "Show me the spot first" : "");
   }

   public static boolean ждётОтвета(BoryaEntity боря) {
      Request р = боря.дрова();
      return боря.проводить() == BoryaEntity.Проводить.ПРОСИТ
         || р != null && !р.вопрос.isEmpty() && р.ответ.isEmpty()
         || боря.снаряжение().ждёт()
         || боря.голод().ждётОтвета()
         || боря.шахта().ждётОтвета()
         || боря.запасДерева().ждётТвоегоОтвета();
   }

   private static void дрова(BoryaEntity боря, List<WheelShow.Ответ> ответы, String ждёшь) {
      Request р = боря.дрова();
      if (р != null && р.идёт() && !р.себе) {
         ответы.add(
            new WheelShow.Ответ(
               "\u0434\u0435\u0440\u0435\u0432\u043e",
               "Get some wood",
               !р.ужеГоворил && ждёшь.isEmpty(),
               р.ужеГоворил ? "Leave Borya alone, he's already doing it" : ждёшь,
               "Ask\u2026"
            )
         );
         ответы.add(
            р.помощь
               ? new WheelShow.Ответ("\u0434\u0440\u043e\u0432\u0430_\u043d\u0435_\u043d\u0430\u0434\u043e", "No need", true, "")
               : new WheelShow.Ответ("\u0434\u0440\u043e\u0432\u0430_\u0445\u0432\u0430\u0442\u0438\u0442", "Enough", true, "")
         );
         if ("\u0442\u043e\u043f\u043e\u0440".equals(р.вопрос)) {
            ответы.add(new WheelShow.Ответ("\u0434\u0440\u043e\u0432\u0430_\u0440\u0443\u043a\u0430\u043c\u0438", "Chop by hand", true, ""));
         }

         if ("\u0442\u0432\u043e\u0451".equals(р.вопрос)) {
            ответы.add(new WheelShow.Ответ("\u0434\u0440\u043e\u0432\u0430_\u043c\u043e\u0436\u043d\u043e", "You may chop", true, ""));
            ответы.add(new WheelShow.Ответ("\u0434\u0440\u043e\u0432\u0430_\u043d\u0435\u043b\u044c\u0437\u044f", "Don't touch", true, ""));
         }

         вШахту(боря, ответы, проводы(боря), ждёшь);
      } else {
         if (р != null && "\u0441\u0443\u043d\u0434\u0443\u043a".equals(р.вопрос)) {
            ответы.add(new WheelShow.Ответ("\u0434\u0440\u043e\u0432\u0430_\u043e\u0442\u0434\u0430\u0439", "Hand it over", true, ""));
            ответы.add(new WheelShow.Ответ("\u0434\u0440\u043e\u0432\u0430_\u043f\u0443\u0441\u0442\u044c", "Leave it", true, ""));
         }

         String отказ = боря.дроваОтказ();
         String проводы = проводы(боря);
         String нельзя = !рано(боря, 0).isEmpty()
            ? рано(боря, 0)
            : (
               !проводы.isEmpty()
                  ? проводы
                  : (
                     боря.шахта().глубоко(боря)
                        ? "We're deep in the mine"
                        : (
                           боря.шахта().заперта()
                              ? "Leave the mine first"
                              : (
                                 боря.замуровал() != null
                                    ? "Borya is walled in"
                                    : (
                                       боря.вОбмороке()
                                          ? "Borya has fainted"
                                          : (
                                             боря.method_6113()
                                                ? "Borya is asleep"
                                                : (
                                                   боря.злится() && боря.злойОтказал()
                                                      ? "Borya is angry"
                                                      : (
                                                         "\u0434\u043e\u0436\u0434\u044c".equals(отказ)
                                                            ? "It's raining"
                                                            : ("\u0443\u0441\u0442\u0430\u043b".equals(отказ) ? "Borya is tired" : ждёшь)
                                                      )
                                                )
                                          )
                                    )
                              )
                        )
                  )
            );
         int ступень = Axes.ступеньУ(боря);
         if (нельзя.isEmpty() && ступень >= 4) {
            for (int сколько : ступень >= 5 ? new int[]{16, 32, 64, 128} : new int[]{16, 32, 64}) {
               ответы.add(
                  new WheelShow.Ответ(
                     "\u0434\u0435\u0440\u0435\u0432\u043e:" + сколько,
                     String.valueOf(сколько),
                     true,
                     "",
                     "\u041f\u043e\u043f\u0440\u043e\u0441\u0438\u0442\u044c\u2026/\u0414\u043e\u0431\u0443\u0434\u044c \u0434\u0435\u0440\u0435\u0432\u0430"
                  )
               );
            }

            ответы.add(еды(боря, проводы, ждёшь));
            вШахту(боря, ответы, проводы, ждёшь);
         } else {
            ответы.add(new WheelShow.Ответ("\u0434\u0435\u0440\u0435\u0432\u043e", "Get some wood", нельзя.isEmpty(), нельзя, "Ask\u2026"));
            ответы.add(еды(боря, проводы, ждёшь));
            вШахту(боря, ответы, проводы, ждёшь);
         }
      }
   }

   private static void вШахту(BoryaEntity боря, List<WheelShow.Ответ> ответы, String проводы, String ждёшь) {
      if (MineProgress.взят("\u0441\u0430\u043c")) {
         String нельзя = !проводы.isEmpty() ? проводы : вШахтуНельзя(боря);
         if (нельзя.isEmpty()) {
            нельзя = боря.свояШахта().ждётДождя() ? "He'll go after the rain" : ждёшь;
         }

         ответы.add(new WheelShow.Ответ("\u0432_\u0448\u0430\u0445\u0442\u0443", "Go to the mine", нельзя.isEmpty(), нельзя, "Ask\u2026"));
      }
   }

   public static String вШахтуНельзя(BoryaEntity боря) {
      String проводы = проводы(боря);
      return !проводы.isEmpty()
         ? проводы
         : (
            боря.шахта().заперта()
               ? "Leave the mine first"
               : (
                  боря.замуровал() != null
                     ? "Borya is walled in"
                     : (
                        боря.вОбмороке()
                           ? "Borya has fainted"
                           : (
                              боря.method_6113()
                                 ? "Borya is asleep"
                                 : (
                                    боря.злится()
                                       ? "Borya is angry"
                                       : (
                                          боря.свояШахта().вПоходе()
                                             ? "Borya is already doing that"
                                             : (
                                                !боря.естьКирка()
                                                   ? "Borya has no pickaxe"
                                                   : (
                                                      Tiredness.устал(боря)
                                                         ? "Borya is tired"
                                                         : (боря.method_6032() <= боря.method_6063() / 2.0F ? "Borya is hurt" : "")
                                                   )
                                             )
                                       )
                                 )
                           )
                     )
               )
         );
   }

   private static boolean вШахтуНачать(class_3222 игрок, BoryaEntity боря) {
      class_3218 мир = игрок.method_51469();
      if (Wood.дождь(мир, боря)) {
         боря.свояШахта().послеДождя(игрок.method_5667(), мир.method_8510());
         боря.ответить(Lines.САМ_В_ШАХТУ_ПОСЛЕ_ДОЖДЯ, игрок);
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u043a\u043e\u043b\u0435\u0441\u043e \u2014 \u00ab\u0421\u0445\u043e\u0434\u0438 \u0432 \u0448\u0430\u0445\u0442\u0443\u00bb \u0432 \u0434\u043e\u0436\u0434\u044c: \u043f\u043e\u0434\u043e\u0436\u0434\u0443 \u0438 \u043f\u043e\u0439\u0434\u0443 \u0441\u0430\u043c, \u043a\u043e\u0433\u0434\u0430 \u043a\u043e\u043d\u0447\u0438\u0442\u0441\u044f"
            );
         return true;
      } else {
         вШахтуПойти(боря, игрок.method_5667(), мир.method_8510());
         боря.ответить(Lines.САМ_В_ШАХТУ_ИДУ, игрок);
         return true;
      }
   }

   public static void вШахтуПойти(BoryaEntity боря, UUID чей, long сейчас) {
      boolean заМной = боря.switched("\u0445\u043e\u0434\u0438\u0442\u044c \u0437\u0430 \u043c\u043d\u043e\u0439");
      if (заМной) {
         боря.flip("\u0445\u043e\u0434\u0438\u0442\u044c \u0437\u0430 \u043c\u043d\u043e\u0439", false);
      }

      СвояШахта ш = боря.свояШахта();
      if (ш.есть()) {
         double до = Math.hypot((double)ш.вход().method_10263() + 0.5 - боря.method_23317(), (double)ш.вход().method_10260() + 0.5 - боря.method_23321());
         if (до > 200.0) {
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 \u043e\u0441\u0442\u0430\u043b\u0430\u0441\u044c \u0434\u0430\u043b\u0435\u043a\u043e ({} \u0431\u043b, \u0432\u0445\u043e\u0434 {}): \u0432\u044b\u043a\u043e\u043f\u0430\u044e \u043d\u043e\u0432\u0443\u044e",
                  (int)до,
                  ш.вход().method_23854()
               );
            ш.забыть();
         }
      }

      int норма = СвояШахта.норма(MineProgress.уровень(), MineProgress.ПОСЛЕДНИЙ);
      ш.начать(чей, сейчас, норма, заМной);
      McFriend.LOGGER
         .info(
            "\u0411\u043e\u0440\u044f: \u043a\u043e\u043b\u0435\u0441\u043e \u2014 \u00ab\u0421\u0445\u043e\u0434\u0438 \u0432 \u0448\u0430\u0445\u0442\u0443\u00bb: \u043d\u043e\u0440\u043c\u0430 {} \u0431\u043b\u043e\u043a\u043e\u0432 \u0440\u0443\u0434\u044b, \u0441\u0432\u043e\u044f \u0448\u0430\u0445\u0442\u0430 {}",
            норма,
            ш.есть() ? "\u0435\u0441\u0442\u044c" : "not dug yet"
         );
   }

   private static WheelShow.Ответ еды(BoryaEntity боря, String проводы, String ждёшь) {
      String нельзя = !рано(боря, 1).isEmpty()
         ? рано(боря, 1)
         : (
            !проводы.isEmpty()
               ? проводы
               : (
                  боря.шахта().глубоко(боря)
                     ? "We're deep in the mine"
                     : (
                        боря.шахта().заперта()
                           ? "Leave the mine first"
                           : (
                              боря.замуровал() != null
                                 ? "Borya is walled in"
                                 : (
                                    боря.вОбмороке()
                                       ? "Borya has fainted"
                                       : (
                                          боря.method_6113()
                                             ? "Borya is asleep"
                                             : (
                                                боря.злится() && боря.злойОтказал()
                                                   ? "Borya is angry"
                                                   : (
                                                      "\u0434\u043e\u0436\u0434\u044c".equals(боря.едаОтказ())
                                                         ? "It's raining"
                                                         : (
                                                            "\u0443\u0441\u0442\u0430\u043b".equals(боря.едаОтказ())
                                                               ? "Borya is tired"
                                                               : (боря.найдиЕды() != null ? "Borya is already doing that" : ждёшь)
                                                         )
                                                   )
                                             )
                                       )
                                 )
                           )
                     )
               )
         );
      return new WheelShow.Ответ("\u0435\u0434\u044b", "Find some food", нельзя.isEmpty(), нельзя, "Ask\u2026");
   }

   private static String проводы(BoryaEntity боря) {
      return боря.проводить() != BoryaEntity.Проводить.ПРОСИТ && !боря.шахта().ждётОтвета()
         ? (боря.проводить() == BoryaEntity.Проводить.ПРОВОЖАЮТ ? "Escort Borya first" : "")
         : "Answer Borya first";
   }

   static String рано(BoryaEntity боря, int какая) {
      return (!НА_СТЕНДЕ || первыеМинутыНаСтенде) && боря.method_37908() instanceof class_3218 мир && мир.method_8510() < 3600L
         ? подпись(мир.method_8412(), какая)
         : "";
   }

   public static String подпись(long зерно, int какая) {
      return ПРОСЬБЫ_РАНО[Math.floorMod(Long.hashCode(зерно) + какая, ПРОСЬБЫ_РАНО.length)];
   }

   private static boolean дроваНачать(class_3222 игрок, BoryaEntity боря, int выбрано) {
      if (боря.замуровал() != null) {
         return true;
      } else {
         Request р = боря.дрова();
         if (р != null && р.идёт() && !р.себе) {
            р.ужеГоворил = true;
            боря.ответить(р.помощь ? Lines.ДРОВА_УЖЕ_ПОМОГАЮ : Lines.ДРОВА_УЖЕ, игрок);
            return true;
         } else if (Foe.рядомОпасно(боря)) {
            боря.ответить(Lines.БОЙ_ОПАСНО, игрок, Foe.тонОтказа(боря));
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u043a\u043e\u043b\u0435\u0441\u043e \u2014 \u00ab\u0414\u043e\u0431\u0443\u0434\u044c \u0434\u0435\u0440\u0435\u0432\u0430\u00bb, \u0430 \u0440\u044f\u0434\u043e\u043c \u0437\u043b\u043e\u0439: \u0441\u0435\u0439\u0447\u0430\u0441 \u043e\u043f\u0430\u0441\u043d\u043e"
               );
            return true;
         } else if (боря.злится()) {
            боря.злойОтказал(боря.обиделсяДо());
            боря.ворчать(
               боря.злитсяЗаСтену()
                  ? Lines.ЗАМУРОВАН_ДРОВА_ЗЛЮСЬ
                  : (
                     боря.злитсяЗаДобычу()
                        ? Lines.ДОБЫЧА_ДРОВА_ЗЛЮСЬ
                        : (боря.злитсяЗаПечку() ? Lines.ПЕЧКА_ДРОВА_ЗЛЮСЬ : (боря.злитсяЗаВоду() ? Lines.ВОДА_ДРОВА_ЗЛЮСЬ : Lines.ДРОВА_ЗЛЮСЬ))
                  ),
               Set.of(),
               игрок
            );
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u043a\u043e\u043b\u0435\u0441\u043e \u2014 \u00ab\u0414\u043e\u0431\u0443\u0434\u044c \u0434\u0435\u0440\u0435\u0432\u0430\u00bb, \u0430 \u043e\u043d \u0437\u043b\u0438\u0442\u0441\u044f: \u043d\u0435 \u043f\u043e\u0439\u0434\u0443"
               );
            return true;
         } else if (Tiredness.устал(боря)) {
            боря.ответить(Lines.ДРОВА_БЕЗ_СИЛ, игрок);
            боря.дроваОтказ("\u0443\u0441\u0442\u0430\u043b");
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u043a\u043e\u043b\u0435\u0441\u043e \u2014 \u00ab\u0414\u043e\u0431\u0443\u0434\u044c \u0434\u0435\u0440\u0435\u0432\u0430\u00bb, \u0430 \u0441\u0438\u043b \u043d\u0435\u0442: \u043f\u043e\u043a\u0430 \u043d\u0435 \u043e\u0442\u0434\u043e\u0445\u043d\u0451\u0442, \u043a\u043d\u043e\u043f\u043a\u0430 \u0441\u0435\u0440\u0430\u044f"
               );
            return true;
         } else {
            class_3218 мир = игрок.method_51469();
            if (Wood.дождь(мир, боря)) {
               боря.ответить(Lines.ДРОВА_ДОЖДЬ, игрок);
               боря.дроваОтказ("\u0434\u043e\u0436\u0434\u044c");
               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u043a\u043e\u043b\u0435\u0441\u043e \u2014 \u00ab\u0414\u043e\u0431\u0443\u0434\u044c \u0434\u0435\u0440\u0435\u0432\u0430\u00bb, \u0430 \u043d\u0430 \u0443\u043b\u0438\u0446\u0435 \u0434\u043e\u0436\u0434\u044c: \u0434\u043e \u043a\u043e\u043d\u0446\u0430 \u0434\u043e\u0436\u0434\u044f \u043a\u043d\u043e\u043f\u043a\u0430 \u0441\u0435\u0440\u0430\u044f"
                  );
               return true;
            } else {
               boolean старыеВСундуке = р != null && р.шаг == Request.Шаг.ДОЛОЖИТЬ && р.вСундуке > 0;
               Request новая;
               if (р != null && р.себе) {
                  новая = р;
                  Wood.себеВТвою(боря, р, игрок, выбрано);
               } else {
                  новая = new Request(игрок.method_5667(), игрок.method_24515());
                  новая.выбрано = выбрано;
               }

               новая.заМной = боря.switched("\u0445\u043e\u0434\u0438\u0442\u044c \u0437\u0430 \u043c\u043d\u043e\u0439");
               if (новая.заМной) {
                  боря.flip("\u0445\u043e\u0434\u0438\u0442\u044c \u0437\u0430 \u043c\u043d\u043e\u0439", false);
               }

               боря.дрова(новая);
               if (старыеВСундуке) {
                  боря.ответить(Lines.ДРОВА_ЕЩЁ_А_В_СУНДУКЕ, игрок);
               } else if (!Wood.будетПроситьТопор(боря) && (мир.method_8530() || !боря.ответить(Lines.ДРОВА_НОЧЬЮ, игрок))) {
                  боря.ответить(Lines.ДРОВА_ИДУ, игрок);
               }

               McFriend.LOGGER
                  .info(
                     "\u0411\u043e\u0440\u044f: \u043a\u043e\u043b\u0435\u0441\u043e \u2014 \u00ab\u0414\u043e\u0431\u0443\u0434\u044c \u0434\u0435\u0440\u0435\u0432\u0430\u00bb{}",
                     выбрано > 0 ? " (" + выбрано + ")" : ""
                  );
               return true;
            }
         }
      }
   }

   private static boolean едыНачать(class_3222 игрок, BoryaEntity боря) {
      if (боря.замуровал() != null) {
         return true;
      } else if (боря.злится()) {
         боря.злойОтказал(боря.обиделсяДо());
         боря.ворчать(
            боря.злитсяЗаСтену()
               ? Lines.НАЙДИ_ЗЛЮСЬ_СТЕНА
               : (
                  боря.злитсяЗаДобычу()
                     ? Lines.НАЙДИ_ЗЛЮСЬ_ДОБЫЧА
                     : (боря.злитсяЗаПечку() ? Lines.НАЙДИ_ЗЛЮСЬ_ПЕЧКА : (боря.злитсяЗаВоду() ? Lines.НАЙДИ_ЗЛЮСЬ_ВОДА : Lines.НАЙДИ_ЗЛЮСЬ_УДАРЫ))
               ),
            Set.of(),
            игрок
         );
         McFriend.LOGGER
            .info(
               "\u0411\u043e\u0440\u044f: \u043a\u043e\u043b\u0435\u0441\u043e \u2014 \u00ab\u041d\u0430\u0439\u0434\u0438 \u0435\u0434\u044b\u00bb, \u0430 \u043e\u043d \u0437\u043b\u0438\u0442\u0441\u044f: \u043d\u0435 \u043f\u043e\u0439\u0434\u0443"
            );
         return true;
      } else {
         class_3218 мир = игрок.method_51469();
         if (Wood.дождь(мир, боря)) {
            боря.ответить(Lines.НАЙДИ_ДОЖДЬ, игрок, Set.of("\u043e\u0445\u043e\u0442\u0430"));
            боря.едаОтказ("\u0434\u043e\u0436\u0434\u044c");
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u043a\u043e\u043b\u0435\u0441\u043e \u2014 \u00ab\u041d\u0430\u0439\u0434\u0438 \u0435\u0434\u044b\u00bb, \u0430 \u043d\u0430 \u0443\u043b\u0438\u0446\u0435 \u0434\u043e\u0436\u0434\u044c: \u043d\u0435 \u043f\u043e\u0439\u0434\u0443, \u0434\u043e \u043a\u043e\u043d\u0446\u0430 \u0434\u043e\u0436\u0434\u044f \u043a\u043d\u043e\u043f\u043a\u0430 \u0441\u0435\u0440\u0430\u044f"
               );
            return true;
         } else if (Tiredness.устал(боря)) {
            боря.ответить(Lines.НАЙДИ_УСТАЛ, игрок, Set.of("\u043e\u0445\u043e\u0442\u0430"));
            боря.едаОтказ("\u0443\u0441\u0442\u0430\u043b");
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u043a\u043e\u043b\u0435\u0441\u043e \u2014 \u00ab\u041d\u0430\u0439\u0434\u0438 \u0435\u0434\u044b\u00bb, \u0430 \u0441\u0438\u043b \u043d\u0435\u0442: \u043f\u043e\u043a\u0430 \u043d\u0435 \u043e\u0442\u0434\u043e\u0445\u043d\u0451\u0442, \u043a\u043d\u043e\u043f\u043a\u0430 \u0441\u0435\u0440\u0430\u044f"
               );
            return true;
         } else {
            boolean заМной = боря.switched("\u0445\u043e\u0434\u0438\u0442\u044c \u0437\u0430 \u043c\u043d\u043e\u0439");
            if (заМной) {
               боря.flip("\u0445\u043e\u0434\u0438\u0442\u044c \u0437\u0430 \u043c\u043d\u043e\u0439", false);
            }

            боря.найдиЕды(игрок.method_5667(), мир.method_8510(), заМной);
            боря.ответить(Lines.НАЙДИ_ИДУ, игрок, Set.of("\u043e\u0445\u043e\u0442\u0430"));
            McFriend.LOGGER
               .info("\u0411\u043e\u0440\u044f: \u043a\u043e\u043b\u0435\u0441\u043e \u2014 \u00ab\u041d\u0430\u0439\u0434\u0438 \u0435\u0434\u044b\u00bb");
            return true;
         }
      }
   }

   public static void открыть(class_3222 игрок, WheelAsk просьба) {
      BoryaEntity боря = ближний(игрок);
      if (боря == null) {
         игрок.method_7353(class_2561.method_43470("Borya isn't nearby"), true);
      } else {
         class_2338 кровать = кровать(игрок, просьба.смотрю());
         ServerPlayNetworking.send(
            игрок,
            new WheelShow(боря.method_5477().getString(), ответы(игрок, боря, кровать), кровать == null ? -9223372036854775808L : кровать.method_10063())
         );
      }
   }

   public static boolean выбрал(class_3222 игрок, WheelPick выбор) {
      BoryaEntity боря = ближний(игрок);
      if (боря == null) {
         return false;
      } else {
         class_2338 кровать = выбор.кровать() == -9223372036854775808L ? null : кровать(игрок, выбор.кровать());
         WheelShow.Ответ ответ = ответы(игрок, боря, кровать).stream().filter(о -> о.id().equals(выбор.id())).findFirst().orElse(null);
         if (ответ != null && ответ.можно()) {
            String var5 = ответ.id();
            switch (var5) {
               case "\u0438\u0434\u0438":
                  if (боря.шахта().нельзяЗаТобой() && !OpenSkills.шахта()) {
                     боря.said().забыть(Lines.ШАХТА_НЕ_ПОЛЕЗУ);
                     боря.ворчать(Lines.ШАХТА_НЕ_ПОЛЕЗУ, Set.of(), игрок);
                     McFriend.LOGGER
                        .info(
                           "\u0411\u043e\u0440\u044f: \u043a\u043e\u043b\u0435\u0441\u043e \u2014 \u00ab\u0418\u0434\u0438 \u0437\u0430 \u043c\u043d\u043e\u0439\u00bb, \u0430 \u0442\u044b \u0432 \u0448\u0430\u0445\u0442\u0435 \u0438 \u043d\u0430\u0432\u044b\u043a\u0430 \u0448\u0430\u0445\u0442\u044b \u043d\u0435\u0442: \u043d\u0435 \u043f\u043e\u043b\u0435\u0437\u0443"
                        );
                     return true;
                  }

                  if (боря.злится()) {
                     боря.злойОтказал(боря.обиделсяДо());
                     class_2960 злюсь = боря.злитсяЗаСтену()
                        ? Lines.ЗАМУРОВАН_ЗЛЮСЬ
                        : (
                           боря.злитсяЗаДобычу()
                              ? Lines.ДОБЫЧА_ЗЛЮСЬ
                              : (боря.злитсяЗаПечку() ? Lines.ПЕЧКА_ЗЛЮСЬ : (боря.злитсяЗаВоду() ? Lines.ВОДА_ЗЛЮСЬ : Lines.ЗЛЮСЬ))
                        );
                     боря.said().забыть(злюсь);
                     боря.ворчать(злюсь, Set.of(), игрок);
                     McFriend.LOGGER
                        .info(
                           "\u0411\u043e\u0440\u044f: \u043a\u043e\u043b\u0435\u0441\u043e \u2014 \u00ab\u0418\u0434\u0438 \u0437\u0430 \u043c\u043d\u043e\u0439\u00bb, \u0430 \u043e\u043d \u0437\u043b\u0438\u0442\u0441\u044f: \u043d\u0435 \u043f\u043e\u0439\u0434\u0443"
                        );
                     return true;
                  }

                  if (Tiredness.отдыхает(боря) && Sleep.естьГдеЛечь(боря)) {
                     боря.усталость().отказалЗаМной(true);
                     боря.said().забыть(Lines.НЕ_ПОЙДУ);
                     Remark.сказать(боря, Lines.НЕ_ПОЙДУ, null);
                     McFriend.LOGGER
                        .info(
                           "\u0411\u043e\u0440\u044f: \u043a\u043e\u043b\u0435\u0441\u043e \u2014 \u00ab\u0418\u0434\u0438 \u0437\u0430 \u043c\u043d\u043e\u0439\u00bb, \u0430 \u0441\u0438\u043b \u043d\u0435\u0442: \u043d\u0435 \u043f\u043e\u0439\u0434\u0443, \u043f\u043e\u043a\u0430 \u043d\u0435 \u043e\u0442\u0434\u043e\u0445\u043d\u0443"
                        );
                     return true;
                  }

                  if (боря.свояШахта().вПоходе()) {
                     СвояШахта.Поход поход = боря.свояШахта().поход();
                     поход.заМной = true;
                     if (поход.бросил.isEmpty()) {
                        поход.бросил = "\u0437\u0430 \u043c\u043d\u043e\u0439";
                     }

                     боря.ответить(Lines.ИДУ_ЗА_ТОБОЙ, игрок);
                     McFriend.LOGGER
                        .info(
                           "\u0411\u043e\u0440\u044f: \u043a\u043e\u043b\u0435\u0441\u043e \u2014 \u00ab\u0418\u0434\u0438 \u0437\u0430 \u043c\u043d\u043e\u0439\u00bb \u043f\u043e\u0441\u0440\u0435\u0434\u0438 \u043f\u043e\u0445\u043e\u0434\u0430 \u0432 \u0448\u0430\u0445\u0442\u0443: \u043f\u043e\u0434\u043d\u0438\u043c\u0443\u0441\u044c, \u043e\u0442\u0434\u0430\u043c, \u0447\u0442\u043e \u043d\u0430\u043a\u043e\u043f\u0430\u043b, \u0438 \u043f\u043e\u0439\u0434\u0443 ({} \u0438\u0437 {})",
                           поход.всего(),
                           поход.норма
                        );
                     return true;
                  }

                  Request р = боря.дрова();
                  if (р != null && р.себе) {
                     Wood.себеБросить(боря);
                  } else if (р != null && (р.идёт() || р.шаг == Request.Шаг.ПРИ_ВСТРЕЧЕ)) {
                     р.заМной = true;
                     р.неРаньше = -1L;
                     if (р.шаг == Request.Шаг.ПРИ_ВСТРЕЧЕ) {
                        р.шаг = Request.Шаг.ОТДАТЬ;
                     }

                     if (р.бросил.isEmpty() || "\u0442\u043e\u043f\u043e\u0440".equals(р.бросил)) {
                        р.бросил = "\u0437\u0430 \u043c\u043d\u043e\u0439";
                     }

                     боря.шахта().позвал(боря);
                     боря.ответить(Lines.ИДУ_ЗА_ТОБОЙ, игрок);
                     McFriend.LOGGER
                        .info(
                           "\u0411\u043e\u0440\u044f: \u043a\u043e\u043b\u0435\u0441\u043e \u2014 \u00ab\u0418\u0434\u0438 \u0437\u0430 \u043c\u043d\u043e\u0439\u00bb \u043f\u043e\u0441\u0440\u0435\u0434\u0438 \u0434\u0440\u043e\u0432: \u043e\u0442\u0434\u0430\u043c, \u0447\u0442\u043e \u0443\u0441\u043f\u0435\u043b, \u0438 \u043f\u043e\u0439\u0434\u0443 ({}/{})",
                           р.нарублено,
                           р.сколько
                        );
                     return true;
                  }

                  if (боря.найдиЕды() != null) {
                     боря.найдиЕдыПозвать();
                     боря.шахта().позвал(боря);
                     боря.ответить(Lines.ИДУ_ЗА_ТОБОЙ, игрок);
                     McFriend.LOGGER
                        .info(
                           "\u0411\u043e\u0440\u044f: \u043a\u043e\u043b\u0435\u0441\u043e \u2014 \u00ab\u0418\u0434\u0438 \u0437\u0430 \u043c\u043d\u043e\u0439\u00bb \u043f\u043e\u0441\u0440\u0435\u0434\u0438 \u00ab\u041d\u0430\u0439\u0434\u0438 \u0435\u0434\u044b\u00bb: \u043e\u0442\u0434\u0430\u043c, \u0447\u0442\u043e \u0434\u043e\u0431\u044b\u043b, \u0438 \u043f\u043e\u0439\u0434\u0443"
                        );
                     return true;
                  }

                  боря.flip("\u0445\u043e\u0434\u0438\u0442\u044c \u0437\u0430 \u043c\u043d\u043e\u0439", true);
                  боря.шахта().позвал(боря);
                  Remark.сказать(боря, боря.кровать().несёт() ? Lines.НЕСУ_А_ТЫ_ЗОВЁШЬ : Lines.ИДУ_ЗА_ТОБОЙ, null);
                  break;
               case "\u0434\u043e\u043c\u043e\u0439":
                  боря.flip("\u0445\u043e\u0434\u0438\u0442\u044c \u0437\u0430 \u043c\u043d\u043e\u0439", false);
                  боря.запасБлоков().отпустил();
                  боря.домой();
                  if (боря.злится()) {
                     боря.said().забыть(Lines.ДОМОЙ_ЗЛОЙ);
                     боря.ворчать(Lines.ДОМОЙ_ЗЛОЙ, Set.of(), игрок);
                  } else if (Tiredness.отдыхает(боря)) {
                     боря.ответить(Lines.ДОМОЙ_БЕЗ_СИЛ, игрок);
                  } else {
                     боря.ответить(Lines.ДОМОЙ_ИДУ, игрок);
                  }

                  McFriend.LOGGER
                     .info(
                        "\u0411\u043e\u0440\u044f: \u043a\u043e\u043b\u0435\u0441\u043e \u2014 \u00ab\u0418\u0434\u0438 \u0434\u043e\u043c\u043e\u0439\u00bb"
                     );
                  break;
               case "\u043d\u0435_\u0445\u043e\u0434\u0438":
                  боря.flip("\u0445\u043e\u0434\u0438\u0442\u044c \u0437\u0430 \u043c\u043d\u043e\u0439", false);
                  боря.запасБлоков().отпустил();
                  break;
               case "\u043a\u0440\u043e\u0432\u0430\u0442\u044c":
                  boolean новая = !кровать.equals(боря.кровать().где());
                  боря.кровать().назначить(боря, кровать);
                  if (новая) {
                     Remark.сказать(боря, Lines.НОВАЯ_КРОВАТЬ, null, Set.of("\u043a\u043e\u043b\u0435\u0441\u043e\u043c"));
                  }
                  break;
               case "\u0440\u0430\u0437\u0431\u0443\u0434\u0438\u0442\u044c":
                  Sleep.разбудить(боря, игрок);
                  break;
               case "\u043f\u0440\u043e\u0432\u043e\u0436\u0443":
               case "\u043d\u0435_\u043f\u0440\u043e\u0432\u043e\u0436\u0443":
                  боря.ответПроводить(ответ.id());
                  break;
               case "\u0448\u0430\u0445\u0442\u0430_\u043f\u043e\u0448\u043b\u0438":
                  боря.шахта().ответ(боря, true);
                  break;
               case "\u0448\u0430\u0445\u0442\u0430_\u043d\u0435\u0442":
                  боря.шахта().ответ(боря, false);
                  break;
               case "\u043e\u0442\u0434\u0430\u0439_\u0440\u0443\u0434\u0443":
                  РудуТебе.нажал(боря, игрок);
                  break;
               case "\u0432_\u0448\u0430\u0445\u0442\u0443":
                  return вШахтуНачать(игрок, боря);
               case "\u0434\u0435\u0440\u0435\u0432\u043e":
                  return дроваНачать(игрок, боря, 0);
               case "\u0435\u0434\u044b":
                  return едыНачать(игрок, боря);
               case "\u0434\u0440\u043e\u0432\u0430_\u0445\u0432\u0430\u0442\u0438\u0442":
                  боря.дрова().бросил = "\u0445\u0432\u0430\u0442\u0438\u0442";
                  break;
               case "\u0434\u0440\u043e\u0432\u0430_\u043d\u0435_\u043d\u0430\u0434\u043e":
                  боря.дрова().бросил = "\u043d\u0435 \u043d\u0430\u0434\u043e";
                  боря.помощьНеНадо(Chops.серия(игрок.method_5667()));
                  break;
               case "\u0441\u043d\u0430\u0440\u044f\u0436\u0435\u043d\u0438\u0435_\u043f\u043e\u043a\u0430":
                  боря.снаряжение().покаТак(боря, игрок);
                  break;
               case "\u0435\u0434\u0430_\u043d\u0435\u0442":
                  боря.голод().ответНет(игрок);
                  break;
               case "\u0432\u0435\u0440\u0441\u0442\u0430\u043a_\u043f\u043e\u043a\u0430\u0436\u0443":
                  боря.запасДерева().ответил("\u043f\u043e\u043a\u0430\u0436\u0443");
                  break;
               case "\u0432\u0435\u0440\u0441\u0442\u0430\u043a_\u0433\u0434\u0435_\u0445\u043e\u0447\u0435\u0448\u044c":
                  боря.запасДерева().ответил("\u0433\u0434\u0435 \u0445\u043e\u0447\u0435\u0448\u044c");
                  break;
               case "\u044d\u0442\u043e_\u0442\u0435\u0431\u0435":
                  боря.броски().этоТебе(игрок, боря);
                  break;
               case "\u0434\u0440\u043e\u0432\u0430_\u0440\u0443\u043a\u0430\u043c\u0438":
                  боря.дрова().ответ = "\u0440\u0443\u043a\u0430\u043c\u0438";
                  break;
               case "\u0434\u0440\u043e\u0432\u0430_\u043c\u043e\u0436\u043d\u043e":
                  боря.дрова().ответ = "\u043c\u043e\u0436\u043d\u043e";
                  break;
               case "\u0434\u0440\u043e\u0432\u0430_\u043d\u0435\u043b\u044c\u0437\u044f":
                  боря.дрова().ответ = "\u043d\u0435\u043b\u044c\u0437\u044f";
                  break;
               case "\u0434\u0440\u043e\u0432\u0430_\u043e\u0442\u0434\u0430\u0439":
                  боря.дрова().ответ = "\u043e\u0442\u0434\u0430\u0439";
                  break;
               case "\u0434\u0440\u043e\u0432\u0430_\u043f\u0443\u0441\u0442\u044c":
                  боря.дрова().ответ = "\u043f\u0443\u0441\u0442\u044c";
                  break;
               default:
                  if (ответ.id().startsWith("\u0434\u0435\u0440\u0435\u0432\u043e:")) {
                     return дроваНачать(игрок, боря, Integer.parseInt(ответ.id().substring("\u0434\u0435\u0440\u0435\u0432\u043e".length() + 1)));
                  }

                  return false;
            }

            McFriend.LOGGER.info("\u0411\u043e\u0440\u044f: \u043a\u043e\u043b\u0435\u0441\u043e \u2014 \u00ab{}\u00bb", ответ.текст());
            return true;
         } else {
            McFriend.LOGGER
               .info(
                  "\u0411\u043e\u0440\u044f: \u043a\u043e\u043b\u0435\u0441\u043e \u2014 \u00ab{}\u00bb \u0443\u0436\u0435 \u043d\u0435\u043b\u044c\u0437\u044f",
                  выбор.id()
               );
            return false;
         }
      }
   }
}
