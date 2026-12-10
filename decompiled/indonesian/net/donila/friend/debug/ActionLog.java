package net.donila.friend.debug;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.face.Eyes;
import net.donila.friend.face.Trick;
import net.donila.friend.move.Move;
import net.donila.friend.move.Route;
import net.donila.friend.perception.Weather;
import net.donila.friend.talk.Lines;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1282;
import net.minecraft.class_1297;
import net.minecraft.class_1548;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_3532;

public final class ActionLog {
   private static final int ХРАНИТЬ = 10;
   private static final int ПУЛЬС = 100;
   private static final float ДРОЖЬ = 0.3F;
   private static final double ШАГ = 0.02;
   private static final int НА_ХОДУ = 10;
   private static final boolean ПОДРОБНО = true;
   private static final DateTimeFormatter ЧАСЫ = DateTimeFormatter.ofPattern("HH:mm:ss");
   private static final DateTimeFormatter ИМЯ = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
   private static final boolean ВЫКЛЮЧЕН = System.getProperty("fabric-api.gametest") != null && System.getProperty("mcfriend.actionlog") == null;
   private static BufferedWriter писатель;
   private static boolean сломался;
   private static final Map<Integer, ActionLog.Было> БЫЛО = new HashMap<>();
   private static final int ДОЛГО_ИЩЕТ = 10;
   private static BufferedWriter писательКлиента;
   private static boolean сломалсяКлиент;
   private static int строкКлиента;
   private static final Map<Integer, float[]> БЫЛО_КЛИЕНТ = new HashMap<>();
   private static final Map<Integer, class_243> ГДЕ_КЛИЕНТ = new HashMap<>();
   private static final DateTimeFormatter ЧАСЫ_МС = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

   private ActionLog() {
   }

   public static boolean пишет() {
      return !ВЫКЛЮЧЕН && !сломался;
   }

   private static String откуда(String где) {
      return где != null && !где.isEmpty() ? "   \u2190 " + где : "";
   }

