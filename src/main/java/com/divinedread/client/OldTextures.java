package com.divinedread.client;

import com.divinedread.DivineDread;
import com.divinedread.config.DreadConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * Старые текстуры: при первом показе главного меню включает встроенный в игру
 * пакет ресурсов «Programmer Art» (текстуры старых версий). Выключается в конфиге: old_textures = false.
 */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = DivineDread.MODID, value = Dist.CLIENT)
public final class OldTextures {
    private static final String PACK = "programmer_art";
    private static boolean checked;

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (checked || !(event.getScreen() instanceof TitleScreen
                || event.getScreen() instanceof com.divinedread.client.screen.DreadTitleScreen)) {
            return;
        }
        checked = true;
        if (!DreadConfig.OLD_TEXTURES.get()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        PackRepository repo = mc.getResourcePackRepository();
        if (repo.getSelectedIds().contains(PACK) || !repo.getAvailableIds().contains(PACK)) {
            return;
        }
        List<String> ids = new ArrayList<>(repo.getSelectedIds());
        int vanilla = ids.indexOf("vanilla");
        ids.add(vanilla + 1, PACK);
        repo.setSelected(ids);
        mc.options.updateResourcePacks(repo);
        DivineDread.LOGGER.info("Divine Dread: enabled old textures (Programmer Art)");
    }

    private OldTextures() {}
}
