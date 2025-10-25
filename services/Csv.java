package services;

import java.io.*;
import java.nio.file.*;
import java.util.*;

class Csv {
    static final Map<String, String> arquivos = Map.of(
        "full", "data/campeonato-brasileiro-full.csv",
        "gols", "data/campeonato-brasileiro-gols.csv",
        "cartoes", "data/campeonato-brasileiro-cartoes.csv",
        "estatisticas", "data/campeonato-brasileiro-estatisticas-full.csv"
    );

    public static List<String[]> carregar(String chave) throws IOException {
        String path = arquivos.get(chave);
        if (path == null) throw new IllegalArgumentException("Arquivo não encontrado");

        List<String[]> linhas = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(Path.of(path))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                linhas.add(linha.split(","));
            }
        }
        return linhas;
    }
}