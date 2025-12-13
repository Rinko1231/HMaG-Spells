package com.rinko1231.hmagspells.renderer.summonedJiangshi;

import com.github.mechalopa.hmag.client.ModModelLayers;
import com.github.mechalopa.hmag.client.renderer.AbstractGirlRenderer;
import com.github.mechalopa.hmag.client.renderer.layers.JiangshiEyesLayer;
import com.github.mechalopa.hmag.client.util.ModClientUtils;
import com.github.mechalopa.hmag.world.entity.CommonOrUncommonVariant;
import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.rinko1231.hmagspells.entity.SummonedJiangshi;
import net.minecraft.Util;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Map;
@OnlyIn(Dist.CLIENT)
public class SummonedJiangshiRenderer extends AbstractGirlRenderer<SummonedJiangshi, SummonedJiangshiModel<SummonedJiangshi>> {
        private static final Map<CommonOrUncommonVariant, ResourceLocation> TEXTURES = (Map) Util.make(Maps.newEnumMap(CommonOrUncommonVariant.class), (p) -> {
            p.put(CommonOrUncommonVariant.COMMON, ModClientUtils.getHMaGEntityTexture("jiangshi/jiangshi_0"));
            p.put(CommonOrUncommonVariant.UNCOMMON, ModClientUtils.getHMaGEntityTexture("jiangshi/jiangshi_1"));
        });

        public SummonedJiangshiRenderer(EntityRendererProvider.Context context) {
            super(context, new SummonedJiangshiModel(context.bakeLayer(ModModelLayers.JIANGSHI)), 0.5F);
            this.addLayer(new SummonedJiangshiEyesLayer(this));
        }

        protected void setupRotations(SummonedJiangshi entity, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTicks) {
            super.setupRotations(entity, poseStack, ageInTicks, rotationYaw, partialTicks);
            if (this.getModel() != null && !((SummonedJiangshiModel)this.getModel()).riding && !((double)entity.walkAnimation.speed() < 0.01)) {
                float f = 15.0F;
                float f1 = entity.walkAnimation.position(partialTicks) + 7.0F;
                float f2 = (Math.abs(f1 % f - 7.5F) - 3.75F) / 3.75F;
                poseStack.mulPose(Axis.ZP.rotationDegrees(2.5F * f2));
            }

        }

        public ResourceLocation getTextureLocation(SummonedJiangshi entity) {
            return (ResourceLocation)TEXTURES.getOrDefault(entity.getVariant(), (ResourceLocation)TEXTURES.get(CommonOrUncommonVariant.COMMON));
        }
    }
