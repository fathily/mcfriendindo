package net.donila.friend.skills;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopped;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents.Load;
import net.minecraft.class_18;
import net.minecraft.class_1937;
import net.minecraft.class_2487;
import net.minecraft.class_2497;
import net.minecraft.class_2499;
import net.minecraft.class_2519;
import net.minecraft.class_3218;
import net.minecraft.class_18.class_8645;
import net.minecraft.class_7225.class_7874;

public final class WorldSkills extends class_18 {
   private static final String ИМЯ = "mcfriend_skills";
   private static final boolean СТЕНД = System.getProperty("fabric-api.gametest") != null;
   private static final List<String> ИНСТРУМЕНТЫ_НА_СТЕНДЕ = List.of("borya.\u04381", "borya.\u04382", "borya.\u04383", "borya.\u04384", "borya.\u04385");
   private static final class_8645<WorldSkills> FACTORY = new class_8645(WorldSkills::новая, WorldSkills::load, null);
   private static volatile WorldSkills сейчас = new WorldSkills();
   volatile List<String> открытые = List.of();
   volatile int очкиБоя;
   volatile int уровеньБоя;
   volatile int опытБоя;
   volatile List<Integer> стенкиПоказаны;
   volatile List<String> узлыПоказаны;
   volatile Integer ступеньБояПоказана;
   volatile boolean замокБояСломан;
   volatile long прожито = -1L;
   volatile long часыБыли = -1L;
   volatile int очкиБориВзято;
   volatile int очкиБориПоказано;
   volatile Integer ступеньБориПоказана;
   volatile int очкиШахты;
   volatile int уровеньШахты;
   volatile int опытШахты;
   volatile List<Integer> стенкиШахтыПоказаны;
   volatile List<String> узлыШахтыПоказаны;
   volatile Integer ступеньШахтыПоказана;
   volatile boolean киркаШахтыПоказана;
   volatile long вместеВШахте;
   volatile List<String> рудыУчёбы = List.of();
   volatile boolean первыйУголь;
   volatile boolean первоеЖелезо;
   volatile boolean первыйЛазурит;
   volatile List<String> первыеРуды = List.of();
   volatile boolean первоеКопаниеЖдёт;
   volatile long окноШахтыОткрылосьМс;
   volatile boolean вернулсяВИгру;
   volatile long первоеКопаниеЖдётСМс;

   private WorldSkills() {
   }

   private static WorldSkills новая() {
      WorldSkills п = new WorldSkills();
      if (СТЕНД) {
         п.открытые = ИНСТРУМЕНТЫ_НА_СТЕНДЕ;
      }

      return п;
   }

   public static WorldSkills get() {
      return сейчас;
   }

   public static void register() {
      ServerWorldEvents.LOAD.register((Load)(сервер, мир) -> {
         if (мир.method_27983() == class_1937.field_25179) {
            открыт(мир);
         }
      });
      ServerLifecycleEvents.SERVER_STOPPED.register((ServerStopped)сервер -> сейчас = new WorldSkills());
      ServerTickEvents.END_SERVER_TICK.register((EndTick)сервер -> BoryaProgress.тик(сервер.method_30002()));
   }

   private static void открыт(class_3218 мир) {
      сейчас = (WorldSkills)мир.method_17983().method_17924(FACTORY, "mcfriend_skills");
   }

   void изменено() {
      this.method_80();
   }

