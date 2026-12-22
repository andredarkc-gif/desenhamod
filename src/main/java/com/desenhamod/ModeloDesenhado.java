package com.desenhamod;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.renderer.model.BakedQuad;
import net.minecraft.client.renderer.model.IBakedModel;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Direction;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.IModelData;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Mesmo formato do bloco original, mas com a textura do jogador. */
public class ModeloDesenhado extends BakedModelWrapper<IBakedModel> {
    private final Block bloco;

    public ModeloDesenhado(IBakedModel original, Block bloco) {
        super(original);
        this.bloco = bloco;
    }

    @Override
    public List<BakedQuad> getQuads(BlockState estado, Direction lado, Random rand) {
        return pintar(originalModel.getQuads(estado, lado, rand));
    }

    @Override
    public List<BakedQuad> getQuads(BlockState estado, Direction lado, Random rand, IModelData dados) {
        return pintar(originalModel.getQuads(estado, lado, rand, dados));
    }

    private List<BakedQuad> pintar(List<BakedQuad> quads) {
        TextureAtlasSprite sprite = Cliente.sprite(bloco);
        List<BakedQuad> novos = new ArrayList<>(quads.size());
        for (BakedQuad q : quads) {
            int[] v = q.getVertexData().clone();
            float minU = Float.MAX_VALUE, minV = Float.MAX_VALUE, maxU = -Float.MAX_VALUE, maxV = -Float.MAX_VALUE;
            for (int i = 0; i < 4; i++) {
                float u = Float.intBitsToFloat(v[i * 8 + 4]), w = Float.intBitsToFloat(v[i * 8 + 5]);
                minU = Math.min(minU, u); maxU = Math.max(maxU, u);
                minV = Math.min(minV, w); maxV = Math.max(maxV, w);
            }
            for (int i = 0; i < 4; i++) {
                float u = Float.intBitsToFloat(v[i * 8 + 4]), w = Float.intBitsToFloat(v[i * 8 + 5]);
                double pu = maxU > minU ? (u - minU) / (maxU - minU) : 0;
                double pv = maxV > minV ? (w - minV) / (maxV - minV) : 0;
                v[i * 8 + 4] = Float.floatToRawIntBits(sprite.getInterpolatedU(pu * 16));
                v[i * 8 + 5] = Float.floatToRawIntBits(sprite.getInterpolatedV(pv * 16));
            }
            // tintIndex -1: grama e folhas nao pintam seu desenho de verde
            novos.add(new BakedQuad(v, -1, q.getFace(), sprite, q.applyDiffuseLighting()));
        }
        return novos;
    }

    @Override
    public TextureAtlasSprite getParticleTexture() {
        return Cliente.sprite(bloco);
    }

    @Override
    public TextureAtlasSprite getParticleTexture(IModelData dados) {
        return Cliente.sprite(bloco);
    }

    @Override
    public IBakedModel handlePerspective(ItemCameraTransforms.TransformType tipo, MatrixStack matriz) {
        super.handlePerspective(tipo, matriz);
        return this;
    }
}
