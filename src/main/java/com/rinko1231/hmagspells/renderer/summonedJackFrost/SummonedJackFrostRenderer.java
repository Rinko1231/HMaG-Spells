package com.rinko1231.hmagspells.renderer.summonedJackFrost;

import com.github.mechalopa.hmag.client.ModModelLayers;
import com.github.mechalopa.hmag.client.renderer.AbstractGirlRenderer;
import com.github.mechalopa.hmag.client.util.ModClientUtils;
import com.rinko1231.hmagspells.entity.SummonedJackFrost;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
@OnlyIn(Dist.CLIENT)
public class SummonedJackFrostRenderer extends AbstractGirlRenderer<SummonedJackFrost, SummonedJackFrostModel<SummonedJackFrost>> {
        private static final ResourceLocation TEXTURE = ModClientUtils.getHMaGEntityTexture("jack_frost");

        public SummonedJackFrostRenderer(EntityRendererProvider.Context context) {
            super(context, new SummonedJackFrostModel(context.bakeLayer(ModModelLayers.JACK_FROST)), 0.5F, -1);
        }

        public ResourceLocation getTextureLocation(SummonedJackFrost entity) {
            return TEXTURE;
        }
}