   public static void тик(BoryaEntity who) {
      if (!ВЫКЛЮЧЕН && !сломался && !who.method_37908().field_9236 && !who.method_5752().contains("mcfriend_povtor")) {
         ActionLog.Было было = БЫЛО.computeIfAbsent(who.method_5628(), id -> new ActionLog.Было());
         long сейчас = who.method_37908().method_8510();
         if (было.тик0 < 0L) {
            было.тик0 = сейчас;
            было.где = who.method_19538();
            было.поворот = who.method_5791();
            было.тело = who.field_6283;
            было.наклон = who.method_36455();
            было.пульс = сейчас;
            писать(who, было, сейчас, "\u041d\u0410\u0427\u0410\u041b\u041e", "\u0411\u043e\u0440\u044f \u0432 " + где(who));
         }

         String дело = who.tasks().now();
         if (!дело.equals(было.дело)) {
            было.дело = дело;
            писать(who, было, сейчас, "\u0414\u0415\u041b\u041e", дело + откуда(who.tasks().откуда()));
         }

         Object цель = who.eyes().кто() != null ? who.eyes().кто() : who.eyes().точка();
         boolean глазами = who.eyes().глазами();
         if (цель != было.цель || глазами != было.глазами) {
            было.цель = цель;
            было.глазами = глазами;
            писать(who, было, сейчас, "\u0412\u0417\u0413\u041b\u042f\u0414", взгляд(who, цель, глазами) + откуда(who.eyes().откудаВзгляда()));
         }

         class_1297 стережёт = who.eyes().стережёт();
         String почему = стережёт != null ? "" : who.враги().почемуНеСтережёт(who);
         if (стережёт != было.стережёт || !почему.equals(было.почему)) {
            было.стережёт = стережёт;
            было.почему = почему;
            писать(
               who,
               было,
               сейчас,
               "\u0421\u041b\u0415\u0414\u0418\u0422",
               стережёт != null ? следит(who, стережёт) : "\u043d\u0438\u043a\u043e\u0433\u043e" + (почему.isEmpty() ? "" : " \u2014 " + почему)
            );
         }

         boolean голова = who.eyes().ведётГолову();
         if (голова != было.голова) {
            было.голова = голова;
            писать(
               who, было, сейчас, "\u0413\u041e\u041b\u041e\u0412\u0410", голова ? "\u043f\u043e\u0448\u043b\u0430" : "\u0432\u0441\u0442\u0430\u043b\u0430"
            );
         }

         int лицо = Math.abs(who.eyes().face().trick());
         if (лицо != было.лицо) {
            было.лицо = лицо;
            писать(who, было, сейчас, "\u041b\u0418\u0426\u041e", имяЛица(лицо) + (лицо == 0 ? "" : откуда(who.eyes().откудаЛица())));
         }

         Lines.Фраза фраза = who.bubble().фразаСейчас();
         if (фраза != null && фраза != было.фраза) {
            писать(who, было, сейчас, "\u0413\u041e\u0412\u041e\u0420\u0418\u0422", "\u00ab" + фраза.текст() + "\u00bb" + откуда(who.bubble().откуда()));
         }

         было.фраза = фраза;
         было.говорит = who.bubble().говорит();
         class_243 где = who.method_19538();
         boolean идёт = где.method_1025(было.где) > 4.0E-4;
         было.где = где;
         if (идёт != было.идёт) {
            было.идёт = идёт;
            писать(who, было, сейчас, идёт ? "\u0418\u0414\u0401\u0422" : "\u0421\u0422\u041e\u0418\u0422", "");
         }

         boolean щит = who.щитПоднят();
         boolean держит = who.method_6039();
         if (щит != было.щит) {
            было.щит = щит;
            if (щит) {
               было.щитС = сейчас;
               писать(who, было, сейчас, "\u0429\u0418\u0422", "\u043f\u043e\u0434\u043d\u044f\u043b" + откуда(who.щитГде()));
            } else {
               было.щитОпущенВ = сейчас;
               писать(
                  who,
                  было,
                  сейчас,
                  "\u0429\u0418\u0422",
                  "\u043e\u043f\u0443\u0441\u0442\u0438\u043b, \u0431\u044b\u043b \u043f\u043e\u0434\u043d\u044f\u0442 "
                     + (сейчас - было.щитС)
                     + " \u0442\u0438\u043a\u043e\u0432"
                     + откуда(who.щитГде())
               );
            }
         }

         if (держит != было.держит) {
            было.держит = держит;
            if (держит) {
               писать(
                  who,
                  было,
                  сейчас,
                  "\u0429\u0418\u0422",
                  "\u0434\u0435\u0440\u0436\u0438\u0442: \u043f\u043e\u0434\u043d\u044f\u0442 " + (сейчас - было.щитС) + " \u0442\u0438\u043a\u043e\u0432"
               );
            }
         }

         boolean ищет = who.ищетДорогу();
         if (ищет && !было.ищет) {
            было.ищет = true;
            было.ищетС = сейчас;
            было.долго = false;
         } else if (ищет && !было.долго && сейчас - было.ищетС >= 10L) {
            было.долго = true;
            писать(
               who,
               было,
               сейчас,
               "\u0414\u041e\u0420\u041e\u0413\u0410",
               "\u0438\u0449\u0435\u0442 \u0443\u0436\u0435 "
                  + (сейчас - было.ищетС)
                  + " \u0442\u0438\u043a\u043e\u0432, \u0441\u0442\u043e\u0438\u0442"
                  + до(who.цельХода())
            );
         } else if (!ищет && было.ищет) {
            было.ищет = false;
            if (было.долго && !who.getRoute().isEmpty()) {
               писать(
                  who,
                  было,
                  сейчас,
                  "\u0414\u041e\u0420\u041e\u0413\u0410",
                  "\u043d\u0430\u0448\u0451\u043b \u0437\u0430 " + (сейчас - было.ищетС) + " \u0442\u0438\u043a\u043e\u0432" + до(who.цельХода())
               );
            }
         }

         Weather.Сводка погода = who.погода().сейчас();
         if (было.погода == null || !погода.тоЖе(было.погода)) {
            было.погода = погода;
            писать(who, было, сейчас, "\u041f\u041e\u0413\u041e\u0414\u0410", погода.словами());
         }

         float поворот = who.method_5791();
         float тело = who.field_6283;
         float наклон = who.method_36455();
         float дПоворот = class_3532.method_15393(поворот - было.поворот);
         float дТело = class_3532.method_15393(тело - было.тело);
         float дНаклон = наклон - было.наклон;
         boolean двигались = Math.abs(дПоворот) > 0.3F || Math.abs(дТело) > 0.3F || Math.abs(дНаклон) > 0.3F;
         if (двигались || идёт) {
            писать(who, было, сейчас, "\u0422\u0418\u041a", тик(who, поворот, дПоворот, тело, дТело, наклон, дНаклон, где, было.гдеТик));
         } else if (двигались && (!идёт || (сейчас - было.тик0) % 10L == 0L)) {
            писать(
               who,
               было,
               сейчас,
               "\u041f\u041e\u0412\u041e\u0420\u041e\u0422",
               String.format(
                  Locale.ROOT,
                  "\u0433\u043e\u043b\u043e\u0432\u0430 %.1f (%+.1f) \u0442\u0435\u043b\u043e %.1f (%+.1f) \u043d\u0430\u043a\u043b\u043e\u043d %.1f (%+.1f)",
                  поворот,
                  дПоворот,
                  тело,
                  дТело,
                  наклон,
                  дНаклон
               )
            );
         }

         было.гдеТик = где;
         было.поворот = поворот;
         было.тело = тело;
         было.наклон = наклон;
         if (сейчас - было.пульс >= 100L) {
            было.пульс = сейчас;
            писать(
               who,
               было,
               сейчас,
               "\u041f\u0423\u041b\u042c\u0421",
               String.format(
                  Locale.ROOT,
                  "\u0433\u043e\u043b\u043e\u0432\u0430 %.1f \u0442\u0435\u043b\u043e %.1f \u043d\u0430\u043a\u043b\u043e\u043d %.1f \u00b7 %s",
                  поворот,
                  тело,
                  наклон,
                  где(who)
               )
            );
         }

         if ((сейчас - было.тик0) % 20L == 0L) {
            сбросить();
         }
      }
   }

