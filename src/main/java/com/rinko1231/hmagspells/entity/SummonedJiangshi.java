package com.rinko1231.hmagspells.entity;

import com.github.mechalopa.hmag.ModConfigs;
import com.github.mechalopa.hmag.registry.ModSoundEvents;
import com.github.mechalopa.hmag.util.ModTags;
import com.github.mechalopa.hmag.util.ModUtils;
import com.github.mechalopa.hmag.world.entity.CommonOrUncommonVariant;
import com.github.mechalopa.hmag.world.entity.ai.goal.LeapAtTargetGoal2;
import com.github.mechalopa.hmag.world.entity.ai.goal.MeleeAttackGoal2;
import com.rinko1231.hmagspells.entity.ai.GenericProtectOwnerTargetGoal;
import com.rinko1231.hmagspells.init.EntityRegistry;
import com.rinko1231.hmagspells.init.NewSpellRegistry;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.effect.SummonTimer;
import io.redspace.ironsspellbooks.entity.mobs.MagicSummon;
import io.redspace.ironsspellbooks.entity.mobs.goals.*;
import io.redspace.ironsspellbooks.util.OwnerHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.time.LocalDate;
import java.time.temporal.ChronoField;
import java.util.UUID;

import static com.rinko1231.hmagspells.init.MobEffectRegistry.SUMMON_JIANGSHI_TIMER;

public class SummonedJiangshi extends Monster implements VariantHolder<CommonOrUncommonVariant>, MagicSummon {
    public static final int SPEED_BONUS_MAX = 7;
    private static final UUID SPEED_MODIFIER_BY_DAMAGE_UUID = UUID.fromString("A25E5B12-7881-3AE6-D9F5-418CB7D9E02E");
    private static final EntityDataAccessor<Integer> DATA_SPEED_BONUS;
    private static final EntityDataAccessor<Integer> DATA_VARIANT_ID;

    static {
        DATA_SPEED_BONUS = SynchedEntityData.defineId(SummonedJiangshi.class, EntityDataSerializers.INT);
        DATA_VARIANT_ID = SynchedEntityData.defineId(SummonedJiangshi.class, EntityDataSerializers.INT);
    }

    protected LivingEntity cachedSummoner;
    protected UUID summonerUUID;
    private int animationTick;
    private int animationTickO;

    public SummonedJiangshi(EntityType<? extends SummonedJiangshi> type, Level level) {
        super(type, level);
        this.xpReward = 0;
    }

    public SummonedJiangshi(Level level, LivingEntity owner) {
        this(EntityRegistry.SUMMONED_JIANGSHI.get(), level);
        this.xpReward = 0;
        this.setSummoner(owner);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(AttributeRegistry.BLOOD_MAGIC_RESIST.get(), 1.25F)
                .add(Attributes.MAX_HEALTH, (double) 40.0F)
                .add(Attributes.MOVEMENT_SPEED, 0.19)
                .add(Attributes.ATTACK_DAMAGE, (double) 6.0F)
                .add(Attributes.ATTACK_KNOCKBACK, (double) 0.5F)
                .add(Attributes.ARMOR, (double) 4.0F)
                .add(Attributes.KNOCKBACK_RESISTANCE, (double) 0.5F)
                .add(Attributes.FOLLOW_RANGE, (double) 24.0F);
    }

    protected boolean shouldDropLoot() {
        return false;
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_SPEED_BONUS, 0);
        this.entityData.define(DATA_VARIANT_ID, CommonOrUncommonVariant.COMMON.getId());
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(6, new GenericFollowOwnerGoal(this, this::getSummoner, 1.5D, 15.0f, 5.0f, false, 25.0f));

        this.goalSelector.addGoal(7, new SummonedJiangshi.LeapGoal(this));
        this.goalSelector.addGoal(8, (new MeleeAttackGoal2(this, (double) 1.0F, false)).useRaiseArm());

