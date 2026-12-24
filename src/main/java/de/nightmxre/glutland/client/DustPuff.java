package de.nightmxre.glutland.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.BlockPos;

/** A speck of grit carried by the storm. */
final class DustPuff extends TextureSheetParticle {
    private static final float FULL_ALPHA = 0.9f;

    DustPuff(ClientLevel level, double x, double y, double z, double speedX, double speedY, double speedZ,
             SpriteSet sprites) {
        super(level, x, y, z);
        pickSprite(sprites);
        xd = speedX;
        yd = speedY;
        zd = speedZ;
        hasPhysics = false;
        friction = 1f;
        gravity = 0f;

        float shade = 0.85f + random.nextFloat() * 0.3f;
        quadSize = 0.03f + random.nextFloat() * 0.05f;
        lifetime = 14 + random.nextInt(14);
        setColor(0.48f * shade, 0.36f * shade, 0.22f * shade);
        alpha = 0f;
    }

    @Override
    public void tick() {
        super.tick();
        if (removed) return;
        float fade = Math.min(1f, Math.min(age / 8f, (lifetime - age) / 12f));
        alpha = FULL_ALPHA * Math.max(0f, fade);
        // Gone as soon as it drifts into a house or a hillside.
        if (age % 3 == 0 && !level.canSeeSky(BlockPos.containing(x, y, z))) remove();
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
