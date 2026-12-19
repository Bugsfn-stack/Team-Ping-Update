package dev.noxcoded.teamping.client;

import dev.noxcoded.teamping.core.Emote;
import dev.noxcoded.teamping.core.Ping;
import dev.noxcoded.teamping.core.PingType;
import dev.noxcoded.teamping.core.Team;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;

public final class Wheel {
   public static final Emote[] EMOTES;
   public static final PingType[] PINGS;
   public static final int MAX_OPTIONS = 8;
   public static final int MIN_OPTIONS = 2;
   private static final int HOLD_TICKS = 5;
   private static final double RANGE = (double)160.0F;
   private static final double MAX = (double)60.0F;
   private static final double DEAD_ZONE = (double)18.0F;
   private boolean down;
   private boolean emotes;
   private Emote lastEmote;
   private int held;
   private List<Option> options;
   private Target target;
   private double mx;
   private double my;

   public Wheel() {
      this.lastEmote = Emote.GG;
      this.options = List.of();
   }

   public boolean open() {
      return this.down && this.held >= 5;
   }

   public boolean emotes() {
      return this.emotes;
   }

   public void close() {
      this.down = false;
      this.held = 0;
      this.mx = (double)0.0F;
      this.my = (double)0.0F;
   }

   public void move(double dx, double dy) {
      this.mx += dx * (double)0.5F;
      this.my += dy * (double)0.5F;
      double len = Math.sqrt(this.mx * this.mx + this.my * this.my);
      if (len > (double)60.0F) {
         this.mx *= (double)60.0F / len;
         this.my *= (double)60.0F / len;
      }

   }

   public List<Option> options() {
      return this.options;
   }

   public int count() {
      return this.emotes ? EMOTES.length : this.options.size();
   }

   public int selected() {
      if (this.mx * this.mx + this.my * this.my < (double)324.0F) {
         return -1;
      } else {
         int n = this.count();
         if (n == 0) {
            return -1;
         } else {
            double turn = Math.atan2(this.mx, -this.my) / (Math.PI * 2D);
            return Math.floorMod(Math.round(turn * (double)n), n);
         }
      }
   }

   void tick(Minecraft mc, TeamPing mod) {
      if (mc.screen == null && mc.player != null && !mc.player.isSpectator()) {
         boolean pressed = this.down ? (this.emotes ? mod.emoteKey : mod.pingKey).isDown() : mod.pingKey.isDown() || mod.emoteKey.isDown();
         if (pressed) {
            if (!this.down) {
               this.close();
               this.down = true;
               this.emotes = !mod.pingKey.isDown();
               this.target = this.emotes ? null : look(mc.player);
               this.options = mod.config.wheel();
            }

            ++this.held;
         } else if (this.down) {
            boolean wasOpen = this.open();
            int choice = this.selected();
            this.close();
            if (this.emotes) {
               if (wasOpen && choice < 0) {
                  return;
               }

               if (wasOpen) {
                  this.lastEmote = EMOTES[choice];
               }

               mod.sendEmote(this.lastEmote);
            } else if (!wasOpen) {
               this.send(mc, mod, new Option(this.target == null ? PingType.HERE : this.target.type, (CustomPing)null));
            } else if (choice >= 0) {
               this.send(mc, mod, (Option)this.options.get(choice));
            }

         }
      } else {
         this.close();
      }
   }

   private void send(Minecraft mc, TeamPing mod, Option option) {
      PingType type = option.type;
      String label = "";
      Vec3 pos;
      if (type == PingType.HELP) {
         pos = mc.player.position().add((double)0.0F, 2.2, (double)0.0F);
      } else {
         if (this.target == null) {
            mod.actionBar("Too far away to ping");
            return;
         }

         pos = this.target.pos;
         if (type == this.target.type) {
            label = this.target.label;
         }
      }

      mod.sendPing(option.at(pos.x, pos.y, pos.z, mc.level.dimension().location().toString(), label));
   }

   private static Target look(LocalPlayer player) {
      Vec3 from = player.getEyePosition();
      HitResult block = player.pick((double)160.0F, 1.0F, false);
      boolean hitBlock = block.getType() != HitResult.Type.MISS;
      Vec3 to = hitBlock ? block.getLocation() : from.add(player.getViewVector(1.0F).scale((double)160.0F));
      AABB area = (new AABB(from, to)).inflate((double)1.0F);
      EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, from, to, area, (ex) -> ex != player && !ex.isSpectator() && !ex.isInvisible() && (ex.isPickable() || ex instanceof ItemEntity), from.distanceToSqr(to));
      if (hit == null) {
         return hitBlock ? new Target(to, PingType.HERE, "") : null;
      } else {
         Entity e = hit.getEntity();
         Vec3 top = e.position().add((double)0.0F, (double)e.getBbHeight() + (e instanceof Player ? (double)0.75F : 0.3), (double)0.0F);
         if (e instanceof ItemEntity) {
            ItemEntity item = (ItemEntity)e;
            return new Target(top, PingType.LOOT, item.getItem().getHoverName().getString());
         } else if (!(e instanceof Player)) {
            return new Target(top, PingType.HERE, e.getName().getString());
         } else {
            Player other = (Player)e;
            Team team = TeamPing.get().team;
            boolean friend = team != null && team.get(other.getGameProfile().name()) != null;
            return new Target(top, friend ? PingType.HERE : PingType.ENEMY, other.getGameProfile().name());
         }
      }
   }

   static {
      EMOTES = new Emote[]{Emote.GG, Emote.LAUGH, Emote.SKULL, Emote.THUMBS};
      PINGS = new PingType[]{PingType.ENEMY, PingType.GOING, PingType.HELP, PingType.LOOT};
   }

   public static record Option(PingType type, CustomPing custom) {
      public String title() {
         return this.custom == null ? this.type.title : this.custom.name;
      }

      public Ping at(double x, double y, double z, String dimension, String label) {
         return this.custom == null ? new Ping(this.type, x, y, z, dimension, label) : Ping.custom(x, y, z, dimension, this.custom.name, this.custom.item, this.custom.color);
      }
   }

   private static record Target(Vec3 pos, PingType type, String label) {
   }
}
