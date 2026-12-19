package dev.noxcoded.teamping.client;

import dev.noxcoded.teamping.core.Ping;
import dev.noxcoded.teamping.core.PingScale;
import dev.noxcoded.teamping.core.PingType;
import java.util.Locale;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.class_10799;
import net.minecraft.class_1297;
import net.minecraft.class_1799;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_9779;

public final class Hud implements HudElement {
   private static final int ICON_TEXTURE = 64;
   private static final int WHEEL_TEXTURE = 512;
   private static final int WHEEL_SIZE = 150;
   private static final int EDGE = 22;
   private final TeamPing mod;

   public Hud(TeamPing mod) {
      this.mod = mod;
   }

   public void render(class_332 g, class_9779 delta) {
      class_310 mc = class_310.method_1551();
      if (this.mod.team != null && mc.field_1724 != null && mc.field_1687 != null) {
         float partial = delta.method_60637(false);
         String dimension = mc.field_1687.method_27983().method_29177().toString();
         Projection view = new Projection(mc, g, partial);
         Effects.Style style = Effects.Style.of(this.mod.config.animation);

         for(Markers.Marker m : this.mod.markers.all()) {
            if (m.ping.dimension().equals(dimension)) {
               Effects.world(g, view, style, new class_243(m.ping.x(), m.ping.y(), m.ping.z()), m.ground, (float)m.age + partial, this.mod.pingColor(m.ping, m.from), alpha(m, partial) * (float)this.mod.config.pingOpacity / 100.0F);
            }
         }

         for(Markers.Marker m : this.mod.markers.all()) {
            if (m.ping.dimension().equals(dimension)) {
               this.marker(g, mc, view, m, partial);
            }
         }

         this.mod.emotes.forEach((name, e) -> this.emote(g, view, name, e, partial));
         this.feed(g, mc.field_1772, partial);
         if (this.mod.wheel.open()) {
            this.wheel(g, mc.field_1772);
         }

         String inviter = this.mod.team.pendingInvite();
         if (inviter != null && mc.field_1755 == null) {
            this.invite(g, mc.field_1772, inviter);
         }

      }
   }

   private static float alpha(Markers.Marker m, float partial) {
      return Math.max(0.05F, Math.min(1.0F, ((float)(m.life - m.age) - partial) / 15.0F));
   }

   private void marker(class_332 g, class_310 mc, Projection view, Markers.Marker m, float partial) {
      class_243 at = new class_243(m.ping.x(), m.ping.y(), m.ping.z());
      boolean behind = view.behind(at);
      double[] offset = view.offset(at);
      double w = (double)g.method_51421() / (double)2.0F;
      double h = (double)g.method_51443() / (double)2.0F;
      double dx = behind ? -offset[0] : offset[0];
      double dy = behind ? -offset[1] : offset[1];
      double maxX = w - (double)22.0F;
      double maxY = h - (double)22.0F;
      boolean outside = behind || Math.abs(dx) > maxX || Math.abs(dy) > maxY;
      if (outside) {
         if (!this.mod.config.edgeArrows) {
            return;
         }

         if (Math.abs(dx) < 0.001 && Math.abs(dy) < 0.001) {
            dy = (double)1.0F;
         }

         double k = Math.min(maxX / Math.max(1.0E-6, Math.abs(dx)), maxY / Math.max(1.0E-6, Math.abs(dy)));
         dx *= k;
         dy *= k;
      }

      float age = (float)m.age + partial;
      float pop = age < 5.0F ? 1.4F - 0.08F * age : 1.0F;
      float x = (float)(w + dx);
      float y = (float)(h + dy);
      if (outside) {
         this.edge(g, x, y, (float)Math.atan2(dy, dx), m.ping, m.from, alpha(m, partial), pop);
      } else {
         this.draw(g, mc.field_1772, x, y, m.ping, m.from, view.distance(at), alpha(m, partial), pop, age);
      }

   }

   static class_243 emoteSpot(class_1297 e, float partial) {
      return e.method_30950(partial).method_1031((double)0.0F, (double)e.method_17682() + (double)0.75F, (double)0.0F);
   }

   private void emote(class_332 g, Projection view, String name, TeamPing.ActiveEmote e, float partial) {
      class_1297 who = TeamPing.player(name);
      if (who != null && Highlight.canMark(who)) {
         if (who != class_310.method_1551().field_1724 || !class_310.method_1551().field_1690.method_31044().method_31034()) {
            class_243 spot = emoteSpot(who, partial);
            float[] p = view.point(spot);
            if (p != null) {
               float age = (float)e.age + partial;
               float size = PingScale.icon(view.distance(spot), true) * (float)this.mod.config.pingSize / 100.0F * Math.min(1.0F, age / 4.0F);
               float alpha = Math.min(1.0F, (70.0F - age) / 12.0F);
               g.method_51448().pushMatrix();
               g.method_51448().translate(p[0], p[1] - (16.0F + Math.min(10.0F, age * 0.5F) + 1.5F * (float)Math.sin((double)(age * 0.2F))) * size);
               g.method_51448().scale(size, size);
               g.method_51448().rotate(0.12F * (float)Math.sin((double)(age * 0.25F)));
               texture(g, TeamPing.emoteIcon(e.emote), -14, -14, 28, 64, argb(Math.max(0.02F, alpha), 16777215));
               g.method_51448().popMatrix();
            }
         }
      }
   }

