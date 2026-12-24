package de.nightmxre.glutland.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.BlockPos;

/** Dust carried by the storm: large soft clouds far off and specks of grit close by. */
final class DustPuff extends TextureSheetParticle {
    private final float fullAlpha;

    DustPuff(ClientLevel level, double x, double y, double z, double speedX, double speedY, double speedZ,
             SpriteSet sprites, boolean cloud) {
        super(level, x, y, z);
        pickSprite(sprites);
        xd = speedX;
        yd = speedY;
        zd = speedZ;
        hasPhysics = false;
        friction = 1f;
        gravity = 0f;

        float shade = 0.85f + random.nextFloat() * 0.3f;
        if (cloud) {
            quadSize = 1.6f + random.nextFloat() * 1.8f;
            lifetime = 40 + random.nextInt(30);
            fullAlpha = 0.34f;
            setColor(0.70f * shade, 0.54f * shade, 0.34f * shade);
        } else {
            quadSize = 0.03f + random.nextFloat() * 0.05f;
            lifetime = 14 + random.nextInt(14);
            fullAlpha = 0.9f;
            setColor(0.48f * shade, 0.36f * shade, 0.22f * shade);
        }
        alpha = 0f;
    }

    @Override
    public void tick() {
        super.tick();
        if (removed) return;
        float fade = Math.min(1f, Math.min(age / 8f, (lifetime - age) / 12f));
        alpha = fullAlpha * Math.max(0f, fade);
        // Gone as soon as it drifts into a house or a hillside.
        if (age % 3 == 0 && !level.canSeeSky(BlockPos.containing(x, y, z))) remove();
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    /** A cloud is far bigger than its hitbox, so it must not vanish when its centre leaves the screen. */
    @Override
    public boolean shouldCull() {
        return false;
    }
}
