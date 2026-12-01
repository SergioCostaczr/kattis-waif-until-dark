import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.StringTokenizer;

/**
 * Submissão única para o Kattis "Waif Until Dark" (open.kattis.com/problems/waif).
 * Baseada nas classes de referência algs4-java (Bag, Queue, FlowEdge, FlowNetwork, FordFulkerson),
 * reunidas em um único arquivo sem declaração de package (requisito do juiz Kattis).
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

        int n = Integer.parseInt(firstToken);
        int m = sc.nextInt();
        int p = sc.nextInt();

        int source = 0;
        int sink = n + m + p + 1;
        int totalVertices = n + m + p + 2;

        FlowNetwork network = new FlowNetwork(totalVertices);

        for (int child = 1; child <= n; child++) {
            network.addEdge(new FlowEdge(source, child, 1.0));
            int k = sc.nextInt();
            for (int i = 0; i < k; i++) {
                int toy = sc.nextInt();
                int toyNode = n + toy;
                network.addEdge(new FlowEdge(child, toyNode, 1.0));
            }
        }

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

        for (int toy = 1; toy <= m; toy++) {
            if (!hasCategory[toy]) {
                int toyNode = n + toy;
                network.addEdge(new FlowEdge(toyNode, sink, 1.0));
            }
        }

        FordFulkerson maxFlow = new FordFulkerson(network, source, sink);
        System.out.println(Math.round(maxFlow.value()));
    }

    // --- Classes de referência algs4-java ---

    static class Bag<Item> implements Iterable<Item> {
        private Node<Item> first;
        private int n;

        private static class Node<Item> {
            private Item item;
            private Node<Item> next;
        }

        public Bag() {
            first = null;
            n = 0;
        }

        public void add(Item item) {
            Node<Item> oldfirst = first;
            first = new Node<>();
            first.item = item;
            first.next = oldfirst;
            n++;
        }

        public Iterator<Item> iterator() {
            return new LinkedIterator(first);
        }

        private class LinkedIterator implements Iterator<Item> {
            private Node<Item> current;

            public LinkedIterator(Node<Item> first) {
                current = first;
            }

            public boolean hasNext() {
                return current != null;
            }

            public Item next() {
                if (!hasNext()) throw new NoSuchElementException();
                Item item = current.item;
                current = current.next;
                return item;
            }
        }
    }

    static class Queue<Item> implements Iterable<Item> {
        private Node<Item> first;
        private Node<Item> last;
        private int n;

        private static class Node<Item> {
            private Item item;
            private Node<Item> next;
        }

        public Queue() {
            first = null;
            last = null;
            n = 0;
        }

        public boolean isEmpty() {
            return first == null;
        }

        public void enqueue(Item item) {
            Node<Item> oldlast = last;
            last = new Node<>();
            last.item = item;
            last.next = null;
            if (isEmpty()) first = last;
            else oldlast.next = last;
            n++;
        }

        public Item dequeue() {
            if (isEmpty()) throw new NoSuchElementException("Queue underflow");
            Item item = first.item;
            first = first.next;
            n--;
            if (isEmpty()) last = null;
            return item;
        }

        public Iterator<Item> iterator() {
            return new LinkedIterator(first);
        }

        private class LinkedIterator implements Iterator<Item> {
            private Node<Item> current;

            public LinkedIterator(Node<Item> first) {
                current = first;
            }

            public boolean hasNext() {
                return current != null;
            }

            public Item next() {
                if (!hasNext()) throw new NoSuchElementException();
                Item item = current.item;
                current = current.next;
                return item;
            }
        }
    }

    static class FlowEdge {
        private static final double FLOATING_POINT_EPSILON = 1.0E-10;
        private final int v;
        private final int w;
        private final double capacity;
        private double flow;

        public FlowEdge(int v, int w, double capacity) {
            this.v = v;
            this.w = w;
            this.capacity = capacity;
            this.flow = 0.0;
        }

        public int from() { return v; }
        public int to() { return w; }
        public double capacity() { return capacity; }
        public double flow() { return flow; }

        public int other(int vertex) {
            if (vertex == v) return w;
            else if (vertex == w) return v;
            else throw new IllegalArgumentException("invalid endpoint");
        }

        public double residualCapacityTo(int vertex) {
            if (vertex == v) return flow;
            else if (vertex == w) return capacity - flow;
            else throw new IllegalArgumentException("invalid endpoint");
        }

        public void addResidualFlowTo(int vertex, double delta) {
            if (vertex == v) flow -= delta;
            else if (vertex == w) flow += delta;
            else throw new IllegalArgumentException("invalid endpoint");

            if (Math.abs(flow) <= FLOATING_POINT_EPSILON) flow = 0;
            if (Math.abs(flow - capacity) <= FLOATING_POINT_EPSILON) flow = capacity;
        }
    }

    static class FlowNetwork {
        private final int V;
        private int E;
        private final Bag<FlowEdge>[] adj;

        @SuppressWarnings("unchecked")
        public FlowNetwork(int V) {
            this.V = V;
            this.E = 0;
            adj = (Bag<FlowEdge>[]) new Bag[V];
            for (int v = 0; v < V; v++) {
                adj[v] = new Bag<>();
            }
        }

        public int V() { return V; }
        public int E() { return E; }

        public void addEdge(FlowEdge e) {
            int v = e.from();
            int w = e.to();
            adj[v].add(e);
            adj[w].add(e);
            E++;
        }

        public Iterable<FlowEdge> adj(int v) {
            return adj[v];
        }
    }

    static class FordFulkerson {
        private final int V;
        private boolean[] marked;
        private FlowEdge[] edgeTo;
        private double value;

        public FordFulkerson(FlowNetwork G, int s, int t) {
            V = G.V();
            value = excess(G, t);
            while (hasAugmentingPath(G, s, t)) {
                double bottle = Double.POSITIVE_INFINITY;
                for (int v = t; v != s; v = edgeTo[v].other(v)) {
                    bottle = Math.min(bottle, edgeTo[v].residualCapacityTo(v));
                }
                for (int v = t; v != s; v = edgeTo[v].other(v)) {
                    edgeTo[v].addResidualFlowTo(v, bottle);
                }
                value += bottle;
            }
        }

        public double value() {
            return value;
        }

        private boolean hasAugmentingPath(FlowNetwork G, int s, int t) {
            edgeTo = new FlowEdge[G.V()];
            marked = new boolean[G.V()];
            Queue<Integer> queue = new Queue<>();
            queue.enqueue(s);
            marked[s] = true;
            while (!queue.isEmpty() && !marked[t]) {
                int v = queue.dequeue();
                for (FlowEdge e : G.adj(v)) {
                    int w = e.other(v);
                    if (e.residualCapacityTo(w) > 0 && !marked[w]) {
                        edgeTo[w] = e;
                        marked[w] = true;
                        queue.enqueue(w);
                    }
                }
            }
            return marked[t];
        }

        private double excess(FlowNetwork G, int v) {
            double excess = 0.0;
            for (FlowEdge e : G.adj(v)) {
                if (v == e.from()) excess -= e.flow();
                else excess += e.flow();
            }
            return excess;
        }
    }
}
