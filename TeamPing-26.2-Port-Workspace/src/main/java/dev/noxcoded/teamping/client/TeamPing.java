package dev.noxcoded.teamping.client;

import com.mojang.authlib.GameProfile;
import dev.noxcoded.teamping.core.Emote;
import dev.noxcoded.teamping.core.Ping;
import dev.noxcoded.teamping.core.PingType;
import dev.noxcoded.teamping.core.SendQueue;
import dev.noxcoded.teamping.core.Team;
import dev.noxcoded.teamping.core.Wire;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.class_1109;
import net.minecraft.class_124;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_243;
import net.minecraft.class_2556;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_634;
import net.minecraft.class_638;
import net.minecraft.class_640;
import net.minecraft.class_742;
import net.minecraft.class_746;
import net.minecraft.class_239.class_240;
import net.minecraft.class_304.class_11900;
import net.minecraft.class_3675.class_307;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class TeamPing implements ClientModInitializer, Team.Out {
   public static final String ID = "teamping";
   public static final Logger LOG = LoggerFactory.getLogger("TeamPing");
   private static final int[] COLORS = new int[]{4962559, 6022013, 16757820, 13073919, 16743096, 5235670, 16769355};
   private static final int JOIN_DELAY = 60;
   private static final String FILE = "file:";
   private static final int PING_GAP = 15;
   private static TeamPing instance;
   public static final Set<String> TEST_ONLINE = new LinkedHashSet();
   public Config config;
   public Team team;
   public class_304 pingKey;
   public class_304 teamKey;
   public class_304 emoteKey;
   public class_304 streamerKey;
   public class_304 acceptKey;
   public class_304 declineKey;
   public final Markers markers = new Markers();
   public final Wheel wheel = new Wheel();
   public final Feed feed = new Feed();
   public final Custom custom = new Custom();
   public final Map<String, ActiveEmote> emotes = new HashMap();
   private final Map<String, Integer> totems = new HashMap();
   public final Hud hud = new Hud(this);
   private final SendQueue queue = new SendQueue(this::transmit);
   private final Deque<String> sentCodes = new ArrayDeque();
   private String server = "";
   private int ticks;
   private int lastPing = -15;
   private boolean warnedSender;

   public static TeamPing get() {
      return instance;
   }

   public static class_2960 id(String path) {
      return class_2960.method_60655("teamping", path);
   }

   public void onInitializeClient() {
      instance = this;
      this.config = Config.load();
      class_304.class_11900 category = class_11900.method_74698(id("main"));
      this.pingKey = key("ping", 82, category);
      this.teamKey = key("team", 79, category);
      this.emoteKey = key("emote", 66, category);
      this.streamerKey = key("streamer", -1, category);
      this.acceptKey = key("accept", 89, category);
      this.declineKey = key("decline", 78, category);
      ClientLifecycleEvents.CLIENT_STARTED.register((ClientLifecycleEvents.ClientStarted)(mc) -> this.custom.reload());
      ClientPlayConnectionEvents.JOIN.register((ClientPlayConnectionEvents.Join)(handler, sender, mc) -> mc.execute(() -> this.join(mc)));
      ClientPlayConnectionEvents.DISCONNECT.register((ClientPlayConnectionEvents.Disconnect)(handler, mc) -> mc.execute(this::leaveServer));
      ClientTickEvents.END_CLIENT_TICK.register(this::tick);
      ClientReceiveMessageEvents.ALLOW_CHAT.register((ClientReceiveMessageEvents.AllowChat)(message, signed, sender, params, time) -> this.allowChat(message, sender, params));
      ClientReceiveMessageEvents.ALLOW_GAME.register((ClientReceiveMessageEvents.AllowGame)(message, overlay) -> overlay || this.allowText(message.getString()));
      HudElementRegistry.addLast(id("hud"), this.hud);
   }

   private static class_304 key(String name, int code, class_304.class_11900 category) {
      return KeyBindingHelper.registerKeyBinding(new class_304("key.teamping." + name, class_307.field_1668, code, category));
   }

   private void join(class_310 mc) {
      this.server = mc.method_1558() != null ? mc.method_1558().field_3761 : "singleplayer";
      this.queue.clear();
      this.sentCodes.clear();
      this.clearScreen();
      this.totems.clear();
      this.ticks = 0;
      this.lastPing = -15;
      this.warnedSender = false;
      this.team = null;
      Team loaded = new Team(mc.method_53462().name(), this);
      loaded.restore(new ArrayList(this.config.team(this.server)));
      this.team = loaded;
   }

   private void leaveServer() {
      this.team = null;
      this.queue.clear();
      this.clearScreen();
      this.wheel.close();
   }

   private void clearScreen() {
      this.markers.clear();
      this.feed.clear();
      this.emotes.clear();
   }

   private void tick(class_310 mc) {
      if (this.team != null && mc.field_1724 != null && mc.field_1687 != null) {
         ++this.ticks;
         if (this.ticks >= 60) {
            if (this.ticks % 20 == 0) {
               this.team.online(this.onlineNames());
            }

            this.team.tick();
            this.queue.tick();
         }

         this.markers.tick();
         this.feed.tick();
         this.emotes.values().removeIf((e) -> ++e.age >= 70);

         while(this.streamerKey.method_1436()) {
            this.config.streamerMode = !this.config.streamerMode;
            this.config.save();
            this.actionBar("Streamer mode " + (this.config.streamerMode ? "on" : "off"));
         }

         while(this.teamKey.method_1436()) {
            if (mc.field_1755 == null) {
               mc.method_1507(new TeamScreen(this));
            }
         }

         String inviter = this.team.pendingInvite();

         while(this.acceptKey.method_1436()) {
            if (inviter != null) {
               this.team.accept(inviter);
            }
         }

         while(this.declineKey.method_1436()) {
            if (inviter != null) {
               this.team.decline(inviter);
            }
         }

         do {
            while(this.pingKey.method_1436()) {
            }
         } while(this.emoteKey.method_1436());

         this.wheel.tick(mc, this);
      }
   }

   public Collection<String> onlineNames() {
      Set<String> names = new LinkedHashSet(TEST_ONLINE);

      for(class_640 p : players()) {
         names.add(p.method_2966().name());
      }

      return names;
   }

   public static List<class_640> players() {
      List<class_640> list = new ArrayList();
      class_634 connection = class_310.method_1551().method_1562();
      if (connection == null) {
         return list;
      } else {
         for(class_640 p : connection.method_2880()) {
            if (Wire.validName(p.method_2966().name())) {
               list.add(p);
            }
         }

         return list;
      }
   }

   public void sendPing(Ping ping) {
      if (this.team != null && this.ticks - this.lastPing >= 15) {
         int targets = this.team.activeCount();
         if (!this.queue.hasRoomFor(targets)) {
            this.actionBar("Pinging too fast, wait a moment");
         } else {
            this.lastPing = this.ticks;
            this.team.ping(ping);
            this.show(class_310.method_1551().method_53462().name(), ping);
            this.sound(ping.type());
            if (targets == 0) {
               this.actionBar("Only you can see this: no teammates online");
            }

         }
      }
   }

   private void show(String from, Ping ping) {
      this.markers.add(from, ping, this.config.pingSeconds * 20, ground(new class_243(ping.x(), ping.y(), ping.z())));
   }

   private static class_243 ground(class_243 at) {
      class_310 mc = class_310.method_1551();
      class_3965 hit = mc.field_1687.method_17742(new class_3959(at.method_1031((double)0.0F, 0.1, (double)0.0F), at.method_1031((double)0.0F, (double)-6.0F, (double)0.0F), class_3960.field_17558, class_242.field_1348, mc.field_1724));
      return hit.method_17783() == class_240.field_1333 ? at : hit.method_17784();
   }

   public void sendEmote(Emote emote) {
      if (this.team != null && this.ticks - this.lastPing >= 15) {
         if (!this.queue.hasRoomFor(this.team.activeCount())) {
            this.actionBar("Too fast, wait a moment");
         } else {
            this.lastPing = this.ticks;
            this.team.emote(emote);
            this.showEmote(class_310.method_1551().method_53462().name(), emote);
         }
      }
   }

   public void emoted(String from, Emote emote) {
      if (this.config.showEmotes && !this.muted(from)) {
         this.showEmote(from, emote);
      }

   }

   private void showEmote(String from, Emote emote) {
      class_310 mc = class_310.method_1551();
      class_1297 e = player(from);
      Projection view = new Projection(mc, mc.method_22683().method_4486(), mc.method_22683().method_4502(), 1.0F);
      boolean firstPersonSelf = e == mc.field_1724 && mc.field_1690.method_31044().method_31034();
      if (e != null && !firstPersonSelf && Highlight.canMark(e) && view.onScreen(Hud.emoteSpot(e, 1.0F))) {
         this.emotes.put(from, new ActiveEmote(emote));
      } else {
         this.feed.add(emoteIcon(emote), this.shown(from) + ": " + emote.title, this.senderColor(from));
      }

   }

   public static class_2960 emoteIcon(Emote e) {
      String var10000 = e.name();
      return id("textures/gui/emote_" + var10000.toLowerCase(Locale.ROOT) + ".png");
   }

   public static class_1297 player(String name) {
      class_638 level = class_310.method_1551().field_1687;
      if (level == null) {
         return null;
      } else {
         for(class_742 p : level.method_18456()) {
            if (p.method_7334().name().equals(name)) {
               return p;
            }
         }

         return null;
      }
   }

   public boolean muted(String name) {
      return this.config.muted.contains(Wire.key(name));
   }

   public void toggleMute(String name) {
      String k = Wire.key(name);
      if (!this.config.muted.remove(k)) {
         this.config.muted.add(k);
      }

      this.config.save();
   }

   public void entityEvent(class_1297 entity, byte event) {
      if (this.team != null && entity instanceof class_1657 p) {
         Team.Member m = this.team.get(p.method_7334().name());
         if (m != null && m.active()) {
            if (event == 3) {
               this.totems.remove(m.name);
            } else if (event == 35) {
               int n = (Integer)this.totems.merge(m.name, 1, Integer::sum);
               if (this.config.totemAlerts) {
                  Feed var10000 = this.feed;
                  class_1799 var10001 = new class_1799(class_1802.field_8288);
                  String var10002 = this.shown(m.name);
                  var10000.add(var10001, var10002 + " popped a totem" + (n > 1 ? " (" + n + ")" : ""), color(m));
               }
            }

         }
      }
   }

   public void saveSquad(String name) {
      if (this.team != null && !name.isEmpty() && !this.team.members().isEmpty()) {
         List<String> names = new ArrayList();

         for(Team.Member m : this.team.members()) {
            names.add(m.name);
         }

         this.config.squads.put(name, names);
         this.config.save();
      }
   }

   public void inviteSquad(String name) {
      List<String> names = (List)this.config.squads.get(name);
      if (this.team != null && names != null) {
         Set<String> here = new HashSet();

         for(String n : this.onlineNames()) {
            here.add(Wire.key(n));
         }

         List<String> missing = new ArrayList();

         for(String n : names) {
            if (!n.equalsIgnoreCase(class_310.method_1551().method_53462().name()) && this.team.get(n) == null) {
               if (here.contains(Wire.key(n))) {
                  this.team.invite(n);
               } else {
                  missing.add(n);
               }
            }
         }

         if (!missing.isEmpty()) {
            this.notice("Not online: " + String.join(", ", missing));
         }

      }
   }

   public String shown(String name) {
      if (!this.config.streamerMode) {
         return name;
      } else if (name.equalsIgnoreCase(class_310.method_1551().method_53462().name())) {
         return "You";
      } else {
         Team.Member m = this.team == null ? null : this.team.get(name);
         return m == null ? "A player" : "Teammate " + (m.color + 1);
      }
   }

   private String hideNames(String text, Collection<String> names) {
      for(String n : names) {
         text = text.replaceAll("(?<![A-Za-z0-9_])" + Pattern.quote(n) + "(?![A-Za-z0-9_])", this.shown(n));
      }

      return text;
   }

   public void actionBar(String text) {
      class_746 player = class_310.method_1551().field_1724;
      if (player != null) {
         player.method_7353(class_2561.method_43470(text), true);
      }

   }

   public void sound(PingType type) {
      if (this.config.volume > 0) {
         float var10000;
         switch (type) {
            case ENEMY -> var10000 = 0.7F;
            case HELP -> var10000 = 0.5F;
            case LOOT -> var10000 = 1.6F;
            default -> var10000 = 1.2F;
         }

         float pitch = var10000;
         float volume = (float)this.config.volume / 100.0F;
         if (!this.config.sound.startsWith("file:") || !this.custom.play(this.config.sound.substring("file:".length()), volume)) {
            class_310.method_1551().method_1483().method_4873(class_1109.method_4757(Sounds.of(this.config.sound).event(), pitch, volume));
         }
      }
   }

   public void nextSound() {
      List<String> all = new ArrayList();

      for(Sounds s : Sounds.values()) {
         all.add(s.name());
      }

      for(String f : this.custom.soundNames()) {
         all.add("file:" + f);
      }

      this.config.sound = (String)all.get((all.indexOf(this.config.sound) + 1) % all.size());
   }

   public String soundTitle() {
      return this.config.sound.startsWith("file:") ? this.config.sound.substring("file:".length()) : Sounds.of(this.config.sound).title;
   }

   public static int color(Team.Member m) {
      return (Integer)instance.config.playerColors.getOrDefault(Wire.key(m.name), COLORS[m.color % COLORS.length]);
   }

   public int senderColor(String name) {
      Team.Member m = this.team == null ? null : this.team.get(name);
      return m == null ? this.config.myColor : color(m);
   }

   public int pingColor(Ping ping, String sender) {
      return ping.isCustom() && !this.config.colorByPlayer ? ping.color() : this.pingColor(ping.type(), sender);
   }

   public int pingColor(PingType type, String sender) {
      int c = this.config.colorByPlayer ? 0 : this.config.pingColor(type);
      return c == 0 ? this.senderColor(sender) : c;
   }

   private void transmit(String to, String line) {
      class_634 connection = class_310.method_1551().method_1562();
      if (connection != null) {
         Wire.Msg m = Wire.decode(line);
         this.sentCodes.add(m.nonce());
         if (this.sentCodes.size() > 100) {
            this.sentCodes.poll();
         }

         connection.method_45730(this.config.messageCommand + " " + to + " " + line);
      }
   }

   private boolean allowChat(class_2561 message, GameProfile sender, class_2556.class_7602 params) {
      String text = message.getString();
      Wire.Msg m = Wire.decode(text);
      if (m != null && this.team != null) {
         if (this.sentCodes.contains(m.nonce())) {
            return false;
         } else if (sender == null) {
            return this.allowText(text);
         } else if (!params.comp_919().method_40225(class_2556.field_39799)) {
            return true;
         } else {
            this.team.receive(sender.name(), m);
            return false;
         }
      } else {
         return true;
      }
   }

   private boolean allowText(String text) {
      Wire.Msg m = Wire.decode(text);
      if (m != null && this.team != null) {
         if (this.sentCodes.contains(m.nonce())) {
            return false;
         } else {
            String self = class_310.method_1551().method_53462().name();
            if (!m.to().equalsIgnoreCase(self)) {
               return true;
            } else {
               String from = Wire.senderFrom(m.prefix(), this.onlineNames(), self);
               if (from != null) {
                  this.team.receive(from, m);
               } else if (!this.warnedSender) {
                  this.warnedSender = true;
                  this.notice("Got a team message but couldn't tell who sent it. This server may be using nicknames.");
               }

               return false;
            }
         }
      } else {
         return true;
      }
   }

   public void control(String to, String line) {
      this.queue.control(to, line);
   }

   public void ping(String to, String line) {
      this.queue.ping(to, line);
   }

   public void notice(String text) {
      class_746 player = class_310.method_1551().field_1724;
      if (player != null) {
         if (this.config.streamerMode) {
            Set<String> names = new LinkedHashSet(this.onlineNames());
            if (this.team != null) {
               for(Team.Member m : this.team.members()) {
                  names.add(m.name);
               }
            }

            for(List<String> squad : this.config.squads.values()) {
               names.addAll(squad);
            }

            text = this.hideNames(text, names);
         }

         player.method_7353(class_2561.method_43470("[Team] ").method_27692(class_124.field_1075).method_10852(class_2561.method_43470(text).method_27692(class_124.field_1068)), false);
      }
   }

   public void pinged(String from, Ping ping) {
      if (!this.muted(from)) {
         this.show(from, ping);
         this.sound(ping.type());
      }
   }

   public void changed() {
      if (this.team != null) {
         List<String> names = new ArrayList();

         for(Team.Member m : this.team.members()) {
            names.add(m.name);
         }

         this.config.teams.put(this.server, names);
         this.config.save();
      }
   }

   public static final class ActiveEmote {
      public static final int LIFE = 70;
      public final Emote emote;
      public int age;

      ActiveEmote(Emote emote) {
         this.emote = emote;
      }
   }
}
