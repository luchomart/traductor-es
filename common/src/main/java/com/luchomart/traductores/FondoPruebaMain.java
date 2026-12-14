package com.luchomart.traductores;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/**
 * Etapa 0 de «traducir con el juego cerrado» (prueba de factibilidad, código descartable).
 * Proceso aparte que lanza {@link FondoPrueba} al cerrar el juego: abre una ventanita y anota en un log cada 10 s,
 * para ver si sobrevive al cierre del juego en cada launcher. No usa nada de Minecraft ni del loader.
 * Argumentos: copia (normal, setsid, start, wmi), carpeta del log, PID del juego, jar del mod, jar de Gson.
 */
public final class FondoPruebaMain {
    private static final long MAX_MS = 30 * 60_000L; // se cierra sola a los 30 min
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    private static Path log;
    private static long start;
    private static long gamePid;
    private static volatile long gameDiedAt = -1;

    private FondoPruebaMain() {}

    public static void main(String[] args) throws Exception {
        String copy = args[0];
        Path dir = Path.of(args[1]);
        gamePid = Long.parseLong(args[2]);
        String modJar = args.length > 3 ? args[3] : "?";
        String gsonJar = args.length > 4 ? args[4] : "?";
        start = System.currentTimeMillis();
        Files.createDirectories(dir);
        log = dir.resolve(copy + ".log");
        write("Arrancó la copia «" + copy + "». PID " + ProcessHandle.current().pid() + ", juego PID " + gamePid);
        write("Java: " + ProcessHandle.current().info().command().orElse("?") + " (" + System.getProperty("java.version") + ")");
        write("Sistema: " + System.getProperty("os.name") + " " + System.getProperty("os.version"));
        write("Jar del mod: " + modJar);
        write("Jar de Gson: " + gsonJar);
        try {
            Class.forName("com.google.gson.Gson");
            write("Gson se carga: sí");
        } catch (Throwable t) {
            write("Gson se carga: NO (" + t + ")");
        }

        try {
            SwingUtilities.invokeAndWait(() -> window(copy));
            write("Ventana: abierta");
        } catch (Throwable t) {
            write("Ventana: NO se pudo abrir (" + t + "). Sigue sin ventana.");
        }

        while (true) {
            Thread.sleep(10_000);
            boolean alive = ProcessHandle.of(gamePid).map(ProcessHandle::isAlive).orElse(false);
            if (!alive && gameDiedAt < 0) gameDiedAt = System.currentTimeMillis();
            write("Sigo viva: " + secs() + " s. Juego " + (alive ? "abierto" : "cerrado (sigo después del cierre)"));
            if (System.currentTimeMillis() - start > MAX_MS) {
                write("30 minutos: me cierro sola.");
                System.exit(0);
            }
        }
    }

    private static void window(String copy) {
        JFrame f = new JFrame("Traductor ES · prueba de fondo (" + copy + ")");
        f.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        f.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) {
                write("Cerrada por el jugador a los " + secs() + " s.");
                System.exit(0);
            }
        });
        JPanel p = new JPanel(new GridLayout(0, 1, 4, 4));
        p.setBorder(new EmptyBorder(10, 12, 10, 12));
        JLabel title = new JLabel("Copia «" + copy + "»: si ves esto con el juego cerrado, sobrevivió.");
        JLabel time = new JLabel();
        JLabel game = new JLabel();
        JLabel shutdown = new JLabel("Apagado: sin probar");
        JButton test = new JButton("Probar apagado (no apaga)");
        test.addActionListener(e -> {
            shutdown.setText("Apagado: probando…");
            new Thread(() -> {
                String r = testShutdown();
                write("Prueba de apagado: " + r);
                SwingUtilities.invokeLater(() -> shutdown.setText("Apagado: " + r));
            }).start();
        });
        p.add(title);
        p.add(time);
        p.add(game);
        p.add(shutdown);
        p.add(test);
        f.getContentPane().add(p, BorderLayout.CENTER);
        Timer t = new Timer(1000, e -> {
            time.setText("Viva hace " + secs() + " s (se cierra sola a los 30 min)");
            game.setText(gameDiedAt < 0 ? "El juego sigue abierto"
                    : "El juego se cerró hace " + (System.currentTimeMillis() - gameDiedAt) / 1000 + " s");
        });
        t.start();
        f.pack();
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }

    /** Comprueba si se podría apagar sin administrador, sin apagar de verdad. */
    private static String testShutdown() {
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        try {
            if (os.contains("win")) {
                // Programa un apagado a 10 minutos y lo cancela enseguida (Windows muestra un aviso un momento).
                String s = run(List.of("shutdown", "/s", "/t", "600"));
                String a = run(List.of("shutdown", "/a"));
                return "programar → " + s + "; cancelar → " + a;
            }
            if (os.contains("linux")) {
                return "CanPowerOff → " + run(List.of("busctl", "call", "org.freedesktop.login1",
                        "/org/freedesktop/login1", "org.freedesktop.login1.Manager", "CanPowerOff"));
            }
            return "no se prueba en este sistema";
        } catch (Exception e) {
            return "error: " + e;
        }
    }

    private static String run(List<String> cmd) throws IOException, InterruptedException {
        Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
        String out;
        try (InputStream in = p.getInputStream()) {
            out = new String(in.readAllBytes(), StandardCharsets.UTF_8).trim();
        }
        int code = p.waitFor();
        return "código " + code + (out.isEmpty() ? "" : " («" + out.replace('\n', ' ') + "»)");
    }

    private static long secs() {
        return (System.currentTimeMillis() - start) / 1000;
    }

    private static synchronized void write(String line) {
        try {
            Files.writeString(log, LocalTime.now().format(HORA) + " " + line + System.lineSeparator(),
                    StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {
            // Sin log no hay a quién avisarle.
        }
    }
}
