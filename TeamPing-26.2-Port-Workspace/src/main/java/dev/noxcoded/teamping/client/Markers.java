package dev.noxcoded.teamping.client;

import dev.noxcoded.teamping.core.Ping;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_243;

public final class Markers {
   private static final int PER_PLAYER = 3;
   private final List<Marker> list = new ArrayList();

   public void add(String from, Ping ping, int life, class_243 ground) {
      int mine = 0;

      for(int i = this.list.size() - 1; i >= 0; --i) {
         if (((Marker)this.list.get(i)).from.equals(from)) {
            ++mine;
            if (mine >= 3) {
               this.list.remove(i);
            }
         }
      }

      this.list.add(new Marker(from, ping, life, ground));
   }

   public void tick() {
      for(Marker m : this.list) {
         ++m.age;
      }

      this.list.removeIf((mx) -> mx.age >= mx.life);
   }

   public List<Marker> all() {
      return this.list;
   }

   public void clear() {
      this.list.clear();
   }

   public static final class Marker {
      public final String from;
      public final Ping ping;
      public final int life;
      public int age;
      public final class_243 ground;

      Marker(String from, Ping ping, int life, class_243 ground) {
         this.ground = ground;
         this.from = from;
         this.ping = ping;
         this.life = life;
      }
   }
}
