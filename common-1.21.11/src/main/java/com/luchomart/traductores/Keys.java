package com.luchomart.traductores;

import com.mojang.blaze3d.platform.InputConstants;

/** Códigos de teclas que usan las pantallas del mod. Salen de InputConstants: en 1.21.11 son los de GLFW; en 26.x, otros. */
public final class Keys {
    public static final int ENTER = InputConstants.KEY_RETURN;
    public static final int NUMPAD_ENTER = InputConstants.KEY_NUMPADENTER;
    public static final int PAGE_UP = InputConstants.KEY_PAGEUP;
    public static final int PAGE_DOWN = InputConstants.KEY_PAGEDOWN;

    private Keys() {}

    /** Si Ctrl estaba apretado. */
    public static boolean ctrl(int modifiers) {
        return (modifiers & InputConstants.MOD_CONTROL) != 0;
    }
}
