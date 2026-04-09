package com.rinko1231.hmagspells.spell.blood;

import com.rinko1231.hmagspells.HMaGSpells;
import com.rinko1231.hmagspells.config.HMaGSpellsConfig;

import com.rinko1231.hmagspells.entity.SummonedJiangshi;
import com.rinko1231.hmagspells.utils.MyUtils;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.*;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;
@SuppressWarnings("removal")
@AutoSpellConfig
public class SummonJiangshiSpell extends AbstractSpell {
    private final ResourceLocation spellId = HMaGSpells.id("summon_jiangshi");
    private final DefaultConfig defaultConfig;

    public SummonJiangshiSpell() {
        this.defaultConfig = (new DefaultConfig())
                .setMinRarity(SpellRarity.UNCOMMON)
                .setSchoolResource(SchoolRegistry.BLOOD_RESOURCE)
                .setMaxLevel(5)
                .setAllowCrafting(false)
                .setCooldownSeconds((double) 120.0F).build();
        this.manaCostPerLevel = 10;
        this.baseSpellPower = 10;
        this.spellPowerPerLevel = 5;
        this.castTime = 20;
        this.baseManaCost = 60;
    }

    public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
        return List.of(
                Component.translatable("ui.irons_spellbooks.summon_count",
                        new Object[]{Utils.stringTruncation(this.getSummonCount(spellLevel) , 1)}),
                Component.translatable("ui.irons_spellbooks.hp",
                        new Object[]{Utils.stringTruncation( (double) this.getSummonHealth(spellLevel, caster) , 1)}),
                Component.translatable("ui.irons_spellbooks.damage",
                        new Object[]{Utils.stringTruncation( (double) this.getSummonDamage(spellLevel, caster) , 1)})
        );
    }

    @Override
    public boolean allowLooting() {
        return HMaGSpellsConfig.summonJiangshiAllowLooting.get();
    }

    public CastType getCastType() {
        return CastType.LONG;
    }

    public DefaultConfig getDefaultConfig() {
        return this.defaultConfig;
    }

    public ResourceLocation getSpellResource() {
        return this.spellId;
    }

    public Optional<SoundEvent> getCastStartSound() {
        return Optional.of(SoundEvents.EVOKER_PREPARE_SUMMON);
    }

    public Optional<SoundEvent> getCastFinishSound() {
        return Optional.of(SoundEvents.EVOKER_CAST_SPELL);
    }

    public float extraHealthBasedOnSpellPower(int spellLevel, LivingEntity caster) {
        return HMaGSpellsConfig.summonedJiangshiBonusHealthSpellPowerRatio.get().floatValue() * this.getSpellPower(spellLevel, caster);
    }
    public float extraATKBasedOnSpellPower(int spellLevel, LivingEntity caster) {
        return HMaGSpellsConfig.summonedJiangshiBonusATKSpellPowerRatio.get().floatValue() * this.getSpellPower(spellLevel, caster);
    }
    public float getSummonHealth(int spellLevel, LivingEntity caster)
    {
        return HMaGSpellsConfig.summonedJiangshiBaseHealth.get().floatValue() + this.extraHealthBasedOnSpellPower(spellLevel, caster);
    }
    public float getSummonDamage(int spellLevel, LivingEntity caster)
    {
        return HMaGSpellsConfig.summonedJiangshiBaseAttackDamage.get().floatValue() + this.extraATKBasedOnSpellPower(spellLevel, caster);
    }
    public int getSummonCount(int spellLevel)
    {
        int summonCount = MyUtils.maxCap(7,(int)(spellLevel/2)) +1;
        return MyUtils.minCap(1,summonCount);
    }
    public int getRecastCount(int spellLevel, @Nullable LivingEntity entity) {
        return 2;
    }

    public void onRecastFinished(ServerPlayer serverPlayer, RecastInstance recastInstance, RecastResult recastResult, ICastDataSerializable castDataSerializable) {
        if (SummonManager.recastFinishedHelper(serverPlayer, recastInstance, recastResult, castDataSerializable)) {
            super.onRecastFinished(serverPlayer, recastInstance, recastResult, castDataSerializable);
        }

    }

    public ICastDataSerializable getEmptyCastData() {
        return new SummonedEntitiesCastData();
    }
    public void onCast(Level world, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
        PlayerRecasts recasts = playerMagicData.getPlayerRecasts();
        if (!recasts.hasRecastForSpell(this)) {
            SummonedEntitiesCastData summonedEntitiesCastData = new SummonedEntitiesCastData();
            int summonTime = 12000;
            for (int i = 0; i < this.getSummonCount(spellLevel); ++i) {
                SummonedJiangshi summonedJIANGSHI = new SummonedJiangshi(world, entity);

                summonedJIANGSHI.getAttributes().getInstance(Attributes.ATTACK_DAMAGE).setBaseValue((double) this.getSummonDamage(spellLevel, entity));
                summonedJIANGSHI.getAttributes().getInstance(Attributes.MAX_HEALTH).setBaseValue((double) this.getSummonHealth(spellLevel, entity));
                summonedJIANGSHI.setHealth(summonedJIANGSHI.getMaxHealth());

                summonedJIANGSHI.moveTo(entity.getEyePosition().add(new Vec3(Utils.getRandomScaled((double) 2.0F), (double) 1.0F, Utils.getRandomScaled((double) 2.0F))));
                summonedJIANGSHI.finalizeSpawn((ServerLevel) world, world.getCurrentDifficultyAt(summonedJIANGSHI.getOnPos()), MobSpawnType.MOB_SUMMONED, (SpawnGroupData) null, null);
                //SummonedJIANGSHI creature = (SummonedJIANGSHI) ((SpellSummonEvent) NeoForge.EVENT_BUS.post(new SpellSummonEvent(entity, summonedJIANGSHI, this.spellId, spellLevel))).getCreature();
                //summonedJIANGSHI.addEffect(new MobEffectInstance(SUMMON_JIANGSHI_TIMER.get(), summonTime, 0, false, false, false));
                world.addFreshEntity(summonedJIANGSHI);
                SummonManager.initSummon(entity, summonedJIANGSHI, summonTime, summonedEntitiesCastData);
            }
                RecastInstance recastInstance = new RecastInstance(this.getSpellId(), spellLevel, this.getRecastCount(spellLevel, entity), summonTime, castSource, summonedEntitiesCastData);
                recasts.addRecast(recastInstance, playerMagicData);
            }

        super.onCast(world, spellLevel, entity, castSource, playerMagicData);
    }

}
