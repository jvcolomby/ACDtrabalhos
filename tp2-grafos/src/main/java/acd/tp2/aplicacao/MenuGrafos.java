package acd.tp2.aplicacao;

import acd.tp2.algoritmos.BellmanFord;
import acd.tp2.algoritmos.BuscaEmLargura;
import acd.tp2.algoritmos.BuscaEmProfundidade;
import acd.tp2.algoritmos.Dijkstra;
import acd.tp2.algoritmos.FloydWarshall;
import acd.tp2.algoritmos.FordFulkerson;
import acd.tp2.algoritmos.Kruskal;
import acd.tp2.algoritmos.OrdenacaoTopologica;
import acd.tp2.algoritmos.Prim;
import acd.tp2.algoritmos.ResultadoArvoreGeradora;
import acd.tp2.algoritmos.ResultadoCaminhos;
import acd.tp2.algoritmos.ResultadoTodosCaminhos;
import acd.tp2.grafos.AdjListGraph;
import acd.tp2.grafos.AdjMatrixGraph;
import acd.tp2.grafos.Edge;
import acd.tp2.grafos.GraphType;
import acd.tp2.grafos.IGraph;
import acd.tp2.grafos.Representacao;
import java.io.PrintStream;
import java.util.Scanner;

public class MenuGrafos {
    private static final String[] NOMES = {
        "", "Busca em largura", "Busca em profundidade", "Ordenação topológica",
        "Kruskal", "Prim", "Bellman-Ford", "Dijkstra", "Floyd-Warshall", "Ford-Fulkerson"
    };

    public static void main(String[] args) {
        executar(new Scanner(System.in), System.out);
    }

    public static void executar(Scanner entrada, PrintStream saida) {
        while (true) {
            saida.println("\nTP2 - Algoritmos de grafos");
            for (int i = 1; i < NOMES.length; i++) saida.println(i + " - " + NOMES[i]);
            saida.println("0 - Sair");
            saida.print("Escolha: ");
            if (!entrada.hasNextLine()) return;
            String escolha = entrada.nextLine().trim();
            if (escolha.equals("0")) return;
            int opcao;
            try {
                opcao = Integer.parseInt(escolha);
            } catch (NumberFormatException erro) {
                saida.println("Opção inválida.");
                continue;
            }
            if (opcao < 1 || opcao >= NOMES.length) {
                saida.println("Opção inválida.");
                continue;
            }
            saida.print("Representação (L = lista, M = matriz): ");
            if (!entrada.hasNextLine()) return;
            String escolhaRepresentacao = entrada.nextLine().trim().toUpperCase();
            Representacao representacao;
            if (escolhaRepresentacao.equals("L")) representacao = Representacao.LISTA;
            else if (escolhaRepresentacao.equals("M")) representacao = Representacao.MATRIZ;
            else {
                saida.println("Representação inválida.");
                continue;
            }
            IGraph grafo = exemplo(opcao, representacao);
            mostrarGrafo(grafo, representacao, saida);
            saida.println("Algoritmo: " + NOMES[opcao]);
            long inicio = System.nanoTime();
            Object resultado = calcular(opcao, grafo);
            long tempoNs = System.nanoTime() - inicio;
            mostrarResultado(opcao, resultado, grafo.numVertices(), saida);
            saida.printf("Tempo: %d ns (%.3f ms)%n", tempoNs, tempoNs / 1_000_000.0);
        }
    }

