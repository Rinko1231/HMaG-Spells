package com.rinko1231.hmagspells.config;


import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

public class HMaGSpellsConfig {

    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static ForgeConfigSpec SPEC;

    public static ForgeConfigSpec.BooleanValue summonJiangshiAllowLooting;
    public static ForgeConfigSpec.DoubleValue summonedJiangshiBaseHealth;
    public static ForgeConfigSpec.DoubleValue summonedJiangshiBonusHealthSpellPowerRatio;
    public static ForgeConfigSpec.DoubleValue summonedJiangshiBaseAttackDamage;
    public static ForgeConfigSpec.DoubleValue summonedJiangshiBonusATKSpellPowerRatio;

    public static ForgeConfigSpec.BooleanValue summonJackFrostAllowLooting;
    public static ForgeConfigSpec.DoubleValue summonedJackFrostBaseHealth;
    public static ForgeConfigSpec.DoubleValue summonedJackFrostBonusHealthSpellPowerRatio;
    public static ForgeConfigSpec.DoubleValue summonedJackFrostBaseAttackDamage;
    public static ForgeConfigSpec.DoubleValue summonedJackFrostBonusATKSpellPowerRatio;

    public static ForgeConfigSpec.BooleanValue summonAlrauneAllowLooting;
    public static ForgeConfigSpec.DoubleValue summonedAlrauneBaseHealth;
    public static ForgeConfigSpec.DoubleValue summonedAlrauneBonusHealthSpellPowerRatio;
    public static ForgeConfigSpec.DoubleValue summonedAlrauneBaseAttackDamage;
    public static ForgeConfigSpec.DoubleValue summonedAlrauneBonusATKSpellPowerRatio;


    static {


        BUILDER.comment("HMaG Spells Config");

        BUILDER.push("Summon Jiangshi Spell");
        
        summonJiangshiAllowLooting = BUILDER
                .comment("Whether the Spell can be obtained from loot chests")
                .define("summonJiangshiAllowLooting",false);
        summonedJiangshiBaseHealth = BUILDER
                .defineInRange("summonedJiangshiBaseHealth", 20.0f ,1, Integer.MAX_VALUE);
        summonedJiangshiBonusHealthSpellPowerRatio = BUILDER
                .comment("Determines how much bonus health summoned creatures gain from your Spell Power.")
                .defineInRange("summonedJiangshiBonusHealthSpellPowerRatio", 0.3f,0, Integer.MAX_VALUE);
        summonedJiangshiBaseAttackDamage = BUILDER
                .defineInRange("summonedJiangshiBaseAttackDamage", 4.0F ,0,  Integer.MAX_VALUE);
        summonedJiangshiBonusATKSpellPowerRatio = BUILDER
                .comment("Determines how much bonus attack damage summoned creatures gain from your Spell Power.")
                .defineInRange("summonedJiangshiBonusATKSpellPowerRatio", 0.3f,0, Integer.MAX_VALUE);

        BUILDER.pop();

        BUILDER.push("Summon Jack Frost Spell");

        summonJackFrostAllowLooting = BUILDER
                .comment("Whether the Spell can be obtained from loot chests")
                .define("summonJackFrostAllowLooting",false);
        summonedJackFrostBaseHealth = BUILDER
                .defineInRange("summonedJackFrostBaseHealth", 25.0f ,1, Integer.MAX_VALUE);
        summonedJackFrostBonusHealthSpellPowerRatio = BUILDER
                .comment("Determines how much bonus health summoned creatures gain from your Spell Power.")
                .defineInRange("summonedJackFrostBonusHealthSpellPowerRatio", 0.2f,0, Integer.MAX_VALUE);
        summonedJackFrostBaseAttackDamage = BUILDER
                .defineInRange("summonedJackFrostBaseAttackDamage", 2.0F ,0,  Integer.MAX_VALUE);
        summonedJackFrostBonusATKSpellPowerRatio = BUILDER
                .comment("Determines how much bonus attack damage summoned creatures gain from your Spell Power.")
                .defineInRange("summonedJackFrostBonusATKSpellPowerRatio", 0.4f,0, Integer.MAX_VALUE);
        
        BUILDER.pop();

        BUILDER.push("Summon Alraune Spell");

        summonAlrauneAllowLooting = BUILDER
                .comment("Whether the Spell can be obtained from loot chests")
                .define("summonAlrauneAllowLooting",false);
        summonedAlrauneBaseHealth = BUILDER
                .defineInRange("summonedAlrauneBaseHealth", 25.0f ,1, Integer.MAX_VALUE);
        summonedAlrauneBonusHealthSpellPowerRatio = BUILDER
                .comment("Determines how much bonus health summoned creatures gain from your Spell Power.")
                .defineInRange("summonedAlrauneBonusHealthSpellPowerRatio", 0.3f,0, Integer.MAX_VALUE);
        summonedAlrauneBaseAttackDamage = BUILDER
                .defineInRange("summonedAlrauneBaseAttackDamage", 4.0F ,0,  Integer.MAX_VALUE);
        summonedAlrauneBonusATKSpellPowerRatio = BUILDER
                .comment("Determines how much bonus attack damage summoned creatures gain from your Spell Power.")
                .defineInRange("summonedAlrauneBonusATKSpellPowerRatio", 0.3f,0, Integer.MAX_VALUE);
        BUILDER.pop();



        BUILDER.push("MISC");

        //build.define


        SPEC = BUILDER.build();
    }

    @SuppressWarnings("removal")
    public static void setup() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, SPEC, "HMaGSpellsConfig.toml");
    }


}