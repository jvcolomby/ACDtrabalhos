package acd.tp2.grafos;

import java.util.ArrayList;
import java.util.List;

public class AdjMatrixGraph implements IGraph {
    private final List<Vertex> vertices = new ArrayList<>();
    private final List<Edge> edges = new ArrayList<>();
    private final Edge[][] matrix;
    private final GraphType type;

    public AdjMatrixGraph(int numVertices, GraphType type) {
        if (numVertices < 0 || type == null) throw new IllegalArgumentException("Grafo inválido");
        this.type = type;
        matrix = new Edge[numVertices][numVertices];
        for (int i = 0; i < numVertices; i++) vertices.add(new Vertex(i));
    }
    public GraphType type() { return type; }
    public List<Vertex> vertices() { return List.copyOf(vertices); }
    public List<Edge> edges() { return List.copyOf(edges); }
    public void addEdge(int u, int v) { addEdge(u, v, 1.0); }
    public void addEdge(int u, int v, double weight) {
        validateVertex(u);
        validateVertex(v);
        if (matrix[u][v] != null) throw new IllegalArgumentException("Aresta duplicada");
        Edge edge = new Edge(vertices.get(u), vertices.get(v), weight);
        edges.add(edge);
        matrix[u][v] = edge;
        if (type == GraphType.UNDIRECTED) matrix[v][u] = edge;
    }
    public Edge getEdge(int u, int v) {
        validateVertex(u);
        validateVertex(v);
        return matrix[u][v];
    }
    public List<Edge> adj(int u) {
        validateVertex(u);
        List<Edge> result = new ArrayList<>();
        for (Edge edge : matrix[u]) if (edge != null) result.add(edge);
        return result;
    }
    public int numVertices() { return vertices.size(); }
    public int numEdges() { return edges.size(); }
    private void validateVertex(int u) {
        if (u < 0 || u >= numVertices()) throw new IndexOutOfBoundsException("Vértice inválido: " + u);
    }
}