   private static String тик(BoryaEntity who, float голова, float дГолова, float тело, float дТело, float наклон, float дНаклон, class_243 где, class_243 был) {
      StringBuilder с = new StringBuilder(
         String.format(
            Locale.ROOT,
            "\u0433\u043e\u043b\u043e\u0432\u0430 %.1f (%+.1f) \u043d\u0430\u043a\u043b\u043e\u043d %.1f (%+.1f) \u0442\u0435\u043b\u043e %.1f (%+.1f) \u0445\u043e\u0434 %.1f",
            class_3532.method_15393(голова),
            дГолова,
            наклон,
            дНаклон,
            class_3532.method_15393(тело),
            дТело,
            class_3532.method_15393(who.method_36454())
         )
      );
      if (был != null) {
         double dx = где.field_1352 - был.field_1352;
         double dz = где.field_1350 - был.field_1350;
         double d = Math.sqrt(dx * dx + dz * dz);
         с.append(
            d > 0.005
               ? String.format(
                  Locale.ROOT,
                  " | \u0441\u0434\u0432\u0438\u0433 %.0f\u00b0 %.3f \u0431\u043b, \u0432\u0432\u0435\u0440\u0445 %+.2f",
                  class_3532.method_15393((float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0)),
                  d,
                  где.field_1351 - был.field_1351
               )
               : " | \u043d\u0430 \u043c\u0435\u0441\u0442\u0435"
         );
      }

      с.append(who.method_24828() ? ", \u0437\u0435\u043c\u043b\u044f" : ", \u0432\u043e\u0437\u0434\u0443\u0445");
      class_243 цель = who.eyes().итогЦель();
      if (цель != null) {
         class_243 глаза = who.method_33571();
         double dx = цель.field_1352 - глаза.field_1352;
         double dy = цель.field_1351 - глаза.field_1351;
         double dz = цель.field_1350 - глаза.field_1350;
         double гор = Math.sqrt(dx * dx + dz * dz);
         float вбок = class_3532.method_15393((float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0) - голова);
         float вниз = (float)(-Math.toDegrees(Math.atan2(dy, гор))) - наклон;
         String мимо = who.eyes().итогМимо();
         с.append(
            String.format(
               Locale.ROOT,
               " | \u0433\u043b\u0430\u0437\u0430: %s%s, %.1f \u0431\u043b, \u043e\u0442 \u0433\u043e\u043b\u043e\u0432\u044b \u0432\u0431\u043e\u043a %+.0f\u00b0, %s %.0f\u00b0",
               who.eyes().итогЧей(),
               мимо.isEmpty() ? "" : " (" + мимо + ")",
               Math.sqrt(dx * dx + dy * dy + dz * dz),
               вбок,
               вниз >= 0.0F ? "\u0432\u043d\u0438\u0437" : "\u0432\u0432\u0435\u0440\u0445",
               Math.abs(вниз)
            )
         );
      } else {
         с.append(" | \u0433\u043b\u0430\u0437\u0430: \u043d\u0438\u043a\u0443\u0434\u0430");
      }

      Route маршрут = who.getRoute();
      if (!маршрут.isEmpty()) {
         int ход = who.ходМаршрута();
         с.append(String.format(Locale.ROOT, " | \u043c\u0430\u0440\u0448\u0440\u0443\u0442 %d/%d", ход, маршрут.size()));
         if (ход >= 0 && ход < маршрут.size()) {
            Move м = маршрут.move(ход);
            с.append(' ').append(м.kind()).append(" \u2192 ").append(м.to().method_23854());
         }
      }

      if (who.вПрыжке()) {
         с.append(" | \u043f\u0440\u044b\u0436\u043e\u043a, \u0432 \u0432\u043e\u0437\u0434\u0443\u0445\u0435 ").append(who.тиковВВоздухе()).append(" \u0442");
      }

      if (who.бегом()) {
         с.append(" | \u0431\u0435\u0433\u043e\u043c");
      }

      return с.toString();
   }

