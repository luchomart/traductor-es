package com.luchomart.traductores;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/**
 * Base de las pantallas del mod (versión 26.x, igual en Fabric y NeoForge). Como en 1.21, la pantalla dibuja el fondo por su cuenta:
 * los paneles van justo después del fondo y antes de los botones. Teclas y clics llegan como eventos.
 */
public abstract class BaseScreen extends Screen {
    protected BaseScreen(Component title) {
        super(title);
    }

    /** Fondos de paneles y decoraciones: quedan detrás de los botones. */
    protected void renderPanels(Gfx g, int mouseX, int mouseY, float partialTick) {}

    /** Textos y demás: quedan delante de los botones. */
    protected void renderContent(Gfx g, int mouseX, int mouseY, float partialTick) {}

    /** La ruedita del mouse: amount > 0 es hacia arriba. Devolver true si la pantalla la usó. */
    protected boolean onScroll(double mouseX, double mouseY, double amount) {
        return false;
    }

    /** Una tecla (códigos de GLFW). Devolver true si la pantalla la usó. */
    protected boolean onKey(int keyCode, int modifiers) {
        return false;
    }

    /** En 26.x el botón izquierdo es el 1: las pantallas del mod cuentan desde 0, como antes. */
    private static int button(MouseButtonEvent event) {
        return event.button() - InputConstants.MOUSE_BUTTON_LEFT;
    }

    /** Clic del mouse (0 = izquierdo). Devolver true si la pantalla lo usó (no le llega a los botones). */
    protected boolean onMouseDown(double mouseX, double mouseY, int button) {
        return false;
    }

    /** Arrastre del mouse con un botón apretado. Devolver true si la pantalla lo usó. */
    protected boolean onMouseDrag(double mouseX, double mouseY, int button) {
        return false;
    }

    /** Se soltó un botón del mouse. */
    protected void onMouseUp(double mouseX, double mouseY, int button) {}

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return onScroll(mouseX, mouseY, scrollY) || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return onKey(event.key(), event.modifiers()) || super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return onMouseDown(event.x(), event.y(), button(event)) || super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        return onMouseDrag(event.x(), event.y(), button(event)) || super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        onMouseUp(event.x(), event.y(), button(event));
        return super.mouseReleased(event);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        renderPanels(new Gfx(graphics), mouseX, mouseY, partialTick);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        renderContent(new Gfx(graphics), mouseX, mouseY, partialTick);
    }
}
