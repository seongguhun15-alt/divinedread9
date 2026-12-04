package com.divinedread.event;

import com.divinedread.DivineDread;
import com.divinedread.entity.ChoirMemberEntity;
import com.divinedread.entity.FillerEntity;
import com.divinedread.entity.HollowGodEntity;
import com.divinedread.registry.ModEntities;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DivineDread.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModCommonEvents {
    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.HOLLOW_GOD.get(), HollowGodEntity.createAttributes().build());
        event.put(ModEntities.CHOIR_MEMBER.get(), ChoirMemberEntity.createAttributes().build());
        event.put(ModEntities.FILLER.get(), FillerEntity.createAttributes().build());
    }

    private ModCommonEvents() {}
}
