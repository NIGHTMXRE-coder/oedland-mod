package de.nightmxre.glutland.client;

import com.mojang.blaze3d.systems.RenderSystem;
import de.nightmxre.glutland.Glutland;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Dust storms: brown haze, blowing dust and a howling wind, with or without shaders.
 * When one comes depends only on the time of day, so everyone on a server sees the same storm
 * without anything having to be sent. The first one is certain: /time set 30000
 */
@Mod.EventBusSubscriber(modid = "glutland", value = Dist.CLIENT)
public final class DustStorm {
    private static final float STORM_CHANCE = 0.3f;
    /** Ticks a storm takes to build up and to die down. */
    private static final int RAMP = 200;
    private static final float SIGHT = 36f;

    private static float strength;
    private static float lastStrength;
    /** How open to the sky the player is: nothing reaches into caves. */
    private static float open;
    private static float lastOpen;
    private static Wind wind;
    private static int windPause;
    private static int age;
    private static final ResourceLocation HAZE = new ResourceLocation("glutland", "textures/gui/dust_haze.png");

    private DustStorm() {
    }

    /** How strong the storm is at this time, from 0 to 1. */
    private static float forecast(long time) {
        long day = Math.floorDiv(time, 24000L);
        return Math.max(storm(day, time), storm(day - 1, time));
    }

    private static float storm(long day, long time) {
        if (day < 1 || (day != 1 && roll(day, 1) >= STORM_CHANCE)) return 0;
        long start = day * 24000L + (day == 1 ? 5800 : (long) (roll(day, 2) * 20000));
        long end = start + 2400 + (long) (roll(day, 3) * 2400);
        return Mth.clamp(Math.min(time - start, end - time) / (float) RAMP, 0f, 1f);
    }

    private static float roll(long day, int salt) {
        long h = day * 341873128712L + salt * 132897987541L;
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
        return ((h ^ (h >>> 31)) >>> 40) / (float) (1 << 24);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || minecraft.player == null || level.dimension() != Level.OVERWORLD) {
            strength = lastStrength = 0;
            return;
        }
        lastStrength = strength;
        lastOpen = open;
        if (minecraft.isPaused()) return;
        age = (age + 1) % 100000;

        strength = Mth.approach(strength, forecast(level.getDayTime()), 0.01f);
        int light = level.getBrightness(LightLayer.SKY, BlockPos.containing(minecraft.player.getEyePosition()));
        open = Mth.approach(open, Mth.clamp(light / 12f, 0f, 1f), 0.04f);
        if (strength <= 0) return;