   public static void поНему(BoryaEntity who, class_1282 откуда, float было, boolean щит, int щитТиков, boolean держит, boolean вЩит, double толчок) {
      ActionLog.Было б = !ВЫКЛЮЧЕН && !сломался ? БЫЛО.get(who.method_5628()) : null;
      if (б != null) {
         long сейчас = who.method_37908().method_8510();
         class_1297 кто = откуда.method_5529();
         class_1297 чем = откуда.method_5526();
         String имя = чем != null && чем != кто
            ? чем.method_5477().getString() + (кто != null ? " \u043e\u0442 " + кто.method_5477().getString() : "")
            : кто.method_5477().getString();
         String удар = вЩит
            ? "\u0432 \u0449\u0438\u0442, \u0443\u0440\u043e\u043d\u0430 \u043d\u0435\u0442"
            : String.format(
               Locale.ROOT,
               "\u0443\u0440\u043e\u043d %.1f, \u0437\u0434\u043e\u0440\u043e\u0432\u044c\u0435 %.1f \u2192 %.1f",
               было - who.method_6032(),
               было,
               who.method_6032()
            );
         String щитом;
         if (щит) {
            щитом = "\u0449\u0438\u0442 \u043f\u043e\u0434\u043d\u044f\u0442 "
               + щитТиков
               + " \u0442\u0438\u043a\u043e\u0432, "
               + (держит ? "\u0434\u0435\u0440\u0436\u0438\u0442" : "\u0435\u0449\u0451 \u043d\u0435 \u0434\u0435\u0440\u0436\u0438\u0442");
         } else if (б.щитОпущенВ >= 0L && сейчас - б.щитОпущенВ <= 40L) {
            щитом = "\u0449\u0438\u0442 \u043e\u043f\u0443\u0449\u0435\u043d "
               + (сейчас - б.щитОпущенВ)
               + " \u0442\u0438\u043a\u043e\u0432 \u043d\u0430\u0437\u0430\u0434"
               + откуда(who.щитГде());
         } else {
            щитом = who.method_6079().method_31574(class_1802.field_8255)
               ? "\u0449\u0438\u0442 \u0432 \u0440\u0443\u043a\u0435, \u043e\u043f\u0443\u0449\u0435\u043d"
               : "\u0449\u0438\u0442\u0430 \u0432 \u0440\u0443\u043a\u0435 \u043d\u0435\u0442";
         }

         class_243 точка = откуда.method_5510();
         String сторона = "";
         if (точка != null) {
            float туда = (float)Math.toDegrees(Math.atan2(точка.field_1350 - who.method_23321(), точка.field_1352 - who.method_23317())) - 90.0F;
            float вбок = class_3532.method_15393(туда - who.method_5791());
            сторона = String.format(
               Locale.ROOT,
               " \u00b7 %s, \u0432\u0431\u043e\u043a %+.0f\u00b0 \u043e\u0442 \u0433\u043e\u043b\u043e\u0432\u044b%s",
               Math.abs(вбок) < 90.0F
                  ? "\u0441\u043f\u0435\u0440\u0435\u0434\u0438"
                  : (Math.abs(вбок) < 135.0F ? "\u0441\u0431\u043e\u043a\u0443" : "\u0441\u0437\u0430\u0434\u0438"),
               вбок,
               кто != null ? String.format(Locale.ROOT, ", %s \u0432 %.1f \u0431\u043b", кто.method_5477().getString(), кто.method_5739(who)) : ""
            );
         }

         писать(
            who,
            б,
            сейчас,
            "\u041f\u041e \u041d\u0415\u041c\u0423",
            имя + " \u00b7 " + удар + String.format(Locale.ROOT, ", \u0442\u043e\u043b\u0447\u043e\u043a %.2f", толчок) + " \u00b7 " + щитом + сторона
         );
      }
   }

