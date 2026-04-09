package com.rinko1231.hmagspells.renderer.summonedJiangshi;


import com.github.mechalopa.hmag.client.renderer.layers.EyesLayer2;
import com.github.mechalopa.hmag.client.util.ModClientUtils;
import com.github.mechalopa.hmag.world.entity.CommonOrUncommonVariant;
import com.google.common.collect.Maps;
import com.rinko1231.hmagspells.entity.SummonedJiangshi;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Map;

@OnlyIn(Dist.CLIENT)
public class SummonedJiangshiEyesLayer<T extends SummonedJiangshi, M extends SummonedJiangshiModel<T>> extends EyesLayer2<T, M> {
    private static final Map<CommonOrUncommonVariant, RenderType> RENDER_TYPES = (Map) Util.make(Maps.newEnumMap(CommonOrUncommonVariant.class), (p) -> {
        p.put(CommonOrUncommonVariant.COMMON, RenderType.eyes(ModClientUtils.getHMaGEntityTexture("jiangshi/jiangshi_eyes_0")));
        p.put(CommonOrUncommonVariant.UNCOMMON, RenderType.eyes(ModClientUtils.getHMaGEntityTexture("jiangshi/jiangshi_eyes_1")));
    });

    public SummonedJiangshiEyesLayer(RenderLayerParent<T, M> renderLayerParent) {
        super(renderLayerParent);
    }

    public RenderType renderType(T entity) {
        return (RenderType)RENDER_TYPES.getOrDefault(entity.getVariant(), (RenderType)RENDER_TYPES.get(CommonOrUncommonVariant.COMMON));
    }
}
