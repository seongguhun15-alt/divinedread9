package com.divinedread.client;

import com.divinedread.entity.HollowGodEntity;
import com.divinedread.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;

/**
 * 3D-скример: камера отрывается от игрока и летит к лицу Пустого Бога.
 * 0..26 тиков - подъём к лицу; 26..46 - Он срывает белый квадрат, лицо дрожит;
 * 46..56 - рывок в упор с открытой пастью; 56..62 - темнота.
 */
@OnlyIn(Dist.CLIENT)
public final class CameraScare {
    public static final int LENGTH = 62;
    private static final int RISE_END = 26;
    private static final int HOLD_END = 46;
    private static final int LUNGE_END = 56;
    private static final RandomSource RANDOM = RandomSource.create();

    @Nullable
    private static ArmorStand camera;
    private static int godId = -1;
    private static int ticks;
    private static Vec3 startEye = Vec3.ZERO;
    private static boolean hidGui;
    private static long lastPlayedAt = -1000;

    public static boolean active() {
        return camera != null;
    }

    /** Был ли 3D-скример только что (тогда финальный экран не показывает плоское лицо). */
    public static boolean recentlyPlayed() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && mc.level.getGameTime() - lastPlayedAt < 200;
    }

    public static void start(int entityId) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return;
        }
        Entity entity = mc.level.getEntity(entityId);
        if (!(entity instanceof HollowGodEntity)) {
            ClientDread.startScare(); // Он не виден клиенту: плоский скример
            return;
        }
        stop();
        godId = entityId;
        ticks = 0;
        lastPlayedAt = mc.level.getGameTime();
        startEye = mc.player.getEyePosition(1.0F);
        camera = new ArmorStand(mc.level, startEye.x, startEye.y, startEye.z);
        camera.setInvisible(true);
        place(startEye, mc.player.getYRot(), mc.player.getXRot(), true);
        hidGui = !mc.options.hideGui;
        mc.options.hideGui = true;
        mc.setCameraEntity(camera);
    }

    public static void stop() {
        Minecraft mc = Minecraft.getInstance();
        if (camera != null) {
            if (mc.player != null) {
                mc.setCameraEntity(mc.player);
            }
            if (hidGui) {
                mc.options.hideGui = false;
            }
        }
        camera = null;
        godId = -1;
        hidGui = false;
    }

    /** Ставит камеру так, чтобы глаза оказались в точке eye. */
    private static void place(Vec3 eye, float yaw, float pitch, boolean snap) {
        if (camera == null) {
            return;
        }
        double y = eye.y - camera.getEyeHeight();
        if (snap) {
            camera.xo = eye.x;
            camera.yo = y;
            camera.zo = eye.z;
            camera.yRotO = yaw;
            camera.xRotO = pitch;
        } else {
            camera.xo = camera.getX();
            camera.yo = camera.getY();
            camera.zo = camera.getZ();
            camera.yRotO = camera.getYRot();
            camera.xRotO = camera.getXRot();
        }
        camera.setPos(eye.x, y, eye.z);
        // без скачка через -180/180
        float prevYaw = camera.yRotO;
        camera.setYRot(prevYaw + Mth.wrapDegrees(yaw - prevYaw));
        camera.setXRot(pitch);
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (camera == null) {
            return;
        }
        if (mc.level == null || mc.player == null) {
            stop();
            return;
        }
        ticks++;
        Entity entity = mc.level.getEntity(godId);
        if (ticks > LENGTH || !(entity instanceof HollowGodEntity god)) {
            stop();
            return;
        }
        if (ticks == RISE_END) {
            mc.getSoundManager().play(ClientDread.global(ModSounds.SCREAM.get(), 1.0F));
        }

        Vec3 face = god.facePosition(1.0F);
        Vec3 forward = god.forward(1.0F);
        Vec3 near = face.add(forward.scale(34.0)).add(0.0, -4.0, 0.0);
        Vec3 close = face.add(forward.scale(13.0)).add(0.0, -1.5, 0.0);

        Vec3 eye;
        if (ticks <= RISE_END) {
            float t = ease(ticks / (float) RISE_END);
            eye = lerp(startEye, near, t).add(0.0, Mth.sin(t * Mth.PI) * 12.0, 0.0);
        } else if (ticks <= HOLD_END) {
            float shake = 0.35F + (ticks - RISE_END) / (float) (HOLD_END - RISE_END) * 0.6F;
            eye = near.add(jitter(shake));
        } else if (ticks <= LUNGE_END) {
            float t = (ticks - HOLD_END) / (float) (LUNGE_END - HOLD_END);
            eye = lerp(near, close, t * t).add(jitter(1.4F));
        } else {
            eye = close.add(jitter(0.6F));
        }
        Vec3 look = face.subtract(eye);
        float yaw = (float) (Mth.atan2(look.z, look.x) * Mth.RAD_TO_DEG) - 90.0F;
        float pitch = (float) (-(Mth.atan2(look.y, Math.sqrt(look.x * look.x + look.z * look.z)) * Mth.RAD_TO_DEG));
        place(eye, yaw, pitch, false);
    }

    private static Vec3 jitter(float amount) {
        return new Vec3((RANDOM.nextDouble() - 0.5) * amount, (RANDOM.nextDouble() - 0.5) * amount,
                (RANDOM.nextDouble() - 0.5) * amount);
    }

    private static float ease(float t) {
        t = Mth.clamp(t, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    private static Vec3 lerp(Vec3 a, Vec3 b, float t) {
        return new Vec3(Mth.lerp(t, a.x, b.x), Mth.lerp(t, a.y, b.y), Mth.lerp(t, a.z, b.z));
    }

    /** Вспышки поверх картинки: красная при срывании квадрата, затем темнота. */
    public static void renderOverlay(GuiGraphics g, int width, int height, float partialTick) {
        if (camera == null) {
            return;
        }
        float t = ticks + partialTick;
        if (t > RISE_END && t < HOLD_END && ((int) t / 2) % 3 == 0) {
            g.fill(0, 0, width, height, 0x40A00000);
        }
        if (t > LUNGE_END - 2) {
            int a = (int) (Mth.clamp((t - (LUNGE_END - 2)) / 4.0F, 0.0F, 1.0F) * 255);
            g.fill(0, 0, width, height, a << 24);
        }
        // виньетка
        int edge = 0x90000000;
        g.fillGradient(0, 0, width, height / 6, edge, 0);
        g.fillGradient(0, height - height / 6, width, height, 0, edge);
    }

    private CameraScare() {}
}
