package com.luchomart.traductores;

/** Códigos de teclas que usan las pantallas del mod. Hasta 1.21 son los de GLFW. */
public final class Keys {
    public static final int ENTER = 257;
    public static final int NUMPAD_ENTER = 335;
    public static final int PAGE_UP = 266;
    public static final int PAGE_DOWN = 267;

    private Keys() {}

    /** Si Ctrl estaba apretado. */
    public static boolean ctrl(int modifiers) {
        return (modifiers & 2) != 0;
    }
}
