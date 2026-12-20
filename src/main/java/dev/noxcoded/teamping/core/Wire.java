package dev.noxcoded.teamping.core;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Wire {
   private static final Pattern TOKEN = Pattern.compile("\\[tp1;([a-z0-9]{6});([A-Za-z0-9_]{1,16});([A-Z])((?:;[^;\\[\\]]*)*)\\]");
   private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_]{1,16}");
   private static final Pattern WORD = Pattern.compile("(?<![A-Za-z0-9_])[A-Za-z0-9_]{1,16}(?![A-Za-z0-9_])");
   private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyz0123456789";
   private static final SecureRandom RANDOM = new SecureRandom();

   private Wire() {
   }

   public static String encode(String to, char type, String... args) {
      StringBuilder sb = new StringBuilder("[tp1;");

      for(int i = 0; i < 6; ++i) {
         sb.append("abcdefghijklmnopqrstuvwxyz0123456789".charAt(RANDOM.nextInt("abcdefghijklmnopqrstuvwxyz0123456789".length())));
      }

      sb.append(';').append(to).append(';').append(type);

      for(String a : args) {
         sb.append(';').append(a);
      }

      return sb.append(']').toString();
   }

   public static Msg decode(String text) {
      if (text != null && text.contains("[tp1;")) {
         Matcher m = TOKEN.matcher(text);
         if (!m.find()) {
            return null;
         } else {
            String rest = m.group(4);
            List<String> args = rest.isEmpty()
               ? List.of()
               : new ArrayList<>(Arrays.asList(rest.substring(1).split(";", -1)));
            return new Msg(m.group(1), m.group(2), m.group(3).charAt(0), args, text.substring(0, m.start()));
         }
      } else {
         return null;
      }
   }

   public static boolean validName(String s) {
      return s != null && NAME.matcher(s).matches();
   }

   public static String senderFrom(String prefix, Collection<String> online, String self) {
      String found = null;
      Matcher m = WORD.matcher(prefix);

      while(m.find()) {
         for(String n : online) {
            if (n.equals(m.group()) && !n.equalsIgnoreCase(self)) {
               if (found != null && !found.equals(n)) {
                  return null;
               }

               found = n;
            }
         }
      }

      return found;
   }

   public static String cleanLabel(String s) {
      if (s == null) {
         return "";
      } else {
         String c = s.replaceAll("[^A-Za-z0-9 '_!?+-]", "").trim();
         return c.length() > 24 ? c.substring(0, 24).trim() : c;
      }
   }

   public static String key(String name) {
      return name.toLowerCase(Locale.ROOT);
   }

   public static record Msg(String nonce, String to, char type, List<String> args, String prefix) {
   }
}
