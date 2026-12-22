package com.desenhamod;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.block.Block;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.StringTextComponent;

import java.util.Arrays;

public class TelaDesenho extends Screen {
    private static final int[] CORES = {
        0xFF000000, 0xFF555555, 0xFFAAAAAA, 0xFFFFFFFF, 0xFF7A4A24, 0xFFB98A57, 0xFFD32F2F, 0xFFFF8C00,
        0xFFFFDD33, 0xFF6ABE30, 0xFF2E6B2E, 0xFF35C4D7, 0xFF2D5BD0, 0xFF7B3FB5, 0xFFF06FAF, 0xFFF2C6A0
    };
    private static final int CEL = 9, MINIMO = 64;

    private final Block bloco;
    private final int[] pixels = new int[256];
    private final boolean[] pintado = new boolean[256];
    private int cor = CORES[0];
    private int total;
    private Button pronto;

    public TelaDesenho(Block bloco) {
        super(new StringTextComponent("Desenhe o bloco"));
        this.bloco = bloco;
        Arrays.fill(pixels, 0xFFFFFFFF);
    }

    private int gradeX() { return width / 2 - 100; }
    private int gradeY() { return height / 2 - 82; }
    private int paletaX() { return gradeX() + 16 * CEL + 12; }

    @Override
    protected void init() {
        int y = gradeY() + 16 * CEL + 8;
        pronto = addButton(new Button(width / 2 - 100, y, 96, 20, new StringTextComponent("Pronto!"), b -> {
            Desenhos.salvar(bloco, pixels);
            closeScreen();
        }));
        addButton(new Button(width / 2 + 4, y, 96, 20, new StringTextComponent("Limpar"), b -> {
            Arrays.fill(pixels, 0xFFFFFFFF);
            Arrays.fill(pintado, false);
            total = 0;
        }));
    }

    @Override
    public void render(MatrixStack m, int mouseX, int mouseY, float parcial) {
        renderBackground(m);
        drawCenteredString(m, font, "Desenhe: " + bloco.getRegistryName(), width / 2, gradeY() - 14, 0xFFFFFF);
        int gx = gradeX(), gy = gradeY();
        fill(m, gx - 1, gy - 1, gx + 16 * CEL + 1, gy + 16 * CEL + 1, 0xFF333333);
        for (int i = 0; i < 256; i++) {
            int x = gx + i % 16 * CEL, y = gy + i / 16 * CEL;
            fill(m, x, y, x + CEL - 1, y + CEL - 1, pixels[i]);
        }
        for (int i = 0; i < CORES.length; i++) {
            int x = paletaX() + i % 2 * 18, y = gy + i / 2 * 18;
            if (CORES[i] == cor) fill(m, x - 1, y - 1, x + 17, y + 17, 0xFFFFFF00);
            fill(m, x, y, x + 16, y + 16, CORES[i]);
        }
        pronto.active = total >= MINIMO;
        if (!pronto.active)
            drawCenteredString(m, font, "Pinte mais " + (MINIMO - total) + " quadrados",
                    width / 2, gradeY() + 16 * CEL + 32, 0xFFAAAA);
        super.render(m, mouseX, mouseY, parcial);
    }

    private boolean pintar(double mx, double my) {
        int cx = (int) Math.floor((mx - gradeX()) / CEL), cy = (int) Math.floor((my - gradeY()) / CEL);
        if (cx < 0 || cy < 0 || cx > 15 || cy > 15) return false;
        int i = cy * 16 + cx;
        if (!pintado[i]) { pintado[i] = true; total++; }
        pixels[i] = cor;
        return true;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int botao) {
        for (int i = 0; i < CORES.length; i++) {
            int x = paletaX() + i % 2 * 18, y = gradeY() + i / 2 * 18;
            if (mx >= x && mx < x + 16 && my >= y && my < y + 16) {
                cor = CORES[i];
                return true;
            }
        }
        return pintar(mx, my) || super.mouseClicked(mx, my, botao);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int botao, double dx, double dy) {
        return pintar(mx, my) || super.mouseDragged(mx, my, botao, dx, dy);
    }
}
