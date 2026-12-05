package connection;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

class ConnectionEvent {
    long timestamp;   // seconds
    String ip;
    int port;

    public ConnectionEvent(long t, String ip, int port) {
        this.timestamp = t;
        this.ip = ip;
        this.port = port;
    }
}

class Solution {

    public List<String> findSuspicious(List<ConnectionEvent> events) {
        HashMap<String, List<Long>> connectionMap = new HashMap<>();
        List<String> flagged = new ArrayList<>();
        for(ConnectionEvent event : events) {
            String key = event.ip + ":" + event.port;
            List<Long> times = connectionMap.getOrDefault(key, new ArrayList<>());
            if (times.size() >= 2) {
                long prev = times.get(times.size() - 2);
                long curr = event.timestamp;
                if ((curr - prev) < 60 && !flagged.contains(key)) {
                    flagged.add(key);
                }
            }
            times.add(event.timestamp);
            connectionMap.put(key, times);
        }
        return flagged;
    }

    public static void main(String[] args) {
        /**
         * (0,   "10.0.0.1", 443)
         * (10,  "10.0.0.2", 22)
         * (20,  "10.0.0.1", 443)
         * (30,  "10.0.0.2", 22)
         * (55,  "10.0.0.1", 443)
         * (90,  "10.0.0.2", 22)
         * (100, "10.0.0.2", 22)
         * (120, "10.0.0.2", 22)
         */
        Solution sol = new Solution();
        List<ConnectionEvent> events = new ArrayList<>();
        events.add(new ConnectionEvent(0, "10.0.0.1", 443));
        events.add(new ConnectionEvent(10,  "10.0.0.2", 22));
        events.add(new ConnectionEvent(20,  "10.0.0.1", 443));
        events.add(new ConnectionEvent(30,  "10.0.0.2", 22));
        events.add(new ConnectionEvent(55,  "10.0.0.1", 443));
        events.add(new ConnectionEvent(90,  "10.0.0.2", 22));
        events.add(new ConnectionEvent(100, "10.0.0.2", 22));
        events.add(new ConnectionEvent(120, "10.0.0.2", 22));

        System.out.println(sol.findSuspicious(events));
    }
}
