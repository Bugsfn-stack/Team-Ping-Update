package dev.noxcoded.teamping.client;

import dev.noxcoded.teamping.core.Emote;
import dev.noxcoded.teamping.core.Ping;
import dev.noxcoded.teamping.core.PingType;
import dev.noxcoded.teamping.core.Team;
import java.util.List;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1675;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3966;
import net.minecraft.class_746;
import net.minecraft.class_239.class_240;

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

   void tick(class_310 mc, TeamPing mod) {
      if (mc.field_1755 == null && mc.field_1724 != null && !mc.field_1724.method_7325()) {
         boolean pressed = this.down ? (this.emotes ? mod.emoteKey : mod.pingKey).method_1434() : mod.pingKey.method_1434() || mod.emoteKey.method_1434();
         if (pressed) {
            if (!this.down) {
               this.close();
               this.down = true;
               this.emotes = !mod.pingKey.method_1434();
               this.target = this.emotes ? null : look(mc.field_1724);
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

   private void send(class_310 mc, TeamPing mod, Option option) {
      PingType type = option.type;
      String label = "";
      class_243 pos;
      if (type == PingType.HELP) {
         pos = mc.field_1724.method_73189().method_1031((double)0.0F, 2.2, (double)0.0F);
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

      mod.sendPing(option.at(pos.field_1352, pos.field_1351, pos.field_1350, mc.field_1687.method_27983().method_29177().toString(), label));
   }

   private static Target look(class_746 player) {
      class_243 from = player.method_33571();
      class_239 block = player.method_5745((double)160.0F, 1.0F, false);
      boolean hitBlock = block.method_17783() != class_240.field_1333;
      class_243 to = hitBlock ? block.method_17784() : from.method_1019(player.method_5828(1.0F).method_1021((double)160.0F));
      class_238 area = (new class_238(from, to)).method_1014((double)1.0F);
      class_3966 hit = class_1675.method_18075(player, from, to, area, (ex) -> ex != player && !ex.method_7325() && !ex.method_5767() && (ex.method_5863() || ex instanceof class_1542), from.method_1025(to));
      if (hit == null) {
         return hitBlock ? new Target(to, PingType.HERE, "") : null;
      } else {
         class_1297 e = hit.method_17782();
         class_243 top = e.method_73189().method_1031((double)0.0F, (double)e.method_17682() + (e instanceof class_1657 ? (double)0.75F : 0.3), (double)0.0F);
         if (e instanceof class_1542) {
            class_1542 item = (class_1542)e;
            return new Target(top, PingType.LOOT, item.method_6983().method_7964().getString());
         } else if (!(e instanceof class_1657)) {
            return new Target(top, PingType.HERE, e.method_5477().getString());
         } else {
            class_1657 other = (class_1657)e;
            Team team = TeamPing.get().team;
            boolean friend = team != null && team.get(other.method_7334().name()) != null;
            return new Target(top, friend ? PingType.HERE : PingType.ENEMY, other.method_7334().name());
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

   private static record Target(class_243 pos, PingType type, String label) {
   }
}
