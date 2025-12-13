package com.rinko1231.hmagspells.entity;


import com.github.mechalopa.hmag.ModConfigs;
import com.github.mechalopa.hmag.registry.ModSoundEvents;
import com.github.mechalopa.hmag.util.ModTags;
import com.github.mechalopa.hmag.world.entity.ai.goal.MeleeAttackGoal2;
import com.github.mechalopa.hmag.world.entity.ai.goal.RangedAttackGoal2;
import com.rinko1231.hmagspells.api.AnotherMagicManager;
import com.rinko1231.hmagspells.api.MagicSpell;
import com.rinko1231.hmagspells.entity.ai.GenericProtectOwnerTargetGoal;
import com.rinko1231.hmagspells.entity.projectile.AlraunePoisonSeedEntity;
import com.rinko1231.hmagspells.entity.projectile.NewAcidOrb;
import com.rinko1231.hmagspells.init.EntityRegistry;
import com.rinko1231.hmagspells.init.NewSpellRegistry;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.effect.SummonTimer;
import io.redspace.ironsspellbooks.entity.mobs.MagicSummon;
import io.redspace.ironsspellbooks.entity.mobs.goals.*;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import io.redspace.ironsspellbooks.util.OwnerHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import java.util.Objects;
import java.util.UUID;

import static com.rinko1231.hmagspells.init.MobEffectRegistry.SUMMON_ALRAUNE_TIMER;

public class SummonedAlraune extends Monster implements RangedAttackMob, MagicSummon {
    protected LivingEntity cachedSummoner;
    protected UUID summonerUUID;
    private final AnotherMagicManager anotherMagicManager = new AnotherMagicManager();

