package com.divinedread.registry;

import com.divinedread.DivineDread;
import com.divinedread.entity.HollowGodEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, DivineDread.MODID);

    /** Пустой Бог: великан ~147 блоков ростом (около 20 деревьев). */
    public static final RegistryObject<EntityType<HollowGodEntity>> HOLLOW_GOD = ENTITIES.register("hollow_god",
            () -> EntityType.Builder.<HollowGodEntity>of(HollowGodEntity::new, MobCategory.MONSTER)
                    .sized(9.0F, 148.0F)
                    .fireImmune()
                    .clientTrackingRange(16)
                    .updateInterval(2)
                    .build(DivineDread.id("hollow_god").toString()));

    private ModEntities() {}
}
