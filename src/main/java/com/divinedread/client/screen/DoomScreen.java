package com.divinedread.client.screen;

import com.divinedread.DivineDread;
import com.divinedread.client.DreadOverlays;
import com.divinedread.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.GenericDirtMessageScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.nio.file.Path;

/**
 * Финал: Он поймал игрока в God Us.
 * Скример, затем надписи на чёрном. Если deleteWorld - выход из мира и его удаление.
 */
@OnlyIn(Dist.CLIENT)
public class DoomScreen extends Screen {
    private final int faceTicks;
    private final int endTicks;
    private final boolean deleteWorld;
    private int ticks;
    private boolean finished;

    /** showFace = плоский скример в начале (если 3D-скримера не было, например при гибели). */
    public DoomScreen(boolean deleteWorld, boolean showFace) {
        super(Component.empty());
        this.deleteWorld = deleteWorld;
        this.faceTicks = showFace ? 50 : 0;
        this.endTicks = this.faceTicks + 110;
    }

    @Override
    protected void init() {
        if (ticks == 0 && faceTicks > 0) {
            Minecraft mc = Minecraft.getInstance();
            mc.getSoundManager().play(new SimpleSoundInstance(ModSounds.SCREAM.get().getLocation(), SoundSource.MASTER,
                    1.0F, 0.85F, SoundInstance.createUnseededRandom(), false, 0, SoundInstance.Attenuation.NONE,
                    0.0, 0.0, 0.0, true));
        }
    }

    @Override
    public void tick() {
        ticks++;
        if (ticks >= endTicks && !finished) {
            finished = true;
            finish();
        }
    }

    private void finish() {
        Minecraft mc = Minecraft.getInstance();
        if (!deleteWorld) {
            mc.setScreen(null);
            return;
        }
        String folder = null;
        IntegratedServer server = mc.getSingleplayerServer();
        if (server != null) {
            Path root = server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
            if (root.getFileName() != null) {
                folder = root.getFileName().toString();
            }
        }
        boolean local = mc.isLocalServer();
        if (mc.level != null) {
            mc.level.disconnect();
        }
        if (local) {
            mc.clearLevel(new GenericDirtMessageScreen(Component.translatable("screen.divinedread.forgetting")));
        } else {
            mc.clearLevel();
        }
        boolean deleted = false;
        if (folder != null) {
            try (LevelStorageSource.LevelStorageAccess access = mc.getLevelSource().createAccess(folder)) {
                access.deleteLevel();
                deleted = true;
                DivineDread.LOGGER.info("God Us: world '{}' has been forgotten", folder);
            } catch (Exception e) {
                DivineDread.LOGGER.error("God Us: failed to delete world '{}'", folder, e);
            }
        }
        mc.setScreen(new ForgottenScreen(deleted));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        float age = ticks + partialTick;
        if (ticks < faceTicks) {
            DreadOverlays.drawFace(g, this.width, this.height, age, ticks < faceTicks - 10 ? 1.0F : 0.3F);
            return;
        }
        g.fill(0, 0, this.width, this.height, 0xFF000000);
        float t = age - faceTicks;
        int a1 = (int) (Mth.clamp(t / 20.0F, 0.0F, 1.0F) * 255);
        int a2 = (int) (Mth.clamp((t - 30.0F) / 20.0F, 0.0F, 1.0F) * 255);
        int cy = this.height / 2;
        if (a1 > 4) {
            g.drawCenteredString(this.font, Component.translatable("screen.divinedread.doom.0"),
                    this.width / 2, cy - 14, (a1 << 24) | 0xB01010);
        }
        if (a2 > 4) {
            String key = deleteWorld ? "screen.divinedread.doom.delete" : "screen.divinedread.doom.kill";
            g.drawCenteredString(this.font, Component.translatable(key), this.width / 2, cy + 4, (a2 << 24) | 0xDDDDDD);
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
