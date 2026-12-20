package dev.noxcoded.teamping.client;

import dev.noxcoded.teamping.core.Ping;
import dev.noxcoded.teamping.core.PingScale;
import dev.noxcoded.teamping.core.PingType;
import java.util.Locale;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class Hud implements HudElement {
   private static final int ICON_TEXTURE = 64;
   private static final int WHEEL_TEXTURE = 512;
   private static final int WHEEL_SIZE = 150;
   private static final int EDGE = 22;
   private final TeamPing mod;

   public Hud(TeamPing mod) {
      this.mod = mod;
   }

   public void extractRenderState(GuiGraphicsExtractor g, DeltaTracker delta) {
      Minecraft mc = Minecraft.getInstance();
      if (this.mod.team != null && mc.player != null && mc.level != null) {
         float partial = delta.getGameTimeDeltaPartialTick(false);
         String dimension = mc.level.dimension().identifier().toString();
         Projection view = new Projection(mc, g, partial);
         Effects.Style style = Effects.Style.of(this.mod.config.animation);

         for(Markers.Marker m : this.mod.markers.all()) {
            if (m.ping.dimension().equals(dimension)) {
               Effects.world(g, view, style, new Vec3(m.ping.x(), m.ping.y(), m.ping.z()), m.ground, (float)m.age + partial, this.mod.pingColor(m.ping, m.from), alpha(m, partial) * (float)this.mod.config.pingOpacity / 100.0F);
            }
         }

         for(Markers.Marker m : this.mod.markers.all()) {
            if (m.ping.dimension().equals(dimension)) {
               this.marker(g, mc, view, m, partial);
            }
         }

         this.mod.emotes.forEach((name, e) -> this.emote(g, view, name, e, partial));
         this.feed(g, mc.font, partial);
         if (this.mod.wheel.open()) {
            this.wheel(g, mc.font);
         }

         String inviter = this.mod.team.pendingInvite();
         if (inviter != null && mc.gui.screen() == null) {
            this.invite(g, mc.font, inviter);
         }

      }
   }

   private static float alpha(Markers.Marker m, float partial) {
      return Math.max(0.05F, Math.min(1.0F, ((float)(m.life - m.age) - partial) / 15.0F));
   }

   private void marker(GuiGraphicsExtractor g, Minecraft mc, Projection view, Markers.Marker m, float partial) {
      Vec3 at = new Vec3(m.ping.x(), m.ping.y(), m.ping.z());
      boolean behind = view.behind(at);
      double[] offset = view.offset(at);
      double w = (double)g.guiWidth() / (double)2.0F;
      double h = (double)g.guiHeight() / (double)2.0F;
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
         this.draw(g, mc.font, x, y, m.ping, m.from, view.distance(at), alpha(m, partial), pop, age);
      }

   }

   static Vec3 emoteSpot(Entity e, float partial) {
      return e.getPosition(partial).add((double)0.0F, (double)e.getBbHeight() + (double)0.75F, (double)0.0F);
   }

   private void emote(GuiGraphicsExtractor g, Projection view, String name, TeamPing.ActiveEmote e, float partial) {
      Entity who = TeamPing.player(name);
      if (who != null && Highlight.canMark(who)) {
         if (who != Minecraft.getInstance().player || !Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            Vec3 spot = emoteSpot(who, partial);
            float[] p = view.point(spot);
            if (p != null) {
               float age = (float)e.age + partial;
               float size = PingScale.icon(view.distance(spot), true) * (float)this.mod.config.pingSize / 100.0F * Math.min(1.0F, age / 4.0F);
               float alpha = Math.min(1.0F, (70.0F - age) / 12.0F);
               g.pose().pushMatrix();
               g.pose().translate(p[0], p[1] - (16.0F + Math.min(10.0F, age * 0.5F) + 1.5F * (float)Math.sin((double)(age * 0.2F))) * size);
               g.pose().scale(size, size);
               g.pose().rotate(0.12F * (float)Math.sin((double)(age * 0.25F)));
               texture(g, TeamPing.emoteIcon(e.emote), -14, -14, 28, 64, argb(Math.max(0.02F, alpha), 16777215));
               g.pose().popMatrix();
            }
         }
      }
   }

   private void feed(GuiGraphicsExtractor g, Font font, float partial) {
      int y = g.guiHeight() / 4;

      for(Feed.Entry e : this.mod.feed.all()) {
         float age = (float)e.age + partial;
         float alpha = Math.max(0.05F, Math.min(1.0F, (80.0F - age) / 12.0F));
         float slide = age < 5.0F ? (5.0F - age) * -20.0F : 0.0F;
         int w = font.width(e.text) + 30;
         g.pose().pushMatrix();
         g.pose().translate(slide, (float)y);
         g.fill(4, 0, 4 + w, 20, argb(alpha * 0.8F, 1316380));
         g.fill(4, 0, 6, 20, argb(alpha, e.color));
         if (e.item != null) {
            g.item(e.item, 8, 2);
         } else {
            texture(g, e.icon, 8, 2, 16, 64, argb(alpha, 16777215));
         }

         g.text(font, e.text, 28, 6, argb(alpha, 16777215), true);
         g.pose().popMatrix();
         y += 22;
      }

   }

   void draw(GuiGraphicsExtractor g, Font font, float x, float y, Ping ping, String from, double distance, float alpha, float pop, float age) {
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

   private void edge(GuiGraphicsExtractor g, float x, float y, float angle, Ping ping, String from, float alpha, float pop) {
      float size = Math.min(1.4F, (float)this.mod.config.pingSize / 100.0F) * 0.85F;
      alpha *= (float)this.mod.config.pingOpacity / 100.0F;
      int color = this.mod.pingColor(ping, from);
      this.icon(g, x, y, size * pop, ping, color, alpha);
      g.pose().pushMatrix();
      g.pose().translate(x, y);
      g.pose().scale(size, size);
      g.pose().rotate(angle);
      texture(g, TeamPing.id("textures/gui/arrow.png"), 11, -5, 10, 64, argb(alpha, color));
      g.pose().popMatrix();
   }

   private void icon(GuiGraphicsExtractor g, float x, float y, float scale, Ping ping, int color, float alpha) {
      PingType type = ping.type();
      ItemStack item = ItemIcons.get(ping.item());
      g.pose().pushMatrix();
      g.pose().translate(x, y);
      g.pose().scale(scale, scale);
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

      g.pose().popMatrix();
   }

   private float fade(float alpha) {
      return Math.min(1.0F, alpha / ((float)this.mod.config.pingOpacity / 100.0F));
   }

   private static void item(GuiGraphicsExtractor g, ItemStack item, float scale) {
      g.pose().pushMatrix();
      g.pose().scale(scale, scale);
      g.item(item, -8, -8);
      g.pose().popMatrix();
   }

   private static void text(GuiGraphicsExtractor g, Font font, String s, float x, float y, float scale, int color) {
      g.pose().pushMatrix();
      g.pose().translate(x, y);
      g.pose().scale(scale, scale);
      g.text(font, s, -font.width(s) / 2, 0, color, true);
      g.pose().popMatrix();
   }

   private void wheel(GuiGraphicsExtractor g, Font font) {
      int half = 75;
      int selected = this.mod.wheel.selected();
      g.pose().pushMatrix();
      g.pose().translate((float)g.guiWidth() / 2.0F, (float)g.guiHeight() / 2.0F);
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
         g.pose().pushMatrix();
         g.pose().rotate((float)angle);
         texture(g, TeamPing.id("textures/gui/wheel_" + n + ".png"), -half, -half, 150, 512, on ? argb(0.85F, color) : argb(0.72F, 1316380));
         g.pose().popMatrix();
         g.pose().pushMatrix();
         g.pose().translate((float)Math.sin(angle) * 53.0F, (float)(-Math.cos(angle)) * 53.0F);
         ItemStack item = emotes ? null : ItemIcons.get(ping.item());
         if (item != null) {
            g.item(item, -8, -13);
         } else {
            Identifier icon = emotes ? TeamPing.emoteIcon(Wheel.EMOTES[i]) : this.icon(ping.type());
            texture(g, icon, -9, -13, 18, 64, !on && !emotes ? argb(1.0F, this.tint(ping.type(), color)) : -1);
         }

         text(g, font, font.plainSubstrByWidth(title, textRoom), 0.0F, 6.0F, textScale, -1);
         g.pose().popMatrix();
      }

      if (selected >= 0 && n > 4) {
         text(g, font, ((Wheel.Option)this.mod.wheel.options().get(selected)).title(), 0.0F, (float)(half + 5), 1.0F, -1);
      }

      g.pose().popMatrix();
   }

   private void invite(GuiGraphicsExtractor g, Font font, String from) {
      String var10000 = this.mod.shown(from);
      String top = var10000 + " invited you to their team";
      var10000 = this.mod.acceptKey.getTranslatedKeyMessage().getString();
      String keys = "[" + var10000 + "] Accept    [" + this.mod.declineKey.getTranslatedKeyMessage().getString() + "] Decline";
      int w = Math.max(font.width(top), font.width(keys)) + 20;
      int x = (g.guiWidth() - w) / 2;
      g.fill(x, 24, x + w, 58, -803989988);
      g.fill(x, 24, x + w, 26, -11814657);
      g.drawCenteredString(font, top, g.guiWidth() / 2, 31, -1);
      g.drawCenteredString(font, keys, g.guiWidth() / 2, 44, -4603184);
   }

   private int tint(PingType t, int color) {
      return this.mod.custom.icon((String)this.mod.config.pingIcons.get(t.name())) != null ? 16777215 : color;
   }

   private Identifier icon(PingType t) {
      Identifier own = this.mod.custom.icon((String)this.mod.config.pingIcons.get(t.name()));
      if (own != null) {
         return own;
      } else {
         String var10000 = t.name();
         return TeamPing.id("textures/gui/" + var10000.toLowerCase(Locale.ROOT) + ".png");
      }
   }

   private static void texture(GuiGraphicsExtractor g, Identifier id, int x, int y, int size, int texture, int color) {
      g.blit(RenderPipelines.GUI_TEXTURED, id, x, y, 0.0F, 0.0F, size, size, texture, texture, texture, texture, color);
   }

   static int argb(float alpha, int rgb) {
      return Math.round(alpha * 255.0F) << 24 | rgb & 16777215;
   }
}
