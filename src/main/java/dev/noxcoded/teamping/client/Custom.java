package dev.noxcoded.teamping.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;
import net.fabricmc.loader.api.FabricLoader;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.JOrbisAudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import org.lwjgl.BufferUtils;

public final class Custom {
   public static final Path FOLDER = FabricLoader.getInstance().getConfigDir().resolve("teamping");
   private static final int MAX_FILES = 64;
   private static final long MAX_BYTES = 4194304L;
   private static final int MAX_PIXELS = 2048;
   private static final int SIZE = 64;
   private final Map<String, Identifier> icons;
   private final Map<String, byte[]> sounds;
   private int skipped;

   public Custom() {
      this.icons = new TreeMap(String.CASE_INSENSITIVE_ORDER);
      this.sounds = new TreeMap(String.CASE_INSENSITIVE_ORDER);
   }

   public void reload() {
      TextureManager textures = Minecraft.getInstance().getTextureManager();
      Collection var10000 = this.icons.values();
      Objects.requireNonNull(textures);
      var10000.forEach(textures::release);
      this.icons.clear();
      this.sounds.clear();
      this.skipped = 0;
      int n = 0;

      for(Path p : this.files("icons", ".png")) {
         int var19 = n++;
         Identifier id = TeamPing.id("custom/" + var19);

         try {
            InputStream in = Files.newInputStream(p);

            try {
               NativeImage image = NativeImage.read(in);

               try {
                  if (image.getWidth() > 2048 || image.getHeight() > 2048) {
                     throw new IOException("bigger than 2048 pixels");
                  }

                  textures.register(id, new SmoothTexture(id, fit(image)));
                  this.icons.put(p.getFileName().toString(), id);
               } catch (Throwable var13) {
                  if (image != null) {
                     try {
                        image.close();
                     } catch (Throwable var12) {
                        var13.addSuppressed(var12);
                     }
                  }

                  throw var13;
               }

               if (image != null) {
                  image.close();
               }
            } catch (Throwable var14) {
               if (in != null) {
                  try {
                     in.close();
                  } catch (Throwable var11) {
                     var14.addSuppressed(var11);
                  }
               }

               throw var14;
            }

            if (in != null) {
               in.close();
            }
         } catch (RuntimeException | IOException e) {
            this.skip(p, e);
         }
      }

      for(Path p : this.files("sounds", ".ogg", ".wav")) {
         try {
            byte[] data = Files.readAllBytes(p);
            open(p.getFileName().toString(), data).close();
            this.sounds.put(p.getFileName().toString(), data);
         } catch (RuntimeException | IOException e) {
            this.skip(p, e);
         }
      }

   }

   private void skip(Path p, Exception e) {
      ++this.skipped;
      TeamPing.LOG.warn("Skipping {}: {}", p, e.toString());
   }

   private List<Path> files(String folder, String... endings) {
      Path dir = FOLDER.resolve(folder);
      List<Path> found = new ArrayList();

      try {
         Files.createDirectories(dir);
         Stream<Path> s = Files.list(dir);

         try {
            for(Path p : s.sorted().toList()) {
               String name = p.getFileName().toString().toLowerCase(Locale.ROOT);
               boolean match = false;

               for(String e : endings) {
                  match |= name.endsWith(e);
               }

               if (match && Files.isRegularFile(p, new LinkOption[0])) {
                  if (Files.size(p) <= 4194304L && found.size() < 64) {
                     found.add(p);
                  } else {
                     this.skip(p, new IOException("too big, or too many files"));
                  }
               }
            }
         } catch (Throwable var15) {
            if (s != null) {
               try {
                  s.close();
               } catch (Throwable var14) {
                  var15.addSuppressed(var14);
               }
            }

            throw var15;
         }

         if (s != null) {
            s.close();
         }
      } catch (IOException e) {
         TeamPing.LOG.warn("Could not look in {}", dir, e);
      }

      return found;
   }

