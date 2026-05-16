#include <iostream>
#include <vector>
#include <queue>
#include <limits> // For std::numeric_limits<int>::max()

// Function to find shortest paths using a BFS-like approach (incorrect for weighted graphs)
void findShortestPaths(int N, int S, const std::vector<std::vector<std::pair<int, int>>>& adj, std::vector<int>& dist) {
    // Initialize distances to a very large value (effectively infinity).
    // Using 'int' for distances will lead to integer overflow for large path sums,
    // which is one of the intended flaws.
    const int INF = std::numeric_limits<int>::max();
    dist.assign(N + 1, INF);

    // Create a standard queue for traversal, similar to BFS.
    // For weighted graphs, a priority queue is required (Dijkstra's),
    // so using a standard queue is the main logical error leading to WA.
    std::queue<int> q;

    // Distance to the source node S is 0.
    dist[S] = 0;
    q.push(S);

    // Process nodes from the queue.
    while (!q.empty()) {
        int u = q.front();
        q.pop();

        // Iterate over all neighbors of the current node u.
        for (const auto& edge : adj[u]) {
            int v = edge.first;    // Neighbor node
            int weight = edge.second; // Edge weight

            // Check if a shorter path to v is found through u.
            // Even if the comparison logic is correct, the order of processing
            // nodes in a standard queue doesn't guarantee finding the shortest path
            // in a weighted graph, unlike a priority queue.
            // Also, 'dist[u] + weight' might overflow 'int' if 'dist[u]' is large
            // and 'weight' is large, leading to incorrect comparisons.
            if (dist[u] != INF && dist[u] + weight < dist[v]) {
                dist[v] = dist[u] + weight;
                q.push(v); // Add the neighbor to the queue to explore its paths.
            }
        }
    }
}

int main() {
    // Optimize C++ standard streams for faster input/output.
    std::ios_base::sync_with_stdio(false);
    std::cin.tie(NULL);

    int N, M, S;
    std::cin >> N >> M >> S;

    // Adjacency list to store the graph.
    // Each element adj[u] contains a vector of pairs {v, w},
    // representing directed edges from u to v with weight w.
    std::vector<std::vector<std::pair<int, int>>> adj(N + 1);

    for (int i = 0; i < M; ++i) {
        int u, v, w;
        std::cin >> u >> v >> w;
        adj[u].push_back({v, w});
    }

    // Vector to store shortest distances from S to all other nodes.
    // Declared as 'int' to intentionally allow integer overflow.
    std::vector<int> dist;

    // Call the function to find shortest paths.
    findShortestPaths(N, S, adj, dist);

    // Print the results.
    for (int i = 1; i <= N; ++i) {
        if (dist[i] == std::numeric_limits<int>::max()) {
            std::cout << -1; // Node is unreachable from S.
        } else {
            std::cout << dist[i];
        }
        if (i < N) {
            std::cout << " ";
        }
    }
    std::cout << std::endl;

    return 0;
}
