package com.luchomart.traductores;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Util;

import java.net.URI;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/** Llamadas al juego que cambian de nombre o de lugar entre versiones (1.21.11: la pantalla sigue en Minecraft; Util en net.minecraft.util). */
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
        Minecraft.getInstance().getChatListener().handleSystemMessage(line, false);
    }

    public static boolean altDown() {
        return Minecraft.getInstance().hasAltDown();
    }

    public static void openUri(String uri) {
        Util.getPlatform().openUri(URI.create(uri));
    }

    public static void openPath(Path path) {
        Util.getPlatform().openPath(path);
    }

    public static String text(StringTag tag) {
        return tag.value();
    }

    /** Recursos de una carpeta cuya ruta cumple el filtro, como "namespace:ruta" → pila de recursos. */
    public static Map<String, List<Resource>> listStacks(ResourceManager rm, String folder, Predicate<String> path) {
        Map<String, List<Resource>> out = new HashMap<>();
        for (Map.Entry<Identifier, List<Resource>> e : rm.listResourceStacks(folder, id -> path.test(id.getPath())).entrySet()) {
            out.put(e.getKey().toString(), e.getValue());
        }
        return out;
    }
}