        blowDust(minecraft, level);
        if (windPause > 0) {
            windPause--;
        } else if (wind == null || !minecraft.getSoundManager().isActive(wind)) {
            wind = new Wind();
            minecraft.getSoundManager().play(wind);
            windPause = 40;
        }
    }

    private static void blowDust(Minecraft minecraft, ClientLevel level) {
        RandomSource random = level.getRandom();
        double angle = roll(level.getDayTime() / 24000L, 4) * Math.PI * 2;
        double windX = Math.cos(angle);
        double windZ = Math.sin(angle);
        float amount = strength * open;

        // The fractions add up over several ticks.
        int clouds = (int) (amount * 1.6f + random.nextFloat() * 0.999f);
        for (int i = 0; i < clouds; i++) {
            double direction = random.nextDouble() * Math.PI * 2;
            double distance = 7 + random.nextDouble() * 19;
            puff(minecraft, level, Glutland.DUST_CLOUD.get(),
                    minecraft.player.getX() + Math.cos(direction) * distance - windX * 7,
                    minecraft.player.getY() + random.nextDouble() * 7 - 1,
                    minecraft.player.getZ() + Math.sin(direction) * distance - windZ * 7,
                    windX * 0.28, (random.nextDouble() - 0.5) * 0.02, windZ * 0.28);
        }

        int specks = (int) (amount * 18);
        for (int i = 0; i < specks; i++) {
            puff(minecraft, level, Glutland.DUST_SPECK.get(),
                    minecraft.player.getX() + (random.nextDouble() - 0.5) * 24 - windX * 7,
                    minecraft.player.getY() + random.nextDouble() * 8 - 2,
                    minecraft.player.getZ() + (random.nextDouble() - 0.5) * 24 - windZ * 7,
                    windX * 0.7, (random.nextDouble() - 0.5) * 0.1, windZ * 0.7);
        }
    }

    private static void puff(Minecraft minecraft, ClientLevel level, SimpleParticleType type,
                             double x, double y, double z, double speedX, double speedY, double speedZ) {
        BlockPos pos = BlockPos.containing(x, y, z);
        if (!level.getBlockState(pos).isAir() || !level.canSeeSky(pos)) return;
        minecraft.particleEngine.createParticle(type, x, y, z, speedX, speedY, speedZ);
    }

    /**
     * Shader packs react to the weather, not to Minecraft's fog: Complementary turns rain over a biome
     * without precipitation into a brown dust storm, and Bliss has a sandstorm tied to thunder.
     * So the weather this player sees follows the dust storm. Nothing changes on the server.
     */
    @SubscribeEvent
    public static void onRender(TickEvent.RenderTickEvent event) {
        ClientLevel level = Minecraft.getInstance().level;
        if (event.phase != TickEvent.Phase.START || level == null || level.dimension() != Level.OVERWORLD) return;
        float storm = Mth.lerp(event.renderTickTime, lastStrength, strength);
        level.setRainLevel(storm);
        level.setThunderLevel(storm);
    }

    /** Sheets of dust blowing past the eyes, with or without shaders. */
    static void haze(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height) {
        float storm = felt(partialTick) * Mth.lerp(partialTick, lastOpen, open);
        Minecraft minecraft = Minecraft.getInstance();
        if (storm <= 0.01f || minecraft.player == null || minecraft.level == null) return;
        float light = 0.2f + 0.8f * daylight(minecraft.level, partialTick);
        float time = age + partialTick;
        // Turning the head moves the dust, so it does not look stuck to the screen.
        float turn = minecraft.player.getViewYRot(partialTick) / 100f * width;
        float tilt = minecraft.player.getViewXRot(partialTick) / 70f * height;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        int tint = FastColor.ARGB32.color((int) (storm * 36), (int) (184 * light), (int) (140 * light),
                (int) (84 * light));
        graphics.fill(0, 0, width, height, tint);
        graphics.setColor(0.72f * light, 0.55f * light, 0.33f * light, storm * 0.28f);
        sheet(graphics, width, height, width * 4 / 5, height * 3 / 4,
                turn + time * width * 0.012f, tilt - time * height * 0.002f);
        graphics.setColor(0.80f * light, 0.65f * light, 0.42f * light, storm * 0.20f);
        sheet(graphics, width, height, width / 2, height * 2 / 5,
                turn + time * width * 0.022f + width * 0.2f, tilt + Mth.sin(time / 40f) * height * 0.03f);
        graphics.setColor(1f, 1f, 1f, 1f);
    }

    private static void sheet(GuiGraphics graphics, int width, int height, int tileWidth, int tileHeight,
                              float shiftX, float shiftY) {
        if (tileWidth <= 0 || tileHeight <= 0) return;
        graphics.blit(HAZE, 0, 0, Mth.positiveModulo(shiftX, (float) tileWidth),
                Mth.positiveModulo(shiftY, (float) tileHeight), width, height, tileWidth, tileHeight);
    }

    private static float daylight(ClientLevel level, float partialTick) {
        return Mth.clamp(Mth.cos(level.getSunAngle(partialTick)) * 2f + 0.5f, 0f, 1f);
    }

    private static float felt(double partialTick) {
        float partial = (float) partialTick;
        return Mth.lerp(partial, lastStrength, strength) * Mth.lerp(partial, lastOpen, open);
    }

    @SubscribeEvent
    public static void onFog(ViewportEvent.RenderFog event) {
        float storm = felt(event.getPartialTick());
        if (storm <= 0 || event.getType() != FogType.NONE) return;
        float far = event.getFarPlaneDistance();
        if (far <= SIGHT) return;
        event.setFarPlaneDistance((float) (far * Math.pow(SIGHT / far, storm)));
        event.setNearPlaneDistance(Mth.lerp(storm, event.getNearPlaneDistance(), 0f));
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        float storm = felt(event.getPartialTick());
        ClientLevel level = Minecraft.getInstance().level;
        if (storm <= 0 || level == null || event.getCamera().getFluidInCamera() != FogType.NONE) return;
        float daylight = 0.2f + 0.8f * daylight(level, (float) event.getPartialTick());
        event.setRed(Mth.lerp(storm, event.getRed(), 0.60f * daylight));
        event.setGreen(Mth.lerp(storm, event.getGreen(), 0.45f * daylight));
        event.setBlue(Mth.lerp(storm, event.getBlue(), 0.28f * daylight));
    }

    /** Minecraft's own gliding wind, played low and gusty, so no sound files are needed. */
    private static final class Wind extends AbstractTickableSoundInstance {
        private int age;

        Wind() {
            super(SoundEvents.ELYTRA_FLYING, SoundSource.WEATHER, SoundInstance.createUnseededRandom());
            looping = true;
            delay = 0;
            volume = 0.01f;
            relative = true;
            attenuation = SoundInstance.Attenuation.NONE;
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            if (strength <= 0 || Minecraft.getInstance().level == null) {
                stop();
                return;
            }
            age++;
            float gust = 0.8f + 0.2f * Mth.sin(age / 23f) * Mth.sin(age / 61f);
            volume = Math.max(0.01f, strength * open * gust * 0.8f);
            pitch = 0.6f + 0.08f * Mth.sin(age / 37f);
        }
    }
}
