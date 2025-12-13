package com.rinko1231.hmagspells;



import com.rinko1231.hmagspells.config.HMaGSpellsConfig;

import com.rinko1231.hmagspells.init.*;

import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.jetbrains.annotations.NotNull;

@SuppressWarnings("removal")
@Mod(HMaGSpells.MOD_ID)
public class HMaGSpells {
    public static final String MOD_ID = "hmagspells";
    public static final String MODID = "hmagspells"; //下划线很烦

    public HMaGSpells() {
        final IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        HMaGSpellsConfig.setup();
        itemRegistry.ITEMS.register(modEventBus);

        MinecraftForge.EVENT_BUS.register(this);
        EntityRegistry.register(modEventBus);

        NewSpellRegistry.register(modEventBus);

        MobEffectRegistry.MOB_EFFECT_DEFERRED_REGISTER.register(modEventBus);
    }

    //好用的ResourceLocation
    public static ResourceLocation id(@NotNull String path) {
        return new ResourceLocation(MOD_ID, path);
    }

}
