package com.luchomart.traductores;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Controla la tarea de traducción y su relación con el juego (menú, comandos, recarga).
 * Cada plataforma (NeoForge, Forge) conecta sus eventos con los métodos on*.
 */
public final class Traductor {
    private static final long SHOW_RESULT_MS = 30_000;

    private static volatile TranslationJob job;

    /** Estado de la conexión con la IA, para el indicador del panel. */
    public enum Connection { UNKNOWN, OK, FAIL }
    public static volatile Connection connection = Connection.UNKNOWN;
    /** Modelo con el que se conectó, o el motivo del fallo. */
    public static volatile String connectionDetail = "";

    public static void setConnection(Connection state, String detail) {
        connection = state;
        connectionDetail = detail == null ? "" : detail;
    }
    /** Idioma con el que ya se evaluó el inicio automático (para volver a evaluar si el jugador lo cambia). */
    private static String autoStartCheckedLang;
    /** Terminó mientras se jugaba: los textos se recargan al volver al menú. */
    private static boolean reloadOnMenu;
    private static long finishedAtMs;
    /** El jugador cerró el asistente con "Ahora no": no se vuelve a abrir solo en esta sesión. */
    public static boolean wizardDismissed;
    /** La pausa la puso el mod al entrar a un mundo (y no el jugador). */
    private static boolean autoPaused;

    /** La versión nueva del mod, si hay (se mira una vez por sesión, al llegar al menú). */
    private static volatile UpdateCheck.Available newVersion;
    private static boolean updateChecked;

    private Traductor() {}

    public static TranslationJob job() { return job; }

    public static boolean isRunning() {
        TranslationJob j = job;
        return j != null && j.isRunning();
    }

    /** Lanza una pasada de traducción si no hay una en curso. */
    public static synchronized boolean start() {
        if (isRunning()) return false;
        Minecraft mc = Minecraft.getInstance();
        String target = SpanishTarget.resolve(Config.get().targetLanguage, mc.options.languageCode);
        if (target == null) {
            toast("Traductor ES", "Elegí un idioma español en Opciones → Idioma (o un destino en config.json)");
            return false;
        }
        TranslationJob j = new TranslationJob(Config.get().snapshot(), target, Traductor::onFinish);
        launch(j);
        // Arrancó dentro de un mundo (comando o «Usar este servicio»): vale la opción «Mientras juego».
        if (mc.level != null) applyWhilePlaying(j, false);
        return true;
    }

    /**
     * Rearma el pack con las correcciones guardadas, sin usar la IA, y recarga los textos al terminar (también
     * dentro de un mundo). Devuelve false si hay una traducción en curso: la corrección se aplica cuando termine.
     */
    public static synchronized boolean applyCorrections() {
        if (isRunning()) return false;
        Minecraft mc = Minecraft.getInstance();
        String target = SpanishTarget.resolve(Config.get().targetLanguage, mc.options.languageCode);
        if (target == null) return false;
        launch(new TranslationJob(Config.get().snapshot(), target, Traductor::onFinish, true));
        return true;
    }

