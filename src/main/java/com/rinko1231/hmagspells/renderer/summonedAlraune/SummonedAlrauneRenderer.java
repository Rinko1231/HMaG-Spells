package com.rinko1231.hmagspells.renderer.summonedAlraune;

import com.github.mechalopa.hmag.client.ModModelLayers;

import com.github.mechalopa.hmag.client.renderer.AbstractGirlRenderer;
import com.github.mechalopa.hmag.client.util.ModClientUtils;

import com.rinko1231.hmagspells.entity.SummonedAlraune;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SummonedAlrauneRenderer extends AbstractGirlRenderer<SummonedAlraune, SummonedAlrauneModel<SummonedAlraune>> {
    private static final ResourceLocation TEXTURE = ModClientUtils.getHMaGEntityTexture("alraune");

    public SummonedAlrauneRenderer(EntityRendererProvider.Context context) {
        super(context, new SummonedAlrauneModel(context.bakeLayer(ModModelLayers.ALRAUNE)), 0.5F, -1);
    }

    public ResourceLocation getTextureLocation(SummonedAlraune entity) {
        return TEXTURE;
    }
}
