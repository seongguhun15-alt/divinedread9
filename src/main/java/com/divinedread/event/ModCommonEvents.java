package com.divinedread.event;

import com.divinedread.DivineDread;
import com.divinedread.entity.AngelEntity;
import com.divinedread.entity.BaristaEntity;
import com.divinedread.entity.ChoirMemberEntity;
import com.divinedread.entity.CrawlerEntity;
import com.divinedread.entity.WatcherEntity;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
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
        event.put(ModEntities.ANGEL.get(), AngelEntity.createAttributes().build());
        event.put(ModEntities.CRAWLER.get(), CrawlerEntity.createAttributes().build());
        event.put(ModEntities.WATCHER.get(), WatcherEntity.createAttributes().build());
        event.put(ModEntities.BARISTA.get(), BaristaEntity.createAttributes().build());
    }

    /** Ангел и Ползун появляются сами, как обычные монстры: в темноте, редко. */
    @SubscribeEvent
    public static void onSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(ModEntities.ANGEL.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModEntities.CRAWLER.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    private ModCommonEvents() {}
}