   public static void дорогиНет(BoryaEntity who, class_2338 куда) {
      ActionLog.Было б = !ВЫКЛЮЧЕН && !сломался ? БЫЛО.get(who.method_5628()) : null;
      if (б != null) {
         long сейчас = who.method_37908().method_8510();
         писать(
            who,
            б,
            сейчас,
            "\u0414\u041e\u0420\u041e\u0413\u0410",
            "\u043d\u0435\u0442" + до(куда) + (б.ищет ? ", \u0438\u0441\u043a\u0430\u043b " + (сейчас - б.ищетС) + " \u0442\u0438\u043a\u043e\u0432" : "")
         );
      }
   }

   public static void отскок(BoryaEntity who, class_1297 от, class_2338 куда) {
      ActionLog.Было б = !ВЫКЛЮЧЕН && !сломался ? БЫЛО.get(who.method_5628()) : null;
      if (б != null) {
         String раздут = от instanceof class_1548 крипер
            ? String.format(
               Locale.ROOT,
               ", \u0440\u0430\u0437\u0434\u0443\u0442 %.2f%s",
               крипер.method_7003(1.0F),
               крипер.method_7007() <= 0 && !крипер.method_7000() ? "" : ", \u0448\u0438\u043f\u0438\u0442"
            )
            : "";
         писать(
            who,
            б,
            who.method_37908().method_8510(),
            "\u041e\u0422\u0421\u041a\u041e\u041a",
            String.format(
               Locale.ROOT,
               "\u043e\u0442 %s \u0432 %.1f \u0431\u043b%s: \u0431\u0435\u0433\u043e\u043c%s",
               от.method_5477().getString(),
               от.method_5739(who),
               раздут,
               до(куда)
            )
         );
      }
   }

   public static void вбок(BoryaEntity who, class_1297 стрелок, int натягивал, String куда) {
      ActionLog.Было б = !ВЫКЛЮЧЕН && !сломался ? БЫЛО.get(who.method_5628()) : null;
      if (б != null) {
         писать(
            who,
            б,
            who.method_37908().method_8510(),
            "\u0412\u0411\u041e\u041a",
            String.format(
               Locale.ROOT,
               "\u043e\u0442 %s \u0432 %.1f \u0431\u043b, \u043d\u0430\u0442\u044f\u0433\u0438\u0432\u0430\u0435\u0442 %d \u0442\u0438\u043a\u043e\u0432: %s",
               стрелок.method_5477().getString(),
               стрелок.method_5739(who),
               натягивал,
               куда
            )
         );
      }
   }

