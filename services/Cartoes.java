package services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Cartoes {
    private String cor;
    private String jogador;

    public Cartoes(String cor, String jogador) {
        this.cor = cor;
        this.jogador = jogador;
    }

    public String getCor() {
        return cor;
    }

    public String getJogador() {
        return jogador;
    }

    public static Optional<Cartoes> converteCsv(String linha) {
    
            try {
                String[] coluna = linha.replace("\"", "").split(",");

                String cor = coluna[3].trim().replace("\"", "");
                String jogador = coluna[4];

                Cartoes cartao = new Cartoes(cor, jogador);
                    return Optional.of(cartao);
            } catch (Exception e) {
                System.out.println("Erro ao processar linha: " + linha);
                return Optional.empty();
            }
        }

    public static List<Cartoes> lerCsv(Path path) throws IOException {
        if (!Files.exists(path)) return new ArrayList<>();

        try (Stream<String> lines = Files.lines(path)) {
            return lines
                .skip(1)
                .map(String::trim)
                .map(Cartoes::converteCsv)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());
        }
    }

    public static String maisAmarelos() {
        try {
            Path path = Path.of(Csv.arquivos.get("cartoes"));
            List<Cartoes> cartoes = lerCsv(path);
    
            Map<String, Long> cartao = cartoes.stream()
                .filter(c -> c.getCor() != null && c.getCor().trim().equalsIgnoreCase("Amarelo"))
                .collect(Collectors.groupingBy(Cartoes::getJogador, Collectors.counting()));

            return Collections.max(cartao.entrySet(), Map.Entry.comparingByValue()).getKey();

        } catch (IOException e) {
            System.err.println("Erro" + e.getMessage());
                return "Erro de leitura de arquivo";
        }
    }

    public static String maisVermelhos() {
        try {
            Path path = Path.of(Csv.arquivos.get("cartoes"));
            List<Cartoes> cartoes = lerCsv(path);
    
            Map<String, Long> cartao = cartoes.stream()
                .filter(c -> c.getCor() != null && c.getCor().trim().equalsIgnoreCase("Vermelho"))
                .collect(Collectors.groupingBy(Cartoes::getJogador, Collectors.counting()));

            return Collections.max(cartao.entrySet(), Map.Entry.comparingByValue()).getKey();

        } catch (IOException e) {
            System.err.println("Erro" + e.getMessage());
                return "Erro de leitura de arquivo";
        }
    }
}
