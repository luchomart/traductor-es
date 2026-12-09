package com.luchomart.traductores;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Base de las pantallas del mod (versión 1.19.2): fondo, paneles, botones y contenido. Al final, los textos de
 * fondo de los campos y las ayudas, que en esta versión no dibuja el juego (ver Widgets).
 */
public abstract class BaseScreen extends Screen {
    private static final int TOOLTIP_WIDTH = 170;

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
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        return onScroll(mouseX, mouseY, delta) || super.mouseScrolled(mouseX, mouseY, delta);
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
    public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        Gfx g = new Gfx(pose);
        renderBackground(pose);
        renderPanels(g, mouseX, mouseY, partialTick);
        super.render(pose, mouseX, mouseY, partialTick);
        renderContent(g, mouseX, mouseY, partialTick);
        renderHints(pose);
        renderWidgetTooltip(pose, mouseX, mouseY);
    }

    private void renderHints(PoseStack pose) {
        for (GuiEventListener child : children()) {
            if (!(child instanceof EditBox box) || !box.visible || box.isFocused() || !box.getValue().isEmpty()) continue;
            Component hint = Widgets.hintOf(box);
            if (hint != null) font.drawShadow(pose, hint, box.x + 4, box.y + (box.getHeight() - 8) / 2, 0xFFE0E0E0);
        }
    }

    private void renderWidgetTooltip(PoseStack pose, int mouseX, int mouseY) {
        for (GuiEventListener child : children()) {
            if (!(child instanceof AbstractWidget w) || !w.visible) continue;
            if (mouseX < w.x || mouseX >= w.x + w.getWidth() || mouseY < w.y || mouseY >= w.y + w.getHeight()) continue;
            Component tooltip = Widgets.tooltipOf(w);
            if (tooltip != null) renderTooltip(pose, font.split(tooltip, TOOLTIP_WIDTH), mouseX, mouseY);
            return;
        }
    }
}
