import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

public class Buscador {
    // Movimentos possiveis no mapa: cima, baixo, esquerda e direita.
    static final int[][] DIRECOES = {
        {-1, 0},
        {1, 0},
        {0, -1},
        {0, 1}
    };

    static Resultado buscar(Mapa mapa, boolean usarAEstrela) {
        // Estruturas principais usadas tanto no Dijkstra quanto no A*.
        int linhas = mapa.grade.length;
        int colunas = mapa.grade[0].length;

        int[][] distancia = new int[linhas][colunas];
        Posicao[][] anterior = new Posicao[linhas][colunas];
        boolean[][] visitado = new boolean[linhas][colunas];

        for (int[] linha : distancia) {
            Arrays.fill(linha, Integer.MAX_VALUE);
        }

        // A fila sempre remove primeiro o no com menor custoF.
        PriorityQueue<No> fila = new PriorityQueue<>(
            Comparator.comparingInt(no -> no.custoF)
        );

        // A busca comeca na entrada do mapa, com custo inicial zero.
        distancia[mapa.entrada.linha][mapa.entrada.coluna] = 0;
        fila.add(
            new No(
                mapa.entrada.linha,
                mapa.entrada.coluna,
                0,
                0
            )
        );

        int visitados = 0;
        Posicao saidaEncontrada = null;

        while (!fila.isEmpty()) {
            No atual = fila.poll();

            // Evita processar duas vezes a mesma posicao.
            if (visitado[atual.linha][atual.coluna]) {
                continue;
            }

            visitado[atual.linha][atual.coluna] = true;
            visitados++;

            if (ehSaida(mapa, atual.linha, atual.coluna)) {
                saidaEncontrada = new Posicao(atual.linha, atual.coluna);
                break;
            }

            // Dijkstra: usa apenas o custo real do caminho ate cada posicao.
            if (!usarAEstrela) {
                for (int[] direcao : DIRECOES) {

                    int novaLinha = atual.linha + direcao[0];
                    int novaColuna = atual.coluna + direcao[1];

                    if (!posicaoValida(mapa, novaLinha, novaColuna)) {
                        continue;
                    }

                    int novoCusto =
                        distancia[atual.linha][atual.coluna] + 1;

                    if (novoCusto < distancia[novaLinha][novaColuna]) {

                        distancia[novaLinha][novaColuna] = novoCusto;

                        anterior[novaLinha][novaColuna] =
                            new Posicao(atual.linha, atual.coluna);

                        fila.add(
                            new No(
                                novaLinha,
                                novaColuna,
                                novoCusto,
                                novoCusto
                            )
                        );
                    }
                }
            } else {
                // A*: usa custo real G + heuristica H para priorizar a fila.
                for (int[] direcao : DIRECOES) {
                    int novaLinha = atual.linha + direcao[0];
                    int novaColuna = atual.coluna + direcao[1];

                    if (!posicaoValida(mapa, novaLinha, novaColuna)) {
                        continue;
                    }

                    int novoCustoG =
                        distancia[atual.linha][atual.coluna] + 1;

                    if (novoCustoG < distancia[novaLinha][novaColuna]) {
                        distancia[novaLinha][novaColuna] = novoCustoG;

                        anterior[novaLinha][novaColuna] =
                            new Posicao(atual.linha, atual.coluna);

                        int custoH = usarAEstrela
                            ? heuristica(novaLinha, novaColuna, mapa.saidas)
                            : 0;

                        fila.add(new No(
                            novaLinha,
                            novaColuna,
                            novoCustoG,
                            novoCustoG + custoH
                        ));
                    }
                }
            }
        }

        List<Posicao> caminho = saidaEncontrada == null
            ? Collections.emptyList()
            : reconstruirCaminho(anterior, mapa.entrada, saidaEncontrada);

        return new Resultado(
            usarAEstrela ? "A*" : "Dijkstra",
            saidaEncontrada != null,
            caminho,
            saidaEncontrada == null
                ? -1
                : distancia[saidaEncontrada.linha][saidaEncontrada.coluna],
            visitados
        );
    }

    static int heuristica(int linha, int coluna, List<Posicao> saidas) {
        // Heuristica Manhattan: distancia sem diagonais ate a saida mais proxima.
        int menorDistancia = Integer.MAX_VALUE;

        for (Posicao saida : saidas) {
            int distanciaManhattan = Math.abs(linha - saida.linha)
                + Math.abs(coluna - saida.coluna);
            menorDistancia = Math.min(menorDistancia, distanciaManhattan);
        }

        return menorDistancia;
    }

    static boolean posicaoValida(Mapa mapa, int linha, int coluna) {
        // Uma posicao valida precisa estar dentro do mapa e nao pode ser parede.
        return linha >= 0
            && linha < mapa.grade.length
            && coluna >= 0
            && coluna < mapa.grade[0].length
            && mapa.grade[linha][coluna] != '#';
    }

    static boolean ehSaida(Mapa mapa, int linha, int coluna) {
        return mapa.grade[linha][coluna] == 'S';
    }

    static List<Posicao> reconstruirCaminho(
        Posicao[][] anterior,
        Posicao entrada,
        Posicao saida
    ) {
        // Volta da saida ate a entrada usando a matriz de anteriores.
        List<Posicao> caminho = new ArrayList<>();
        Posicao atual = saida;

        while (atual != null) {
            caminho.add(atual);

            if (atual.linha == entrada.linha && atual.coluna == entrada.coluna) {
                break;
            }

            atual = anterior[atual.linha][atual.coluna];
        }

        Collections.reverse(caminho);
        return caminho;
    }
}

class Mapa {
    final char[][] grade;
    final Posicao entrada;
    final List<Posicao> saidas;

    Mapa(char[][] grade, Posicao entrada, List<Posicao> saidas) {
        this.grade = grade;
        this.entrada = entrada;
        this.saidas = saidas;
    }
}

class Posicao {
    final int linha;
    final int coluna;

    Posicao(int linha, int coluna) {
        this.linha = linha;
        this.coluna = coluna;
    }
}

class No {
    final int linha;
    final int coluna;
    final int custoG;
    final int custoF;

    No(int linha, int coluna, int custoG, int custoF) {
        this.linha = linha;
        this.coluna = coluna;
        this.custoG = custoG;
        this.custoF = custoF;
    }
}

class Resultado {
    final String nome;
    final boolean encontrouSaida;
    final List<Posicao> caminho;
    final int custo;
    final int visitados;

    Resultado(
        String nome,
        boolean encontrouSaida,
        List<Posicao> caminho,
        int custo,
        int visitados
    ) {
        this.nome = nome;
        this.encontrouSaida = encontrouSaida;
        this.caminho = caminho;
        this.custo = custo;
        this.visitados = visitados;
    }
}
