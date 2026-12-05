package binarysearch;

import java.util.*;

class VerdictStore {
    private class Verdict {
        private String verdict;
        private int timestamp;
        public Verdict(String v, int t) {
            this.verdict = v;
            this.timestamp = t;
        }
    }
    private HashMap<String, List<Verdict>> verdictMap = null;
    public VerdictStore() {
        verdictMap = new HashMap<String, List<Verdict>>();
    }

    // Record that `indicator` had `verdict` starting at `timestamp`.
    public void set(String indicator, String verdict, int timestamp) {
        verdictMap.computeIfAbsent(indicator, k -> new ArrayList<Verdict>())
                .add(new Verdict(verdict, timestamp));
    }

    // Verdict from the latest set() with ts <= timestamp, or "" if none.
    public String get(String indicator, int timestamp) {
        List<Verdict> verdicts = verdictMap.get(indicator);
        String result = "";
        if (verdicts != null) {
            int l=0, r=verdicts.size()-1;
            while (l<=r) {
                int mid = l + (r-l)/2;
                Verdict verdict = verdicts.get(mid);
                if (verdict.timestamp <= timestamp) {
                    result = verdict.verdict;
                    l = mid +1;
                } else {
                    r = mid - 1;
                }
            }
        }
        return result;
    }

    public static void main(String[] args) {
        VerdictStore s = new VerdictStore();
        s.set("1.2.3.4", "benign", 1);
        System.out.println(s.get("1.2.3.4", 1) + "  (want benign)");
        System.out.println(s.get("1.2.3.4", 3) + "  (want benign)");
        s.set("1.2.3.4", "malicious", 4);
        System.out.println(s.get("1.2.3.4", 4) + "  (want malicious)");
        System.out.println(s.get("1.2.3.4", 5) + "  (want malicious)");
        System.out.println("[" + s.get("1.2.3.4", 0) + "]  (want [])");
        System.out.println("[" + s.get("evil.com", 5) + "]  (want [])");
    }
}

