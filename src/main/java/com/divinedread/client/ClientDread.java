package com.divinedread.client;

import com.divinedread.DivineDread;
import com.divinedread.entity.HollowGodEntity;
import com.divinedread.godus.GodUsTrial;
import com.divinedread.registry.ModParticles;
import com.divinedread.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

/** Клиентское состояние: пасмурная атмосфера, музыка, таймер God Us, скример. */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = DivineDread.MODID, value = Dist.CLIENT)
public final class ClientDread {
    private static final float ATMOSPHERE_STEP = 1.0F / 200.0F; // 10 секунд до полной пасмурности

    static boolean atmosphereOn;
    static float atmosphere;
    static float prevAtmosphere;

    static int timerTicks = -1;
    static boolean hunted;

    static int scareTicks;
    static final int SCARE_LENGTH = 34;

    @Nullable
    private static SoundInstance music;

    // ------------------------------------------------------------------ доступ

    public static float atmosphere(float partialTick) {
        return Mth.lerp(partialTick, prevAtmosphere, atmosphere);
    }

    public static boolean inGodUs() {
        ClientLevel level = Minecraft.getInstance().level;
        return level != null && level.dimension() == GodUsTrial.GOD_US;
    }

    public static int timerTicks() {
        return timerTicks;
    }

    public static boolean hunted() {
        return hunted;
    }

    public static int scareTicks() {
        return scareTicks;
    }

    // ------------------------------------------------------------------ команды от сервера

    static void setAtmosphere(boolean on) {
        atmosphereOn = on;
    }

    static void playMusic(boolean on) {
        Minecraft mc = Minecraft.getInstance();
        if (music != null) {
            mc.getSoundManager().stop(music);
            music = null;
        }
        if (on) {
            mc.getMusicManager().stopPlaying();
            music = global(ModSounds.ARRIVAL.get(), 1.0F);
            mc.getSoundManager().play(music);
        }
    }

    static void startScare() {
        scareTicks = SCARE_LENGTH;
        Minecraft.getInstance().getSoundManager().play(global(ModSounds.SCREAM.get(), 1.0F));
    }

    /** Звук без позиции, громкость зависит только от «Общей громкости». */
    static SoundInstance global(SoundEvent sound, float volume) {
        return new SimpleSoundInstance(sound.getLocation(), SoundSource.MASTER, volume, 1.0F,
                SoundInstance.createUnseededRandom(), false, 0, SoundInstance.Attenuation.NONE,
                0.0, 0.0, 0.0, true);
    }

    static void reset() {
        atmosphereOn = false;
        atmosphere = 0.0F;
        prevAtmosphere = 0.0F;
        timerTicks = -1;
        hunted = false;
        scareTicks = 0;
        if (music != null) {
            Minecraft.getInstance().getSoundManager().stop(music);
            music = null;
        }
    }

    // ------------------------------------------------------------------ события

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return;
        }
        if (mc.isPaused()) {
            return;
        }
        CameraScare.tick();
        updateShake(mc);
        prevAtmosphere = atmosphere;
        atmosphere = Mth.clamp(atmosphere + (atmosphereOn ? ATMOSPHERE_STEP : -ATMOSPHERE_STEP * 2.0F), 0.0F, 1.0F);
        if (timerTicks > 0 && !hunted) {
            timerTicks--;
        }
        if (scareTicks > 0) {
            scareTicks--;
        }
        if (atmosphere > 0.01F && mc.level.dimension() == Level.OVERWORLD) {
            spawnRain(mc.level, mc.player, atmosphere);
        }
    }

    private static void spawnRain(ClientLevel level, Player player, float strength) {
        RandomSource random = level.random;
        int count = (int) (34 * strength);
        for (int i = 0; i < count; i++) {
            double x = player.getX() + (random.nextDouble() - 0.5) * 36.0;
            double z = player.getZ() + (random.nextDouble() - 0.5) * 36.0;
            int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
            if (top > player.getY() + 24.0) {
                continue; // игрок глубоко под землёй
            }
            double y = Math.max(top, player.getY()) + 6.0 + random.nextDouble() * 12.0;
            level.addParticle(ModParticles.FAINT_RAIN.get(), x, y, z,
                    0.015, -1.05 - random.nextDouble() * 0.35, 0.01);
        }
    }

    private static boolean fogUntouchable(ViewportEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getCamera().getFluidInCamera() != FogType.NONE || mc.player == null) {
            return true;
        }
        return mc.player.hasEffect(MobEffects.BLINDNESS) || mc.player.hasEffect(MobEffects.DARKNESS);
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (fogUntouchable(event)) {
            return;
        }
        boolean sky = event.getMode() == FogRenderer.FogMode.FOG_SKY;
        if (inGodUs()) {
            event.setNearPlaneDistance(sky ? 0.0F : 2.0F);
            event.setFarPlaneDistance(Math.min(event.getFarPlaneDistance(), sky ? 20.0F : 72.0F));
            event.setCanceled(true);
            return;
        }
        float a = atmosphere((float) event.getPartialTick());
        if (a <= 0.001F) {
            return;
        }
        float far = event.getFarPlaneDistance();
        float near = event.getNearPlaneDistance();
        // Туман редкий: сквозь него должен быть виден силуэт великана ростом 150 блоков
        event.setFarPlaneDistance(Mth.lerp(a, far, Math.min(far, sky ? 60.0F : 150.0F)));
        event.setNearPlaneDistance(Mth.lerp(a, near, sky ? 0.0F : 1.0F));
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        float a = atmosphere((float) event.getPartialTick());
        if (a <= 0.001F || inGodUs()) {
            return;
        }
        event.setRed(Mth.lerp(a, event.getRed(), 0.40F));
        event.setGreen(Mth.lerp(a, event.getGreen(), 0.42F));
        event.setBlue(Mth.lerp(a, event.getBlue(), 0.46F));
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        CameraScare.stop();
        reset();
    }

    // ------------------------------------------------------------------ дрожь земли от шагов великана

    private static float shake;
    private static float prevShake;

    private static void updateShake(Minecraft mc) {
        prevShake = shake;
        shake *= 0.82F;
        for (HollowGodEntity god : mc.level.getEntitiesOfClass(HollowGodEntity.class,
                mc.player.getBoundingBox().inflate(160.0))) {
            if (!god.isHunting()) {
                continue;
            }
            double dist = Math.sqrt(god.distanceToSqr(mc.player));
            float strength = (float) Math.max(0.0, 1.0 - dist / 140.0);
            int cycle = god.tickCount % 29; // такт шага, как у звука на сервере
            if (cycle == 0 && strength > 0.0F) {
                shake = Math.max(shake, 2.2F * strength);
            }
        }
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        float s = Mth.lerp((float) event.getPartialTick(), prevShake, shake);
        if (s < 0.01F) {
            return;
        }
        double t = (Minecraft.getInstance().level != null ? Minecraft.getInstance().level.getGameTime() : 0)
                + event.getPartialTick();
        event.setPitch(event.getPitch() + (float) Math.sin(t * 2.7) * s * 0.6F);
        event.setRoll(event.getRoll() + (float) Math.sin(t * 3.3) * s * 0.5F);
    }

    private ClientDread() {}
}
