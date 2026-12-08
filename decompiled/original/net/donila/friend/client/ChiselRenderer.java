package net.donila.friend.client;

import net.donila.friend.move.Breaking;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_863;
import net.minecraft.class_2350.class_2351;
import net.minecraft.class_239.class_240;

@Environment(EnvType.CLIENT)
public final class ChiselRenderer {
   private static boolean showing;

   private ChiselRenderer() {
   }

   public static void showing(boolean on) {
      showing = on;
   }

   public static void render(WorldRenderContext context) {
      if (showing) {
         class_310 client = class_310.method_1551();
         if (client.field_1687 != null
            && client.field_1724 != null
            && client.field_1765 instanceof class_3965 hit
            && client.field_1765.method_17783() == class_240.field_1332) {
            class_2338 pos = hit.method_17777();
            class_2680 state = client.field_1687.method_8320(pos);
            if (!state.method_26215()) {
               double ticks = Breaking.ticks(client.field_1687, pos, state, client.field_1724);
               String line = ticks >= 1000000.0
                  ? "\u043d\u0435 \u0441\u043b\u043e\u043c\u0430\u0442\u044c"
                  : String.format("%.1f \u0442\u0438\u043a\u0430 \u00b7 %.2f \u0441\u0435\u043a", ticks, ticks / 20.0);
               double top = state.method_26218(client.field_1687, pos).method_1110()
                  ? 1.0
                  : state.method_26218(client.field_1687, pos).method_1105(class_2351.field_11052);
               class_863.method_23106(
                  context.matrixStack(),
                  context.consumers(),
                  line,
                  (double)pos.method_10263() + 0.5,
                  (double)pos.method_10264() + top + 0.55,
                  (double)pos.method_10260() + 0.5,
                  -1,
                  0.012F
               );
            }
         }
      }
   }
}