    /**
     * Sigue la traducción con el servicio elegido ahora en el panel: corta la pasada en curso (lo traducido queda
     * guardado) y arranca otra, que solo manda lo que falta.
     */
    public static synchronized void restartWithCurrentConfig() {
        TranslationJob old = job;
        if (old == null || !old.isRunning()) {
            start();
            return;
        }
        old.restarting = true;
        old.cancel();
        Thread t = new Thread(() -> {
            while (old.isRunning()) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    return;
                }
            }
            Minecraft.getInstance().execute(Traductor::start);
        }, "Traductor ES - cambio de servicio");
        t.setDaemon(true);
        t.start();
        TraductorES.LOG.info("[Traductor ES] Se sigue la traducción con otro servicio");
    }

    private static void launch(TranslationJob j) {
        job = j;
        Thread t = new Thread(j, "Traductor ES");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        t.start();
    }

    private static void onFinish(TranslationJob j) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            finishedAtMs = System.currentTimeMillis();
            boolean inMenu = mc.level == null;
            if (j.applyOnly) {
                // El jugador acaba de corregir algo: se recarga ya, aunque esté en un mundo.
                if (j.packChanged) mc.reloadResourcePacks();
                if (j.questsChanged && !inMenu) toast("Traductor ES", "Corrección guardada. Las misiones se ven al volver a entrar al mundo.");
                return;
            }
            if (j.packChanged && inMenu && Config.get().autoReload) {
                mc.reloadResourcePacks();
            } else if (j.packChanged) {
                reloadOnMenu = Config.get().autoReload;
                // Si quedó algo en inglés, un solo aviso con las dos cosas (antes salían dos seguidos).
                toast("Traductor ES", (j.hasMissing() ? missingInvite(j) : shortResult(j)) + " Lo traducido se aplica al volver al menú (o con F3+T).");
            } else if (j.state != TranslationJob.State.DONE && !j.restarting) {
                toast("Traductor ES", shortResult(j));
            }
            // Las misiones las carga FTB Quests al abrir el mundo: si ya estaba adentro, las ve la próxima vez.
            if (j.questsChanged && !inMenu) toast("Traductor ES", "Misiones traducidas: se ven al volver a entrar al mundo.");
            // Sin IA quedó algo en inglés: se invita a completarlo (en el menú lo dice el aviso de la esquina).
            if (j.hasMissing() && !inMenu && !j.packChanged) toast("Traductor ES", missingInvite(j));
            // Falló por algo de configuración y el jugador está en el menú: el asistente lo ayuda a arreglarlo.
            Config cfg = Config.get();
            if (j.setupProblem && cfg.showWizard && !wizardDismissed && Mc.screen() instanceof TitleScreen) {
                Mc.setScreen(new WizardScreen(Mc.screen()));
            }
        });
    }

    /** Resultado en pocas palabras para el aviso: el detalle del error (a veces largo y en inglés) queda en el panel y el log. */
    private static String shortResult(TranslationJob j) {
        return switch (j.state) {
            case ERROR -> j.setupProblem ? "Se detuvo: hay que revisar la configuración. Abrí el panel para ver el motivo."
                    : "Se detuvo por un error. Abrí el panel para ver el motivo.";
            case CANCELLED -> "Traducción cancelada.";
            default -> "¡Traducción terminada!";
        };
    }

    /** La invitación a completar lo que la comunidad todavía no tiene. */
    static String missingInvite(TranslationJob j) {
        int pct = j.coveredPct();
        String head = pct >= 0 ? "Ya tenés el " + pct + " % en español gracias a la comunidad. ¿Nos ayudás con el resto? "
                : fmt(j.missing) + " textos quedaron en inglés. ";
        return head + "Traducilo en Correcciones → «Faltan» y compartilo: así le sirve a todos.";
    }

    private static void toast(String title, String msg) {
        Platform.toast(Component.literal(title), Component.literal(msg));
    }

    // ---------- Eventos ----------

    /** Después de inicializar cualquier pantalla. */
    public static void onScreenInit(Screen screen) {
        if (!(screen instanceof TitleScreen)) return;
        checkForUpdate();
        Minecraft mc = Minecraft.getInstance();
        if (reloadOnMenu) {
            reloadOnMenu = false;
            mc.execute(mc::reloadResourcePacks);
            return; // al terminar la recarga se vuelve a abrir el menú y se evalúa lo demás
        }
        // Primera vez (o nunca se completó): el asistente en vez de traducir directamente.
        Config setup = Config.get();
        if (!setup.setupDone && setup.showWizard && !wizardDismissed && !isRunning()) {
            mc.execute(() -> Mc.setScreen(new WizardScreen(screen)));
            return;
        }
        // Se evalúa una vez por idioma: si el jugador lo cambia a español durante la sesión, arranca.
        // También al volver de un mundo con fichas de REI nuevas: esos textos recién aparecen al entrar.
        String lang = mc.options.languageCode;
        Config cfg = Config.get();
        if (lang.equals(autoStartCheckedLang) && !(cfg.translateBooks && InfoTexts.hasNew())) return;
        autoStartCheckedLang = lang;
        if (!cfg.autoStart || isRunning()) return;
        // Cerró el asistente sin terminarlo: no se traduce por su cuenta hasta que lo complete (o lo desactive).
        if (!cfg.setupDone && cfg.showWizard) return;
        if (SpanishTarget.resolve(cfg.targetLanguage, lang) == null) {
            TraductorES.LOG.info("[Traductor ES] El idioma del juego es {}, no es una variante del español: no se traduce automáticamente", lang);
            return;
        }
        start();
    }

    /** Una vez por sesión y sin frenar el menú. Sin internet no pasa nada: queda en el log. */
    private static void checkForUpdate() {
        if (updateChecked || !Config.get().checkUpdates) return;
        updateChecked = true;
        Thread t = new Thread(() -> {
            UpdateCheck.Installed mine = UpdateCheck.installed();
            if (mine == null) return;
            try {
                UpdateCheck.Available v = UpdateCheck.check(mine, SharedTranslations.HTTP);
                newVersion = v;
                if (v != null) TraductorES.LOG.info("[Traductor ES] Hay una versión nueva: {} (instalada: {})", v.version(), mine.version());
            } catch (Exception e) {
                TraductorES.LOG.info("[Traductor ES] No se pudo ver si hay una versión nueva: {}", e.toString());
            }
        }, "Traductor ES - versión");
        t.setDaemon(true);
        t.start();
    }

    /** La versión nueva del mod, o null si no hay (o no se pudo saber). */
    static UpdateCheck.Available newVersion() { return newVersion; }

    /** Al entrar a un mundo o servidor. */
    public static void onWorldJoin() {
        applyWhilePlaying(job, true);
    }

    /** Pausa la traducción si la opción «Mientras juego» lo pide. announce: avisar también si sigue. */
    private static void applyWhilePlaying(TranslationJob j, boolean announce) {
        if (j == null || !j.isRunning() || j.isPauseRequested() || j.applyOnly) return;
        // La opción es la del panel; si la IA es local o no, la de la traducción en curso (puede haber cambiado de servicio).
        Config cfg = Config.get();
        boolean keep = switch (cfg.whilePlaying) { case "si" -> true; case "no" -> false; default -> !j.usesLocalAi(); };
        if (keep) {
            if (announce) toast("Traductor ES", j.usesLocalAi()
                    ? "La traducción sigue mientras jugás (la IA de tu PC comparte la placa de video: puede bajar los FPS)"
                    : "La traducción sigue mientras jugás");
            return;
        }
        j.pause();
        autoPaused = true;
        toast("Traductor ES", "En pausa mientras jugás. Sigue al volver al menú");
    }

    /** Al salir de un mundo o servidor. */
    public static void onWorldLeave() {
        TranslationJob j = job;
        if (!autoPaused) return;
        autoPaused = false;
        if (j != null && j.isRunning()) j.resume();
    }

    /** Al cerrar el juego. */
    public static void onShutdown() {
        InfoTexts.save();
        TranslationJob j = job;
        if (j != null && j.isRunning()) j.flushCache();
        FondoPrueba.maybeLaunch(); // etapa 0 del modo sin juego: solo si existe config/traductor_es/fondo-prueba
    }

    /** Dónde quedó el aviso en el último dibujo (para saber si un clic cae adentro); ancho 0 = no se ve. */
    private static int toastX, toastY, toastW, toastH;

    /**
     * Después de dibujar cualquier pantalla: en el menú principal muestra el aviso de progreso en la esquina.
     * Con el mouse encima se resalta: un clic abre el panel (ver {@link #onScreenClick}).
     */
    public static void onScreenRender(Screen screen, Gfx g, int mouseX, int mouseY) {
        toastW = 0;
        updateW = 0;
        if (!(screen instanceof TitleScreen)) return;
        drawToast(screen, g, mouseX, mouseY);
        drawUpdate(screen, g, mouseX, mouseY);
    }

    /** Dónde quedó el aviso de versión nueva en el último dibujo; ancho 0 = no se ve. */
    private static int updateX, updateY, updateW;
    private static final int UPDATE_H = 32, CLOSE = 13;

    /** Aviso de versión nueva, debajo del de progreso si está. Un clic abre CurseForge; la × lo cierra hasta la próxima versión. */
    private static void drawUpdate(Screen screen, Gfx g, int mouseX, int mouseY) {
        UpdateCheck.Available v = newVersion;
        Config cfg = Config.get();
        if (v == null || !cfg.checkUpdates || v.version().equals(cfg.dismissedUpdate)) return;
        Font font = Minecraft.getInstance().font;
        // Debajo del de progreso, con lugar para su renglón de «Clic para abrir el panel».
        int w = 176, x = screen.width - w - 4, y = toastW > 0 ? toastY + toastH + 16 : 4;
        updateX = x; updateY = y; updateW = w;
        UiKit.overlay(g, x, y, w, UPDATE_H);
        boolean close = insideClose(mouseX, mouseY);
        if (insideUpdate(mouseX, mouseY)) {
            if (!close) outline(g, x, y, w, UPDATE_H);
            String hint = close ? "No avisar más de esta versión" : "Clic para verla en CurseForge";
            g.drawString(font, hint, x + w - font.width(hint), y + UPDATE_H + 3, UiKit.GOLD, true);
        }
        UiKit.icon(g, x + 6, y + 8, 1);
        int tx = x + 26, tw = w - 32;
        g.drawString(font, "Actualizá Traductor ES", tx, y + 6, UiKit.YELLOW, false);
        String sub = v.news().isEmpty() ? "Salió la versión " + v.version() : v.version() + ": " + v.news();
        if (font.width(sub) > tw) sub = font.plainSubstrByWidth(sub, tw - font.width("…")) + "…";
        g.drawString(font, sub, tx, y + 18, UiKit.MUTED, false);
        g.drawString(font, "×", x + w - 9, y + 4, close ? UiKit.WHITE : UiKit.DIM, false);
    }

    private static boolean insideUpdate(double mx, double my) {
        return updateW > 0 && mx >= updateX && mx < updateX + updateW && my >= updateY && my < updateY + UPDATE_H;
    }

    private static boolean insideClose(double mx, double my) {
        return insideUpdate(mx, my) && mx >= updateX + updateW - CLOSE && my < updateY + CLOSE;
    }

    /** Borde dorado de un recuadro con el mouse encima. */
    private static void outline(Gfx g, int x, int y, int w, int h) {
        int c = UiKit.GOLD;
        g.fill(x, y, x + w, y + 1, c);
        g.fill(x, y + h - 1, x + w, y + h, c);
        g.fill(x, y, x + 1, y + h, c);
        g.fill(x + w - 1, y, x + w, y + h, c);
    }

    private static void drawToast(Screen screen, Gfx g, int mouseX, int mouseY) {
        TranslationJob j = job;
        if (j == null || j.applyOnly) return;
        if (!j.isRunning() && System.currentTimeMillis() - finishedAtMs > SHOW_RESULT_MS) return;
        Font font = Minecraft.getInstance().font;
        int w = 176, h = 38, x = screen.width - w - 4, y = 4;
        toastX = x; toastY = y; toastW = w; toastH = h;
        UiKit.overlay(g, x, y, w, h);
        if (insideToast(mouseX, mouseY)) {
            outline(g, x, y, w, h);
            String hint = "Clic para abrir el panel";
            g.drawString(font, hint, x + w - font.width(hint), y + h + 3, UiKit.GOLD, true);
        }
        int tx = x + 26, tw = w - 32;
        switch (j.state) {
            case SCANNING -> {
                UiKit.icon(g, x + 6, y + 11, 1);
                int dTotal = j.downloadTotal, dDone = j.downloadDone;
                if (dTotal > 0) { // bajando de la comunidad: barra con el avance
                    g.drawString(font, "Bajando de la comunidad", tx, y + 6, UiKit.YELLOW, false);
                    UiKit.progressBar(g, tx, y + 17, tw, 5, (double) dDone / dTotal, true, 0xFF55C8FF, 0xFF2A8AC0);
                    g.drawString(font, fmt(dDone) + " de " + fmt(dTotal) + " archivos", tx, y + 26, UiKit.MUTED, false);
                } else {
                    g.drawString(font, "Traductor ES", tx, y + 8, UiKit.YELLOW, false);
                    UiKit.loading(g, font, font.plainSubstrByWidth(j.message, tw - UiKit.SPINNER_W - UiKit.SPINNER_GAP), tx, y + 21, UiKit.MUTED);
                }
            }
            case TRANSLATING, PAUSED -> {
                UiKit.icon(g, x + 6, y + 11, 1);
                boolean paused = j.isPaused();
                int pct = j.total == 0 ? 0 : j.done * 100 / j.total;
                g.drawString(font, paused ? "En pausa" : "Traduciendo mods…", tx, y + 6, UiKit.YELLOW, false);
                String p = pct + " %";
                g.drawString(font, p, x + w - 6 - font.width(p), y + 6, UiKit.WHITE, false);
                String waiting = j.waitingMessage();
                SpeedLevel lvl = speedLevel(j);
                UiKit.progressBar(g, tx, y + 17, tw, 5, j.total == 0 ? 0 : (double) j.done / j.total, !paused && waiting == null,
                        lvl == null ? 0xFF7FF23A : lvl.color, lvl == null ? 0xFF4CAF1A : lvl.shade());
                String sub;
                int color = UiKit.MUTED;
                if (paused) sub = "Reanudá desde el panel";
                else if (waiting != null) { sub = waiting; color = UiKit.YELLOW; }
                else {
                    String left = remaining(j);
                    sub = j.currentNamespace + (left != null ? " · quedan " + left : "");
                }
                g.drawString(font, font.plainSubstrByWidth(sub, tw), tx, y + 26, color, false);
            }
            case DONE -> {
                if (j.hasMissing()) {
                    UiKit.icon(g, x + 6, y + 11, 1);
                    g.drawString(font, "Listo con la comunidad", tx, y + 8, UiKit.GREEN, false);
                    String head = j.coveredPct() >= 0 ? j.coveredPct() + " % en español" : "Faltan " + fmt(j.missing);
                    // La más larga que entra (con la interfaz grande el recuadro queda angosto).
                    String line = head + " · ¿nos ayudás?";
                    if (font.width(line) > tw) line = head + " · ¿ayudás?";
                    if (font.width(line) > tw) line = font.plainSubstrByWidth(head, tw);
                    g.drawString(font, line, tx, y + 21, UiKit.YELLOW, false);
                    return;
                }
                UiKit.check(g, x + 6, y + 11, 1);
                g.drawString(font, "¡Traducción terminada!", tx, y + 8, UiKit.GREEN, false);
                String sub = j.missing == 0 ? "No falta nada"
                        : j.done > 0 ? Traductor.fmt(j.done - j.failed) + " textos nuevos en español" : "No había textos nuevos";
                g.drawString(font, font.plainSubstrByWidth(sub, tw), tx, y + 21, UiKit.MUTED, false);
            }
            case CANCELLED -> {
                UiKit.icon(g, x + 6, y + 11, 1);
                g.drawString(font, "Traducción cancelada", tx, y + 8, UiKit.YELLOW, false);
                g.drawString(font, "Lo hecho quedó guardado", tx, y + 21, UiKit.MUTED, false);
            }
            case ERROR -> {
                UiKit.icon(g, x + 6, y + 11, 1);
                g.drawString(font, "Traductor ES: hay un problema", tx, y + 8, UiKit.RED, false);
                g.drawString(font, font.plainSubstrByWidth(j.message, tw), tx, y + 21, UiKit.MUTED, false);
            }
        }
    }

    private static boolean insideToast(double mx, double my) {
        return toastW > 0 && mx >= toastX && mx < toastX + toastW && my >= toastY && my < toastY + toastH;
    }

    /** Clic en cualquier pantalla: si cae en un aviso del menú principal, hace lo suyo. true = el clic se usó. */
    public static boolean onScreenClick(Screen screen, double mouseX, double mouseY, int button) {
        if (button != 0 || !(screen instanceof TitleScreen)) return false;
        UpdateCheck.Available v = newVersion;
        if (v != null && insideUpdate(mouseX, mouseY)) {
            if (insideClose(mouseX, mouseY)) {
                Config.get().dismissedUpdate = v.version();
                Config.get().save();
            } else {
                Mc.openUri(UpdateCheck.PAGE);
            }
            return true;
        }
        if (!insideToast(mouseX, mouseY)) return false;
        TranslationJob j = job;
        // Si quedó algo en inglés, en la pestaña donde se elige qué hacer (traducirlo a mano o completarlo con IA).
        Mc.setScreen(j != null && j.hasMissing() ? ConfigScreen.onConnectionTab(screen) : new ConfigScreen(screen));
        return true;
    }

    /** El comando /traductor. Genérico en la fuente: cada loader tiene la suya para comandos de cliente. */
    public static <S> LiteralArgumentBuilder<S> command() {
        return LiteralArgumentBuilder.<S>literal("traductor")
                .executes(Traductor::cmdStatus)
                .then(LiteralArgumentBuilder.<S>literal("estado").executes(Traductor::cmdStatus))
                .then(LiteralArgumentBuilder.<S>literal("corregir")
                        .executes(ctx -> openCorrections(""))
                        .then(com.mojang.brigadier.builder.RequiredArgumentBuilder.<S, String>argument("texto",
                                com.mojang.brigadier.arguments.StringArgumentType.greedyString())
                                .executes(ctx -> openCorrections(com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "texto")))))
                .then(LiteralArgumentBuilder.<S>literal("panel").executes(ctx -> {
                    // Al tick siguiente: el chat se cierra después de ejecutar el comando y taparía el panel.
                    Minecraft mc = Minecraft.getInstance();
                    mc.execute(() -> Mc.setScreen(new ConfigScreen(Mc.screen())));
                    return Command.SINGLE_SUCCESS;
                }))
                .then(LiteralArgumentBuilder.<S>literal("iniciar").executes(ctx -> reply(ctx, start() ? "Traducción iniciada" : "Ya hay una traducción en curso")))
                .then(LiteralArgumentBuilder.<S>literal("pausar").executes(ctx -> {
                    TranslationJob j = job;
                    if (j == null || !j.isRunning()) return reply(ctx, "No hay ninguna traducción en curso");
                    j.pause();
                    autoPaused = false;
                    return reply(ctx, "Traducción en pausa");
                }))
                .then(LiteralArgumentBuilder.<S>literal("reanudar").executes(ctx -> {
                    TranslationJob j = job;
                    if (j == null || !j.isRunning()) return reply(ctx, "No hay ninguna traducción en curso");
                    j.resume();
                    return reply(ctx, "Traducción reanudada");
                }))
                .then(LiteralArgumentBuilder.<S>literal("cancelar").executes(ctx -> {
                    TranslationJob j = job;
                    if (j == null || !j.isRunning()) return reply(ctx, "No hay ninguna traducción en curso");
                    j.cancel();
                    return reply(ctx, "Cancelando… lo ya traducido se guarda");
                }));
    }

    /** El editor de correcciones, con la búsqueda ya escrita. Al tick siguiente, como el panel. */
    private static int openCorrections(String query) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> Mc.setScreen(new CorrectionScreen(Mc.screen(), query)));
        return Command.SINGLE_SUCCESS;
    }

    private static <S> int cmdStatus(CommandContext<S> ctx) {
        TranslationJob j = job;
        if (j == null) return reply(ctx, "Traductor ES: todavía no se ejecutó en esta sesión. Usá /traductor iniciar o abrí el panel con /traductor panel");
        for (Component line : statusLines(j)) chat(line);
        return Command.SINGLE_SUCCESS;
    }

    private static <S> int reply(CommandContext<S> ctx, String msg) {
        chat(Component.literal("[Traductor ES] ").withStyle(ChatFormatting.GOLD)
                .append(Component.literal(msg).withStyle(ChatFormatting.WHITE)));
        return Command.SINGLE_SUCCESS;
    }

    /** Los comandos son del cliente: la respuesta va directo al chat propio. */
    private static void chat(Component line) {
        Mc.chat(line);
    }

    // ---------- Texto de estado ----------

    public static List<Component> statusLines(TranslationJob j) {
        List<Component> out = new ArrayList<>();
        Component title = Component.literal("Traductor ES: ").withStyle(ChatFormatting.GOLD);
        switch (j.state) {
            case SCANNING -> out.add(title.copy().append(Component.literal(j.message).withStyle(ChatFormatting.WHITE)));
            case TRANSLATING, PAUSED -> {
                int pct = j.total == 0 ? 0 : j.done * 100 / j.total;
                String head = (j.isPaused() ? "en pausa " : "traduciendo ")
                        + fmt(j.done) + " / " + fmt(j.total) + " (" + pct + " %)";
                out.add(title.copy().append(Component.literal(head).withStyle(
                        j.isPaused() ? ChatFormatting.YELLOW : ChatFormatting.WHITE)));
                out.add(Component.literal("con " + j.aiLabel()).withStyle(ChatFormatting.GRAY));
                SpeedLevel lvl = speedLevel(j);
                String left = remaining(j);
                net.minecraft.network.chat.MutableComponent detail = Component.literal(j.currentNamespace + " · ").withStyle(ChatFormatting.GRAY);
                detail.append(lvl == null ? Component.literal("midiendo velocidad…").withStyle(ChatFormatting.GRAY)
                        : Component.literal(SpeedLevel.describe(j.displayRate())).withStyle(st -> st.withColor(lvl.color & 0xFFFFFF)));
                if (left != null) detail.append(Component.literal(" · quedan " + left).withStyle(ChatFormatting.GRAY));
                out.add(detail);
                String waiting = j.waitingMessage();
                if (waiting != null && !j.isPaused()) out.add(Component.literal(waiting).withStyle(ChatFormatting.YELLOW));
                if (j.failed > 0) out.add(Component.literal(j.failed + " fallidos (quedan en el idioma original)").withStyle(ChatFormatting.RED));
                String quota = j.quota();
                if (quota != null) out.add(Component.literal(quota).withStyle(ChatFormatting.DARK_AQUA));
                if (j.isSlow()) out.add(Component.literal(j.willAutoSwitch() ? "Va lento: si sigue así, cambia solo de modelo o servicio"
                        : j.usesLocalAi() ? "Va lento: probá un modelo más chico o la nube (pestaña Conexión)"
                        : "Va lento: probá otro modelo o servicio (pestaña Conexión)").withStyle(ChatFormatting.GOLD));
            }
            case DONE -> out.add(title.copy().append(Component.literal(j.message).withStyle(ChatFormatting.GREEN)));
            case CANCELLED -> out.add(title.copy().append(Component.literal(j.message).withStyle(ChatFormatting.YELLOW)));
            case ERROR -> out.add(title.copy().append(Component.literal(j.message).withStyle(ChatFormatting.RED)));
        }
        return out;
    }

    /** Nivel de velocidad, o null mientras no hay datos suficientes (los primeros 40 textos o el primer minuto). */
    static SpeedLevel speedLevel(TranslationJob j) {
        long elapsed = System.currentTimeMillis() - j.translateStartMs - j.totalPausedMs();
        if (j.translateStartMs == 0 || (j.recentRate() < 0 && j.done < 40 && elapsed < 60_000)) return null;
        return SpeedLevel.of(j.displayRate());
    }

    static String fmt(int n) {
        return String.format(Locale.ROOT, "%,d", n).replace(',', '.');
    }

    /**
     * Cuánto falta: con el ritmo real cuando ya hay datos (un minuto o 40 textos), y antes con el estimado del
     * servicio. Null si no falta nada.
     */
    static String remaining(TranslationJob j) {
        int left = j.total - j.done;
        if (left <= 0) return null;
        double rate = j.displayRate(); // el de los últimos minutos: después de un cambio de servicio, el promedio engaña
        long elapsed = System.currentTimeMillis() - j.translateStartMs - j.totalPausedMs();
        if (rate > 0 && (j.done >= 40 || elapsed > 60_000)) return duration((long) (left / rate * 60_000));
        return j.guessDuration(left);
    }

    static String duration(long ms) {
        long min = Math.max(1, ms / 60_000);
        return min < 60 ? "~" + min + " min" : "~" + (min / 60) + " h " + (min % 60) + " min";
    }
}
