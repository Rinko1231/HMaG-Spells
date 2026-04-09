package com.rinko1231.hmagspells.init;

import com.rinko1231.hmagspells.HMaGSpells;

import com.rinko1231.hmagspells.entity.*;

import com.rinko1231.hmagspells.entity.projectile.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import static com.rinko1231.hmagspells.HMaGSpells.MODID;


public class EntityRegistry {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, MODID);

    public static final RegistryObject<EntityType<SummonedJiangshi>> SUMMONED_JIANGSHI =
            ENTITIES.register("summoned_jiangshi",
                    () -> EntityType.Builder.<SummonedJiangshi>of(SummonedJiangshi::new, MobCategory.MISC)
                            .sized(0.6F, 1.95F)
                            .clientTrackingRange(8)
                            .setUpdateInterval(3)
                            .setShouldReceiveVelocityUpdates(false)
                            .build((HMaGSpells.id( "summoned_jiangshi")).toString()));
    public static final RegistryObject<EntityType<SummonedJackFrost>> SUMMONED_JACK_FROST =
            ENTITIES.register("summoned_jack_frost",
                    () -> EntityType.Builder.<SummonedJackFrost>of(SummonedJackFrost::new, MobCategory.MISC)
                            .sized(0.6F, 1.95F)
                            .immuneTo(new Block[]{Blocks.POWDER_SNOW})
                            .clientTrackingRange(8)
                            .setUpdateInterval(3)
                            .setShouldReceiveVelocityUpdates(false)
                            .build((HMaGSpells.id( "summoned_jack_frost")).toString()));
    public static final RegistryObject<EntityType<SummonedAlraune>> SUMMONED_ALRAUNE =
            ENTITIES.register("summoned_alraune",
                    () -> EntityType.Builder.<SummonedAlraune>of(SummonedAlraune::new, MobCategory.MISC)
                            .sized(0.6F, 1.95F)
                            .setTrackingRange(8)
                            .setUpdateInterval(3)
                            .setShouldReceiveVelocityUpdates(false)
                            .build((HMaGSpells.id( "summoned_alraune")).toString()));

    public static final RegistryObject<EntityType<NewPoisonCloud>> NEW_POISON_CLOUD =
            ENTITIES.register("new_poison_cloud",
                    () -> EntityType.Builder.<NewPoisonCloud>of(NewPoisonCloud::new, MobCategory.MISC)
                            .sized(4.0F, 1.2F)
                            .clientTrackingRange(64)
                            .build((HMaGSpells.id( "new_poison_cloud")).toString()));
    public static final RegistryObject<EntityType<NewPoisonArrow>> NEW_POISON_ARROW =
            ENTITIES.register("new_poison_arrow",
                    () -> EntityType.Builder.<NewPoisonArrow>of(NewPoisonArrow::new, MobCategory.MISC)
                            .sized(0.5F, 0.5F)
                            .clientTrackingRange(64)
                            .build((HMaGSpells.id( "new_poison_arrow")).toString()));
    public static final RegistryObject<EntityType<NewAcidOrb>> NEW_ACID_ORB =
            ENTITIES.register("new_acid_orb",
                    () -> EntityType.Builder.<NewAcidOrb>of(NewAcidOrb::new, MobCategory.MISC)
                            .sized(0.75F, 0.75F)
                            .clientTrackingRange(64)
                            .build((HMaGSpells.id( "new_acid_orb")).toString()));
    public static final RegistryObject<EntityType<JackFrostHardSnowballEntity>> JACK_FROST_HARD_SNOWBALL_ENTITY =
            ENTITIES.register("jack_frost_hard_snowball_entity",
                    () -> EntityType.Builder.<JackFrostHardSnowballEntity>of(JackFrostHardSnowballEntity::new, MobCategory.MISC)
                            .sized(0.25F, 0.25F)
                            .setTrackingRange(4)
                            .setUpdateInterval(10)
                            .setShouldReceiveVelocityUpdates(true)
                            .setCustomClientFactory(JackFrostHardSnowballEntity::new)
                            .build((HMaGSpells.id( "jack_frost_hard_snowball_entity")).toString()));
    public static final RegistryObject<EntityType<AlraunePoisonSeedEntity>> ALRAUNE_POISON_SEED_ENTITY =
            ENTITIES.register("alraune_poison_seed_entity",
                    () -> EntityType.Builder.<AlraunePoisonSeedEntity>of(AlraunePoisonSeedEntity::new, MobCategory.MISC)
                            .sized(0.25F, 0.25F)
                            .setTrackingRange(4)
                            .setUpdateInterval(10)
                            .setShouldReceiveVelocityUpdates(true)
                            .setCustomClientFactory(AlraunePoisonSeedEntity::new)
                            .build((HMaGSpells.id( "alraune_poison_seed_entity")).toString()));

    public static void register(IEventBus eventBus) {
        ENTITIES.register(eventBus);
    }
}