   private static String до(class_2338 куда) {
      return куда == null ? "" : " \u0434\u043e " + куда.method_10263() + " " + куда.method_10264() + " " + куда.method_10260();
   }

   public static void бьёт(BoryaEntity who, class_1297 кого, boolean попал, float было, float стало, boolean вПрыжке) {
      ActionLog.Было б = !ВЫКЛЮЧЕН && !сломался ? БЫЛО.get(who.method_5628()) : null;
      if (б != null) {
         String чем = who.method_6047().method_7960() ? "\u043a\u0443\u043b\u0430\u043a\u043e\u043c" : who.method_6047().method_7964().getString();
         писать(
            who,
            б,
            who.method_37908().method_8510(),
            "\u0411\u042c\u0401\u0422",
            кого.method_5477().getString()
               + " \u00b7 "
               + чем
               + (вПрыжке ? " \u00b7 \u0432 \u043f\u0440\u044b\u0436\u043a\u0435" : "")
               + " \u00b7 "
               + (
                  попал
                     ? String.format(Locale.ROOT, "\u0437\u0434\u043e\u0440\u043e\u0432\u044c\u0435 %.1f \u2192 %.1f", было, стало)
                     : "\u043d\u0435 \u043f\u0440\u043e\u0448\u0451\u043b"
               )
         );
      }
   }

   private static String взгляд(BoryaEntity who, Object цель, boolean глазами) {
      if (цель == null) {
         return "\u043d\u0438\u043a\u0443\u0434\u0430 \u2014 \u043f\u0440\u044f\u043c\u043e \u043f\u0435\u0440\u0435\u0434 \u0441\u043e\u0431\u043e\u0439";
      } else {
         class_243 точка = цель instanceof class_1297 кто ? кто.method_33571() : (class_243)цель;
         class_243 глаза = who.method_33571();
         double dx = точка.field_1352 - глаза.field_1352;
         double dy = точка.field_1351 - глаза.field_1351;
         double dz = точка.field_1350 - глаза.field_1350;
         double вбокДаль = Math.sqrt(dx * dx + dz * dz);
         float туда = (float)Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
         float вбок = class_3532.method_15393(туда - who.method_5791());
         float вверх = (float)Math.toDegrees(Math.atan2(dy, вбокДаль)) + who.method_36455();
         String что = цель instanceof class_1297 ктоx
            ? "\u043d\u0430 " + ктоx.method_5477().getString()
            : String.format(Locale.ROOT, "\u0432 \u0442\u043e\u0447\u043a\u0443 %.1f %.1f %.1f", точка.field_1352, точка.field_1351, точка.field_1350);
         return String.format(
            Locale.ROOT,
            "%s \u2014 \u0432\u0431\u043e\u043a %+.0f\u00b0, %s %.0f\u00b0, %.1f \u0431\u043b \u00b7 %s",
            что,
            вбок,
            вверх >= 0.0F ? "\u0432\u0432\u0435\u0440\u0445" : "\u0432\u043d\u0438\u0437",
            Math.abs(вверх),
            Math.sqrt(вбокДаль * вбокДаль + dy * dy),
            глазами ? "\u043e\u0434\u043d\u0438\u043c\u0438 \u0433\u043b\u0430\u0437\u0430\u043c\u0438" : "\u0441 \u0433\u043e\u043b\u043e\u0432\u043e\u0439"
         );
      }
   }

   private static String следит(BoryaEntity who, class_1297 кого) {
      String взгляд = взгляд(who, кого, false);
      return взгляд.substring(0, взгляд.lastIndexOf(" \u00b7 "));
   }

   private static String имяЛица(int лицо) {
      return Trick.имя(лицо);
   }