   private static WorldSkills load(class_2487 тег, class_7874 реестры) {
      WorldSkills п = new WorldSkills();
      п.открытые = строки(тег, "\u043e\u0442\u043a\u0440\u044b\u0442\u044b\u0435");
      п.очкиБоя = тег.method_10550("\u043e\u0447\u043a\u0438\u0411\u043e\u044f");
      п.уровеньБоя = тег.method_10550("\u0443\u0440\u043e\u0432\u0435\u043d\u044c\u0411\u043e\u044f");
      п.опытБоя = тег.method_10550("\u043e\u043f\u044b\u0442\u0411\u043e\u044f");
      п.стенкиПоказаны = тег.method_10545("\u0441\u0442\u0435\u043d\u043a\u0438\u041f\u043e\u043a\u0430\u0437\u0430\u043d\u044b")
         ? числа(тег, "\u0441\u0442\u0435\u043d\u043a\u0438\u041f\u043e\u043a\u0430\u0437\u0430\u043d\u044b")
         : null;
      п.узлыПоказаны = тег.method_10545("\u0443\u0437\u043b\u044b\u041f\u043e\u043a\u0430\u0437\u0430\u043d\u044b")
         ? строки(тег, "\u0443\u0437\u043b\u044b\u041f\u043e\u043a\u0430\u0437\u0430\u043d\u044b")
         : null;
      п.ступеньБояПоказана = тег.method_10545("\u0441\u0442\u0443\u043f\u0435\u043d\u044c\u0411\u043e\u044f\u041f\u043e\u043a\u0430\u0437\u0430\u043d\u0430")
         ? тег.method_10550("\u0441\u0442\u0443\u043f\u0435\u043d\u044c\u0411\u043e\u044f\u041f\u043e\u043a\u0430\u0437\u0430\u043d\u0430")
         : null;
      п.замокБояСломан = тег.method_10577("\u0437\u0430\u043c\u043e\u043a\u0411\u043e\u044f\u0421\u043b\u043e\u043c\u0430\u043d");
      п.прожито = тег.method_10545("\u043f\u0440\u043e\u0436\u0438\u0442\u043e") ? тег.method_10537("\u043f\u0440\u043e\u0436\u0438\u0442\u043e") : -1L;
      п.часыБыли = тег.method_10545("\u0447\u0430\u0441\u044b\u0411\u044b\u043b\u0438")
         ? тег.method_10537("\u0447\u0430\u0441\u044b\u0411\u044b\u043b\u0438")
         : -1L;
      п.очкиБориВзято = тег.method_10550("\u043e\u0447\u043a\u0438\u0411\u043e\u0440\u0438\u0412\u0437\u044f\u0442\u043e");
      п.очкиБориПоказано = тег.method_10550("\u043e\u0447\u043a\u0438\u0411\u043e\u0440\u0438\u041f\u043e\u043a\u0430\u0437\u0430\u043d\u043e");
      п.ступеньБориПоказана = тег.method_10545(
            "\u0441\u0442\u0443\u043f\u0435\u043d\u044c\u0411\u043e\u0440\u0438\u041f\u043e\u043a\u0430\u0437\u0430\u043d\u0430"
         )
         ? тег.method_10550("\u0441\u0442\u0443\u043f\u0435\u043d\u044c\u0411\u043e\u0440\u0438\u041f\u043e\u043a\u0430\u0437\u0430\u043d\u0430")
         : null;
      п.очкиШахты = тег.method_10550("\u043e\u0447\u043a\u0438\u0428\u0430\u0445\u0442\u044b");
      п.уровеньШахты = тег.method_10550("\u0443\u0440\u043e\u0432\u0435\u043d\u044c\u0428\u0430\u0445\u0442\u044b");
      п.опытШахты = тег.method_10550("\u043e\u043f\u044b\u0442\u0428\u0430\u0445\u0442\u044b");
      п.стенкиШахтыПоказаны = тег.method_10545(
            "\u0441\u0442\u0435\u043d\u043a\u0438\u0428\u0430\u0445\u0442\u044b\u041f\u043e\u043a\u0430\u0437\u0430\u043d\u044b"
         )
         ? числа(тег, "\u0441\u0442\u0435\u043d\u043a\u0438\u0428\u0430\u0445\u0442\u044b\u041f\u043e\u043a\u0430\u0437\u0430\u043d\u044b")
         : null;
      п.узлыШахтыПоказаны = тег.method_10545("\u0443\u0437\u043b\u044b\u0428\u0430\u0445\u0442\u044b\u041f\u043e\u043a\u0430\u0437\u0430\u043d\u044b")
         ? строки(тег, "\u0443\u0437\u043b\u044b\u0428\u0430\u0445\u0442\u044b\u041f\u043e\u043a\u0430\u0437\u0430\u043d\u044b")
         : null;
      п.ступеньШахтыПоказана = тег.method_10545(
            "\u0441\u0442\u0443\u043f\u0435\u043d\u044c\u0428\u0430\u0445\u0442\u044b\u041f\u043e\u043a\u0430\u0437\u0430\u043d\u0430"
         )
         ? тег.method_10550("\u0441\u0442\u0443\u043f\u0435\u043d\u044c\u0428\u0430\u0445\u0442\u044b\u041f\u043e\u043a\u0430\u0437\u0430\u043d\u0430")
         : null;
      п.киркаШахтыПоказана = тег.method_10577("\u043a\u0438\u0440\u043a\u0430\u0428\u0430\u0445\u0442\u044b\u041f\u043e\u043a\u0430\u0437\u0430\u043d\u0430");
      п.вместеВШахте = тег.method_10537("\u0432\u043c\u0435\u0441\u0442\u0435\u0412\u0428\u0430\u0445\u0442\u0435");
      п.рудыУчёбы = тег.method_10545("\u0440\u0443\u0434\u044b\u0423\u0447\u0451\u0431\u044b")
         ? строки(тег, "\u0440\u0443\u0434\u044b\u0423\u0447\u0451\u0431\u044b")
         : List.of();
      п.первыйУголь = тег.method_10577("\u043f\u0435\u0440\u0432\u044b\u0439\u0423\u0433\u043e\u043b\u044c");
      п.первоеЖелезо = тег.method_10577("\u043f\u0435\u0440\u0432\u043e\u0435\u0416\u0435\u043b\u0435\u0437\u043e");
      п.первыйЛазурит = тег.method_10577("\u043f\u0435\u0440\u0432\u044b\u0439\u041b\u0430\u0437\u0443\u0440\u0438\u0442");
      п.первыеРуды = тег.method_10545("\u043f\u0435\u0440\u0432\u044b\u0435\u0420\u0443\u0434\u044b")
         ? строки(тег, "\u043f\u0435\u0440\u0432\u044b\u0435\u0420\u0443\u0434\u044b")
         : List.of();
      п.первоеКопаниеЖдёт = тег.method_10577("\u043f\u0435\u0440\u0432\u043e\u0435\u041a\u043e\u043f\u0430\u043d\u0438\u0435\u0416\u0434\u0451\u0442");
      return п;
   }