   private void feed(class_332 g, class_327 font, float partial) {
      int y = g.method_51443() / 4;

      for(Feed.Entry e : this.mod.feed.all()) {
         float age = (float)e.age + partial;
         float alpha = Math.max(0.05F, Math.min(1.0F, (80.0F - age) / 12.0F));
         float slide = age < 5.0F ? (5.0F - age) * -20.0F : 0.0F;
         int w = font.method_1727(e.text) + 30;
         g.method_51448().pushMatrix();
         g.method_51448().translate(slide, (float)y);
         g.method_25294(4, 0, 4 + w, 20, argb(alpha * 0.8F, 1316380));
         g.method_25294(4, 0, 6, 20, argb(alpha, e.color));
         if (e.item != null) {
            g.method_51427(e.item, 8, 2);
         } else {
            texture(g, e.icon, 8, 2, 16, 64, argb(alpha, 16777215));
         }

         g.method_51433(font, e.text, 28, 6, argb(alpha, 16777215), true);
         g.method_51448().popMatrix();
         y += 22;
      }

   }

   void draw(class_332 g, class_327 font, float x, float y, Ping ping, String from, double distance, float alpha, float pop, float age) {
      Config c = this.mod.config;
      float size = (float)c.pingSize / 100.0F;
      float icon = PingScale.icon(distance, c.shrinkFar);
      float text = PingScale.text(icon) * size;
      icon *= size;
      alpha *= (float)c.pingOpacity / 100.0F;
      String label = ping.label();
      if (c.streamerMode && this.mod.onlineNames().contains(label)) {
         label = "";
      }

      String title = label.isEmpty() ? ping.type().title : label;
      if (c.showDistance && !c.streamerMode) {
         title = title + "  " + Math.round(distance) + "m";
      }

      float titleH = 8.5F * text;
      float nameH = c.showSender ? 7.0F * text : 0.0F;
      y -= 3.0F + titleH + nameH;
      float lift = Effects.Style.of(c.animation).bounce() ? Effects.bounce(age) : 0.0F;
      this.icon(g, x, y - (11.0F + lift) * icon, icon * pop, ping, this.mod.pingColor(ping, from), alpha);
      text(g, font, title, x, y, 0.85F * text, argb(alpha, 16777215));
      if (c.showSender) {
         text(g, font, this.mod.shown(from), x, y + titleH, 0.7F * text, argb(alpha, this.mod.senderColor(from)));
      }

   }

   private void edge(class_332 g, float x, float y, float angle, Ping ping, String from, float alpha, float pop) {
      float size = Math.min(1.4F, (float)this.mod.config.pingSize / 100.0F) * 0.85F;
      alpha *= (float)this.mod.config.pingOpacity / 100.0F;
      int color = this.mod.pingColor(ping, from);
      this.icon(g, x, y, size * pop, ping, color, alpha);
      g.method_51448().pushMatrix();
      g.method_51448().translate(x, y);
      g.method_51448().scale(size, size);
      g.method_51448().rotate(angle);
      texture(g, TeamPing.id("textures/gui/arrow.png"), 11, -5, 10, 64, argb(alpha, color));
      g.method_51448().popMatrix();
   }

   private void icon(class_332 g, float x, float y, float scale, Ping ping, int color, float alpha) {
      PingType type = ping.type();
      class_1799 item = ItemIcons.get(ping.item());
      g.method_51448().pushMatrix();
      g.method_51448().translate(x, y);
      g.method_51448().scale(scale, scale);
      if (this.mod.config.pingBackground) {
         texture(g, TeamPing.id("textures/gui/badge.png"), -10, -10, 20, 64, argb(alpha, 16777215));
         if (item == null) {
            texture(g, this.icon(type), -7, -7, 14, 64, argb(alpha, this.tint(type, color)));
         } else {
            item(g, item, 0.8F * this.fade(alpha));
         }
      } else if (item != null) {
         item(g, item, 1.1F * this.fade(alpha));
      } else {
         texture(g, this.icon(type), -9, -9, 18, 64, argb(alpha, this.tint(type, color)));
      }

      g.method_51448().popMatrix();
   }

