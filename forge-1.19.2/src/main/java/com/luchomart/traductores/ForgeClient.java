package com.luchomart.traductores;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.FolderPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.event.GameShuttingDownEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;

/** Conexión con Forge 1.19.2: solo se carga en el cliente. */
final class ForgeClient {
    private ForgeClient() {}

    static void init(IEventBus modBus) {
        Config.load();
        PackWriter.ensureExists();

        modBus.addListener(EventPriority.NORMAL, false, AddPackFindersEvent.class, ForgeClient::onAddPackFinders);
        IEventBus bus = MinecraftForge.EVENT_BUS;
        bus.addListener(EventPriority.NORMAL, false, ScreenEvent.Init.Post.class, e -> Traductor.onScreenInit(e.getScreen()));
        bus.addListener(EventPriority.NORMAL, false, ScreenEvent.Render.Post.class, e -> Traductor.onScreenRender(e.getScreen(), new Gfx(e.getPoseStack()), e.getMouseX(), e.getMouseY()));
        bus.addListener(EventPriority.NORMAL, false, ScreenEvent.MouseButtonPressed.Pre.class, e -> {
            if (Traductor.onScreenClick(e.getScreen(), e.getMouseX(), e.getMouseY(), e.getButton())) e.setCanceled(true);
        });
        bus.addListener(EventPriority.NORMAL, false, RegisterClientCommandsEvent.class, e -> e.getDispatcher().register(Traductor.command()));
        bus.addListener(EventPriority.NORMAL, false, ClientPlayerNetworkEvent.LoggingIn.class, e -> Traductor.onWorldJoin());
        bus.addListener(EventPriority.NORMAL, false, ClientPlayerNetworkEvent.LoggingOut.class, e -> Traductor.onWorldLeave());
        bus.addListener(EventPriority.NORMAL, false, GameShuttingDownEvent.class, e -> Traductor.onShutdown());
        // Al final, para que la pista "Alt: ver original" quede debajo de lo que agregan otros mods.
        bus.addListener(EventPriority.LOWEST, false, ItemTooltipEvent.class, e -> OriginalText.onTooltip(e.getToolTip()));
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new ConfigScreen(parent)));

        TraductorES.LOG.info("[Traductor ES] Cargado. Configuración en {}", Config.DIR);
    }

    /** Registra el pack generado: siempre activo y por encima del resto. */
    private static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) return;
        PackWriter.ensureExists();
        event.addRepositorySource((consumer, constructor) -> {
            // El nombre tiene que ser PACK_ID: así se reconoce el pack propio al escanear. Si no, lo traducido parece
            // "español oficial" y la pasada siguiente lo saca del pack.
            Pack pack = Pack.create(PackWriter.PACK_ID, true, () -> new FolderPackResources(PackWriter.DIR.toFile()) {
                        @Override
                        public String getName() {
                            return PackWriter.PACK_ID;
                        }
                    },
                    (id, title, required, resources, metadata, position, source, hidden) ->
                            constructor.create(id, Component.literal("Traductor ES"), required, resources, metadata, position, source, hidden),
                    Pack.Position.TOP, PackSource.BUILT_IN);
            if (pack != null) consumer.accept(pack);
            else TraductorES.LOG.error("[Traductor ES] No se pudo crear el pack de traducciones");
        });
    }
}
