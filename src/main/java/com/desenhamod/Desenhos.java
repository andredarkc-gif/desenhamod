package com.desenhamod;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AtlasTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;

/** Salva os desenhos em .minecraft/desenhos e envia para a textura do jogo. */
public class Desenhos {
    private static File arquivo(Block b) {
        String nome = b.getRegistryName().toString().replace(':', '_').replace('/', '_');
        return new File(new File(Minecraft.getInstance().gameDir, "desenhos"), nome + ".png");
    }

    static boolean existe(Block b) {
        return arquivo(b).isFile();
    }

    static void salvar(Block b, int[] argb) {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        img.setRGB(0, 0, 16, 16, argb, 0, 16);
        File f = arquivo(b);
        f.getParentFile().mkdirs();
        try {
            ImageIO.write(img, "png", f);
        } catch (IOException e) {
            e.printStackTrace();
        }
        aplicar(b, argb);
    }

    static int[] carregar(Block b) {
        if (!existe(b)) return null;
        try {
            BufferedImage img = ImageIO.read(arquivo(b));
            if (img == null || img.getWidth() != 16 || img.getHeight() != 16) return null;
            return img.getRGB(0, 0, 16, 16, null, 0, 16);
        } catch (IOException e) {
            return null;
        }
    }

    /** Escreve os pixels direto no atlas: o bloco muda na hora. */
    static void aplicar(Block b, int[] argb) {
        TextureAtlasSprite sprite = Cliente.sprite(b);
        Minecraft.getInstance().getTextureManager().bindTexture(AtlasTexture.LOCATION_BLOCKS_TEXTURE);
        int largura = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
        int altura = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
        int x = Math.round(sprite.getMinU() * largura);
        int y = Math.round(sprite.getMinV() * altura);

        GL11.glPixelStorei(GL11.GL_UNPACK_ROW_LENGTH, 0);
        GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_PIXELS, 0);
        GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_ROWS, 0);
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 4);

        for (int nivel = 0; nivel <= 4; nivel++) {
            if (GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, nivel, GL11.GL_TEXTURE_WIDTH) == 0) break;
            int tam = 16 >> nivel, passo = 1 << nivel;
            ByteBuffer buf = BufferUtils.createByteBuffer(tam * tam * 4);
            for (int py = 0; py < tam; py++) {
                for (int px = 0; px < tam; px++) {
                    int c = argb[py * passo * 16 + px * passo];
                    buf.put((byte) (c >> 16)).put((byte) (c >> 8)).put((byte) c).put((byte) (c >>> 24));
                }
            }
            buf.flip();
            GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D, nivel, x >> nivel, y >> nivel, tam, tam,
                    GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buf);
        }
    }
}
