package com.rinko1231.hmagspells.entity.projectile;

import com.github.mechalopa.hmag.world.entity.projectile.ModProjectileItemEntity;
import com.rinko1231.hmagspells.init.EntityRegistry;
import com.rinko1231.hmagspells.init.NewSpellRegistry;
import io.redspace.ironsspellbooks.damage.DamageSources;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.PlayMessages;

public class JackFrostHardSnowballEntity extends ModProjectileItemEntity {
    public JackFrostHardSnowballEntity(EntityType<? extends ModProjectileItemEntity> type, Level level) {
        super(type, level);
    }

    public JackFrostHardSnowballEntity(Level level, LivingEntity thrower) {
        super(EntityRegistry.JACK_FROST_HARD_SNOWBALL_ENTITY.get(), thrower, level);
    }

    public JackFrostHardSnowballEntity(Level level, double x, double y, double z) {
        super(EntityRegistry.JACK_FROST_HARD_SNOWBALL_ENTITY.get(), x, y, z, level);
    }

    public JackFrostHardSnowballEntity(PlayMessages.SpawnEntity spawnEntity, Level level) {
        this(EntityRegistry.JACK_FROST_HARD_SNOWBALL_ENTITY.get(), level);
    }

    protected Item getDefaultItem() {
        return Items.SNOWBALL;
    }

    @OnlyIn(Dist.CLIENT)
    private ParticleOptions getParticle() {
        ItemStack stack = this.getItemRaw();
        return (ParticleOptions)(stack.isEmpty() ? ParticleTypes.ITEM_SNOWBALL : new ItemParticleOption(ParticleTypes.ITEM, stack));
    }

    @OnlyIn(Dist.CLIENT)
    public void handleEntityEvent(byte id) {
        if (id == 3) {
            ParticleOptions particleoptions = this.getParticle();

            for(int i = 0; i < 8; ++i) {
                this.level().addParticle(particleoptions, this.getX(), this.getY(), this.getZ(), (double)0.0F, (double)0.0F, (double)0.0F);
            }
        }

    }

    protected void onHitServer(HitResult result) {
        this.level().broadcastEntityEvent(this, (byte)3);
        super.onHitServer(result);
    }

    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        float f = this.getDamage();
        Entity entity = result.getEntity();
        f = (float)((double)f * (double)2.0F);
        DamageSources.applyDamage(entity,f, NewSpellRegistry.SUMMON_JACK_FROST.get().getDamageSource(this, this.getOwner()).setFreezeTicks(entity.getTicksRequiredToFreeze() + 20));
        //entity.hurt(this.damageSources().thrown(this, this.getOwner()), f);
    }
}
