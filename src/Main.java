package src;

import services.Gols;
import services.Cartoes;
import services.Partidas;

import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        System.out.println("Time com mais vitórias em 2008: " + Partidas.timeMaisVenceu2008());
        System.out.println("Estado com menos jogos entre 2003 e 2022: " + Partidas.estado());
        System.out.println("Jogador com mais gols: " + Gols.jogadorMaisGols());
        System.out.println("Jogador com mais gols de pênalti: " + Gols.MaisPenaltis());
        System.out.println("Jogador com mais gols contra: " + Gols.contra());
        System.out.println("Jogador com mais cartões amarelos: " + Cartoes.maisAmarelos());
        System.out.println("Jogador com mais cartões vermelhos: " + Cartoes.maisVermelhos());
        System.out.println("Placar com mais gols: " + Partidas.somaGols());
    }
}