   public class_2487 method_75(class_2487 тег, class_7874 реестры) {
      class_2499 открытые = new class_2499();
      this.открытые.forEach(s -> открытые.add(class_2519.method_23256(s)));
      тег.method_10566("\u043e\u0442\u043a\u0440\u044b\u0442\u044b\u0435", открытые);
      тег.method_10569("\u043e\u0447\u043a\u0438\u0411\u043e\u044f", this.очкиБоя);
      тег.method_10569("\u0443\u0440\u043e\u0432\u0435\u043d\u044c\u0411\u043e\u044f", this.уровеньБоя);
      тег.method_10569("\u043e\u043f\u044b\u0442\u0411\u043e\u044f", this.опытБоя);
      if (this.стенкиПоказаны != null) {
         class_2499 стенки = new class_2499();
         this.стенкиПоказаны.forEach(i -> стенки.add(class_2497.method_23247(i)));
         тег.method_10566("\u0441\u0442\u0435\u043d\u043a\u0438\u041f\u043e\u043a\u0430\u0437\u0430\u043d\u044b", стенки);
      }

      if (this.узлыПоказаны != null) {
         class_2499 узлы = new class_2499();
         this.узлыПоказаны.forEach(s -> узлы.add(class_2519.method_23256(s)));
         тег.method_10566("\u0443\u0437\u043b\u044b\u041f\u043e\u043a\u0430\u0437\u0430\u043d\u044b", узлы);
      }

      if (this.ступеньБояПоказана != null) {
         тег.method_10569(
            "\u0441\u0442\u0443\u043f\u0435\u043d\u044c\u0411\u043e\u044f\u041f\u043e\u043a\u0430\u0437\u0430\u043d\u0430", this.ступеньБояПоказана
         );
      }

      тег.method_10556("\u0437\u0430\u043c\u043e\u043a\u0411\u043e\u044f\u0421\u043b\u043e\u043c\u0430\u043d", this.замокБояСломан);
      тег.method_10544("\u043f\u0440\u043e\u0436\u0438\u0442\u043e", this.прожито);
      тег.method_10544("\u0447\u0430\u0441\u044b\u0411\u044b\u043b\u0438", this.часыБыли);
      тег.method_10569("\u043e\u0447\u043a\u0438\u0411\u043e\u0440\u0438\u0412\u0437\u044f\u0442\u043e", this.очкиБориВзято);
      тег.method_10569("\u043e\u0447\u043a\u0438\u0411\u043e\u0440\u0438\u041f\u043e\u043a\u0430\u0437\u0430\u043d\u043e", this.очкиБориПоказано);
      if (this.ступеньБориПоказана != null) {
         тег.method_10569(
            "\u0441\u0442\u0443\u043f\u0435\u043d\u044c\u0411\u043e\u0440\u0438\u041f\u043e\u043a\u0430\u0437\u0430\u043d\u0430", this.ступеньБориПоказана
         );
      }

      тег.method_10569("\u043e\u0447\u043a\u0438\u0428\u0430\u0445\u0442\u044b", this.очкиШахты);
      тег.method_10569("\u0443\u0440\u043e\u0432\u0435\u043d\u044c\u0428\u0430\u0445\u0442\u044b", this.уровеньШахты);
      тег.method_10569("\u043e\u043f\u044b\u0442\u0428\u0430\u0445\u0442\u044b", this.опытШахты);
      if (this.стенкиШахтыПоказаны != null) {
         class_2499 стенки = new class_2499();
         this.стенкиШахтыПоказаны.forEach(i -> стенки.add(class_2497.method_23247(i)));
         тег.method_10566("\u0441\u0442\u0435\u043d\u043a\u0438\u0428\u0430\u0445\u0442\u044b\u041f\u043e\u043a\u0430\u0437\u0430\u043d\u044b", стенки);
      }

      if (this.узлыШахтыПоказаны != null) {
         class_2499 узлы = new class_2499();
         this.узлыШахтыПоказаны.forEach(s -> узлы.add(class_2519.method_23256(s)));
         тег.method_10566("\u0443\u0437\u043b\u044b\u0428\u0430\u0445\u0442\u044b\u041f\u043e\u043a\u0430\u0437\u0430\u043d\u044b", узлы);
      }

      if (this.ступеньШахтыПоказана != null) {
         тег.method_10569(
            "\u0441\u0442\u0443\u043f\u0435\u043d\u044c\u0428\u0430\u0445\u0442\u044b\u041f\u043e\u043a\u0430\u0437\u0430\u043d\u0430",
            this.ступеньШахтыПоказана
         );
      }

      тег.method_10556("\u043a\u0438\u0440\u043a\u0430\u0428\u0430\u0445\u0442\u044b\u041f\u043e\u043a\u0430\u0437\u0430\u043d\u0430", this.киркаШахтыПоказана);
      тег.method_10544("\u0432\u043c\u0435\u0441\u0442\u0435\u0412\u0428\u0430\u0445\u0442\u0435", this.вместеВШахте);
      class_2499 руды = new class_2499();
      this.рудыУчёбы.forEach(s -> руды.add(class_2519.method_23256(s)));
      тег.method_10566("\u0440\u0443\u0434\u044b\u0423\u0447\u0451\u0431\u044b", руды);
      тег.method_10556("\u043f\u0435\u0440\u0432\u044b\u0439\u0423\u0433\u043e\u043b\u044c", this.первыйУголь);
      тег.method_10556("\u043f\u0435\u0440\u0432\u043e\u0435\u0416\u0435\u043b\u0435\u0437\u043e", this.первоеЖелезо);
      тег.method_10556("\u043f\u0435\u0440\u0432\u044b\u0439\u041b\u0430\u0437\u0443\u0440\u0438\u0442", this.первыйЛазурит);
      class_2499 первые = new class_2499();
      this.первыеРуды.forEach(s -> первые.add(class_2519.method_23256(s)));
      тег.method_10566("\u043f\u0435\u0440\u0432\u044b\u0435\u0420\u0443\u0434\u044b", первые);
      тег.method_10556("\u043f\u0435\u0440\u0432\u043e\u0435\u041a\u043e\u043f\u0430\u043d\u0438\u0435\u0416\u0434\u0451\u0442", this.первоеКопаниеЖдёт);
      return тег;
   }

   private static List<String> строки(class_2487 тег, String ключ) {
      List<String> с = new ArrayList<>();
      class_2499 список = тег.method_10554(ключ, 8);

      for (int i = 0; i < список.size(); i++) {
         с.add(список.method_10608(i));
      }

      return List.copyOf(с);
   }

   private static List<Integer> числа(class_2487 тег, String ключ) {
      List<Integer> с = new ArrayList<>();
      class_2499 список = тег.method_10554(ключ, 3);

      for (int i = 0; i < список.size(); i++) {
         с.add(список.method_10600(i));
      }

      return List.copyOf(с);
   }
}
