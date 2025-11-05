import Entidades.NotaMusical;
import Entidades.Nota;
import Entidades.Figura;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

public class Archivo {

    public static void guardar(File f, List<NotaMusical> notas) throws IOException {
        Objects.requireNonNull(f, "Archivo nulo");
        Objects.requireNonNull(notas, "Lista de notas nula");

        String name = f.getName();
        if (!name.toLowerCase().endsWith(".json")) {
            f = new File(f.getParentFile(), name + ".json");
        }

        File parent = f.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();

        try (BufferedWriter bw = Files.newBufferedWriter(f.toPath(), StandardCharsets.UTF_8)) {
            bw.write("[\n");
            for (int i = 0; i < notas.size(); i++) {
                NotaMusical n = notas.get(i);
                String line = String.format("  { \"nota\": \"%s\", \"figura\": \"%s\", \"octava\": %d }",
                        n.getNota().name(), n.getFigura().name(), n.getOctava());
                bw.write(line);
                if (i < notas.size() - 1) bw.write(",");
                bw.write("\n");
            }
            bw.write("]\n");
        }
    }

    public static List<NotaMusical> cargar(File f) throws IOException {
        Objects.requireNonNull(f, "Archivo nulo");
        if (!f.exists()) throw new FileNotFoundException("No existe el archivo: " + f.getAbsolutePath());

        String texto = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
        List<NotaMusical> resultado = new ArrayList<>();

        Pattern objetoPattern = Pattern.compile("\\{[^}]*\\}");
        Matcher objetoMatcher = objetoPattern.matcher(texto);

        while (objetoMatcher.find()) {
            String bloque = objetoMatcher.group();
            String notaStr = extraerValorString(bloque, "nota");
            String figuraStr = extraerValorString(bloque, "figura");
            String octavaStr = extraerValorNumero(bloque, "octava");

            if (notaStr == null || figuraStr == null || octavaStr == null) continue;

            try {
                Nota notaEnum = Nota.valueOf(notaStr.trim().toUpperCase());
                Figura figuraEnum = Figura.valueOf(figuraStr.trim().toUpperCase());
                int octava = Integer.parseInt(octavaStr.trim());
                resultado.add(new NotaMusical(notaEnum, figuraEnum, octava));
            } catch (Exception ex) {
                System.err.println("Error en objeto: " + bloque);
            }
        }
        return resultado;
    }

    private static String extraerValorString(String bloque, String key) {
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]+)\"");
        Matcher m = p.matcher(bloque);
        return m.find() ? m.group(1) : null;
    }

    private static String extraerValorNumero(String bloque, String key) {
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*([0-9]+)");
        Matcher m = p.matcher(bloque);
        return m.find() ? m.group(1) : null;
    }
}