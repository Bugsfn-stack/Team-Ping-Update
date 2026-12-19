package dev.noxcoded.teamping.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import dev.noxcoded.teamping.core.PingType;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
   private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().create();
   private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("teamping.json");
   public boolean outlines = true;
   public boolean throughWalls = true;
   public boolean coloredNames = true;
   public int pingSeconds = 8;
   public int pingSize = 100;
   public int pingOpacity = 100;
   public int volume = 100;
   public String sound;
   public boolean shrinkFar;
   public boolean pingBackground;
   public boolean showSender;
   public boolean showDistance;
   public boolean edgeArrows;
   public boolean colorByPlayer;
   public int myColor;
   public String animation;
   public Map<String, String> pingIcons;
   public boolean showEmotes;
   public boolean totemAlerts;
   public boolean streamerMode;
   public Map<String, Integer> pingColors;
   public Map<String, Integer> playerColors;
   public Set<String> muted;
   public Map<String, List<String>> squads;
   public List<CustomPing> customPings;
   public Set<String> hiddenPings;
   public String messageCommand;
   public Map<String, List<String>> teams;

   public Config() {
      this.sound = Sounds.DING.name();
      this.shrinkFar = true;
      this.pingBackground = true;
      this.showSender = true;
      this.showDistance = true;
      this.edgeArrows = true;
      this.colorByPlayer = false;
      this.myColor = 16777215;
      this.animation = Effects.Style.BEAM.name();
      this.pingIcons = new HashMap();
      this.showEmotes = true;
      this.totemAlerts = true;
      this.streamerMode = false;
      this.pingColors = new HashMap();
      this.playerColors = new HashMap();
      this.muted = new HashSet();
      this.squads = new LinkedHashMap();
      this.customPings = new ArrayList();
      this.hiddenPings = new HashSet();
      this.messageCommand = "msg";
      this.teams = new HashMap();
   }

   public static Config load() {
      try {
         if (Files.exists(FILE, new LinkOption[0])) {
            Config c = (Config)GSON.fromJson(Files.readString(FILE), Config.class);
            if (c != null) {
               if (c.teams == null) {
                  c.teams = new HashMap();
               }

               if (c.messageCommand == null || !c.messageCommand.matches("[A-Za-z0-9_:-]{1,32}")) {
                  c.messageCommand = "msg";
               }

               if (c.sound == null) {
                  c.sound = Sounds.DING.name();
               }

               if (c.pingIcons == null) {
                  c.pingIcons = new HashMap();
               }

               if (c.customPings == null) {
                  c.customPings = new ArrayList();
               }

               if (c.hiddenPings == null) {
                  c.hiddenPings = new HashSet();
               }

               c.customPings.removeIf((p) -> p == null || !p.valid());
               if (c.muted == null) {
                  c.muted = new HashSet();
               }

               if (c.squads == null) {
                  c.squads = new LinkedHashMap();
               }

               c.squads.values().removeIf((l) -> l == null);
               if (c.pingColors == null) {
                  c.pingColors = new HashMap();
               }

               if (c.playerColors == null) {
                  c.playerColors = new HashMap();
               }

               c.pingSeconds = Math.clamp((long)c.pingSeconds, 2, 30);
               c.pingSize = Math.clamp((long)c.pingSize, 50, 200);
               c.pingOpacity = Math.clamp((long)c.pingOpacity, 20, 100);
               c.volume = Math.clamp((long)c.volume, 0, 100);
               return c;
            }
         }
      } catch (JsonParseException | IOException e) {
         TeamPing.LOG.warn("Could not read {}, using defaults", FILE, e);
      }

      return new Config();
   }

   public void resetLooks() {
      Config d = new Config();
      this.outlines = d.outlines;
      this.throughWalls = d.throughWalls;
      this.coloredNames = d.coloredNames;
      this.pingSeconds = d.pingSeconds;
      this.pingSize = d.pingSize;
      this.pingOpacity = d.pingOpacity;
      this.volume = d.volume;
      this.sound = d.sound;
      this.shrinkFar = d.shrinkFar;
      this.pingBackground = d.pingBackground;
      this.showSender = d.showSender;
      this.showDistance = d.showDistance;
      this.edgeArrows = d.edgeArrows;
      this.colorByPlayer = d.colorByPlayer;
      this.myColor = d.myColor;
      this.animation = d.animation;
      this.showEmotes = d.showEmotes;
      this.totemAlerts = d.totemAlerts;
      this.pingIcons.clear();
      this.pingColors.clear();
      this.playerColors.clear();
   }

   public int pingColor(PingType t) {
      return (Integer)this.pingColors.getOrDefault(t.name(), t.color);
   }

   public List<Wheel.Option> wheel() {
      List<Wheel.Option> list = new ArrayList();

      for(PingType t : Wheel.PINGS) {
         if (!this.hiddenPings.contains(t.name())) {
            list.add(new Wheel.Option(t, (CustomPing)null));
         }
      }

      for(CustomPing p : this.customPings) {
         list.add(new Wheel.Option(PingType.HERE, p));
      }

      return list.size() > 8 ? list.subList(0, 8) : list;
   }

   public List<String> team(String server) {
      List<String> l = (List)this.teams.get(server);
      return (List<String>)(l == null ? new ArrayList() : l);
   }

   public void save() {
      try {
         Files.createDirectories(FILE.getParent());
         Files.writeString(FILE, GSON.toJson(this));
      } catch (IOException e) {
         TeamPing.LOG.warn("Could not save {}", FILE, e);
      }

   }
}
