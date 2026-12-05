package graphs;

import java.util.*;

class Solution {
    // n hosts numbered 0..n-1; edges[i] = {a, b} is an undirected connection.
    // compromised[i] == true if host i is compromised.
    // Return {numberOfClusters, largestClusterSize}.
    public int[] clusters(int n, int[][] edges, boolean[] compromised) {
        boolean[] visited = new boolean[n];
        HashMap<Integer, List<Integer>> adjacency = new HashMap<Integer, List<Integer>>();
        // Build adjacency list
        for (int[] edge : edges) {
            // if both the hosts are compromised
            if (compromised[edge[0]] && compromised[edge[1]]) {
                adjacency.computeIfAbsent(edge[0], k -> new ArrayList<Integer>())
                        .add(edge[1]);
                adjacency.computeIfAbsent(edge[1], k -> new ArrayList<Integer>())
                        .add(edge[0]);
            }
        }
        int maxSize = 0;
        int count = 0;
        for (int i=0; i<n; i++) {
            int size = 0;
            if (visited[i] || !compromised[i]) continue;
            {
                Queue<Integer> queue = new LinkedList<>();
                queue.offer(i);
                size++;
                count++;
                while (!queue.isEmpty()) {
                    int curr = queue.poll();
                    visited[curr] = true;
                    List<Integer> adjs = adjacency.get(curr);
                    if (adjs != null &&! adjs.isEmpty()) {
                        size++;
                        for (int adj : adjs) {
                            queue.offer(adj);
                        }
                    }
                }
                maxSize = Math.max(maxSize, size);
            }
        }

        // ...
        return new int[]{count, maxSize};
    }
}
