package services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Partidas {
    private LocalDate data;
    private String mandante;
    private String visitante;
    private String vencedor;
    private int mandantePlacar;
    private int visitantePlacar;
    private String mandanteEstado;
    private String visitanteEstado;

    public Partidas(LocalDate data, String mandante, String visitante, String vencedor, int mandantePlacar,
        int visitantePlacar, String mandanteEstado, String visitanteEstado) {
            this.data = data;
            this.mandante = mandante;
            this.visitante = visitante;
            this.vencedor = vencedor;
            this.mandantePlacar = mandantePlacar;
            this.visitantePlacar = visitantePlacar;
            this.mandanteEstado = mandanteEstado;
            this.visitanteEstado = visitanteEstado;
    }

    public LocalDate getData() {
        return data;
    }

    public String getMandante() {
        return mandante;
    }

    public String getVisitante() {
        return visitante;
    }

    public String getVencedor() {
        return vencedor;
    }

    public int getMandantePlacar() {
        return mandantePlacar;
    }

    public int getVisitantePlacar() {
        return visitantePlacar;
    }

    public String getMandanteEstado() {
        return mandanteEstado;
    }

    public String getVisitanteEstado() {
        return visitanteEstado;
    }

    public static Optional<Partidas> converteLinha(String linha) {
        try {
            String[] coluna = linha.replace("\"", "").split(",");

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d/M/yyyy");
            LocalDate data = LocalDate.parse(coluna[2], formatter);
            String mandante = coluna[4];
            String visitante = coluna[5];
            String vencedor = coluna[10].replaceAll("[\"\\u00A0]", "").trim();
            int mandantePlacar = Integer.parseInt(coluna[12]);
            int visitantePlacar = Integer.parseInt(coluna[13]);
            String mandanteEstado = coluna[14];
            String visitanteEstado = coluna[15];

            Partidas partida = new Partidas(data, mandante, visitante, vencedor, mandantePlacar, visitantePlacar, mandanteEstado, visitanteEstado);
            return Optional.of(partida);
        } catch (Exception e) {
            System.out.println("Erro ao processar linha: " + linha);
            return Optional.empty();
        }
    }
    public static List<Partidas> lerCsv(Path path) throws IOException {
        if (!Files.exists(path)) return new ArrayList<>();

        try (Stream<String> lines = Files.lines(path)) {
            return lines
                    .skip(1)
                    .map(String::trim)
                    .map(Partidas::converteLinha)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .collect(Collectors.toList());
            }
        }

    public static String timeMaisVenceu2008() {
        try {
            Path path = Path.of(Csv.arquivos.get("full"));
            List<Partidas> partidas = lerCsv(path);
    
            Map<String, Long> vencedores2008 = partidas.stream()
                .filter(v -> v.getData().getYear() == 2008)
                .filter(v -> "-".equals(v.getVencedor()) == false)
                .collect(Collectors.groupingBy(Partidas::getVencedor, Collectors.counting()));

            long maxVitorias = Collections.max(vencedores2008.values());

            List<String> vencedoresEmpatados = vencedores2008.entrySet().stream()
            .filter(e -> e.getValue() == maxVitorias)
            .map(Map.Entry::getKey)
            .sorted()
            .collect(Collectors.toList());

            String lista = vencedoresEmpatados.stream()
            .map(nome -> nome + " (" + maxVitorias + " vitórias)")
            .collect(Collectors.joining(", "));

        return lista;

        } catch (IOException e) {
            System.err.println("Erro" + e.getMessage());
                return "Erro de leitura de arquivo";
        }
    }

    public static String estado() {
        try {
            Path path = Path.of(Csv.arquivos.get("full"));
            List<Partidas> partidas = lerCsv(path);
    
            Map<String, Long> estado = partidas.stream()
                .filter(e -> e.getMandanteEstado() != null && !e.getMandanteEstado().isBlank())
                .collect(Collectors.groupingBy(Partidas::getMandanteEstado, Collectors.counting()));

            return Collections.min(estado.entrySet(), Map.Entry.comparingByValue()).getKey();

        } catch (IOException e) {
            System.err.println("Erro" + e.getMessage());
                return "Erro de leitura de arquivo";
        }
    }

    public static String somaGols() {
        try {
            Path path = Path.of(Csv.arquivos.get("full"));
            List<Partidas> partidas = lerCsv(path);

            int maiorPlacar = partidas.stream()
                .mapToInt(p -> p.getMandantePlacar() + p.getVisitantePlacar())    
                .max()
                .orElse(0);

            List<Partidas> partidasMaisGols = partidas.stream()
                .filter(p -> p.getMandantePlacar() + p.getVisitantePlacar() == maiorPlacar)
                .collect(Collectors.toList());

            return partidasMaisGols.stream()
                .map(p -> p.getMandante() + " " + p.getMandantePlacar() + " X " 
                + p.getVisitante() + " " + p.getVisitantePlacar())
                .collect(Collectors.joining("\n"));

        } catch (IOException e) {
            System.err.println("Erro" + e.getMessage());
                return "Erro de leitura de arquivo";
        }
    }
}