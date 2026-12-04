package com.divinedread.registry;

import com.divinedread.DivineDread;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, DivineDread.MODID);

    /** Еле заметный дождь перед появлением Пустого Бога. */
    public static final RegistryObject<SimpleParticleType> FAINT_RAIN =
            PARTICLES.register("faint_rain", () -> new SimpleParticleType(true));

    private ModParticles() {}
}
