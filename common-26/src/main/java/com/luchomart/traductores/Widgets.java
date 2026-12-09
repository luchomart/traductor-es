package com.luchomart.traductores;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

/** Creación de botones, ayudas y textos de fondo, igual en todas las versiones. */
public final class Widgets {
    private Widgets() {}

    public static Builder button(Component message, Button.OnPress onPress) {
        return new Builder(Button.builder(message, onPress));
    }

    public static void tooltip(AbstractWidget widget, Component text) {
        widget.setTooltip(Tooltip.create(text));
    }

    public static void hint(EditBox box, Component text) {
        box.setHint(text);
    }

    /** Solo deja escribir números. En 26.x EditBox ya no tiene filtro: el número se valida al leerlo. */
    public static void digitsOnly(EditBox box) {}

    /** Muestra el texto como •••• (claves). */
    public static void masked(EditBox box) {
        box.addFormatter((text, offset) -> FormattedCharSequence.forward("•".repeat(text.length()), Style.EMPTY));
    }

    /** Cuadro de texto de varias líneas. */
    public static MultiLineEditBox multiline(Font font, int x, int y, int w, int h, Component placeholder, Component message) {
        return MultiLineEditBox.builder().setX(x).setY(y).setPlaceholder(placeholder).build(font, w, h, message);
    }

    public static final class Builder {
        private final Button.Builder builder;

        private Builder(Button.Builder builder) {
            this.builder = builder;
        }

        public Builder bounds(int x, int y, int w, int h) {
            builder.bounds(x, y, w, h);
            return this;
        }

        public Builder tooltip(Component text) {
            builder.tooltip(Tooltip.create(text));
            return this;
        }

        public Button build() {
            return builder.build();
        }
    }
}
