package smartairport;

/**
 * Undirected weighted terminal map using arrays and Dijkstra's algorithm.
 */
public class TerminalGraph {

    private String[] names = new String[0];
    private int[][] edges = new int[0][0];

    private int indexOf(String name) {
        for (int i = 0; i < names.length; i++) {
            if (names[i].equals(name)) {
                return i;
            }
        }
        return -1;
    }

    public boolean contains(String name) {
        return indexOf(name) >= 0;
    }

    public void addLocation(String name) {
        new TerminalLocation(name);
        if (contains(name)) {
            throw new IllegalArgumentException("Location already exists");
        }
        int n = names.length;
        String[] nextNames = new String[n + 1];
        int[][] nextEdges = new int[n + 1][n + 1];
        for (int i = 0; i < n; i++) {
            nextNames[i] = names[i];
            for (int j = 0; j < n; j++) {
                nextEdges[i][j] = edges[i][j];
            }
        }
        nextNames[n] = name;
        names = nextNames;
        edges = nextEdges;
    }

    public void addRoute(String a, String b, int minutes) {
        int from = indexOf(a), to = indexOf(b);
        if (from < 0 || to < 0 || from == to || minutes <= 0) {
            throw new IllegalArgumentException("Use two existing locations and a positive time");
        }
        edges[from][to] = minutes;
        edges[to][from] = minutes;
    }

    public String describe() {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < names.length; i++) {
            out.append(names[i]).append(" -> {");
            boolean first = true;
            for (int j = 0; j < names.length; j++) {
                if (edges[i][j] > 0) {
                    if (!first) {
                        out.append(", ");
                    }
                    out.append(names[j]).append("=").append(edges[i][j]);
                    first = false;
                }
            }
            out.append("}").append(System.lineSeparator());
        }
        return out.toString();
    }

    public String shortestPath(String start, String end) {
        int source = indexOf(start), target = indexOf(end), n = names.length;
        if (source < 0 || target < 0) {
            throw new IllegalArgumentException("Unknown location");
        }
        long[] distance = new long[n];
        int[] previous = new int[n];
        boolean[] visited = new boolean[n];
        for (int i = 0; i < n; i++) {
            distance[i] = Long.MAX_VALUE;
            previous[i] = -1;
        }
        distance[source] = 0;
        for (int step = 0; step < n; step++) {
            int best = -1;
            for (int i = 0; i < n; i++) {
                if (!visited[i] && (best < 0 || distance[i] < distance[best])) {
                    best = i;
                }
            }
            if (best < 0 || distance[best] == Long.MAX_VALUE || best == target) {
                break;
            }
            visited[best] = true;
            for (int j = 0; j < n; j++) {
                if (edges[best][j] > 0 && distance[best] + edges[best][j] < distance[j]) {
                    distance[j] = distance[best] + edges[best][j];
                    previous[j] = best;
                }
            }
        }
        if (distance[target] == Long.MAX_VALUE) {
            return "No route from " + start + " to " + end;
        }
        String path = names[target];
        for (int at = previous[target]; at >= 0; at = previous[at]) {
            path = names[at] + " -> " + path;
        }
        return path + " (" + distance[target] + " minutes)";
    }

}
