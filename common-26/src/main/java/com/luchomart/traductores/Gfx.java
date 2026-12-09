package com.luchomart.traductores;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

/** Dibujo de las pantallas, igual en todas las versiones. En 26.x es GuiGraphicsExtractor. */
public final class Gfx {
    private final GuiGraphicsExtractor g;

    public Gfx(GuiGraphicsExtractor g) {
        this.g = g;
    }

    public void fill(int x1, int y1, int x2, int y2, int color) {
        g.fill(x1, y1, x2, y2, color);
    }

    public void drawString(Font font, String text, int x, int y, int color, boolean shadow) {
        g.text(font, text, x, y, color, shadow);
    }

    public void drawString(Font font, Component text, int x, int y, int color, boolean shadow) {
        g.text(font, text, x, y, color, shadow);
    }

    public void drawString(Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow) {
        g.text(font, text, x, y, color, shadow);
    }

    public void drawCenteredString(Font font, String text, int x, int y, int color) {
        g.centeredText(font, text, x, y, color);
    }

    public void drawCenteredString(Font font, Component text, int x, int y, int color) {
        g.centeredText(font, text, x, y, color);
    }

    public void renderComponentTooltip(Font font, List<Component> lines, int x, int y) {
        g.setComponentTooltipForNextFrame(font, lines, x, y);
    }

    /** Texto centrado y agrandado (por ejemplo, el código para conectar GitHub). */
    public void drawScaledCentered(Font font, String text, int x, int y, int color, float scale) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        g.centeredText(font, text, 0, 0, color);
        g.pose().popMatrix();
    }
}
