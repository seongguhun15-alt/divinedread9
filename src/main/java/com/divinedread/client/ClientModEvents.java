package com.divinedread.client;

import com.divinedread.DivineDread;
import com.divinedread.client.particle.FaintRainParticle;
import com.divinedread.client.render.ChoirMemberModel;
import com.divinedread.client.render.ChoirMemberRenderer;
import com.divinedread.client.render.FillerModel;
import com.divinedread.client.render.FillerRenderer;
import com.divinedread.client.render.GodUsEffects;
import com.divinedread.client.render.HollowGodModel;
import com.divinedread.client.render.HollowGodRenderer;
import com.divinedread.registry.ModEntities;
import com.divinedread.registry.ModParticles;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DivineDread.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.HOLLOW_GOD.get(), HollowGodRenderer::new);
        event.registerEntityRenderer(ModEntities.CHOIR_MEMBER.get(), ChoirMemberRenderer::new);
        event.registerEntityRenderer(ModEntities.FILLER.get(), FillerRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(HollowGodModel.LAYER, HollowGodModel::createBodyLayer);
        event.registerLayerDefinition(ChoirMemberModel.LAYER, ChoirMemberModel::createBodyLayer);
        event.registerLayerDefinition(FillerModel.LAYER, FillerModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void onRegisterParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.FAINT_RAIN.get(), FaintRainParticle.Provider::new);
    }

    @SubscribeEvent
    public static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("god_us_timer", DreadOverlays::renderTimer);
        event.registerAboveAll("choir_noise", DreadOverlays::renderNoise);
        event.registerAboveAll("transition_fade", DreadOverlays::renderFade);
        event.registerAboveAll("filler_scare", DreadOverlays::renderFillerScare);
        event.registerAboveAll("hollow_god_scare", DreadOverlays::renderScare);
    }

    @SubscribeEvent
    public static void onRegisterDimensionEffects(RegisterDimensionSpecialEffectsEvent event) {
        event.register(DivineDread.id("god_us"), new GodUsEffects());
    }

    private ClientModEvents() {}
}