   private static String где(BoryaEntity who) {
      return String.format(Locale.ROOT, "%.1f %.1f %.1f", who.method_23317(), who.method_23318(), who.method_23321());
   }

   public static void тикКлиента(BoryaEntity who) {
      if (!ВЫКЛЮЧЕН && !сломалсяКлиент && who.method_37908().field_9236) {
         float голова = who.method_5791();
         float тело = who.field_6283;
         float наклон = who.method_36455();
         float[] было = БЫЛО_КЛИЕНТ.put(who.method_5628(), new float[]{голова, тело, наклон});
         class_243 где = who.method_19538();
         class_243 был = ГДЕ_КЛИЕНТ.put(who.method_5628(), где);
         if (было != null && был != null) {
            float дГ = class_3532.method_15393(голова - было[0]);
            float дТ = class_3532.method_15393(тело - было[1]);
            float дН = наклон - было[2];
            double dx = где.field_1352 - был.field_1352;
            double dz = где.field_1350 - был.field_1350;
            double d = Math.sqrt(dx * dx + dz * dz);
            if (!(Math.abs(дГ) <= 0.3F) || !(Math.abs(дТ) <= 0.3F) || !(Math.abs(дН) <= 0.3F) || !(d <= 0.02)) {
               BufferedWriter куда = писательКлиента();
               if (куда != null) {
                  Eyes глаза = who.eyes();

                  try {
                     куда.write(
                        String.format(
                           Locale.ROOT,
                           "%s \u0442=%-7d \u041a\u041b\u0418\u0415\u041d\u0422 \u0433\u043e\u043b\u043e\u0432\u0430 %.1f (%+.1f) \u043d\u0430\u043a\u043b\u043e\u043d %.1f (%+.1f) \u0442\u0435\u043b\u043e %.1f (%+.1f) | %s | \u0437\u0440\u0430\u0447\u043a\u0438 \u041b %+.2f %+.2f \u041f %+.2f %+.2f%n",
                           LocalTime.now().format(ЧАСЫ_МС),
                           who.field_6012,
                           class_3532.method_15393(голова),
                           дГ,
                           наклон,
                           дН,
                           class_3532.method_15393(тело),
                           дТ,
                           d > 0.005
                              ? String.format(
                                 Locale.ROOT,
                                 "\u0441\u0434\u0432\u0438\u0433 %.0f\u00b0 %.3f \u0431\u043b",
                                 class_3532.method_15393((float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0)),
                                 d
                              )
                              : "\u043d\u0430 \u043c\u0435\u0441\u0442\u0435",
                           глаза.зрачокХ(true),
                           глаза.зрачокУ(true),
                           глаза.зрачокХ(false),
                           глаза.зрачокУ(false)
                        )
                     );
                     if (++строкКлиента % 20 == 0) {
                        куда.flush();
                     }
                  } catch (IOException var19) {
                     сломалсяКлиент = true;
                     McFriend.LOGGER
                        .warn(
                           "\u041b\u043e\u0433\u0438 \u0434\u0435\u0439\u0441\u0442\u0432\u0438\u0439 \u0411\u043e\u0440\u0438 (\u043a\u043b\u0438\u0435\u043d\u0442) \u0432\u044b\u043a\u043b\u044e\u0447\u0435\u043d\u044b: {}",
                           var19.toString()
                        );
                  }
               }
            }
         }
      }
   }