    public SummonedAlraune(EntityType<? extends SummonedAlraune> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        anotherMagicManager.addSpell(new MagicSpell("castPoisonSeed", 60, 2, this::castPoisonSeed));
        anotherMagicManager.addSpell(new MagicSpell("castAcidOrbSpell", 300, 3, this::castAcidOrbSpell));

    }
    public SummonedAlraune(Level level, LivingEntity owner) {
        this(EntityRegistry.SUMMONED_ALRAUNE.get(), level);
        this.xpReward = 0;
        this.setSummoner(owner);
        anotherMagicManager.addSpell(new MagicSpell("castPoisonSeed", 60, 2, this::castPoisonSeed));
        anotherMagicManager.addSpell(new MagicSpell("castAcidOrbSpell", 300, 3, this::castAcidOrbSpell));

    }
    protected boolean shouldDropLoot() {
        return false;
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(6, new GenericFollowOwnerGoal(this, this::getSummoner, 1.5D, 15.0f, 5.0f, false, 25.0f));

        this.goalSelector.addGoal(7, new MeleeAttackGoal2(this, (double)1.5F, false, -1.0F, 3.0F));
        this.goalSelector.addGoal(7, new RangedAttackGoal2(this, (double)1.4F, 40, 60, 9.0F, 4.0F, true));

        this.goalSelector.addGoal(9, new WaterAvoidingRandomStrollGoal(this, (double)1.0F));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(11, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new GenericOwnerHurtByTargetGoal(this, this::getSummoner));
        this.targetSelector.addGoal(2, new GenericOwnerHurtTargetGoal(this, this::getSummoner));
        this.targetSelector.addGoal(3, new GenericCopyOwnerTargetGoal(this, this::getSummoner));
        this.targetSelector.addGoal(4, (new GenericHurtByTargetGoal(this, (entity) -> entity == this.getSummoner())).setAlertOthers(new Class[0]));
        this.targetSelector.addGoal(5, new GenericProtectOwnerTargetGoal(this, this::getSummoner));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(AttributeRegistry.NATURE_MAGIC_RESIST.get(), 1.25F)
                .add(Attributes.MAX_HEALTH, (double)60.0F)
                .add(Attributes.MOVEMENT_SPEED, 0.12)
                .add(Attributes.ATTACK_DAMAGE, (double)6.0F)
                .add(Attributes.ARMOR, (double)5.0F)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.98);
    }


    public void onUnSummon() {
        if (!this.level().isClientSide) {
            MagicManager.spawnParticles(this.level(), ParticleTypes.POOF, this.getX(), this.getY(), this.getZ(), 25, 0.4, 0.8, 0.4, 0.03, false);
            this.setRemoved(RemovalReason.DISCARDED);
        }

    }
    @Override
    public void die(@NotNull DamageSource source) {
        this.onDeathHelper();
        super.die(source);
    }

    public void remove(Entity.RemovalReason pReason) {
        super.remove(pReason);
    }

    @Override
    public boolean isAlliedTo(@NotNull Entity other) {
        return super.isAlliedTo(other) || this.isAlliedHelper(other);
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    @org.jetbrains.annotations.Nullable
    public LivingEntity getSummoner() {
        return OwnerHelper.getAndCacheOwner(this.level(), this.cachedSummoner, this.summonerUUID);
    }

    public void setSummoner(@org.jetbrains.annotations.Nullable LivingEntity owner) {
        if (owner != null) {
            this.summonerUUID = owner.getUUID();
            this.cachedSummoner = owner;
        }
    }
    public void onRemovedFromWorld() {
        this.onRemovedHelper(this, (SummonTimer)SUMMON_ALRAUNE_TIMER.get());
        super.onRemovedFromWorld();
    }
    @Override
    public boolean isPreventingPlayerRest(@NotNull Player player) {
        return !this.isAlliedTo(player);
    }

    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.isAlive() && ModConfigs.cachedServer.ALRAUNE_REGEN && this.isInWaterRainOrBubble() && !this.hasEffect(MobEffects.REGENERATION)) {
            this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 2));
        }

        anotherMagicManager.tick();

    }
    /*
    private int switchHealth = 0;
    private static final int SWITCH_INTERVAL = 200;
    private int switchTimer = 0; // 计时器
    public void aiStep()
    {
        // 定时切换逻辑
        if (!this.level().isClientSide) {
            ++this.switchTimer;
            if (this.switchTimer >= SWITCH_INTERVAL) {
                this.switchTimer = 0; // 重置计时

                if (this.switchHealth == 0) {
                    // 切换为近战模式
                    //this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(GaiaRegistry.METAL_DAGGER.get()));
                    this.setGoals(1);
                    this.switchHealth = 1;

                } else {

                    //this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(GaiaRegistry.CAVE_SPIDER_STAFF.get()));
                    this.setGoals(0);
                    this.switchHealth = 0;
                }
            }
        }

    }*/

    public boolean doHurtTarget(Entity entity) {
        if (Utils.doMeleeAttack(this, entity,
                ((AbstractSpell) NewSpellRegistry.SUMMON_ALRAUNE.get())
                        .getDamageSource(this, this.getSummoner()))) {
            if (entity instanceof LivingEntity) {
                int i = 0;
                if (this.level().getDifficulty() == Difficulty.NORMAL) {
                    i = 5;
                } else if (this.level().getDifficulty() == Difficulty.HARD) {
                    i = 10;
                }

                if (i > 0) {
                    ((LivingEntity)entity).addEffect(new MobEffectInstance(MobEffects.POISON, i * 20, 1));
                    ((LivingEntity)entity).addEffect(new MobEffectInstance(MobEffects.WEAKNESS, i * 20, 1));
                    ((LivingEntity)entity).addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, i * 20, 2));
                }
            }

            return true;
        } else {
            return false;
        }
    }

    public boolean hurt(DamageSource source, float amount) {
        if (source.is(ModTags.DamageTypeTags.ALRAUNE_VULNERABLE_TO)) {
            amount *= 2.0F;
        }

        return super.hurt(source, amount) && !this.shouldIgnoreDamage(source);
    }

    public boolean canBeAffected(MobEffectInstance potioneffect) {
        if (ModTags.checkTagContains(potioneffect.getEffect(), ModTags.MobEffectTags.ALRAUNE_IMMUNE_TO)) {
            MobEffectEvent.Applicable event = new MobEffectEvent.Applicable(this, potioneffect);
            MinecraftForge.EVENT_BUS.post(event);
            return event.getResult() == Event.Result.ALLOW;
        } else {
            return super.canBeAffected(potioneffect);
        }
    }
    public float getATK() {
        float ATK = 6;
        if (this.getAttributes().getInstance(Attributes.ATTACK_DAMAGE) != null)
            ATK = (float) Objects.requireNonNull(this.getAttributes().getInstance(Attributes.ATTACK_DAMAGE)).getValue();
        return ATK;
    }
    public void performRangedAttack(LivingEntity target, float distanceFactor) {
        MagicSpell spell = anotherMagicManager.getRandomAvailableSpell();
        if (spell != null) {
            spell.cast(target, distanceFactor);
        }
    }

    public void castPoisonSeed(LivingEntity target, float distanceFactor) {
        int c = this.getRandom().nextInt(3) + 1;

        for(int i = 0; i < c; ++i) {
            AlraunePoisonSeedEntity shot = new AlraunePoisonSeedEntity(this.level(), this);
            double d0 = target.getEyeY() - (double)1.1F;
            double d1 = target.getX() - this.getX();
            double d2 = d0 - shot.getY();
            double d3 = target.getZ() - this.getZ();
            double d4 = Math.sqrt(d1 * d1 + d3 * d3) * 0.15;
            shot.shoot(d1, d2 + d4, d3, 1.5F, 10.0F);
            shot.setDamage(0.66F* this.getATK());
            this.level().addFreshEntity(shot);
        }

        this.playSound(SoundEvents.LLAMA_SPIT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.swing(InteractionHand.MAIN_HAND);
    }

    public void castAcidOrbSpell(LivingEntity target, float dist) {
        Vec3 from = this.getEyePosition();
        Vec3 to = target.getEyePosition();
        Vec3 direction = to.subtract(from).normalize();
        this.level().playSound(
                null,
                this.blockPosition(),
                SoundRegistry.ACID_ORB_CAST.get(),
                SoundSource.NEUTRAL,
                1.0F,
                1.0F + (this.getRandom().nextFloat() - 0.5F) * 0.2F
        );
        NewAcidOrb orb = new NewAcidOrb(this.level(), this);
        Vec3 spawnPos = from.add(direction.scale(0.5D)); // 0.5格前方生成
        this.lookAt(target, 30.0F, 30.0F);
        orb.setPos(spawnPos.x, spawnPos.y - orb.getBoundingBox().getYsize() * 0.5D, spawnPos.z);
        orb.shoot(
                direction.x,
                direction.y,
                direction.z,
                0.85F,
                0.1F
        );
        orb.setDeltaMovement(orb.getDeltaMovement().add((double)0.0F, 0.2, (double)0.0F));
        orb.setExplosionRadius((float) 3);
        orb.setRendLevel(3);
        orb.setRendDuration(10*15);
        this.level().addFreshEntity(orb);
        this.swing(InteractionHand.MAIN_HAND);
    }

    public int getMaxSpawnClusterSize() {
        return 2;
    }

    public double getMyRidingOffset() {
        return -0.45;
    }

    protected float getStandingEyeHeight(Pose pose, EntityDimensions size) {
        return 1.74F;
    }

    protected SoundEvent getAmbientSound() {
        return (SoundEvent) ModSoundEvents.GIRL_MOB_AMBIENT.get();
    }

    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return (SoundEvent)ModSoundEvents.GIRL_MOB_HURT.get();
    }

    protected SoundEvent getDeathSound() {
        return (SoundEvent)ModSoundEvents.GIRL_MOB_DEATH.get();
    }

    protected void playStepSound(BlockPos pos, BlockState block) {
        this.playSound(SoundEvents.DROWNED_STEP, 0.15F, 1.0F);
    }
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);

        this.summonerUUID = OwnerHelper.deserializeOwner(compound);
    }

    public void addAdditionalSaveData(CompoundTag compound) {

        OwnerHelper.serializeOwner(compound, this.summonerUUID);
    }

    @Nonnull
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
