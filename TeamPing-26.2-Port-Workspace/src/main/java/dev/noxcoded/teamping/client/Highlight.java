package dev.noxcoded.teamping.client;

import dev.noxcoded.teamping.core.Team;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_310;
import net.minecraft.class_746;

public final class Highlight {
   private Highlight() {
   }

   public static int nameColor(class_1297 entity) {
      TeamPing mod = TeamPing.get();
      return mod != null && mod.config.coloredNames ? teamColor(entity) : -1;
   }

   public static int teamColor(class_1297 entity) {
      TeamPing mod = TeamPing.get();
      if (mod != null && mod.team != null && entity instanceof class_1657 player) {
         if (entity.method_73183().method_8608() && !entity.method_5767() && !entity.method_7325()) {
            Team.Member m = mod.team.get(player.method_7334().name());
            return m != null && m.active() ? TeamPing.color(m) : -1;
         } else {
            return -1;
         }
      } else {
         return -1;
      }
   }

   private static boolean seen(class_1297 entity) {
      if (TeamPing.get().config.throughWalls) {
         return true;
      } else {
         class_746 self = class_310.method_1551().field_1724;
         return self != null && self.method_6057(entity);
      }
   }

   public static boolean canMark(class_1297 entity) {
      return !entity.method_5767() && !entity.method_7325() && (entity == class_310.method_1551().field_1724 || seen(entity));
   }

   public static int outlineColor(class_1297 entity) {
      TeamPing mod = TeamPing.get();
      if (mod != null && mod.config.outlines) {
         int c = teamColor(entity);
         return c >= 0 && !seen(entity) ? -1 : c;
      } else {
         return -1;
      }
   }
}
