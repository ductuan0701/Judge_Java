#include <iostream>
#include <vector>
#include <queue>
#include <limits> // Required for std::numeric_limits

// Define a large value to represent infinity for distances.
// Using long long for distances is necessary because edge weights can be up to 10^9
// and there can be up to N-1 edges in a path, leading to total distances up to 10^5 * 10^9 = 10^14.
// std::numeric_limits<long long>::max() provides the maximum possible value for a long long.
const long long INF = std::numeric_limits<long long>::max();

int main() {
    // Optimize C++ standard streams for faster input/output operations.
    std::ios_base::sync_with_stdio(false);
    std::cin.tie(NULL);

    int N, M, S;
    // Read the number of vertices (N), number of edges (M), and the starting vertex (S).
    std::cin >> N >> M >> S;

    // Adjacency list to represent the graph.
    // Each element adj[u] is a vector of pairs, where each pair {v, w}
    // indicates a directed edge from u to v with weight w.
    std::vector<std::vector<std::pair<int, int>>> adj(N + 1);
    for (int i = 0; i < M; ++i) {
        int u, v, w;
        std::cin >> u >> v >> w;
        adj[u].push_back({v, w});
    }

    // Distance array to store the shortest distance from S to each vertex.
    // Initialize all distances to INF.
    std::vector<long long> dist(N + 1, INF);

    // Priority queue for Dijkstra's algorithm.
    // It stores pairs {distance, vertex}.
    // std::priority_queue is a max-heap by default.
    // We use std::greater<std::pair<long long, int>> to make it a min-heap,
    // so it always extracts the pair with the smallest distance.
    std::priority_queue<std::pair<long long, int>,
                        std::vector<std::pair<long long, int>>,
                        std::greater<std::pair<long long, int>>> pq;

    // The distance from the source vertex S to itself is 0.
    dist[S] = 0;
    // Push the source vertex with its distance into the priority queue.
    pq.push({0, S});

    // Dijkstra's algorithm main loop.
    // Continues as long as there are vertices to process in the priority queue.
    while (!pq.empty()) {
        // Extract the vertex u with the smallest distance d from the priority queue.
        long long d = pq.top().first; // Current shortest distance found to u
        int u = pq.top().second;      // The vertex itself
        pq.pop();

        // If we have already found a shorter path to u than the one currently
        // extracted from the priority queue, this means this entry is stale.
        // We skip it because we've already processed u with a better distance.
        if (d > dist[u]) {
            continue;
        }

        // Iterate over all neighbors v of the current vertex u.
        for (const auto& edge : adj[u]) {
            int v = edge.first;     // Neighbor vertex
            int weight = edge.second; // Weight of the edge u -> v

            // If a shorter path to v is found through u:
            // Check if the current path (S -> ... -> u -> v) is shorter than
            // the previously recorded shortest path to v (dist[v]).
            // Note: dist[u] + weight will not overflow if dist[u] is not INF,
            // as max dist is ~10^14, which fits in long long.
            if (dist[u] != INF && dist[u] + weight < dist[v]) {
                // Update the shortest distance to v.
                dist[v] = dist[u] + weight;
                // Push the updated distance and vertex v into the priority queue.
                pq.push({dist[v], v});
            }
        }
    }

    // Print the shortest distances from S to all vertices.
    for (int i = 1; i <= N; ++i) {
        if (dist[i] == INF) {
            // If dist[i] is still INF, it means vertex i is unreachable from S.
            std::cout << -1;
        } else {
            // Otherwise, print the shortest distance.
            std::cout << dist[i];
        }
        // Print a space after each number, except for the last one.
        if (i < N) {
            std::cout << " ";
        }
    }
    std::cout << std::endl; // Newline at the end.

    return 0;
}