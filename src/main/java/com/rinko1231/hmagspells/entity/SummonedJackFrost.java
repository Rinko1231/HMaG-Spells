package com.rinko1231.hmagspells.entity;

import com.github.mechalopa.hmag.ModConfigs;
import com.github.mechalopa.hmag.registry.ModSoundEvents;
import com.github.mechalopa.hmag.util.ModTags;
import com.github.mechalopa.hmag.world.entity.ai.goal.RangedAttackGoal2;
import com.rinko1231.hmagspells.api.AnotherMagicManager;
import com.rinko1231.hmagspells.api.MagicSpell;
import com.rinko1231.hmagspells.entity.ai.GenericProtectOwnerTargetGoal;
import com.rinko1231.hmagspells.entity.projectile.JackFrostHardSnowballEntity;
import com.rinko1231.hmagspells.init.EntityRegistry;
import gaia.registry.GaiaSounds;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.effect.SummonTimer;
import io.redspace.ironsspellbooks.entity.mobs.MagicSummon;
import io.redspace.ironsspellbooks.entity.mobs.goals.*;
import io.redspace.ironsspellbooks.entity.spells.icicle.IcicleProjectile;
import io.redspace.ironsspellbooks.entity.spells.ray_of_frost.RayOfFrostVisualEntity;
import io.redspace.ironsspellbooks.util.OwnerHelper;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FrostedIceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import java.util.Objects;
import java.util.UUID;

import static com.rinko1231.hmagspells.init.MobEffectRegistry.SUMMON_JACK_FROST_TIMER;

public class SummonedJackFrost extends Monster implements RangedAttackMob, MagicSummon {
    protected LivingEntity cachedSummoner;
    protected UUID summonerUUID;
    private final AnotherMagicManager anotherMagicManager = new AnotherMagicManager();

