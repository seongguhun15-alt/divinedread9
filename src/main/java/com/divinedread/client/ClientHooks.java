package com.divinedread.client;

import com.divinedread.client.screen.SacredBookScreen;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Вызывается только через DistExecutor, чтобы клиентские классы не грузились на сервере. */
@OnlyIn(Dist.CLIENT)
public final class ClientHooks {
    public static void openSacredBook(int milestoneMask) {
        Minecraft.getInstance().setScreen(new SacredBookScreen(milestoneMask));
    }

    private ClientHooks() {}
}
