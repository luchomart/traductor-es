package com.luchomart.traductores;

import com.mojang.blaze3d.Blaze3D;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.net.URI;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/** Llamadas al juego que cambian de nombre o de lugar entre versiones (26.x: la pantalla vive en Gui). */
public final class Mc {
    private Mc() {}

    public static Screen screen() {
        return Minecraft.getInstance().gui.screen();
    }

    public static void setScreen(Screen screen) {
        Minecraft.getInstance().gui.setScreen(screen);
    }

    /** Si el juego está recargando recursos (pantalla de carga). */
    public static boolean reloading() {
        return Minecraft.getInstance().gui.overlay() != null;
    }

    public static void chat(Component line) {
        Minecraft.getInstance().gui.chatListener().handleSystemMessage(line, false);
    }

    public static boolean altDown() {
        return Minecraft.getInstance().hasAltDown();
    }

    public static void openUri(String uri) {
        Blaze3D.openUri(URI.create(uri));
    }

    public static void openPath(Path path) {
        Blaze3D.openPath(path);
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
