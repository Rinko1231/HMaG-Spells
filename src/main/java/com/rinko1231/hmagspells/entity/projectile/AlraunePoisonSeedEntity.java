package com.rinko1231.hmagspells.entity.projectile;

import com.github.mechalopa.hmag.registry.ModEntityTypes;
import com.github.mechalopa.hmag.world.entity.projectile.ModProjectileItemEntity;
import com.rinko1231.hmagspells.init.NewSpellRegistry;
import io.redspace.ironsspellbooks.damage.DamageSources;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.PlayMessages;

import java.util.List;

import static com.rinko1231.hmagspells.init.EntityRegistry.ALRAUNE_POISON_SEED_ENTITY;

public class AlraunePoisonSeedEntity extends ModProjectileItemEntity {
    public AlraunePoisonSeedEntity(EntityType<? extends AlraunePoisonSeedEntity> type, Level level) {
        super(type, level);
    }

    public AlraunePoisonSeedEntity(Level level, LivingEntity thrower) {
        super(ALRAUNE_POISON_SEED_ENTITY.get(), thrower, level);
    }

    public AlraunePoisonSeedEntity(Level level, double x, double y, double z) {
        super(ALRAUNE_POISON_SEED_ENTITY.get(), x, y, z, level);
    }

    public AlraunePoisonSeedEntity(PlayMessages.SpawnEntity spawnEntity, Level level) {
        this(ALRAUNE_POISON_SEED_ENTITY.get(), level);
    }

    protected Item getDefaultItem() {
        return Items.BEETROOT_SEEDS;
    }

    @OnlyIn(Dist.CLIENT)
    public void handleEntityEvent(byte id) {
        if (id == 3) {
            for(int i = 0; i < 8; ++i) {
                this.level().addParticle(new ItemParticleOption(ParticleTypes.ITEM, this.getItem()), this.getX(), this.getY(), this.getZ(), ((double)this.random.nextFloat() - (double)0.5F) * 0.08, ((double)this.random.nextFloat() - (double)0.5F) * 0.08, ((double)this.random.nextFloat() - (double)0.5F) * 0.08);
            }
        }

    }

    protected void onHitServer(HitResult result) {
        AABB aabb = this.getBoundingBox().inflate((double)4.0F, (double)2.0F, (double)4.0F);
        List<LivingEntity> list = this.level().getEntitiesOfClass(LivingEntity.class, aabb);
        if (!list.isEmpty()) {
            for(LivingEntity livingEntity : list) {
                if (livingEntity.isAffectedByPotions() && !DamageSources.isFriendlyFireBetween(this.getOwner(),livingEntity)) {
                    double d0 = this.distanceToSqr(livingEntity);
                    if (d0 < (double)16.0F) {
                        double d1 = (double)1.0F - Math.sqrt(d0) / (double)4.0F;
                        if (result.getType() == HitResult.Type.ENTITY && ((EntityHitResult)result).getEntity() == livingEntity) {
                            d1 = (double)1.0F;
                        }

                        int i = 0;
                        if (this.level().getDifficulty() == Difficulty.NORMAL) {
                            i = 140;
                        } else if (this.level().getDifficulty() == Difficulty.HARD) {
                            i = 300;
                        }

                        i = (int)(d1 * (double)i + (double)0.5F);
                        if (i > 20) {
                            livingEntity.addEffect(new MobEffectInstance(MobEffects.POISON, i, 0));
                            livingEntity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, i, 0));
                            livingEntity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, i, 0));
                        }
                    }
                }
            }
        }

        this.level().levelEvent(2002, this.blockPosition(), MobEffects.POISON.getColor());
        this.level().broadcastEntityEvent(this, (byte)3);
        super.onHitServer(result);
    }

    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        DamageSources.applyDamage(result.getEntity(),this.getDamage(), NewSpellRegistry.SUMMON_ALRAUNE.get().getDamageSource(this, this.getOwner()));

        //result.getEntity().hurt(this.damageSources().thrown(this, this.getOwner()), this.getDamage());
    }
}
