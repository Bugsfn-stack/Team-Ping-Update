package dev.noxcoded.teamping.core;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.BiConsumer;

public final class SendQueue {
   static final int COST = 20;
   static final int LIMIT = 140;
   static final int PING_MAX_AGE = 60;
   private final Deque<Item> pings = new ArrayDeque();
   private final Deque<Item> control = new ArrayDeque();
   private final BiConsumer<String, String> sink;
   private int heat;
   private long now;

   public SendQueue(BiConsumer<String, String> sink) {
      this.sink = sink;
   }

   public void ping(String to, String line) {
      this.pings.add(new Item(to, line, this.now));
   }

   public void control(String to, String line) {
      this.control.add(new Item(to, line, this.now));
   }

   public boolean hasRoomFor(int messages) {
      return this.heat + (this.pings.size() + messages) * 20 <= 140;
   }

   public void tick() {
      ++this.now;
      if (this.heat > 0) {
         --this.heat;
      }

      while(!this.pings.isEmpty() && this.now - ((Item)this.pings.peek()).at > 60L) {
         this.pings.poll();
      }

      while(this.heat + 20 <= 140) {
         Item i = this.pings.isEmpty() ? (Item)this.control.poll() : (Item)this.pings.poll();
         if (i == null) {
            return;
         }

         this.heat += 20;
         this.sink.accept(i.to, i.line);
      }

   }

   public void clear() {
      this.pings.clear();
      this.control.clear();
      this.heat = 0;
   }

   private static record Item(String to, String line, long at) {
   }
}
