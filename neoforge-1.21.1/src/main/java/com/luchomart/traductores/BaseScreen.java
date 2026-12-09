package com.luchomart.traductores;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Base de las pantallas del mod (versión 1.21.1). En 1.21 Screen.render dibuja el fondo por su cuenta,
 * así que los paneles se dibujan justo después del fondo y antes de los botones.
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

    /** Clic del mouse. Devolver true si la pantalla lo usó (no le llega a los botones). */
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
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return onKey(keyCode, modifiers) || super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return onMouseDown(mouseX, mouseY, button) || super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        return onMouseDrag(mouseX, mouseY, button) || super.mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        onMouseUp(mouseX, mouseY, button);
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        renderPanels(new Gfx(graphics), mouseX, mouseY, partialTick);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderContent(new Gfx(graphics), mouseX, mouseY, partialTick);
    }
}