   private float fade(float alpha) {
      return Math.min(1.0F, alpha / ((float)this.mod.config.pingOpacity / 100.0F));
   }

   private static void item(class_332 g, class_1799 item, float scale) {
      g.method_51448().pushMatrix();
      g.method_51448().scale(scale, scale);
      g.method_51427(item, -8, -8);
      g.method_51448().popMatrix();
   }

   private static void text(class_332 g, class_327 font, String s, float x, float y, float scale, int color) {
      g.method_51448().pushMatrix();
      g.method_51448().translate(x, y);
      g.method_51448().scale(scale, scale);
      g.method_51433(font, s, -font.method_1727(s) / 2, 0, color, true);
      g.method_51448().popMatrix();
   }

   private void wheel(class_332 g, class_327 font) {
      int half = 75;
      int selected = this.mod.wheel.selected();
      g.method_51448().pushMatrix();
      g.method_51448().translate((float)g.method_51421() / 2.0F, (float)g.method_51443() / 2.0F);
      boolean emotes = this.mod.wheel.emotes();
      int n = this.mod.wheel.count();
      float textScale = n > 4 ? 0.6F : 0.75F;
      int textRoom = (int)((float)(n > 4 ? 40 : 66) / textScale);

      for(int i = 0; i < n; ++i) {
         Ping ping = emotes ? null : ((Wheel.Option)this.mod.wheel.options().get(i)).at((double)0.0F, (double)0.0F, (double)0.0F, "", "");
         String title = emotes ? Wheel.EMOTES[i].title : ((Wheel.Option)this.mod.wheel.options().get(i)).title();
         int color = emotes ? 4962559 : this.mod.pingColor(ping, "");
         boolean on = i == selected;
         double angle = (double)(i * 2) * Math.PI / (double)n;
         g.method_51448().pushMatrix();
         g.method_51448().rotate((float)angle);
         texture(g, TeamPing.id("textures/gui/wheel_" + n + ".png"), -half, -half, 150, 512, on ? argb(0.85F, color) : argb(0.72F, 1316380));
         g.method_51448().popMatrix();
         g.method_51448().pushMatrix();
         g.method_51448().translate((float)Math.sin(angle) * 53.0F, (float)(-Math.cos(angle)) * 53.0F);
         class_1799 item = emotes ? null : ItemIcons.get(ping.item());
         if (item != null) {
            g.method_51427(item, -8, -13);
         } else {
            class_2960 icon = emotes ? TeamPing.emoteIcon(Wheel.EMOTES[i]) : this.icon(ping.type());
            texture(g, icon, -9, -13, 18, 64, !on && !emotes ? argb(1.0F, this.tint(ping.type(), color)) : -1);
         }

         text(g, font, font.method_27523(title, textRoom), 0.0F, 6.0F, textScale, -1);
         g.method_51448().popMatrix();
      }

      if (selected >= 0 && n > 4) {
         text(g, font, ((Wheel.Option)this.mod.wheel.options().get(selected)).title(), 0.0F, (float)(half + 5), 1.0F, -1);
      }

      g.method_51448().popMatrix();
   }

   private void invite(class_332 g, class_327 font, String from) {
      String var10000 = this.mod.shown(from);
      String top = var10000 + " invited you to their team";
      var10000 = this.mod.acceptKey.method_16007().getString();
      String keys = "[" + var10000 + "] Accept    [" + this.mod.declineKey.method_16007().getString() + "] Decline";
      int w = Math.max(font.method_1727(top), font.method_1727(keys)) + 20;
      int x = (g.method_51421() - w) / 2;
      g.method_25294(x, 24, x + w, 58, -803989988);
      g.method_25294(x, 24, x + w, 26, -11814657);
      g.method_25300(font, top, g.method_51421() / 2, 31, -1);
      g.method_25300(font, keys, g.method_51421() / 2, 44, -4603184);
   }

   private int tint(PingType t, int color) {
      return this.mod.custom.icon((String)this.mod.config.pingIcons.get(t.name())) != null ? 16777215 : color;
   }

   private class_2960 icon(PingType t) {
      class_2960 own = this.mod.custom.icon((String)this.mod.config.pingIcons.get(t.name()));
      if (own != null) {
         return own;
      } else {
         String var10000 = t.name();
         return TeamPing.id("textures/gui/" + var10000.toLowerCase(Locale.ROOT) + ".png");
      }
   }

   private static void texture(class_332 g, class_2960 id, int x, int y, int size, int texture, int color) {
      g.method_25293(class_10799.field_56883, id, x, y, 0.0F, 0.0F, size, size, texture, texture, texture, texture, color);
   }

   static int argb(float alpha, int rgb) {
      return Math.round(alpha * 255.0F) << 24 | rgb & 16777215;
   }
}
