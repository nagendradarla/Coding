package LRU;

import java.util.HashMap;

class ResponseCache {
    int capacity = 0;
    HashMap<String, Node> cacheMap = null;
    Node dummyHead = null;
    Node dummpTail = null;

    /**
     * Double linked list to maintain the order
     * HashMap to access the values
     * removeNode(Node node) will remove the node
     * addNodeAtFront(Node node) will add the node at the front
     */
    public ResponseCache(int capacity) {
        this.capacity = capacity; // 2 for dummys
        cacheMap = new HashMap<String, Node>();
        dummyHead = new Node("dummyHead", -1, null, null);
        dummpTail = new Node("dummpTail", -1, null, null);
        dummyHead.next = dummpTail;
        dummpTail.prev = dummyHead;
    }

    public void removeNode(Node node) {
        Node prev = node.prev;
        Node next = node.next;
        prev.next = next;
        next.prev = prev;
    }

    public void addNodeAtFront(Node node) {
        Node currHead = dummyHead.next;
        dummyHead.next = node;
        node.next = currHead;
        currHead.prev = node;
        node.prev = dummyHead;
    }


    // Return the value if the key exists, else -1.
    // A successful get counts as a "use".
    public int get(String key) {
        Node node = cacheMap.get(key);
        if (node == null) return -1;
        removeNode(node);
        addNodeAtFront(node);
        return node.val;
    }

    // Insert or update the key. An update also counts as a "use".
    // If inserting a new key exceeds capacity, evict the
    // least recently used key first.
    public void put(String key, int value) {
        Node node = cacheMap.get(key);
        if (node != null) {
            node.val = value;
            removeNode(node);
            addNodeAtFront(node);
            return;
        } else {
            if (cacheMap.size() == capacity) {
                cacheMap.remove(dummpTail.prev.key);
                removeNode(dummpTail.prev);
            }
            node = new Node(key, value);
            addNodeAtFront(node);
        }
        cacheMap.put(key, node);
    }

    class Node {
        String key;
        int val;
        Node next;
        Node prev;
        public Node(String k, int v, Node next, Node prev) {
            this.key = k;
            this.val = v;
            this.next = next;
            this.prev = prev;
        }

        public Node(String k, int v) {
            this.key = k;
            this.val = v;
        }
    }

    public static void main(String[] args) {
        ResponseCache cache = new ResponseCache(2);
        cache.put("ip:1.2.3.4", 10);
        cache.put("ip:5.6.7.8", 20);
        cache.get("ip:1.2.3.4");          // -> 10
        cache.put("domain:evil.com", 30); // evicts "ip:5.6.7.8"
        cache.get("ip:5.6.7.8");          // -> -1
        cache.put("ip:1.2.3.4", 15);      // update
        cache.get("ip:1.2.3.4");          // -> 15
        cache.get("domain:evil.com");     //
    }
}