   private static BufferedWriter писательКлиента() {
      if (писательКлиента == null && !сломалсяКлиент) {
         try {
            Path папка = FabricLoader.getInstance()
               .getGameDir()
               .resolve("mcfriend")
               .resolve("\u0434\u0435\u0439\u0441\u0442\u0432\u0438\u044f")
               .resolve("\u043a\u043b\u0438\u0435\u043d\u0442");
            Files.createDirectories(папка);

            try (Stream<Path> файлы = Files.list(папка)) {
               List<Path> старые = файлы.filter(ф -> ф.getFileName().toString().endsWith(".txt")).sorted().toList();

               for (int i = 0; i + 10 - 1 < старые.size(); i++) {
                  Files.deleteIfExists(старые.get(i));
               }
            }

            Path файл = папка.resolve(LocalDateTime.now().format(ИМЯ) + ".txt");
            писательКлиента = Files.newBufferedWriter(файл, StandardCharsets.UTF_8);
            McFriend.LOGGER
               .info(
                  "\u041b\u043e\u0433\u0438 \u0434\u0435\u0439\u0441\u0442\u0432\u0438\u0439 \u0411\u043e\u0440\u0438, \u043a\u043b\u0438\u0435\u043d\u0442: {}",
                  файл
               );
         } catch (IOException var6) {
            сломалсяКлиент = true;
            McFriend.LOGGER
               .warn(
                  "\u041b\u043e\u0433\u0438 \u0434\u0435\u0439\u0441\u0442\u0432\u0438\u0439 \u0411\u043e\u0440\u0438 (\u043a\u043b\u0438\u0435\u043d\u0442) \u0432\u044b\u043a\u043b\u044e\u0447\u0435\u043d\u044b: {}",
                  var6.toString()
               );
         }

         return писательКлиента;
      } else {
         return писательКлиента;
      }
   }

   private static void писать(BoryaEntity who, ActionLog.Было было, long сейчас, String что, String подробно) {
      BufferedWriter куда = писатель();
      if (куда != null) {
         try {
            куда.write(
               String.format(
                  Locale.ROOT,
                  "%s \u0442=%-7d %s%-8s %s%n",
                  LocalTime.now().format(ЧАСЫ),
                  сейчас - было.тик0,
                  БЫЛО.size() > 1 ? "#" + who.method_5628() + " " : "",
                  что,
                  подробно
               )
            );
         } catch (IOException var8) {
            сломаться(var8);
         }
      }
   }

   private static void сбросить() {
      if (писатель != null) {
         try {
            писатель.flush();
         } catch (IOException var1) {
            сломаться(var1);
         }
      }
   }

   private static BufferedWriter писатель() {
      if (писатель == null && !сломался) {
         try {
            Path папка = FabricLoader.getInstance().getGameDir().resolve("mcfriend").resolve("\u0434\u0435\u0439\u0441\u0442\u0432\u0438\u044f");
            Files.createDirectories(папка);

            try (Stream<Path> файлы = Files.list(папка)) {
               List<Path> старые = файлы.filter(ф -> ф.getFileName().toString().endsWith(".txt")).sorted().toList();

               for (int i = 0; i + 10 - 1 < старые.size(); i++) {
                  Files.deleteIfExists(старые.get(i));
               }
            }

            Path файл = папка.resolve(LocalDateTime.now().format(ИМЯ) + ".txt");
            писатель = Files.newBufferedWriter(файл, StandardCharsets.UTF_8);
            McFriend.LOGGER.info("\u041b\u043e\u0433\u0438 \u0434\u0435\u0439\u0441\u0442\u0432\u0438\u0439 \u0411\u043e\u0440\u0438: {}", файл);
         } catch (IOException var6) {
            сломаться(var6);
         }

         return писатель;
      } else {
         return писатель;
      }
   }

   private static void сломаться(IOException беда) {
      сломался = true;
      McFriend.LOGGER
         .warn(
            "\u041b\u043e\u0433\u0438 \u0434\u0435\u0439\u0441\u0442\u0432\u0438\u0439 \u0411\u043e\u0440\u0438 \u0432\u044b\u043a\u043b\u044e\u0447\u0435\u043d\u044b: {}",
            беда.toString()
         );
   }

   private static final class Было {
      long тик0 = -1L;
      String дело = "";
      Object цель;
      boolean глазами;
      class_1297 стережёт;
      String почему = "";
      boolean голова;
      int лицо;
      boolean говорит;
      Lines.Фраза фраза;
      boolean идёт;
      float поворот;
      float тело;
      float наклон;
      class_243 где;
      long пульс;
      Weather.Сводка погода;
      boolean щит;
      boolean держит;
      long щитС = -1L;
      long щитОпущенВ = -1L;
      boolean ищет;
      long ищетС;
      boolean долго;
      class_243 гдеТик;

      private Было() {
      }
   }
}
