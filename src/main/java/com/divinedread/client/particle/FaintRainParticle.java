package com.divinedread.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Тонкая полупрозрачная струйка дождя. Падает ровно, у земли рассыпается мелкими брызгами. */
@OnlyIn(Dist.CLIENT)
public class FaintRainParticle extends TextureSheetParticle {

    protected FaintRainParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
        super(level, x, y, z);
        this.xd = dx;
        this.yd = dy;
        this.zd = dz;
        this.gravity = 0.0F;
        this.friction = 1.0F;
        this.hasPhysics = true;
        this.lifetime = 50;
        this.quadSize = 0.2F + this.random.nextFloat() * 0.12F;
        this.alpha = 0.18F + this.random.nextFloat() * 0.14F;
        float tint = 0.78F + this.random.nextFloat() * 0.1F;
        this.setColor(tint, tint + 0.03F, tint + 0.1F);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.onGround) {
            if (this.random.nextInt(3) == 0) {
                this.level.addParticle(ParticleTypes.RAIN, this.x, this.y + 0.05, this.z, 0.0, 0.0, 0.0);
            }
            this.remove();
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                       double dx, double dy, double dz) {
            FaintRainParticle particle = new FaintRainParticle(level, x, y, z, dx, dy, dz);
            particle.pickSprite(sprites);
            return particle;
        }
    }
}
