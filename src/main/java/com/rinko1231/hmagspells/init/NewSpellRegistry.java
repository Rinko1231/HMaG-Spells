package com.rinko1231.hmagspells.init;



import com.rinko1231.hmagspells.spell.blood.SummonJiangshiSpell;
import com.rinko1231.hmagspells.spell.ice.SummonJackFrostSpell;
import com.rinko1231.hmagspells.spell.nature.SummonAlrauneSpell;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import static com.rinko1231.hmagspells.HMaGSpells.MODID;


public class NewSpellRegistry {
    public static final DeferredRegister<AbstractSpell> SPELLS =
            DeferredRegister.create(SpellRegistry.SPELL_REGISTRY_KEY, MODID);

    public static final RegistryObject<AbstractSpell> SUMMON_ALRAUNE =
            SPELLS.register("summon_alraune", SummonAlrauneSpell::new);

    public static final RegistryObject<AbstractSpell> SUMMON_JIANGSHI =
            SPELLS.register("summon_jiangshi", SummonJiangshiSpell::new);

    public static final RegistryObject<AbstractSpell> SUMMON_JACK_FROST =
            SPELLS.register("summon_jack_frost", SummonJackFrostSpell::new);


    public static void register(IEventBus eventBus) {
        SPELLS.register(eventBus);
    }
}
