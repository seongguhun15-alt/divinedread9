package com.divinedread.client.render;

import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Небо God Us в духе старых версий (альфа/бета): обычное голубое небо, облака, близкий туман.
 * Пустой знакомый мир, в котором никого нет.
 */
@OnlyIn(Dist.CLIENT)
public class GodUsEffects extends DimensionSpecialEffects {
    public GodUsEffects() {
        super(108.0F, true, SkyType.NORMAL, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 color, float brightness) {
        return color.multiply(brightness * 0.94F + 0.06F, brightness * 0.94F + 0.06F, brightness * 0.91F + 0.09F);
    }

    @Override
    public boolean isFoggyAt(int x, int y) {
        return false;
    }
}
