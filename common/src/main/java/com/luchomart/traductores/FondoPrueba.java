package com.luchomart.traductores;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Etapa 0 de «traducir con el juego cerrado» (prueba de factibilidad, código descartable).
 * Si existe el archivo vacío config/traductor_es/fondo-prueba, al cerrar el juego lanza {@link FondoPruebaMain}
 * con el Java del juego, en varias copias (directa y desacopladas), para ver cuáles sobreviven en cada launcher.
 * Todo queda anotado en config/traductor_es/fondo-prueba-logs/.
 */
public final class FondoPrueba {
    private FondoPrueba() {}

    public static void maybeLaunch() {
        Path trigger = Config.DIR.resolve("fondo-prueba");
        if (!Files.exists(trigger)) return;
        Path dir = Config.DIR.resolve("fondo-prueba-logs");
        try {
            Files.createDirectories(dir);
            Path log = dir.resolve("lanzador.log");
            note(log, "---- Cierre del juego, PID " + ProcessHandle.current().pid());
            String java = javaExe();
            note(log, "Java del juego: " + java);
            Path mods = Config.DIR.getParent().getParent().resolve("mods");
            String modJar = whereIs(FondoPruebaMain.class, mods, "traductor", log);
            String gsonJar = whereIs(com.google.gson.Gson.class, null, null, log);
            note(log, "Jar del mod: " + modJar);
            note(log, "Jar de Gson: " + gsonJar);
            if (modJar == null || gsonJar == null) {
                note(log, "Falta un jar: no se lanza nada.");
                return;
            }
            String pid = Long.toString(ProcessHandle.current().pid());
            String cp = modJar + File.pathSeparator + gsonJar;
            String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
            for (String copy : copies(os)) {
                List<String> base = List.of(java, "-cp", cp, FondoPruebaMain.class.getName(),
                        copy, dir.toString(), pid, modJar, gsonJar);
                List<String> cmd = wrap(copy, base);
                try {
                    Path out = dir.resolve(copy + ".salida.txt");
                    Process p = new ProcessBuilder(cmd)
                            .redirectErrorStream(true)
                            .redirectOutput(out.toFile())
                            .start();
                    note(log, "Lanzada «" + copy + "», PID " + p.pid());
                } catch (Exception e) {
                    note(log, "No se pudo lanzar «" + copy + "»: " + e);
                }
            }
        } catch (Throwable t) {
            TraductorES.LOG.warn("[Traductor ES] Prueba de fondo: {}", t.toString());
        }
    }

    private static List<String> copies(String os) {
        if (os.contains("win")) return List.of("normal", "start", "wmi");
        if (os.contains("linux")) return List.of("normal", "setsid");
        return List.of("normal");
    }

    /** Cada forma de lanzar: directa, o desacoplada del juego para que el launcher no la arrastre al cerrar. */
    private static List<String> wrap(String copy, List<String> base) {
        List<String> cmd = new ArrayList<>();
        switch (copy) {
            case "setsid" -> { // sesión propia: no recibe las señales del grupo del juego
                cmd.add("setsid");
                cmd.add("-f");
                cmd.addAll(base);
            }
            case "start" -> { // cmd /c start: el proceso queda sin padre
                cmd.addAll(List.of("cmd", "/c", "start", "\"TraductorES\"", "/b"));
                cmd.addAll(base);
            }
            case "wmi" -> { // lo crea el servicio de WMI: queda fuera del «job» del launcher
                StringBuilder line = new StringBuilder();
                for (String a : base) {
                    if (line.length() > 0) line.append(' ');
                    line.append('"').append(a).append('"');
                }
                String ps = "Invoke-CimMethod -ClassName Win32_Process -MethodName Create -Arguments @{CommandLine='"
                        + line.toString().replace("'", "''") + "'}";
                String encoded = Base64.getEncoder().encodeToString(ps.getBytes(StandardCharsets.UTF_16LE));
                cmd.addAll(List.of("powershell", "-NoProfile", "-NonInteractive", "-EncodedCommand", encoded));
            }
            default -> cmd.addAll(base);
        }
        return cmd;
    }

    /** El Java con el que corre el juego; en Windows, su javaw (sin consola) si está al lado. */
    private static String javaExe() {
        String java = ProcessHandle.current().info().command().orElse("java");
        if (java.toLowerCase(Locale.ROOT).endsWith("java.exe")) {
            Path w = Path.of(java).resolveSibling("javaw.exe");
            if (Files.exists(w)) return w.toString();
        }
        return java;
    }

    /** El jar (o carpeta, en desarrollo) de donde sale una clase; si el loader lo esconde, se busca por nombre. */
    private static String whereIs(Class<?> c, Path searchDir, String nameHint, Path log) {
        String raw = "?";
        try {
            raw = String.valueOf(c.getProtectionDomain().getCodeSource().getLocation());
            note(log, c.getSimpleName() + " viene de: " + raw);
            if (raw.startsWith("file:")) {
                Path p = Path.of(URI.create(raw));
                if (Files.exists(p)) return p.toString();
            }
            // NeoForge: union:/ruta/al.jar%23123!/ (o una carpeta, en desarrollo). Se corta en el %23 (#) o el !.
            Matcher m = Pattern.compile("^[a-z]+:(/.*?)(?:%23|#|!).*$").matcher(raw);
            if (m.find()) {
                String s = percentDecode(m.group(1));
                if (s.matches("/[A-Za-z]:/.*")) s = s.substring(1); // Windows: /C:/... → C:/...
                Path p = Path.of(s);
                if (Files.exists(p)) return p.toString();
                note(log, "No existe: " + p);
            }
        } catch (Exception e) {
            note(log, "No se pudo leer de dónde viene " + c.getSimpleName() + ": " + e);
        }
        if (searchDir != null && Files.isDirectory(searchDir)) {
            try (Stream<Path> s = Files.list(searchDir)) {
                Path found = s.filter(p -> {
                    String n = p.getFileName().toString().toLowerCase(Locale.ROOT);
                    return n.endsWith(".jar") && n.contains(nameHint);
                }).findFirst().orElse(null);
                if (found != null) {
                    note(log, "Encontrado por nombre en mods/: " + found);
                    return found.toString();
                }
            } catch (IOException e) {
                note(log, "No se pudo mirar mods/: " + e);
            }
        }
        return null;
    }

    /** Decodifica los %XX de una ruta (espacios y acentos), sin tocar el '+' como haría URLDecoder. */
    static String percentDecode(String s) {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        int i = 0;
        while (i < s.length()) {
            if (s.charAt(i) == '%' && i + 2 < s.length()
                    && Character.digit(s.charAt(i + 1), 16) >= 0 && Character.digit(s.charAt(i + 2), 16) >= 0) {
                out.write(Integer.parseInt(s.substring(i + 1, i + 3), 16));
                i += 3;
            } else {
                int cp = s.codePointAt(i);
                byte[] b = new String(Character.toChars(cp)).getBytes(StandardCharsets.UTF_8);
                out.write(b, 0, b.length);
                i += Character.charCount(cp);
            }
        }
        return out.toString(StandardCharsets.UTF_8);
    }

    private static void note(Path log, String line) {
        try {
            Files.writeString(log, LocalTime.now().withNano(0) + " " + line + System.lineSeparator(),
                    StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {
            // Sin log no hay a quién avisarle.
        }
    }
}