        this.goalSelector.addGoal(9, new WaterAvoidingRandomStrollGoal(this, (double) 1.0F));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(11, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new GenericOwnerHurtByTargetGoal(this, this::getSummoner));
        this.targetSelector.addGoal(2, new GenericOwnerHurtTargetGoal(this, this::getSummoner));
        this.targetSelector.addGoal(3, new GenericCopyOwnerTargetGoal(this, this::getSummoner));
        this.targetSelector.addGoal(4, (new GenericHurtByTargetGoal(this, (entity) -> entity == this.getSummoner())).setAlertOthers(new Class[0]));
        this.targetSelector.addGoal(5, new GenericProtectOwnerTargetGoal(this, this::getSummoner));

    }

    public MobType getMobType() {
        return MobType.UNDEAD;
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
        this.onRemovedHelper(this, (SummonTimer) SUMMON_JIANGSHI_TIMER.get());
        super.onRemovedFromWorld();
    }

    @Override
    public boolean isPreventingPlayerRest(@NotNull Player player) {
        return !this.isAlliedTo(player);
    }

    public void tick() {
        if (this.level().isClientSide()) {
            this.animationTickO = this.animationTick;
        }

        super.tick();
        if (this.level().isClientSide()) {
            if (!this.onGround() && !this.isInWaterOrBubble() && !this.isPassenger()) {
                if (this.animationTick < 10) {
                    this.animationTick = Math.min(this.animationTick + 1, 10);
                }
            } else if (this.animationTick > 0) {
                this.animationTick = Math.max(this.animationTick - 5, 0);
            }
        }

    }

    public void aiStep() {
        if (this.level().isClientSide()) {
            if (this.tickCount % Math.max(8 - this.getSpeedBonus(), 1) == 0) {
                this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, this.getRandomX((double) 0.75F), this.getRandomY() - (double) 0.25F, this.getRandomZ((double) 0.75F), (double) 0.0F, (double) 0.0F, (double) 0.0F);
            }
        } else if ((this.isOnFire() || this.getTarget() == null || !this.getTarget().isAlive() || !this.hasLineOfSight(this.getTarget()) || !(this.distanceToSqr(this.getTarget()) <= (double) 64.0F)) && this.getSpeedBonus() > 0 && this.tickCount % 20 == 0 && this.getRandom().nextInt(4) == 0) {
            this.setSpeedBonus(this.getSpeedBonus() - 1);
        }

        //ModUtils.burnInDay(this, this.getRandom(), this.isSunBurnTick());
        super.aiStep();
    }

    public boolean doHurtTarget(Entity entity) {
        if (Utils.doMeleeAttack(this, entity,
                ((AbstractSpell) NewSpellRegistry.SUMMON_JIANGSHI.get())
                        .getDamageSource(this, this.getSummoner()))) {
            ModUtils.catchFire(this, entity, this.getRandom());
            if (entity instanceof LivingEntity) {
                int i = 5;
                if (i > 0) {
                    ((LivingEntity) entity).addEffect(new MobEffectInstance(MobEffects.WITHER, i * 20, 0));
                }
            }

            return true;
        } else {
            return false;
        }
    }

    public boolean hurt(DamageSource source, float amount) {
        if (source.is(ModTags.DamageTypeTags.JIANGSHI_RESISTANT_TO)) {
            amount *= 0.5F;
        }
        if (!this.isNoAi() && !source.is(net.minecraft.tags.DamageTypeTags.NO_ANGER) && !source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE) && !(amount <= 0.0F) && source.getEntity() != null && source.getEntity() instanceof LivingEntity) {
            this.setSpeedBonus(this.getSpeedBonus() + 1);
        }

        return !this.shouldIgnoreDamage(source) && super.hurt(source, amount);

    }

    public void thunderHit(ServerLevel serverLevel, LightningBolt lightningBolt) {
        super.thunderHit(serverLevel, lightningBolt);
        if (!this.isNoAi()) {
            this.setSpeedBonus(0);
        }

    }

    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor levelAccessor, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        spawnData = super.finalizeSpawn(levelAccessor, difficulty, spawnType, spawnData, dataTag);
        RandomSource randomsource = levelAccessor.getRandom();
        this.setVariant(CommonOrUncommonVariant.getSpawnVariant(randomsource, ModConfigs.cachedServer.JIANGSHI_ANOTHER_VARIANT_SPAWN_CHANCE));
        if (this.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            LocalDate localdate = LocalDate.now();
            int i = localdate.get(ChronoField.DAY_OF_MONTH);
            int j = localdate.get(ChronoField.MONTH_OF_YEAR);
            if (j == 10 && i == 31 && randomsource.nextFloat() < 0.25F) {
                this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(randomsource.nextFloat() < 0.1F ? Blocks.JACK_O_LANTERN : Blocks.CARVED_PUMPKIN));
                this.armorDropChances[EquipmentSlot.HEAD.getIndex()] = 0.0F;
            }
        }

        return spawnData;
    }

    public int getSpeedBonus() {
        return (Integer) this.entityData.get(DATA_SPEED_BONUS);
    }

    private void setSpeedBonus(int value) {
        value = Mth.clamp(value, 0, 7);
        if (value != this.getSpeedBonus()) {
            if (!this.level().isClientSide()) {
                this.getAttribute(Attributes.MOVEMENT_SPEED).removeModifier(SPEED_MODIFIER_BY_DAMAGE_UUID);
                if (value > 0) {
                    this.getAttribute(Attributes.MOVEMENT_SPEED).addPermanentModifier(new AttributeModifier(SPEED_MODIFIER_BY_DAMAGE_UUID, "Speed bonus by damage", 0.6 * ((double) value / (double) 7.0F), AttributeModifier.Operation.MULTIPLY_TOTAL));
                }
            }

            this.entityData.set(DATA_SPEED_BONUS, value);
        }

    }

    public CommonOrUncommonVariant getVariant() {
        return CommonOrUncommonVariant.byId((Integer) this.entityData.get(DATA_VARIANT_ID));
    }

    public void setVariant(CommonOrUncommonVariant variant) {
        this.entityData.set(DATA_VARIANT_ID, variant.getId());
    }

    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.setSpeedBonus(compound.getInt("SpeedBonus"));
        this.setVariant(CommonOrUncommonVariant.byId(compound.getInt("Variant")));
        this.summonerUUID = OwnerHelper.deserializeOwner(compound);
    }

    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("SpeedBonus", this.getSpeedBonus());
        compound.putInt("Variant", this.getVariant().getId());
        OwnerHelper.serializeOwner(compound, this.summonerUUID);
    }

    public int getMaxSpawnClusterSize() {
        return 3;
    }

    public double getMyRidingOffset() {
        return -0.45;
    }

    protected float getStandingEyeHeight(Pose pose, EntityDimensions size) {
        return 1.74F;
    }

    @OnlyIn(Dist.CLIENT)
    public float getAnimationScale(float f) {
        return Mth.lerp(f, (float) this.animationTickO / 10.0F, (float) this.animationTick / 10.0F);
    }

    protected SoundEvent getAmbientSound() {
        return (SoundEvent) ModSoundEvents.JIANGSHI_AMBIENT.get();
    }

    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return (SoundEvent) ModSoundEvents.JIANGSHI_HURT.get();
    }

    protected SoundEvent getDeathSound() {
        return (SoundEvent) ModSoundEvents.JIANGSHI_DEATH.get();
    }

    protected void playStepSound(BlockPos pos, BlockState block) {
        this.playSound(SoundEvents.HUSK_STEP, 0.15F, 1.0F);
    }

    @Nonnull
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    private class LeapGoal extends LeapAtTargetGoal2 {
        private final SummonedJiangshi mob;

        public LeapGoal(SummonedJiangshi mob) {
            super(mob, 0.4F, 0.2F, 8.0F, 12);
            this.mob = mob;
        }

        public boolean canUse() {
            return super.canUse() && this.mob.hasLineOfSight(this.mob.getTarget());
        }

        public void start() {
            super.start();
            this.mob.playSound((SoundEvent) ModSoundEvents.JIANGSHI_JUMP.get(), 0.8F, 1.0F);
        }

        public float getMaxAttackDistance() {
            return super.getMaxAttackDistance() - 3.0F * ((float) this.mob.getSpeedBonus() / 7.0F);
        }

        public double getXZD() {
            return super.getXZD() + 0.3 * ((double) this.mob.getSpeedBonus() / (double) 7.0F);
        }
    }
}
