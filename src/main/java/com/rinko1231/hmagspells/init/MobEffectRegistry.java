package com.rinko1231.hmagspells.init;




import io.redspace.ironsspellbooks.effect.SummonTimer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;


import static com.rinko1231.hmagspells.HMaGSpells.MOD_ID;
public class MobEffectRegistry {
    public static final DeferredRegister<MobEffect> MOB_EFFECT_DEFERRED_REGISTER;



    public static final RegistryObject<MobEffect> SUMMON_JIANGSHI_TIMER;
    public static final RegistryObject<MobEffect> SUMMON_JACK_FROST_TIMER;
    public static final RegistryObject<MobEffect> SUMMON_ALRAUNE_TIMER;


    static {
        MOB_EFFECT_DEFERRED_REGISTER = DeferredRegister.create(Registries.MOB_EFFECT, MOD_ID);


        SUMMON_JIANGSHI_TIMER = MOB_EFFECT_DEFERRED_REGISTER.register("summon_jiangshi_timer",
                () -> new SummonTimer(MobEffectCategory.BENEFICIAL, 9876543));
        SUMMON_ALRAUNE_TIMER = MOB_EFFECT_DEFERRED_REGISTER.register("summon_alraune_timer",
                () -> new SummonTimer(MobEffectCategory.BENEFICIAL, 12495141));
        SUMMON_JACK_FROST_TIMER = MOB_EFFECT_DEFERRED_REGISTER.register("summon_jack_frost_timer",
                () -> new SummonTimer(MobEffectCategory.BENEFICIAL, 12495141));
    }

    public MobEffectRegistry() {
    }

    public static void register(IEventBus eventBus) {
        MOB_EFFECT_DEFERRED_REGISTER.register(eventBus);
    }
}