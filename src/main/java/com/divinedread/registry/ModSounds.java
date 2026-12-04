package com.divinedread.registry;

import com.divinedread.DivineDread;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, DivineDread.MODID);

    /** Музыка появления (Arrival). */
    public static final RegistryObject<SoundEvent> ARRIVAL = register("hollow_god.arrival");
    public static final RegistryObject<SoundEvent> SCREAM = register("hollow_god.scream");
    public static final RegistryObject<SoundEvent> STEP = register("hollow_god.step");
    public static final RegistryObject<SoundEvent> WHISPER = register("hollow_god.whisper");
    public static final RegistryObject<SoundEvent> DRONE = register("god_us.drone");
    public static final RegistryObject<SoundEvent> CLOCK = register("god_us.clock");
    public static final RegistryObject<SoundEvent> EXIT = register("god_us.exit");
    /** Музыка God Us: длится ровно столько, сколько таймер. */
    public static final RegistryObject<SoundEvent> GOD_US_MUSIC = register("god_us.music");
    public static final RegistryObject<SoundEvent> CHOIR_CHANT = register("choir.chant");
    public static final RegistryObject<SoundEvent> BUNKER_HUM = register("choir.hum");
    public static final RegistryObject<SoundEvent> FILLER_STEP = register("filler.step");
    public static final RegistryObject<SoundEvent> FILLER_NOTICE = register("filler.notice");
    public static final RegistryObject<SoundEvent> FILLER_SCREAM = register("filler.scream");

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(DivineDread.id(name)));
    }

    private ModSounds() {}
}