    public SummonedJackFrost(EntityType<? extends SummonedJackFrost> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        anotherMagicManager.addSpell(new MagicSpell("castHardSnowball", 30, 2, this::castHardSnowball));
        anotherMagicManager.addSpell(new MagicSpell("icicleShoot", 30, 2, this::icicleShoot));
        anotherMagicManager.addSpell(new MagicSpell("castRayOfFrost", 300, 3, this::castRayOfFrost));

    }
    public SummonedJackFrost(Level level, LivingEntity owner) {
        this(EntityRegistry.SUMMONED_JACK_FROST.get(), level);
        this.xpReward = 0;
        this.setSummoner(owner);
        anotherMagicManager.addSpell(new MagicSpell("castHardSnowball", 30, 2, this::castHardSnowball));
        anotherMagicManager.addSpell(new MagicSpell("icicleShoot", 30, 2, this::icicleShoot));
        anotherMagicManager.addSpell(new MagicSpell("castRayOfFrost", 300, 3, this::castRayOfFrost));

    }
    protected boolean shouldDropLoot() {
        return false;
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(6, new GenericFollowOwnerGoal(this, this::getSummoner, 1.5D, 15.0f, 5.0f, false, 25.0f));

        this.goalSelector.addGoal(7, new RangedAttackGoal2(this, 1.3, 20, 40, 15.0F, true));

        this.goalSelector.addGoal(9, new WaterAvoidingRandomStrollGoal(this, (double)1.0F));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(11, new LookAtPlayerGoal(this, Mob.class, 8.0F));

        this.goalSelector.addGoal(12, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new GenericOwnerHurtByTargetGoal(this, this::getSummoner));
        this.targetSelector.addGoal(2, new GenericOwnerHurtTargetGoal(this, this::getSummoner));
        this.targetSelector.addGoal(3, new GenericCopyOwnerTargetGoal(this, this::getSummoner));
        this.targetSelector.addGoal(4, (new GenericHurtByTargetGoal(this, (entity) -> entity == this.getSummoner())).setAlertOthers(new Class[0]));
        this.targetSelector.addGoal(5, new GenericProtectOwnerTargetGoal(this, this::getSummoner));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(AttributeRegistry.ICE_MAGIC_RESIST.get(), 1.25F)
                .add(Attributes.ATTACK_DAMAGE, 3.0F)
                .add(Attributes.MAX_HEALTH, (double)60.0F)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ARMOR, (double)2.0F);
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
        this.onRemovedHelper(this, (SummonTimer)SUMMON_JACK_FROST_TIMER.get());
        super.onRemovedFromWorld();
    }
    @Override
    public boolean isPreventingPlayerRest(@NotNull Player player) {
        return !this.isAlliedTo(player);
    }


    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide()) {
            if (ModConfigs.cachedServer.JACK_FROST_FREEZES_WATER && ForgeEventFactory.getMobGriefingEvent(this.level(), this) && this.onGround()) {
                BlockState blockstate = Blocks.FROSTED_ICE.defaultBlockState();
                int i = 2;
                BlockPos blockpos = this.blockPosition();
                BlockPos.MutableBlockPos blockpos$mutable = new BlockPos.MutableBlockPos();

                for(BlockPos blockpos1 : BlockPos.betweenClosed(blockpos.offset(-i, -1, -i), blockpos.offset(i, -1, i))) {
                    if (blockpos1.closerToCenterThan(this.position(), (double)i)) {
                        blockpos$mutable.set(blockpos1.getX(), blockpos1.getY() + 1, blockpos1.getZ());
                        BlockState blockstate1 = this.level().getBlockState(blockpos$mutable);
                        if (blockstate1.isAir() && this.level().getBlockState(blockpos1) == FrostedIceBlock.meltsInto() && blockstate.canSurvive(this.level(), blockpos1) && this.level().isUnobstructed(blockstate, blockpos1, CollisionContext.empty()) && !ForgeEventFactory.onBlockPlace(this, BlockSnapshot.create(this.level().dimension(), this.level(), blockpos1), Direction.UP)) {
                            this.level().setBlockAndUpdate(blockpos1, blockstate);
                            this.level().scheduleTick(blockpos1, Blocks.FROSTED_ICE, Mth.nextInt(this.getRandom(), 60, 120));
                        }
                    }
                }
            }
        }

    }

    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.isAlive() && ModConfigs.cachedServer.JACK_FROST_REGEN && (this.isInPowderSnow || this.wasInPowderSnow) && !this.hasEffect(MobEffects.REGENERATION)) {
            this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 2));
        }
        anotherMagicManager.tick();
    }

    public boolean hurt(DamageSource source, float amount) {
        if (source.is(ModTags.DamageTypeTags.JACK_FROST_VULNERABLE_TO)) {
            amount *= 2.0F;
        }

        return !this.shouldIgnoreDamage(source) && super.hurt(source, amount);
    }

    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);

        this.summonerUUID = OwnerHelper.deserializeOwner(compound);
    }

    public void addAdditionalSaveData(CompoundTag compound) {

        OwnerHelper.serializeOwner(compound, this.summonerUUID);
    }
    
    public void performRangedAttack(LivingEntity target, float distance) {
        MagicSpell spell = anotherMagicManager.getRandomAvailableSpell();
        if (spell != null) {
            spell.cast(target, distance);
        }
    }
    public void castHardSnowball(LivingEntity target, float distance) {
        int c = this.getRandom().nextInt(3) + 3;

        for(int i = 0; i < c; ++i) {
            JackFrostHardSnowballEntity snowball = new JackFrostHardSnowballEntity(this.level(), this);
            double d0 = target.getEyeY() - (double)1.1F;
            double d1 = target.getX() - this.getX();
            double d2 = d0 - snowball.getY();
            double d3 = target.getZ() - this.getZ();
            double d4 = Math.sqrt(d1 * d1 + d3 * d3) * 0.2;
            snowball.shoot(d1, d2 + d4, d3, 1.5F, 10.0F);
            snowball.setDamage(this.getATK());
            this.level().addFreshEntity(snowball);
        }

        this.playSound(SoundEvents.SNOW_GOLEM_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.swing(InteractionHand.MAIN_HAND);
    }

    public void castRayOfFrost(LivingEntity target, float distance) {
        this.level().addFreshEntity(new RayOfFrostVisualEntity(this.level(), this.getEyePosition(), target.position(), this));
        DamageSources.applyDamage(target, this.getATK()*2, SpellRegistry.ICICLE_SPELL.get().getDamageSource(this).setFreezeTicks(target.getTicksRequiredToFreeze() + 50));
        MagicManager.spawnParticles(this.level(), ParticleHelper.ICY_FOG, target.getX(), target.getY(), target.getZ(), 4, (double)0.0F, (double)0.0F, (double)0.0F, 0.3, true);
        MagicManager.spawnParticles(this.level(), ParticleHelper.SNOWFLAKE, target.getX(), target.getY(), target.getZ(), 50, (double)0.0F, (double)0.0F, (double)0.0F, 0.3, false);
        this.swing(InteractionHand.MAIN_HAND);
    }
    public float getATK() {
        float ATK = 8;
        if (this.getAttributes().getInstance(Attributes.ATTACK_DAMAGE) != null)
            ATK = (float) Objects.requireNonNull(this.getAttributes().getInstance(Attributes.ATTACK_DAMAGE)).getValue();
        return ATK;
    }

    public void icicleShoot(LivingEntity target, float distanceFactor) {
        this.playSound((SoundEvent) GaiaSounds.GAIA_SHOOT.get(), 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        double d0 = target.getX() - this.getX();
        double d1 = target.getEyeY() - this.getEyeY();
        double d2 = target.getZ() - this.getZ();
        double f1 = (double) Mth.sqrt(distanceFactor) * (double)0.5F;
        Vec3 vec3 = new Vec3(d0 + this.getRandom().nextGaussian() * f1, d1, d2 + this.getRandom().nextGaussian() * f1).normalize();
        IcicleProjectile icicleProjectile = new IcicleProjectile(this.level(), this);
        icicleProjectile.setPos(this.position().add((double)0.0F, (double)this.getEyeHeight() - this.getBoundingBox().getYsize() * (double)0.5F, (double)0.0F));
        icicleProjectile.setOwner(this);
        icicleProjectile.shoot(vec3);
        icicleProjectile.setDamage(SpellRegistry.ICICLE_SPELL.get().getDamageSource(this.getSummoner()).spell().getSpellPower(1, this.getSummoner()));
        this.level().addFreshEntity(icicleProjectile);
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
        this.playSound(SoundEvents.ZOMBIE_STEP, 0.15F, 1.0F);
    }

    @Nonnull
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}