   private static NativeImage fit(NativeImage src) {
      int w = src.getWidth();
      int h = src.getHeight();
      double step = (double)Math.max(w, h) / (double)64.0F;
      double ox = ((double)w - (double)64.0F * step) / (double)2.0F;
      double oy = ((double)h - (double)64.0F * step) / (double)2.0F;
      NativeImage out = new NativeImage(64, 64, true);

      for(int y = 0; y < 64; ++y) {
         for(int x = 0; x < 64; ++x) {
            int x0 = (int)Math.floor(ox + (double)x * step);
            int y0 = (int)Math.floor(oy + (double)y * step);
            int x1 = Math.max(x0 + 1, (int)Math.floor(ox + (double)(x + 1) * step));
            int y1 = Math.max(y0 + 1, (int)Math.floor(oy + (double)(y + 1) * step));
            long a = 0L;
            long r = 0L;
            long g = 0L;
            long b = 0L;

            for(int sy = y0; sy < y1; ++sy) {
               for(int sx = x0; sx < x1; ++sx) {
                  if (sx >= 0 && sy >= 0 && sx < w && sy < h) {
                     int c = src.getPixel(sx, sy);
                     int ca = c >>> 24;
                     a += (long)ca;
                     r += (long)ca * (long)(c >> 16 & 255);
                     g += (long)ca * (long)(c >> 8 & 255);
                     b += (long)ca * (long)(c & 255);
                  }
               }
            }

            if (a == 0L) {
               out.setPixel(x, y, 0);
            } else {
               long n = (long)(x1 - x0) * (long)(y1 - y0);
               out.setPixel(x, y, (int)(a / n) << 24 | (int)(r / a) << 16 | (int)(g / a) << 8 | (int)(b / a));
            }
         }
      }

      return out;
   }

   public Collection<String> iconNames() {
      return this.icons.keySet();
   }

   public Collection<String> soundNames() {
      return this.sounds.keySet();
   }

   public int skipped() {
      return this.skipped;
   }

   public Identifier icon(String name) {
      return name == null ? null : (Identifier)this.icons.get(name);
   }

   public boolean play(String name, float volume) {
      byte[] data = (byte[])this.sounds.get(name);
      if (data == null) {
         return false;
      } else {
         Minecraft.getInstance().getSoundManager().play(new FileSound(name, data, volume));
         return true;
      }
   }

   public static AudioStream open(String name, byte[] data) throws IOException {
      InputStream in = new ByteArrayInputStream(data);
      return (AudioStream)(name.toLowerCase(Locale.ROOT).endsWith(".wav") ? new WavStream(in) : new JOrbisAudioStream(in));
   }

   private static final class SmoothTexture extends DynamicTexture {
      SmoothTexture(Identifier id, NativeImage image) {
         Objects.requireNonNull(id);
         super(id::toString, image);
      }

      public void upload() {
         this.sampler = RenderSystem.getSamplerCache().getSampler(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, FilterMode.LINEAR, false);
         super.upload();
      }
   }

   private static final class FileSound extends AbstractSoundInstance {
      private final String name;
      private final byte[] data;

      FileSound(String name, byte[] data, float volume) {
         super(TeamPing.id("custom"), SoundSource.MASTER, SoundInstance.createUnseededRandom());
         this.name = name;
         this.data = data;
         this.volume = volume;
         this.relative = true;
         this.attenuation = SoundInstance.Attenuation.NONE;
      }

      public CompletableFuture<AudioStream> getAudioStream(SoundBufferLibrary loader, Identifier id, boolean repeat) {
         try {
            return CompletableFuture.completedFuture(Custom.open(this.name, this.data));
         } catch (IOException e) {
            return CompletableFuture.failedFuture(e);
         }
      }
   }

   private static final class WavStream implements AudioStream {
      private final AudioInputStream in;

      WavStream(InputStream raw) throws IOException {
         try {
            AudioInputStream a = AudioSystem.getAudioInputStream(raw);
            AudioFormat f = a.getFormat();
            if (f.getChannels() > 2) {
               throw new IOException("more than two channels");
            } else {
               this.in = AudioSystem.getAudioInputStream(new AudioFormat(f.getSampleRate(), 16, f.getChannels(), true, false), a);
            }
         } catch (IllegalArgumentException | UnsupportedAudioFileException e) {
            throw new IOException("not a WAV file the game can play", e);
         }
      }

      public AudioFormat getFormat() {
         return this.in.getFormat();
      }

      public ByteBuffer read(int capacity) throws IOException {
         int frame = this.in.getFormat().getFrameSize();
         byte[] bytes = this.in.readNBytes(capacity / frame * frame);
         return bytes.length == 0 ? null : BufferUtils.createByteBuffer(bytes.length).put(bytes).flip();
      }

      public void close() throws IOException {
         this.in.close();
      }
   }
}
