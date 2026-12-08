package net.donila.friend.okno;

import java.util.Map;
import java.util.function.Function;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Task;
import net.donila.friend.task.Мастерит;
import net.minecraft.class_1542;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;

public final class ДелоСтрокой {
   public static final int БЕЗ = 0;
   public static final int СЕРДЦЕ = 1;
   public static final int МОЛНИЯ = 2;
   private static final Map<String, ДелоСтрокой.Как> ДЕЛА = Map.ofEntries(
      Map.entry("nothing to do", вещь("Does nothing", class_1802.field_8557)),
      Map.entry("\u0434\u043e\u043c\u0430", вещь("At home", class_1802.field_8691)),
      Map.entry("\u0445\u043e\u0434\u0438\u0442\u044c \u0437\u0430 \u043c\u043d\u043e\u0439", вещь("Following you", class_1802.field_8251)),
      Map.entry("\u0434\u043e\u0431\u044b\u0442\u044c \u0434\u0435\u0440\u0435\u0432\u043e", вещь("Chopping wood for you", class_1802.field_8583)),
      Map.entry("\u041f\u043e\u0435\u0441\u0442\u044c", вещь("Looking for food", class_1802.field_8176)),
      Map.entry("\u0441\u043f\u0430\u0442\u044c", вещь("Sleeping", class_1802.field_8789)),
      Map.entry("\u043d\u0435\u0441\u0442\u0438 \u043a\u0440\u043e\u0432\u0430\u0442\u044c", вещь("Carrying a bed", class_1802.field_8789)),
      Map.entry("\u0434\u0435\u0440\u0451\u0442\u0441\u044f", вещь("Fighting", class_1802.field_8371)),
      Map.entry("\u0432\u0440\u0430\u0433 \u0430\u0442\u0430\u043a\u0443\u0435\u0442", вещь("Hiding from an enemy", class_1802.field_8255)),
      Map.entry("\u0441\u0442\u0440\u0430\u0445", вещь("Scared", class_1802.field_8073)),
      Map.entry("\u0433\u0440\u043e\u0445\u043e\u0442", вещь("Startled by a bang", class_1802.field_8054)),
      Map.entry("\u0443\u043a\u0440\u044b\u0442\u044c\u0441\u044f", вещь("Sheltering from the rain", class_1802.field_8705)),
      Map.entry("\u0432\u044b\u043b\u0435\u0437 \u0438\u0437 \u0432\u043e\u0434\u044b", вещь("Got out of the water", class_1802.field_17524)),
      Map.entry("\u0446\u0432\u0435\u0442\u043e\u043a", вЛевой("Looking at a flower")),
      Map.entry("\u043f\u043e\u043b\u0443\u0447\u0438\u043b", вЛевой("Looking at a gift")),
      Map.entry("\u0440\u044b\u0431\u0430", вЛевой("Looking at a fish")),
      Map.entry("\u043e\u0442\u0434\u0430\u0451\u0442 \u043e\u0431\u0440\u0430\u0442\u043d\u043e", вЛевой("Giving you an item")),
      Map.entry(
         "\u043f\u043e\u0434\u043d\u0438\u043c\u0430\u0435\u0442, \u0447\u0442\u043e \u0442\u044b \u0431\u0440\u043e\u0441\u0438\u043b",
         new ДелоСтрокой.Как("Picking up what you dropped", ДелоСтрокой::брошено, 0)
      ),
      Map.entry("\u0437\u0430\u043c\u0443\u0440\u043e\u0432\u0430\u043d", вещь("Getting out of a trap", class_1802.field_8403)),
      Map.entry("\u0443\u0441\u0442\u0443\u043f\u0430\u0435\u0442", вещь("Making room for you", class_1802.field_8118)),
      Map.entry("\u0432\u043e\u0440\u0447\u0438\u0442 \u043d\u0430 \u0442\u0435\u0431\u044f", вещь("Grumbling at you", class_1802.field_39057)),
      Map.entry("\u0441\u043a\u0430\u0437\u0430\u0442\u044c \u0442\u0435\u0431\u0435", вещь("Wants to tell you something", class_1802.field_8674)),
      Map.entry("\u0438\u0437\u0434\u0430\u043b\u0438", вещь("Watching from afar", class_1802.field_27070)),
      Map.entry(
         "\u0440\u0430\u0437\u043e\u0431\u0440\u0430\u0442\u044c \u0441\u0442\u0440\u043e\u0439\u043a\u0443",
         вещь("Taking down his build", class_1802.field_20412)
      ),
      Map.entry(
         "\u043a\u043e\u043f\u0430\u0435\u0442 \u0441\u0435\u0431\u0435 \u0437\u0435\u043c\u043b\u044e",
         вещь("Digging dirt for himself", class_1802.field_8831)
      ),
      Map.entry(
         "\u0440\u0443\u0431\u0438\u0442 \u0441\u0435\u0431\u0435 \u0434\u0435\u0440\u0435\u0432\u043e",
         вещь("Chopping wood for himself", class_1802.field_8583)
      ),
      Map.entry("\u0434\u0435\u043b\u0430\u0435\u0442 \u0442\u043e\u043f\u043e\u0440", делает("Making an axe", class_1802.field_8406)),
      Map.entry("\u0434\u0435\u043b\u0430\u0435\u0442 \u043a\u0438\u0440\u043a\u0443", делает("Making a pickaxe", class_1802.field_8647)),
      Map.entry("\u0434\u0435\u043b\u0430\u0435\u0442 \u043b\u043e\u043f\u0430\u0442\u0443", делает("Making a shovel", class_1802.field_8876)),
      Map.entry("\u0434\u0435\u043b\u0430\u0435\u0442 \u043c\u043e\u0442\u044b\u0433\u0443", делает("Making a hoe", class_1802.field_8167)),
      Map.entry("\u0434\u0435\u043b\u0430\u0435\u0442 \u043c\u0435\u0447", делает("Making a sword", class_1802.field_8091)),
      Map.entry("\u0438\u0434\u0451\u0442 \u0437\u0430 \u043a\u0430\u043c\u043d\u0435\u043c", вещь("Going for stone", class_1802.field_20412)),
      Map.entry(
         "\u043a\u043e\u043f\u0430\u0435\u0442 \u0441\u0435\u0431\u0435 \u043a\u0430\u043c\u0435\u043d\u044c",
         вещь("Mining stone for himself", class_1802.field_20412)
      ),
      Map.entry("\u043f\u0440\u043e\u0441\u0438\u0442 \u0431\u0443\u043b\u044b\u0436\u043d\u0438\u043a", вещь("Asking for cobblestone", class_1802.field_20412)),
      Map.entry(
         "\u0431\u0435\u0440\u0451\u0442 \u0431\u0443\u043b\u044b\u0436\u043d\u0438\u043a \u0438\u0437 \u0441\u0443\u043d\u0434\u0443\u043a\u0430",
         вещь("Taking cobblestone from a chest", class_1802.field_8106)
      ),
      Map.entry(
         "\u0431\u0435\u0440\u0451\u0442 \u0434\u0435\u0440\u0435\u0432\u043e \u0438\u0437 \u0441\u0443\u043d\u0434\u0443\u043a\u0430",
         вещь("Taking wood from a chest", class_1802.field_8106)
      ),
      Map.entry(
         "\u043a\u043b\u0430\u0434\u0451\u0442 \u0434\u0435\u0440\u0435\u0432\u043e \u0432 \u0441\u0443\u043d\u0434\u0443\u043a",
         вещь("Putting wood in a chest", class_1802.field_8106)
      ),
      Map.entry(
         "\u0431\u0435\u0440\u0451\u0442 \u0438\u043d\u0441\u0442\u0440\u0443\u043c\u0435\u043d\u0442 \u0438\u0437 \u0441\u0443\u043d\u0434\u0443\u043a\u0430",
         вещь("Taking a tool from a chest", class_1802.field_8106)
      ),
      Map.entry("\u0441\u0442\u0430\u0432\u0438\u0442 \u0432\u0435\u0440\u0441\u0442\u0430\u043a", вещь("Placing a crafting table", class_1802.field_8465)),
      Map.entry(
         "\u0437\u0430\u0431\u0438\u0440\u0430\u0435\u0442 \u0441\u0432\u043e\u0439 \u0432\u0435\u0440\u0441\u0442\u0430\u043a",
         вещь("Picking up his crafting table", class_1802.field_8465)
      ),
      Map.entry(
         "\u0434\u0435\u043b\u0430\u0435\u0442 \u0441\u0435\u0431\u0435 \u0432\u0435\u0449\u0438", вещь("Crafting things for himself", class_1802.field_8465)
      ),
      Map.entry("\u0438\u0434\u0451\u0442 \u0437\u0430 \u0434\u0435\u0440\u0435\u0432\u043e\u043c", вещь("Going for wood", class_1802.field_8583)),
      Map.entry("\u043f\u0440\u043e\u0441\u0438\u0442 \u0434\u0435\u0440\u0435\u0432\u043e", вещь("Asking for wood", class_1802.field_8583)),
      Map.entry(
         "\u0431\u0435\u0440\u0451\u0442 \u0436\u0435\u043b\u0435\u0437\u043e \u0438\u0437 \u0441\u0443\u043d\u0434\u0443\u043a\u0430",
         вещь("Taking iron from a chest", class_1802.field_8106)
      ),
      Map.entry(
         "\u0431\u0435\u0440\u0451\u0442 \u0442\u043e\u043f\u043b\u0438\u0432\u043e \u0438\u0437 \u0441\u0443\u043d\u0434\u0443\u043a\u0430",
         вещь("Taking fuel from a chest", class_1802.field_8106)
      ),
      Map.entry("\u043f\u0440\u043e\u0441\u0438\u0442 \u0436\u0435\u043b\u0435\u0437\u043e", вещь("Asking for iron", class_1802.field_8620)),
      Map.entry("\u0441\u0442\u0430\u0432\u0438\u0442 \u043f\u0435\u0447\u043a\u0443", вещь("Placing a furnace", class_1802.field_8732)),
      Map.entry("\u043f\u043b\u0430\u0432\u0438\u0442 \u0436\u0435\u043b\u0435\u0437\u043e", вещь("Smelting iron", class_1802.field_8732)),
      Map.entry("\u043f\u0440\u043e\u0441\u0438\u0442 \u0432\u0435\u0440\u043d\u0443\u0442\u044c", вещь("Asking for his things back", class_1802.field_8732)),
      Map.entry(
         "\u043f\u043e\u0434\u0431\u0438\u0440\u0430\u0435\u0442 \u0441\u0432\u043e\u0451 \u0443 \u043f\u0435\u0447\u043a\u0438",
         вещь("Picking up his things by the furnace", class_1802.field_8732)
      ),
      Map.entry(
         "\u0437\u0430\u0431\u0438\u0440\u0430\u0435\u0442 \u0441\u0432\u043e\u044e \u043f\u0435\u0447\u043a\u0443",
         вещь("Picking up his furnace", class_1802.field_8732)
      ),
      Map.entry(
         "\u0434\u0435\u043b\u0430\u0435\u0442 \u043d\u0430\u0433\u0440\u0443\u0434\u043d\u0438\u043a", делает("Making a chestplate", class_1802.field_8523)
      ),
      Map.entry("\u0434\u0435\u043b\u0430\u0435\u0442 \u043f\u043e\u043d\u043e\u0436\u0438", делает("Making leggings", class_1802.field_8396)),
      Map.entry("\u0434\u0435\u043b\u0430\u0435\u0442 \u0431\u043e\u0442\u0438\u043d\u043a\u0438", делает("Making boots", class_1802.field_8660)),
      Map.entry("\u0434\u0435\u043b\u0430\u0435\u0442 \u0448\u043b\u0435\u043c", делает("Making a helmet", class_1802.field_8743)),
      Map.entry("\u0434\u0435\u043b\u0430\u0435\u0442 \u0449\u0438\u0442", делает("Making a shield", class_1802.field_8255)),
      Map.entry(
         "\u0431\u0435\u0440\u0451\u0442 \u0431\u043b\u043e\u043a\u0438 \u0438\u0437 \u0441\u0443\u043d\u0434\u0443\u043a\u0430",
         вещь("Taking blocks from a chest", class_1802.field_8106)
      ),
      Map.entry(
         "\u043a\u043b\u0430\u0434\u0451\u0442 \u043b\u0438\u0448\u043d\u0438\u0435 \u0431\u043b\u043e\u043a\u0438 \u0432 \u0441\u0443\u043d\u0434\u0443\u043a",
         вещь("Putting spare blocks in a chest", class_1802.field_8106)
      ),
      Map.entry(
         "\u0441\u043e\u0431\u0438\u0440\u0430\u0435\u0442 \u0441\u0430\u0436\u0435\u043d\u0446\u044b", вещь("Collecting saplings", class_1802.field_17535)
      ),
      Map.entry(
         "\u043a\u043b\u0430\u0434\u0451\u0442 \u0441\u0430\u0436\u0435\u043d\u0446\u044b \u0432 \u0441\u0443\u043d\u0434\u0443\u043a",
         вещь("Putting saplings in a chest", class_1802.field_8106)
      ),
      Map.entry(
         "\u0431\u0435\u0440\u0451\u0442 \u0441\u0430\u0436\u0435\u043d\u0446\u044b \u0438\u0437 \u0441\u0443\u043d\u0434\u0443\u043a\u0430",
         вещь("Taking saplings from a chest", class_1802.field_8106)
      ),
      Map.entry("\u0441\u0430\u0436\u0430\u0435\u0442 \u0440\u043e\u0449\u0443", вещь("Planting a grove", class_1802.field_17535)),
      Map.entry("\u0438\u0434\u0451\u0442 \u0434\u043e\u043c\u043e\u0439", вещь("Heading home", class_1802.field_8691)),
      Map.entry("\u0436\u0434\u0451\u0442 \u0443 \u0432\u0445\u043e\u0434\u0430", вещь("Waiting for you at the entrance", class_1802.field_8810)),
      Map.entry("\u0432 \u0441\u0432\u043e\u0435\u0439 \u0448\u0430\u0445\u0442\u0435", вещь("In his own mine", class_1802.field_8403)),
      Map.entry("\u043e\u0431\u043c\u043e\u0440\u043e\u043a", new ДелоСтрокой.Как("Fainted", б -> class_1799.field_8037, 2)),
      Map.entry("\u0431\u0435\u0437 \u0441\u043e\u0437\u043d\u0430\u043d\u0438\u044f", new ДелоСтрокой.Как("Unconscious", б -> class_1799.field_8037, 1))
   );
   private static final ДелоСтрокой.Как ПРИКАЗ = вещь("Following an order", class_1802.field_8895);
   private static final ДелоСтрокой.Как НИЧЕГО = ДЕЛА.get("nothing to do");