    private static IGraph exemplo(int opcao, Representacao representacao) {
        if (opcao == 4 || opcao == 5) {
            IGraph grafo = novoGrafo(4, GraphType.UNDIRECTED, representacao);
            grafo.addEdge(0, 1, 1);
            grafo.addEdge(0, 2, 4);
            grafo.addEdge(1, 2, 2);
            grafo.addEdge(1, 3, 5);
            grafo.addEdge(2, 3, 3);
            return grafo;
        }
        if (opcao == 9) {
            IGraph grafo = novoGrafo(4, GraphType.DIRECTED, representacao);
            grafo.addEdge(0, 1, 3);
            grafo.addEdge(0, 2, 2);
            grafo.addEdge(1, 2, 1);
            grafo.addEdge(1, 3, 2);
            grafo.addEdge(2, 3, 3);
            return grafo;
        }
        if (opcao >= 6) {
            IGraph grafo = novoGrafo(4, GraphType.DIRECTED, representacao);
            grafo.addEdge(0, 1, 10);
            grafo.addEdge(0, 2, 3);
            grafo.addEdge(2, 1, 1);
            grafo.addEdge(1, 3, 2);
            grafo.addEdge(2, 3, 8);
            return grafo;
        }
        IGraph grafo = novoGrafo(5, GraphType.DIRECTED, representacao);
        grafo.addEdge(0, 1);
        grafo.addEdge(0, 2);
        grafo.addEdge(1, 3);
        grafo.addEdge(2, 3);
        grafo.addEdge(3, 4);
        return grafo;
    }

    private static IGraph novoGrafo(int vertices, GraphType tipo, Representacao representacao) {
        return representacao == Representacao.LISTA
                ? new AdjListGraph(vertices, tipo) : new AdjMatrixGraph(vertices, tipo);
    }

    private static Object calcular(int opcao, IGraph grafo) {
        return switch (opcao) {
            case 1 -> BuscaEmLargura.executar(grafo, 0);
            case 2 -> BuscaEmProfundidade.executar(grafo, 0);
            case 3 -> OrdenacaoTopologica.executar(grafo);
            case 4 -> Kruskal.calcular(grafo);
            case 5 -> Prim.calcular(grafo, 0);
            case 6 -> BellmanFord.calcular(grafo, 0);
            case 7 -> Dijkstra.calcular(grafo, 0);
            case 8 -> FloydWarshall.calcular(grafo);
            case 9 -> FordFulkerson.calcular(grafo, 0, 3);
            default -> throw new IllegalArgumentException("Opção inválida");
        };
    }

    private static void mostrarGrafo(IGraph grafo, Representacao representacao, PrintStream saida) {
        saida.printf("Grafo de entrada: %s, %s, %d vértices, %d arestas%n",
                representacao, grafo.type(), grafo.numVertices(), grafo.numEdges());
        for (Edge aresta : grafo.edges()) saida.println("  " + aresta);
    }

    private static void mostrarResultado(int opcao, Object resultado, int vertices, PrintStream saida) {
        if (opcao <= 3) {
            saida.println("Resultado: " + resultado);
        } else if (opcao == 4 || opcao == 5) {
            ResultadoArvoreGeradora arvore = (ResultadoArvoreGeradora) resultado;
            saida.println("Arestas escolhidas: " + arvore.arestas());
            saida.println("Peso total: " + arvore.pesoTotal());
        } else if (opcao == 6 || opcao == 7) {
            ResultadoCaminhos caminhos = (ResultadoCaminhos) resultado;
            for (int v = 0; v < vertices; v++) {
                saida.printf("0 -> %d: distância %s, caminho %s%n", v,
                        formatar(caminhos.distanciaAte(v)), caminhos.caminhoAte(v));
            }
        } else if (opcao == 8) {
            ResultadoTodosCaminhos caminhos = (ResultadoTodosCaminhos) resultado;
            saida.println("Distâncias entre todos os pares:");
            for (int u = 0; u < vertices; u++) {
                for (int v = 0; v < vertices; v++) {
                    saida.print(formatar(caminhos.distancia(u, v)) + (v == vertices - 1 ? "" : "  "));
                }
                saida.println();
            }
        } else {
            saida.println("Fluxo máximo de 0 até 3: " + resultado);
        }
    }

    private static String formatar(double valor) {
        return Double.isInfinite(valor) ? "∞" : String.valueOf(valor);
    }
}
