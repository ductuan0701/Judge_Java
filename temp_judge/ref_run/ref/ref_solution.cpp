#include <iostream>
#include <vector>
#include <queue>
#include <limits> // Required for std::numeric_limits

int main() {
    // Optimize C++ standard streams for faster input/output operations.
    std::ios_base::sync_with_stdio(false);
    std::cin.tie(NULL);

    int N, M, S;
    // Read the number of vertices, number of edges, and the starting vertex.
    std::cin >> N >> M >> S;

    // Adjacency list to represent the graph.
    // Each element adj[u] is a vector of pairs (v, w), indicating an edge from u to v with weight w.
    // Using N+1 size for 1-based indexing of vertices.
    std::vector<std::vector<std::pair<int, int>>> adj(N + 1);

    // Read M edges and populate the adjacency list.
    for (int i = 0; i < M; ++i) {
        int u, v, w;
        std::cin >> u >> v >> w;
        adj[u].push_back({v, w});
    }

    // Distance array to store the shortest distance from the source S to each vertex.
    // Initialize all distances to a very large value (effectively infinity) using long long max.
    // This is crucial because edge weights can be up to 10^9 and paths can have N-1 edges,
    // leading to total distances exceeding int's capacity.
    std::vector<long long> dist(N + 1, std::numeric_limits<long long>::max());
    // The distance from the source S to itself is 0.
    dist[S] = 0;

    // Priority queue for Dijkstra's algorithm.
    // It stores pairs of (distance, vertex). The 'greater' comparator makes it a min-priority queue,
    // meaning the element with the smallest distance (first element of the pair) will be at the top.
    std::priority_queue<std::pair<long long, int>,
                        std::vector<std::pair<long long, int>>,
                        std::greater<std::pair<long long, int>>> pq;

    // Push the starting vertex S with its initial distance (0) into the priority queue.
    pq.push({0, S});

    // Dijkstra's algorithm main loop.
    while (!pq.empty()) {
        // Extract the vertex 'u' with the smallest current shortest distance 'd' from the priority queue.
        long long d = pq.top().first;
        int u = pq.top().second;
        pq.pop();

        // If we have already found a shorter path to 'u' than the one extracted from the PQ,
        // then this entry is stale and should be skipped. This is important for efficiency.
        if (d > dist[u]) {
            continue;
        }

        // Iterate over all neighbors 'v' of the current vertex 'u'.
        for (const auto& edge : adj[u]) {
            int v = edge.first;     // Neighbor vertex
            int weight = edge.second; // Weight of the edge u -> v

            // Check if a shorter path to 'v' can be found through 'u'.
            // dist[u] != std::numeric_limits<long long>::max() ensures that 'u' is reachable.
            if (dist[u] != std::numeric_limits<long long>::max() && dist[u] + weight < dist[v]) {
                // Update the shortest distance to 'v'.
                dist[v] = dist[u] + weight;
                // Push the updated distance and vertex 'v' into the priority queue.
                pq.push({dist[v], v});
            }
        }
    }

    // Print the shortest distances for all vertices from 1 to N.
    for (int i = 1; i <= N; ++i) {
        // If dist[i] is still its initial max value, it means vertex 'i' is unreachable from 'S'.
        if (dist[i] == std::numeric_limits<long long>::max()) {
            std::cout << -1;
        } else {
            std::cout << dist[i];
        }
        // Print a space after each number, except for the last one.
        if (i < N) {
            std::cout << " ";
        }
    }
    std::cout << std::endl; // Newline at the end of the output.

    return 0; // Indicate successful execution.
}
