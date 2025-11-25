import java.io.*;
import java.util.*;

public class Main {

    public static void main(String[] args) {

        String inputPath = "res/candidatos-vagas.txt";
        String outputPath = "saida.txt";

        try (BufferedReader br = new BufferedReader(new FileReader(inputPath))) {

            // Le Primeira Linha: C V
            String first = br.readLine();
            if (first == null) {
                System.err.println("Arquivo de entrada vazio.");
                return;
            }
            first = first.trim();
            if (first.isEmpty()) {
                System.err.println("Primeira linha vazia.");
                return;
            }

            String[] parts = first.split("\\s+");
            if (parts.length < 2) {
                System.err.println("Formato inválido na primeira linha. Esperado: C V");
                return;
            }

            int C = Integer.parseInt(parts[0]); // candidatos
            int V = Integer.parseInt(parts[1]); // vagas

            // Nós do Grafo:
            // source (0), candidatos (1..C), vagas (C+1..C+V), sink (C+V+1)
            int source = 0;
            int firstCandidate = 1;
            int firstVacancy = C + 1;
            int sink = C + V + 1;
            int nNodes = sink + 1;

            MaxFlowGraph g = new MaxFlowGraph(nNodes);

            // source -> candidatos
            for (int i = 0; i < C; i++) {
                g.addEdge(source, firstCandidate + i, 1);
            }

            // vagas -> sink
            for (int j = 0; j < V; j++) {
                g.addEdge(firstVacancy + j, sink, 1);
            }

            // Ler as Linhas com Pares Candidato Vaga
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] toks = line.split("\\s+");
                if (toks.length < 2) continue;
                int cand = Integer.parseInt(toks[0]); // Assume 1-based
                int vaga = Integer.parseInt(toks[1]); // Assume 1-based

                // Converte Para Índices Usados no Grafo
                int u = firstCandidate + (cand - 1);
                int v = firstVacancy + (vaga - 1);

                // candidato -> vaga (capacidade 1)
                g.addEdge(u, v, 1);
            }

            // Calcula Fluxo máximo
            int maxMatching = g.maxFlow(source, sink);
            System.out.println("Número máximo de candidatos alocados: " + maxMatching);

            // Extrai Emparelhamento: Lista de Pares (candidato, vaga)
            List<int[]> matching = g.extractMatching(firstCandidate, C, firstVacancy, V);

            // Grava saida.txt
            try (PrintWriter pw = new PrintWriter(new FileWriter(outputPath))) {
                pw.println(maxMatching);
                for (int[] pair : matching) {
                    pw.println(pair[0] + " " + pair[1]);
                }
            }

            System.out.println("Arquivo de saída gerado em: " + outputPath);

        } catch (FileNotFoundException fnf) {
            System.err.println("Arquivo de entrada não encontrado: " + inputPath);
            fnf.printStackTrace();
        } catch (IOException ioe) {
            System.err.println("Erro ao ler o arquivo de entrada.");
            ioe.printStackTrace();
        } catch (NumberFormatException nfe) {
            System.err.println("Formato numérico inválido no arquivo de entrada.");
            nfe.printStackTrace();
        }
    }
}