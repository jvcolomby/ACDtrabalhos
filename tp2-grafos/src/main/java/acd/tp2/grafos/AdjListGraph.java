package acd.tp2.grafos;

import java.util.ArrayList;
import java.util.List;

public class AdjListGraph implements IGraph {
    private final List<Vertex> vertices = new ArrayList<>();
    private final List<Edge> edges = new ArrayList<>();
    private final List<List<Edge>> adj = new ArrayList<>();
    private final GraphType type;

    public AdjListGraph(int numVertices, GraphType type) {
        if (numVertices < 0 || type == null) throw new IllegalArgumentException("Grafo inválido");
        this.type = type;
        for (int i = 0; i < numVertices; i++) {
            vertices.add(new Vertex(i));
            adj.add(new ArrayList<>());
        }
    }
    public GraphType type() { return type; }
    public List<Vertex> vertices() { return List.copyOf(vertices); }
    public List<Edge> edges() { return List.copyOf(edges); }
    public void addEdge(int u, int v) { addEdge(u, v, 1.0); }
    public void addEdge(int u, int v, double weight) {
        validateVertex(u);
        validateVertex(v);
        if (getEdge(u, v) != null) throw new IllegalArgumentException("Aresta duplicada");
        Edge edge = new Edge(vertices.get(u), vertices.get(v), weight);
        edges.add(edge);
        adj.get(u).add(edge);
        if (type == GraphType.UNDIRECTED && u != v) adj.get(v).add(edge);
    }
    public Edge getEdge(int u, int v) {
        validateVertex(u);
        validateVertex(v);
        for (Edge edge : adj.get(u)) {
            int a = edge.getU().getId(), b = edge.getV().getId();
            if (a == u && b == v || type == GraphType.UNDIRECTED && a == v && b == u) return edge;
        }
        return null;
    }
    public List<Edge> adj(int u) {
        validateVertex(u);
        return List.copyOf(adj.get(u));
    }
    public int numVertices() { return vertices.size(); }
    public int numEdges() { return edges.size(); }
    private void validateVertex(int u) {
        if (u < 0 || u >= numVertices()) throw new IndexOutOfBoundsException("Vértice inválido: " + u);
    }
}
