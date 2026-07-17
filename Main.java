import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // O programa precisa receber o arquivo do mapa pela linha de comando.
        if (args.length == 0) {
            System.out.println("Uso: java Main <arquivo-do-mapa>");
            System.out.println("Exemplo de mapa: E..#..S");
            return;
        }

        try {
            Mapa mapa = lerMapa(Paths.get(args[0]));

            // Executa os dois algoritmos no mesmo mapa para comparar o resultado.
            Resultado dijkstra = Buscador.buscar(mapa, false);
            Resultado aEstrela = Buscador.buscar(mapa, true);

            exibirResultado(mapa, dijkstra);
            exibirResultado(mapa, aEstrela);
            exibirComparacao(dijkstra, aEstrela);
        } catch (IOException erro) {
            System.out.println("Erro ao ler o mapa: " + erro.getMessage());
        } catch (IllegalArgumentException erro) {
            System.out.println("Mapa invalido: " + erro.getMessage());
        }
    }

    static Mapa lerMapa(Path caminho) throws IOException {
        // Le o arquivo texto e ignora linhas vazias.
        List<String> linhasArquivo = Files.readAllLines(caminho);
        List<String> linhasValidas = new ArrayList<>();

        for (String linha : linhasArquivo) {
            if (!linha.trim().isEmpty()) {
                linhasValidas.add(linha);
            }
        }

        if (linhasValidas.isEmpty()) {
            throw new IllegalArgumentException("arquivo vazio");
        }

        int colunas = linhasValidas.get(0).length();
        char[][] grade = new char[linhasValidas.size()][colunas];
        Posicao entrada = null;
        List<Posicao> saidas = new ArrayList<>();

        // Monta a matriz do mapa e localiza entrada e saidas.
        for (int linha = 0; linha < linhasValidas.size(); linha++) {
            String texto = linhasValidas.get(linha);

            if (texto.length() != colunas) {
                throw new IllegalArgumentException(
                    "todas as linhas precisam ter o mesmo tamanho"
                );
            }

            for (int coluna = 0; coluna < colunas; coluna++) {
                char valor = texto.charAt(coluna);
                grade[linha][coluna] = valor;

                if (valor == 'E') {
                    entrada = new Posicao(linha, coluna);
                } else if (valor == 'S') {
                    saidas.add(new Posicao(linha, coluna));
                }
            }
        }

        if (entrada == null) {
            throw new IllegalArgumentException("faltou marcar a entrada com E");
        }

        if (saidas.isEmpty()) {
            throw new IllegalArgumentException("faltou marcar ao menos uma saida com S");
        }

        return new Mapa(grade, entrada, saidas);
    }

    static void exibirResultado(Mapa mapa, Resultado resultado) {
        // Mostra custo, quantidade de nos visitados e o caminho encontrado.
        System.out.println();
        System.out.println("Resultado " + resultado.nome + ":");

        if (!resultado.encontrouSaida) {
            System.out.println("Nenhuma saida encontrada.");
            System.out.println("Nos visitados: " + resultado.visitados);
            return;
        }

        System.out.println("Custo do caminho: " + resultado.custo);
        System.out.println("Nos visitados: " + resultado.visitados);
        exibirMapaComCaminho(mapa, resultado.caminho);
    }

    static void exibirMapaComCaminho(Mapa mapa, List<Posicao> caminho) {
        // Desenha o caminho com '*', preservando entrada e saida.
        char[][] copia = copiarGrade(mapa.grade);

        for (Posicao posicao : caminho) {
            char valor = copia[posicao.linha][posicao.coluna];

            if (valor != 'E' && valor != 'S') {
                copia[posicao.linha][posicao.coluna] = '*';
            }
        }

        for (char[] linha : copia) {
            System.out.println(new String(linha));
        }
    }

    static char[][] copiarGrade(char[][] grade) {
        char[][] copia = new char[grade.length][grade[0].length];

        for (int linha = 0; linha < grade.length; linha++) {
            copia[linha] = Arrays.copyOf(grade[linha], grade[linha].length);
        }

        return copia;
    }

    static void exibirComparacao(Resultado dijkstra, Resultado aEstrela) {
        // Compara a quantidade de posicoes processadas por cada algoritmo.
        System.out.println();
        System.out.println("Comparacao:");
        System.out.println("Dijkstra visitou " + dijkstra.visitados + " nos.");
        System.out.println("A* visitou " + aEstrela.visitados + " nos.");
    }

}
