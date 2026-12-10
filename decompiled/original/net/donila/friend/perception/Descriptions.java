package net.donila.friend.perception;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_2246;
import net.minecraft.class_2248;

public final class Descriptions {
   private static final Map<class_2248, String> BY_BLOCK = new HashMap<>();
   private static final String UNKNOWN = "some unfamiliar stone with something inside";

   private Descriptions() {
   }

   private static void describe(String text, class_2248... blocks) {
      for (class_2248 block : blocks) {
         BY_BLOCK.put(block, text);
      }
   }

   public static String of(class_2248 block) {
      return BY_BLOCK.getOrDefault(block, "some unfamiliar stone with something inside");
   }

   static {
      describe("matte black spots in gray stone", class_2246.field_10418);
      describe("coal-black spots in nearly black stone", class_2246.field_29219);
      describe("pale orange elongated streaks in gray stone", class_2246.field_10212);
      describe("pale orange streaks in dark gray stone", class_2246.field_29027);
      describe("orange and greenish spots mixed together in gray stone", class_2246.field_27120);
      describe("orange and greenish spots in dark gray stone", class_2246.field_29221);
      describe("large yellow shiny drops in gray stone", class_2246.field_10571);
      describe("yellow shiny drops in dark gray stone", class_2246.field_29026);
      describe("bright red rounded spots in gray stone", class_2246.field_10080);
      describe("bright red spots in dark gray stone", class_2246.field_29030);
      describe("bright blue angular specks in gray stone", class_2246.field_10090);
      describe("bright blue specks in dark gray stone", class_2246.field_29028);
      describe("bright green crystals in gray stone", class_2246.field_10013);
      describe("bright green crystals in dark gray stone", class_2246.field_29220);
      describe("turquoise angular crystals, light at the break, in gray stone", class_2246.field_10442);
      describe("turquoise crystals in dark gray stone", class_2246.field_29029);
      describe("small yellow flecks in dark red porous rock", class_2246.field_23077);
      describe("white curved stripes in dark red porous rock", class_2246.field_10213);
      describe("brown metallic block with dark streaks, no shine", class_2246.field_22109);
   }
}