   private ДелоСтрокой() {
   }

   private static ДелоСтрокой.Как вещь(String строка, class_1792 что) {
      return new ДелоСтрокой.Как(строка, б -> new class_1799(что), 0);
   }

   private static ДелоСтрокой.Как вЛевой(String строка) {
      return new ДелоСтрокой.Как(строка, б -> б.method_6079().method_46651(1), 0);
   }

   private static ДелоСтрокой.Как делает(String строка, class_1792 обычно) {
      return new ДелоСтрокой.Как(строка, б -> {
         class_1799 что = б.tasks().current() instanceof Мастерит м ? м.мастерит() : class_1799.field_8037;
         return что.method_7960() ? new class_1799(обычно) : что.method_46651(1);
      }, 0);
   }

   private static class_1799 брошено(BoryaEntity б) {
      class_1542 e = б.брошеноМне();
      return e != null && e.method_5805() ? e.method_6983().method_46651(1) : б.method_6047().method_46651(1);
   }

   public static ДелоСтрокой.Дело из(BoryaEntity б) {
      Task дело = б.tasks().current();
      ДелоСтрокой.Как как = б.ordered() ? ПРИКАЗ : (дело == null ? НИЧЕГО : ДЕЛА.get(дело.name()));
      if (как == null) {
         String имя = дело.name();
         return new ДелоСтрокой.Дело(имя.isEmpty() ? НИЧЕГО.строка() : Character.toUpperCase(имя.charAt(0)) + имя.substring(1), class_1799.field_8037, 0);
      } else {
         return new ДелоСтрокой.Дело(как.строка(), как.значок().apply(б), как.особый());
      }
   }

   public static record Дело(String строка, class_1799 значок, int особый) {
   }

   private static record Как(String строка, Function<BoryaEntity, class_1799> значок, int особый) {
   }
}
