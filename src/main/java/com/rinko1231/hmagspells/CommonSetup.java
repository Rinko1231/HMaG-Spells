package com.rinko1231.hmagspells;


import com.rinko1231.hmagspells.init.EntityRegistry;
import com.rinko1231.hmagspells.entity.*;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;


import static com.rinko1231.hmagspells.HMaGSpells.MODID;

@Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class CommonSetup {
    @SubscribeEvent
    public static void onEntityAttributeCreation(EntityAttributeCreationEvent event) {

        event.put(EntityRegistry.SUMMONED_JIANGSHI.get(),
                SummonedJiangshi.createAttributes().build());
        event.put(EntityRegistry.SUMMONED_JACK_FROST.get(),
                SummonedJiangshi.createAttributes().build());
        event.put(EntityRegistry.SUMMONED_ALRAUNE.get(),
                SummonedJiangshi.createAttributes().build());


    }
}
