package topKElements;

import java.util.*;

class Solution {
    private static class Alert implements Comparable<Alert> {
        String name;
        int freq;

        public Alert(String name, int freq) {
            this.name = name;
            this.freq = freq;
        }

        @Override
        public int compareTo(Alert that) {
            if (this.freq != that.freq) {
                // Min-heap: lowest frequency sits at the top to be evicted first
                return Integer.compare(this.freq, that.freq);
            }
            // Reverse alphabetical so the "worse" tie (e.g., "Z" over "A") gets evicted first
            return that.name.compareTo(this.name);
        }
    }

    public List<String> topKRules(String[] alerts, int k) {
        // 1. Count frequencies
        Map<String, Integer> counts = new HashMap<>();
        for (String alert : alerts) {
            counts.put(alert, counts.getOrDefault(alert, 0) + 1);
        }

        // 2. Keep only the top K elements in a min-heap
        PriorityQueue<Alert> minHeap = new PriorityQueue<>();
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            minHeap.offer(new Alert(entry.getKey(), entry.getValue()));
            if (minHeap.size() > k) {
                minHeap.poll();
            }
        }

        // 3. Extract from heap and reverse so highest frequency comes first
        List<String> result = new ArrayList<>();
        while (!minHeap.isEmpty()) {
            result.add(minHeap.poll().name);
        }
        Collections.reverse(result);

        return result;
    }
}


