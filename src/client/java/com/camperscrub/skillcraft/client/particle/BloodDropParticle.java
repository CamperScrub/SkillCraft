package com.camperscrub.skillcraft.client.particle;

import com.camperscrub.skillcraft.particle.SkillCraftParticles;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.joml.Quaternionf;

/**
 * A drop of blood. It falls with gravity, facing the camera like any particle; when it hits the
 * ground it turns into a splat lying flat on the block and fades out.
 */
public final class BloodDropParticle extends SingleQuadParticle {

    private static final int SPLAT_TICKS = 40; // how long a splat lasts on the ground

    private final SpriteSet sprites;
    private boolean landed;

    private BloodDropParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd,
                              SpriteSet sprites) {
        super(level, x, y, z, sprites.get(0, 1)); // the first texture: the drop
        this.sprites = sprites;
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        this.gravity = SkillCraftParticles.BLOOD_DROP_GRAVITY;
        this.friction = SkillCraftParticles.BLOOD_DROP_FRICTION;
        this.lifetime = 60;
        this.quadSize = 0.05f + random.nextFloat() * 0.03f;
        setSize(0.01f, 0.01f);
        float shade = 0.8f + random.nextFloat() * 0.2f; // a little variation from drop to drop
        setColor(shade, shade, shade);
    }

    @Override
    public void tick() {
        super.tick(); // moves, falls, ages, and removes it at the end of its lifetime
        if (removed) {
            return;
        }
        if (!landed && onGround) {
            land();
        } else if (landed) {
            setAlpha(1 - (float) age / lifetime);
        }
    }

    /** Becomes a splat: stops moving, sits just above the block so it doesn't flicker, and starts fading. */
    private void land() {
        landed = true;
        setSprite(sprites.get(1, 1)); // the last texture: the splat
        xd = 0;
        yd = 0;
        zd = 0;
        gravity = 0;
        hasPhysics = false;
        y += 0.01;
        yo = y;
        quadSize *= 2;
        age = 0;
        lifetime = SPLAT_TICKS;
    }

    @Override
    public void extract(QuadParticleRenderState state, Camera camera, float partialTick) {
        if (!landed) {
            super.extract(state, camera, partialTick);
            return;
        }
        // Lying flat. Particle quads are one-sided, so draw it facing both up and down.
        extractRotatedQuad(state, camera, new Quaternionf().rotationX(-Mth.HALF_PI), partialTick);
        extractRotatedQuad(state, camera, new Quaternionf().rotationX(Mth.HALF_PI), partialTick);
    }

    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT; // so the splat can fade
    }

    /** Makes blood drops for the particle engine, with the two textures from {@code particles/blood_drop.json}. */
    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                       double xd, double yd, double zd, RandomSource random) {
            return new BloodDropParticle(level, x, y, z, xd, yd, zd, sprites);
        }
    }
}
