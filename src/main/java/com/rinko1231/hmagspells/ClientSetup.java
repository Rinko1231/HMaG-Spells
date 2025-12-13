package com.rinko1231.hmagspells;

import com.github.mechalopa.hmag.client.renderer.ModThrownItemRenderer;

import com.rinko1231.hmagspells.init.EntityRegistry;

import com.rinko1231.hmagspells.renderer.summonedAlraune.SummonedAlrauneRenderer;

import com.rinko1231.hmagspells.renderer.summonedJackFrost.SummonedJackFrostRenderer;
import com.rinko1231.hmagspells.renderer.summonedJiangshi.SummonedJiangshiRenderer;

import io.redspace.ironsspellbooks.entity.spells.acid_orb.AcidOrbRenderer;
import io.redspace.ironsspellbooks.entity.spells.poison_arrow.PoisonArrowRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;


import static com.rinko1231.hmagspells.HMaGSpells.MOD_ID;

@Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void rendererRegister(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(EntityRegistry.SUMMONED_JIANGSHI.get(), SummonedJiangshiRenderer::new);
        event.registerEntityRenderer(EntityRegistry.SUMMONED_JACK_FROST.get(), SummonedJackFrostRenderer::new);
        event.registerEntityRenderer(EntityRegistry.SUMMONED_ALRAUNE.get(), SummonedAlrauneRenderer::new);


        event.registerEntityRenderer(EntityRegistry.JACK_FROST_HARD_SNOWBALL_ENTITY.get(), ModThrownItemRenderer::new);
        event.registerEntityRenderer(EntityRegistry.ALRAUNE_POISON_SEED_ENTITY.get(), ModThrownItemRenderer::new);



        //Sub Summon

        //Projectile
        event.registerEntityRenderer(EntityRegistry.NEW_POISON_CLOUD.get(), NoopRenderer::new);
        event.registerEntityRenderer(EntityRegistry.NEW_POISON_ARROW.get(), PoisonArrowRenderer::new);
        event.registerEntityRenderer(EntityRegistry.NEW_ACID_ORB.get(), AcidOrbRenderer::new);
    }
    /*
    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
 }


    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {
 }*/

}
