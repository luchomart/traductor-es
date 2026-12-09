package com.luchomart.traductores;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/** Llamadas al juego que cambian de nombre o de lugar entre versiones (versión 1.19.2). */
public final class Mc {
    private Mc() {}

    public static Screen screen() {
        return Minecraft.getInstance().screen;
    }

    public static void setScreen(Screen screen) {
        Minecraft.getInstance().setScreen(screen);
    }

    /** Si el juego está recargando recursos (pantalla de carga). */
    public static boolean reloading() {
        return Minecraft.getInstance().getOverlay() != null;
    }

    public static void chat(Component line) {
        Minecraft.getInstance().gui.getChat().addMessage(line);
    }

    public static boolean altDown() {
        return Screen.hasAltDown();
    }

    public static void openUri(String uri) {
        Util.getPlatform().openUri(uri);
    }

    public static void openPath(Path path) {
        Util.getPlatform().openFile(path.toFile());
    }

    public static String text(StringTag tag) {
        return tag.getAsString();
    }

    /** Recursos de una carpeta cuya ruta cumple el filtro, como "namespace:ruta" → pila de recursos. */
    public static Map<String, List<Resource>> listStacks(ResourceManager rm, String folder, Predicate<String> path) {
        Map<String, List<Resource>> out = new HashMap<>();
        for (Map.Entry<ResourceLocation, List<Resource>> e : rm.listResourceStacks(folder, rl -> path.test(rl.getPath())).entrySet()) {
            out.put(e.getKey().toString(), e.getValue());
        }
        return out;
    }
}
