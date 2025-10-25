package services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.text.Collator;

public class Gols {
    private String clube;
    private String atleta;
    private String tipoGol;

    public String getClube() {
        return clube;
    }

    public String getAtleta() {
        return atleta;
    }

    public String getTipoGol() {
        return tipoGol;
    }

    public Gols(String clube, String atleta, String tipoGol) {
        this.clube = clube;
        this.atleta = atleta;
        this.tipoGol = tipoGol;
    }

    public static Optional<Gols> converteLinha(String linha) {
    
        try {
            String[] coluna = linha.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);

            String clube = coluna[2];
            String atleta = coluna[3].trim().replace("\"", "");
            String tipoGol = coluna[5].trim().replace("\"", "");

            Gols gol = new Gols(clube, atleta, tipoGol);
                return Optional.of(gol);

        } catch (Exception e) {
            System.out.println("Erro ao processar linha: " + linha);
                return Optional.empty();
        }
    }

    public static List<Gols> lerCsv(Path path) throws IOException {
        if (!Files.exists(path)) return new ArrayList<>();

        try (Stream<String> lines = Files.lines(path)) {
            return lines
                .skip(1)
                .map(String::trim)
                .map(Gols::converteLinha)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());
        }
    }

    public static String jogadorMaisGols() {
        try {
            Path path = Path.of(Csv.arquivos.get("gols"));
            List<Gols> gols = lerCsv(path);

            Map<String, Long> golsJogador = gols.stream()
                .collect(Collectors.groupingBy(Gols::getAtleta, Collectors.counting()));

            return Collections.max(golsJogador.entrySet(), Map.Entry.comparingByValue()).getKey();
        } catch (IOException e) {
            System.err.println("Erro" + e.getMessage());
                return "Erro de leitura de arquivo";
        }
    }

    public static String MaisPenaltis() {
        try {
            Path path = Path.of(Csv.arquivos.get("gols"));
            List<Gols> gols = lerCsv(path);

            Map<String, Long> penaltisJogador = gols.stream()
                .filter(g -> g.getTipoGol() != null && g.getTipoGol().trim().equalsIgnoreCase("Penalty"))
                .collect(Collectors.groupingBy(Gols::getAtleta, Collectors.counting()));

            return Collections.max(penaltisJogador.entrySet(), Map.Entry.comparingByValue()).getKey();
        } catch (IOException e) {
            System.err.println("Erro" + e.getMessage());
                return "Erro de leitura de arquivo";
        }
    }

    public static String contra() {
        try {
            Path path = Path.of(Csv.arquivos.get("gols"));
            List<Gols> gols = lerCsv(path);

            Map<String, Long> golsContra = gols.stream()
                .filter(g -> g.getTipoGol() != null && g.getTipoGol().equalsIgnoreCase("Gol Contra"))
                .collect(Collectors.groupingBy(Gols::getAtleta, Collectors.counting()));

            long maxGolsContra = golsContra.values().stream()
                .max(Long::compare)
                .orElse(0L);

            Collator collator = Collator.getInstance(Locale.of("pt", "BR"));
            collator.setStrength(Collator.PRIMARY); 

            List<String> atletas = golsContra.entrySet().stream()
                .filter(e -> e.getValue() == maxGolsContra)
                .map(Map.Entry::getKey)
                .sorted(collator::compare)
                .collect(Collectors.toList());

            return String.join(", ", atletas) + " (" + maxGolsContra + " gols contra cada um)";

        } catch (IOException e) {
            System.err.println("Erro" + e.getMessage());
                return "Erro de leitura de arquivo";
        }
    }
}