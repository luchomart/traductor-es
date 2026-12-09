package com.luchomart.traductores;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import net.minecraft.network.chat.Component;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Path;

/** Lo que cambia entre plataformas. Versión Fabric 26.x. */
public final class Platform {
    public static final int PACK_FORMAT = 97;
    private static final SystemToast.SystemToastId TOAST = new SystemToast.SystemToastId(8000L);

    private Platform() {}

    public static Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    public static void toast(Component title, Component message) {
        Minecraft.getInstance().gui.toastManager().addToast(new SystemToast(TOAST, title, message));
    }

    /** Si los libros de Patchouli en data/ se pueden traducir: en esta versión no hay quién los entregue. */
    public static boolean readsDataBooks() {
        return false;
    }

    /** Si las misiones en el formato viejo se pueden traducir: en esta versión no hay quién las aplique. */
    public static boolean readsOldQuests() {
        return false;
    }

    /** La pantalla de idioma del juego (cambia de paquete entre versiones). */
    public static Screen languageScreen(Screen parent) {
        Minecraft mc = Minecraft.getInstance();
        return new LanguageSelectScreen(parent, mc.options, mc.getLanguageManager());
    }
}
