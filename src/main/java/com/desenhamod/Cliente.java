package com.desenhamod;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockModelShapes;
import net.minecraft.client.renderer.model.IBakedModel;
import net.minecraft.client.renderer.model.ModelResourceLocation;
import net.minecraft.client.renderer.texture.AtlasTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;

public class Cliente {
    static final int SLOTS = 1024;
    private static Map<Block, Integer> indices;
    private static boolean recarregar;

    static void iniciar() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(Cliente::costurar);
        FMLJavaModLoadingContext.get().getModEventBus().addListener(Cliente::depoisDeCosturar);
        FMLJavaModLoadingContext.get().getModEventBus().addListener(Cliente::trocarModelos);
        MinecraftForge.EVENT_BUS.addListener(Cliente::clique);
        MinecraftForge.EVENT_BUS.addListener(Cliente::tick);
    }

    static int slot(Block bloco) {
        if (indices == null) {
            List<ResourceLocation> nomes = new ArrayList<>(ForgeRegistries.BLOCKS.getKeys());
            nomes.sort(Comparator.comparing(ResourceLocation::toString));
            indices = new HashMap<>();
            for (int i = 0; i < nomes.size(); i++)
                indices.put(ForgeRegistries.BLOCKS.getValue(nomes.get(i)), Math.min(i, SLOTS - 1));
        }
        return indices.getOrDefault(bloco, SLOTS - 1);
    }

    static ResourceLocation textura(int slot) {
        return new ResourceLocation("desenhamod", "block/slot_" + slot);
    }

    static TextureAtlasSprite sprite(Block bloco) {
        return Minecraft.getInstance()
                .getAtlasSpriteGetter(AtlasTexture.LOCATION_BLOCKS_TEXTURE)
                .apply(textura(slot(bloco)));
    }

    private static void costurar(TextureStitchEvent.Pre e) {
        if (!e.getMap().getTextureLocation().equals(AtlasTexture.LOCATION_BLOCKS_TEXTURE)) return;
        for (int i = 0; i < SLOTS; i++) e.addSprite(textura(i));
    }

    private static void depoisDeCosturar(TextureStitchEvent.Post e) {
        if (e.getMap().getTextureLocation().equals(AtlasTexture.LOCATION_BLOCKS_TEXTURE)) recarregar = true;
    }

    private static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase == TickEvent.Phase.END && recarregar) {
            recarregar = false;
            for (Block b : ForgeRegistries.BLOCKS) {
                int[] pixels = Desenhos.carregar(b);
                if (pixels != null) Desenhos.aplicar(b, pixels);
            }
        }
    }

    private static void trocarModelos(ModelBakeEvent e) {
        Map<ResourceLocation, IBakedModel> modelos = e.getModelRegistry();
        for (Block b : ForgeRegistries.BLOCKS) {
            for (BlockState estado : b.getStateContainer().getValidStates()) {
                trocar(modelos, BlockModelShapes.getModelLocation(estado), b);
            }
            // o item do bloco no inventario (so os que sao cubos/3D)
            ResourceLocation item = new ModelResourceLocation(b.getRegistryName(), "inventory");
            IBakedModel m = modelos.get(item);
            if (m != null && m.isGui3d()) trocar(modelos, item, b);
        }
    }

    private static void trocar(Map<ResourceLocation, IBakedModel> modelos, ResourceLocation onde, Block b) {
        IBakedModel original = modelos.get(onde);
        if (original != null && !(original instanceof ModeloDesenhado))
            modelos.put(onde, new ModeloDesenhado(original, b));
    }

    // Botao de quebrar: sem desenho, abre a tela em vez de quebrar
    private static void clique(InputEvent.ClickInputEvent e) {
        if (!e.isAttack()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.world == null || !(mc.objectMouseOver instanceof BlockRayTraceResult)) return;
        BlockState estado = mc.world.getBlockState(((BlockRayTraceResult) mc.objectMouseOver).getPos());
        Block bloco = estado.getBlock();
        if (estado.isAir() || Desenhos.existe(bloco)) return;
        e.setCanceled(true);
        e.setSwingHand(false);
        if (mc.currentScreen == null) mc.displayGuiScreen(new TelaDesenho(bloco));
    }
}
