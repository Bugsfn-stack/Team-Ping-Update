package dev.noxcoded.teamping.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class Team {
   public static final int MAX_TEAMMATES = 7;
   static final int INVITE_TICKS = 1200;
   static final int STRANGER_TICKS = 160;
   static final int REJECT_GAP = 200;
   static final int INVITE_GAP = 100;
   static final int RETRY_TICKS = 600;
   static final int MAX_HELLOS = 4;
   private final String self;
   private final Out out;
   private final Map<String, Member> members = new LinkedHashMap();
   private final Map<String, Long> sentInvites = new LinkedHashMap();
   private final Map<String, Long> gotInvites = new LinkedHashMap();
   private final Map<String, String> inviteNames = new HashMap();
   private final Map<String, Long> lastInvite = new HashMap();
   private final Map<String, Long> strangers = new HashMap();
   private final Map<String, Long> lastReject = new HashMap();
   private long now;

   public Team(String self, Out out) {
      this.self = self;
      this.out = out;
   }

   public void restore(Collection<String> saved) {
      for(String n : saved) {
         if (Wire.validName(n)) {
            this.add(n);
         }
      }

   }

   public void invite(String name) {
      String k = Wire.key(name);
      if (Wire.validName(name) && !k.equals(Wire.key(this.self)) && !this.members.containsKey(k)) {
         if (this.gotInvites.containsKey(k)) {
            this.accept(name);
         } else if (!this.sentInvites.containsKey(k)) {
            if (this.members.size() >= 7) {
               this.out.notice("Your team is full");
            } else {
               this.sentInvites.put(k, this.now + 1200L);
               this.inviteNames.put(k, name);
               this.send(name, 'I');
               this.out.notice("Invited " + name);
            }
         }
      }
   }

   public void accept(String name) {
      String k = Wire.key(name);
      if (this.gotInvites.remove(k) != null) {
         Member m = this.add(name);
         if (m == null) {
            this.out.notice("Your team is full");
            this.send(name, 'N');
         } else {
            this.confirm(m);
            this.send(name, 'A');
            this.out.notice("You teamed up with " + name);
         }
      }
   }

   public void decline(String name) {
      if (this.gotInvites.remove(Wire.key(name)) != null) {
         this.send(name, 'N');
      }

   }

   public void remove(String name) {
      Member m = (Member)this.members.remove(Wire.key(name));
      if (m != null) {
         if (m.online) {
            this.send(m.name, 'R');
         }

         this.out.notice("Removed " + m.name);
         this.out.changed();
      }
   }

   public void leave() {
      for(Member m : new ArrayList<>(this.members.values())) {
         if (m.online) {
            this.send(m.name, 'R');
         }
      }

      this.members.clear();
      this.out.notice("You left the team");
      this.out.changed();
   }

   public int ping(Ping p) {
      int n = 0;

      for(Member m : this.members.values()) {
         if (m.active()) {
            this.out.ping(m.name, Wire.encode(m.name, 'P', p.toArgs()));
            ++n;
         }
      }

      return n;
   }

   public int emote(Emote e) {
      int n = 0;

      for(Member m : this.members.values()) {
         if (m.active()) {
            this.out.ping(m.name, Wire.encode(m.name, 'E', String.valueOf(e.code)));
            ++n;
         }
      }

      return n;
   }

   public void receive(String from, Wire.Msg msg) {
      if (Wire.validName(from) && !Wire.key(from).equals(Wire.key(this.self)) && msg.to().equalsIgnoreCase(this.self)) {
         String k = Wire.key(from);
         Member m = (Member)this.members.get(k);
         switch (msg.type()) {
            case 'A':
               if (m != null) {
                  this.confirm(m);
               } else if (this.sentInvites.containsKey(k)) {
                  this.joined(from);
               } else {
                  this.reject(from);
               }
            case 'B':
            case 'C':
            case 'D':
            case 'F':
            case 'G':
            case 'J':
            case 'L':
            case 'O':
            case 'Q':
            default:
               break;
            case 'E':
               if (m == null || !m.confirmed || msg.args().isEmpty()) {
                  return;
               }

               Emote e = Emote.byCode((String)msg.args().get(0));
               if (e != null) {
                  this.out.emoted(m.name, e);
               }
               break;
            case 'H':
               if (m != null) {
                  this.confirm(m);
                  this.send(from, 'K');
               } else {
                  this.strangers.putIfAbsent(k, this.now + 160L);
                  this.inviteNames.put(k, from);
               }
               break;
            case 'I':
               if (m != null) {
                  this.confirm(m);
                  this.send(from, 'A');
               } else if (this.sentInvites.containsKey(k)) {
                  this.joined(from);
                  this.send(from, 'A');
               } else if (!this.gotInvites.containsKey(k) && this.due(this.lastInvite, k, 100)) {
                  this.gotInvites.put(k, this.now + 1200L);
                  this.inviteNames.put(k, from);
                  this.out.notice(from + " invited you to their team");
               }
               break;
            case 'K':
               if (m != null) {
                  this.confirm(m);
               }
               break;
            case 'M':
               if (m == null || !m.confirmed || msg.args().isEmpty()) {
                  return;
               }

               String other = (String)msg.args().get(0);
               String ok = Wire.key(other);
               if (!Wire.validName(other) || ok.equals(Wire.key(this.self)) || this.members.containsKey(ok)) {
                  return;
               }

               Member o = this.add(other);
               if (o == null) {
                  return;
               }

               o.online = true;
               this.out.notice(m.name + " added " + other + " to the team");
               if (this.strangers.remove(ok) != null) {
                  this.confirm(o);
                  this.send(other, 'K');
               } else {
                  this.hello(o);
               }
               break;
            case 'N':
               if (this.sentInvites.remove(k) != null) {
                  this.out.notice(from + " declined your invite");
               }
               break;
            case 'P':
               if (m == null || !m.confirmed) {
                  return;
               }

               Ping p = Ping.fromArgs(msg.args());
               if (p != null) {
                  this.out.pinged(m.name, p);
               }
               break;
            case 'R':
               if (m != null) {
                  this.members.remove(k);
                  this.out.notice(m.name + " is no longer on your team");
                  this.out.changed();
               }
         }

      }
   }

   public void online(Collection<String> names) {
      Set<String> keys = new HashSet();

      for(String n : names) {
         keys.add(Wire.key(n));
      }

      for(Member m : this.members.values()) {
         boolean is = keys.contains(Wire.key(m.name));
         if (is && !m.online) {
            m.online = true;
            m.hellos = 0;
            m.nextHello = this.now;
         } else if (!is && m.online) {
            m.online = false;
            m.confirmed = false;
         }
      }

   }

   public void tick() {
      ++this.now;

      for(Member m : this.members.values()) {
         if (m.online && !m.confirmed && m.hellos < 4 && this.now >= m.nextHello) {
            this.hello(m);
         }
      }

      Iterator<Map.Entry<String, Long>> it = this.sentInvites.entrySet().iterator();

      while(it.hasNext()) {
         Map.Entry<String, Long> e = (Map.Entry)it.next();
         if (this.now >= (Long)e.getValue()) {
            it.remove();
            Out var10000 = this.out;
            String var10001 = (String)this.inviteNames.getOrDefault(e.getKey(), (String)e.getKey());
            var10000.notice("No answer from " + var10001 + " (do they have the mod?)");
         }
      }

      this.gotInvites.values().removeIf((t) -> this.now >= t);
      List<String> no = new ArrayList();
      this.strangers.entrySet().removeIf((ex) -> this.now >= (Long)ex.getValue() && no.add((String)this.inviteNames.getOrDefault(ex.getKey(), (String)ex.getKey())));
      no.forEach(this::reject);
   }

   public Member get(String name) {
      return (Member)this.members.get(Wire.key(name));
   }

   public Collection<Member> members() {
      return this.members.values();
   }

   public int activeCount() {
      int n = 0;

      for(Member m : this.members.values()) {
         if (m.active()) {
            ++n;
         }
      }

      return n;
   }

   public boolean invited(String name) {
      return this.sentInvites.containsKey(Wire.key(name));
   }

   public String pendingInvite() {
      Iterator var1 = this.gotInvites.keySet().iterator();
      if (var1.hasNext()) {
         String k = (String)var1.next();
         return (String)this.inviteNames.getOrDefault(k, k);
      } else {
         return null;
      }
   }

   public boolean hasInviteFrom(String name) {
      return this.gotInvites.containsKey(Wire.key(name));
   }

   private void joined(String name) {
      String k = Wire.key(name);
      this.sentInvites.remove(k);
      this.gotInvites.remove(k);
      List<Member> before = new ArrayList<>(this.members.values());
      Member m = this.add(name);
      if (m == null) {
         this.out.notice("Your team is full");
         this.send(name, 'R');
      } else {
         this.confirm(m);
         this.out.notice(name + " joined your team");

         for(Member o : before) {
            if (o.active()) {
               this.send(o.name, 'M', name);
               this.send(name, 'M', o.name);
            }
         }

      }
   }

   private Member add(String name) {
      Member old = (Member)this.members.get(Wire.key(name));
      if (old != null) {
         return old;
      } else if (this.members.size() >= 7) {
         return null;
      } else {
         boolean[] used = new boolean[7];

         for(Member m : this.members.values()) {
            used[m.color] = true;
         }

         int c;
         for(c = 0; used[c]; ++c) {
         }

         Member m = new Member(name, c);
         this.members.put(Wire.key(name), m);
         this.out.changed();
         return m;
      }
   }

   private void confirm(Member m) {
      m.online = true;
      m.confirmed = true;
   }

   private void hello(Member m) {
      ++m.hellos;
      m.nextHello = this.now + 600L;
      this.send(m.name, 'H');
   }

   private void reject(String name) {
      if (this.due(this.lastReject, Wire.key(name), 200)) {
         this.send(name, 'R');
      }

   }

   private boolean due(Map<String, Long> times, String k, int gap) {
      Long t = (Long)times.get(k);
      if (t != null && this.now - t < (long)gap) {
         return false;
      } else {
         times.put(k, this.now);
         return true;
      }
   }

   private void send(String to, char type, String... args) {
      this.out.control(to, Wire.encode(to, type, args));
   }

   public static final class Member {
      public final String name;
      public final int color;
      boolean confirmed;
      boolean online;
      int hellos;
      long nextHello;

      Member(String name, int color) {
         this.name = name;
         this.color = color;
      }

      public boolean active() {
         return this.confirmed && this.online;
      }

      public boolean online() {
         return this.online;
      }
   }

   public interface Out {
      void control(String var1, String var2);

      void ping(String var1, String var2);

      void notice(String var1);

      void pinged(String var1, Ping var2);

      void emoted(String var1, Emote var2);

      void changed();
   }
}
