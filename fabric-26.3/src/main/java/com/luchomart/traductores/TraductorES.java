package com.luchomart.traductores;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import org.slf4j.Logger;

/** Conexión con Fabric. El pack se registra con PackRepositoryMixin y el botón de configuración con Mod Menu. */
public class TraductorES implements ClientModInitializer {
    public static final String MODID = "traductor_es";
    public static final Logger LOG = LogUtils.getLogger();

    @Override
    public void onInitializeClient() {
        Config.load();
        PackWriter.ensureExists();

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            Traductor.onScreenInit(screen);
            // Los eventos de cada pantalla se reinician en cada init, así que no se registran dos veces.
            ScreenEvents.afterExtract(screen).register((s, g, mouseX, mouseY, partialTick) -> Traductor.onScreenRender(s, new Gfx(g), mouseX, mouseY));
            // Clic en el aviso de la esquina: abre el panel (y el clic no le llega a la pantalla).
            // En 26.x el botón izquierdo es el 1; Traductor cuenta desde 0.
            ScreenMouseEvents.allowMouseClick(screen).register((s, e) ->
                    !Traductor.onScreenClick(s, e.x(), e.y(), e.button() - InputConstants.MOUSE_BUTTON_LEFT));
        });
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(Traductor.command()));
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> Traductor.onWorldJoin());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> Traductor.onWorldLeave());
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> Traductor.onShutdown());
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> OriginalText.onTooltip(lines));

        LOG.info("[Traductor ES] Cargado. Configuración en {}", Config.DIR);
    }
}
