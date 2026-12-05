package merge;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

class Solution {
    public int[][] mergeWindows(int[][] windows) {
        List<int[]> result = new ArrayList<>();
        Arrays.sort(windows, Comparator.comparingInt(a -> a[0]));
        for (int i=0; i<windows.length; i++) {
            if (i+1 < windows.length) {
                int[] curr = windows[i];
                int[] next = windows[i+1];
                if (next[0] <= curr[1]) {
                    result.add(new int[]{curr[0], Math.max(curr[1], next[1])});
                    i++;
                } else {
                    result.add(curr);
                }
            } else {
                result.add(windows[i]);
            }
        }
        return result.toArray(new int[0][]);
    }

    public static void main(String[] args) {
        int[][] windows = new int[][]{{1,3},{8,10},{2,6},{15,18}};
        Solution sol = new Solution();
        System.out.println(Arrays.deepToString(sol.mergeWindows(windows)));
    }
}
