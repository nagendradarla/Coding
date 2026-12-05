package tasksOrder;

import java.util.*;

class Solution {
    public int[] taskOrder(int n, int[][] deps) {
        int[] inDegree = new int[n];
        HashMap<Integer, List<Integer>> depMap = new HashMap<>();
        for (int[] dep : deps) {
            int task = dep[0];
            int isDepOn = dep[1];
            List<Integer> list = depMap.getOrDefault(dep[1], new ArrayList<Integer>());
            list.add(task);
            depMap.put(dep[1],list);
            inDegree[task]++;
        }

        Queue<Integer> queue = new LinkedList<>();
        for (int i=0; i<n; i++) {
            if (inDegree[i] == 0) queue.offer(i);
        }
        int tasksCompleted = 0;
        int[] order = new int[n];
        while (!queue.isEmpty()) {
            int current = queue.poll();
            order[tasksCompleted++] = current;
            List<Integer> depTasks = depMap.getOrDefault(current, Collections.emptyList());
            for (int task : depTasks) {
                inDegree[task]--;
                if (inDegree[task] == 0) {
                    queue.offer(task);
                }
            }
        }

        return tasksCompleted == n ? order : new int[0];
    }

    public static void main(String[] args) {
        Solution sol = new Solution();
        int[][] deps = new int[][]{{0,1}, {1,2}, {2,3}, {3,4}};
        System.out.println(Arrays.toString(sol.taskOrder(5, deps)));
    }
}
