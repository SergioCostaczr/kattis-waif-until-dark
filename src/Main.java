import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

import algs4.FlowEdge;
import algs4.FlowNetwork;
import algs4.FordFulkerson;

/**
 * Solução para o problema Kattis "Waif Until Dark" (open.kattis.com/problems/waif)
 * utilizando a implementação de referência algs4 (FlowNetwork, FlowEdge, FordFulkerson).
 */
public class Main {

    private static class FastScanner {
        private final BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        private StringTokenizer st;

        String next() throws IOException {
            while (st == null || !st.hasMoreTokens()) {
                String line = br.readLine();
                if (line == null) {
                    return null;
                }
                st = new StringTokenizer(line);
            }
            return st.nextToken();
        }

        int nextInt() throws IOException {
            return Integer.parseInt(next());
        }
    }

    public static void main(String[] args) throws IOException {
        FastScanner sc = new FastScanner();
        String firstToken = sc.next();
        if (firstToken == null) {
            return;
        }

        int n = Integer.parseInt(firstToken); // crianças
        int m = sc.nextInt();                 // brinquedos
        int p = sc.nextInt();                 // categorias

        int source = 0;
        int sink = n + m + p + 1;
        int totalVertices = n + m + p + 2;

        FlowNetwork network = new FlowNetwork(totalVertices);

        // 1. Fonte -> Crianças (capacidade 1) e Crianças -> Brinquedos desejados (capacidade 1)

        for (int child = 1; child <= n; child++) {
            network.addEdge(new FlowEdge(source, child, 1.0));
            int k = sc.nextInt();
            for (int i = 0; i < k; i++) {
                int toy = sc.nextInt();
                int toyNode = n + toy;
                network.addEdge(new FlowEdge(child, toyNode, 1.0));
            }
        }

        // 2. Categorias: Brinquedos -> Categoria (cap. 1) e Categoria -> Sorvedouro (cap. r)
        boolean[] hasCategory = new boolean[m + 1];
        for (int cat = 1; cat <= p; cat++) {
            int l = sc.nextInt();
            int catNode = n + m + cat;
            for (int i = 0; i < l; i++) {
                int toy = sc.nextInt();
                hasCategory[toy] = true;
                int toyNode = n + toy;
                network.addEdge(new FlowEdge(toyNode, catNode, 1.0));
            }
            int r = sc.nextInt();
            if (r > 0) {
                network.addEdge(new FlowEdge(catNode, sink, r));
            }
        }

        // 3. Brinquedos sem categoria -> Sorvedouro (capacidade 1)
        for (int toy = 1; toy <= m; toy++) {
            if (!hasCategory[toy]) {
                int toyNode = n + toy;
                network.addEdge(new FlowEdge(toyNode, sink, 1.0));
            }
        }

        FordFulkerson maxFlow = new FordFulkerson(network, source, sink);
        System.out.println(Math.round(maxFlow.value()));
    }
}
