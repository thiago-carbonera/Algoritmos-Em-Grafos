import java.util.*;

/**
 * Grafo para cálculo de fluxo máximo usando Edmonds-Karp.
 *
 * Uso:
 *   MaxFlowGraph g = new MaxFlowGraph(nNodes);
 *   g.addEdge(u, v, capacity);
 *   int flow = g.maxFlow(source, sink);
 *
 * Cada aresta criada tem também a aresta residual (reverse).
 */
public class MaxFlowGraph {

    private static class Edge {
        int to;
        int rev;       // índice da aresta reversa na lista de adjacência do 'to'
        int capacity;

        Edge(int to, int rev, int capacity) {
            this.to = to;
            this.rev = rev;
            this.capacity = capacity;
        }
    }

    private final List<List<Edge>> adj;
    private final int n; // número de vértices

    public MaxFlowGraph(int n) {
        this.n = n;
        this.adj = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            adj.add(new ArrayList<>());
        }
    }

    /**
     * Adiciona aresta direcionada u -> v com capacidade cap.
     * Também adiciona a aresta residual v -> u com capacidade 0.
     */
    public void addEdge(int u, int v, int cap) {
        Edge a = new Edge(v, adj.get(v).size(), cap);
        Edge b = new Edge(u, adj.get(u).size(), 0); // residual
        adj.get(u).add(a);
        adj.get(v).add(b);
    }

    /**
     * Implementação de Edmonds-Karp (BFS para encontrar caminho aumentante).
     * Retorna o fluxo máximo do source ao sink.
     */
    public int maxFlow(int s, int t) {
        int flow = 0;
        int[] parentNode = new int[n];
        int[] parentEdgeIdx = new int[n];

        while (true) {
            Arrays.fill(parentNode, -1);
            Queue<Integer> q = new ArrayDeque<>();
            q.add(s);
            parentNode[s] = s; // marca root

            while (!q.isEmpty() && parentNode[t] == -1) {
                int u = q.poll();
                List<Edge> edges = adj.get(u);
                for (int i = 0; i < edges.size(); i++) {
                    Edge e = edges.get(i);
                    if (e.capacity > 0 && parentNode[e.to] == -1) {
                        parentNode[e.to] = u;
                        parentEdgeIdx[e.to] = i;
                        q.add(e.to);
                    }
                }
            }

            // não existe caminho aumentante
            if (parentNode[t] == -1) break;

            // encontra fluxo residual mínimo ao longo do caminho encontrado
            int increment = Integer.MAX_VALUE;
            int v = t;
            while (v != s) {
                int u = parentNode[v];
                Edge e = adj.get(u).get(parentEdgeIdx[v]);
                increment = Math.min(increment, e.capacity);
                v = u;
            }

            // aplica o fluxo (reduz capacidade da aresta, aumenta da residual)
            v = t;
            while (v != s) {
                int u = parentNode[v];
                Edge e = adj.get(u).get(parentEdgeIdx[v]);
                Edge rev = adj.get(v).get(e.rev);

                // "usar" a aresta
                e.capacity -= increment;
                // aumentar capacidade da aresta residual (simula fluxo)
                rev.capacity += increment;

                v = u;
            }

            flow += increment;
        }

        return flow;
    }

    /**
     * Retorna a lista de arestas (u -> v) com fluxo utilizado = 1
     * Útil para extrair emparelhamento: percorre arestas a partir de um nó u (candidato)
     * e verifica arestas que originalmente tinham capacidade 1 e agora foram "usadas".
     *
     * Observação: aqui como alteramos capacities durante a execução, as arestas com
     * capacidade original 1 terão capacity 0 se o fluxo passou por elas e o correspondente
     * adj.get(v).get(rev).capacity será 1 (residual).
     *
     * Para extrair o emparelhamento, procure em cada candidato u as arestas para vagas v
     * onde a aresta residual (v -> u) tem capacidade > 0 (ou, equivalentemente, a aresta
     * u->v tem capacity == 0 se originalmente era 1).
     */
    public List<int[]> extractMatching(int firstCandidateIndex, int numCandidates, int firstVacancyIndex, int numVacancies) {
        List<int[]> matching = new ArrayList<>();

        // Para cada candidato (índice na faixa firstCandidateIndex .. firstCandidateIndex+numCandidates-1)
        for (int ci = 0; ci < numCandidates; ci++) {
            int u = firstCandidateIndex + ci;
            List<Edge> edges = adj.get(u);
            for (Edge e : edges) {
                int v = e.to;
                // consideramos apenas arestas que levam a uma vaga (faixa de vagas)
                if (v >= firstVacancyIndex && v < firstVacancyIndex + numVacancies) {
                    // Se a capacidade desta aresta foi reduzida (original 1 -> agora 0), fluxo = 1
                    // Uma forma simples: se e.capacity == 0 -> foi usado (pois adicionamos com cap 1)
                    // Note: depende do fato de que originalmente colocamos capacity 1 aqui.
                    if (e.capacity == 0) {
                        int candidateIdx = ci + 1; // assume entrada 1-based para candidatos
                        int vacancyIdx = (v - firstVacancyIndex) + 1; // 1-based
                        matching.add(new int[]{candidateIdx, vacancyIdx});
                        // uma vez que candidato tem capacidade 1, pode ter só uma aresta com fluxo
                        break;
                    }
                }
            }
        }

        return matching;
    }
}