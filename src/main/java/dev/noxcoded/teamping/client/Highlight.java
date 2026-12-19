package dev.noxcoded.teamping.client;

import dev.noxcoded.teamping.core.Team;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public final class Highlight {
   private Highlight() {
   }

   public static int nameColor(Entity entity) {
      TeamPing mod = TeamPing.get();
      return mod != null && mod.config.coloredNames ? teamColor(entity) : -1;
   }

   public static int teamColor(Entity entity) {
      TeamPing mod = TeamPing.get();
      if (mod != null && mod.team != null && entity instanceof Player player) {
         if (entity.level().isClientSide() && !entity.isInvisible() && !entity.isSpectator()) {
            Team.Member m = mod.team.get(player.getGameProfile().name());
            return m != null && m.active() ? TeamPing.color(m) : -1;
         } else {
            return -1;
         }
      } else {
         return -1;
      }
   }

   private static boolean seen(Entity entity) {
      if (TeamPing.get().config.throughWalls) {
         return true;
      } else {
         LocalPlayer self = Minecraft.getInstance().player;
         return self != null && self.hasLineOfSight(entity);
      }
   }

   public static boolean canMark(Entity entity) {
      return !entity.isInvisible() && !entity.isSpectator() && (entity == Minecraft.getInstance().player || seen(entity));
   }

   public static int outlineColor(Entity entity) {
      TeamPing mod = TeamPing.get();
      if (mod != null && mod.config.outlines) {
         int c = teamColor(entity);
         return c >= 0 && !seen(entity) ? -1 : c;
      } else {
         return -1;
      }
   }
}
