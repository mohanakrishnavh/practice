package dsa.linkedlist;

import java.util.HashMap;
import java.util.Map;

/**
 * LRU Cache (LeetCode 146)
 *
 * <p>A key-value cache with a fixed {@code capacity} that evicts the <b>least recently used</b>
 * key when it is full. It supports:
 * <ul>
 *   <li>{@code get(key)}: return the key's value, or -1 if it is not in the cache.</li>
 *   <li>{@code put(key, value)}: add the key, or update its value if it is already there. If
 *       adding a new key goes over {@code capacity}, the least recently used key is evicted
 *       first.</li>
 * </ul>
 * Both {@code get} and {@code put} count as a "use" of the key.
 *
 * <p><b>Idea:</b> combine a hash map with a doubly linked list.
 * <ul>
 *   <li>The list keeps the keys in order of use: most recently used right after {@code head},
 *       least recently used right before {@code tail}. {@code head} and {@code tail} are
 *       sentinel nodes, so inserting and deleting never has to handle an empty list or an end
 *       node separately.</li>
 *   <li>The map goes from a key to its list node, so a node is found in O(1) and, because the
 *       list is doubly linked, unlinked in O(1) too.</li>
 * </ul>
 * Using a key moves its node to the front; eviction removes {@code tail.prev}. Each node stores
 * its key as well as its value, so the evicted node's key can be removed from the map.
 *
 * <p>Time complexity: O(1) for {@code get} and {@code put}. Space complexity: O(capacity).
 *
 * <p>Example: with capacity 2, put(1, 1) and put(2, 2), then get(1) returns 1 and makes key 1
 * the most recently used. put(3, 3) then evicts key 2, so get(2) returns -1.
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 */
public class LRUCache {

    /** One cache entry in the usage-ordered list: its key, value and neighbours. */
    public class Node {
        int key;
        int val;
        Node prev;
        Node next;

        /**
         * Creates an entry with no links.
         *
         * @param key the entry's key
         * @param val the entry's value
         */
        public Node(int key, int val) {
            this.key = key;
            this.val = val;
        }
    }

    /** Sentinels: {@code head.next} is the most recently used entry, {@code tail.prev} the least. */
    Node head, tail;
    /** Maximum number of entries the cache holds. */
    int capacity;
    /** Key to its node in the list, for O(1) lookup. */
    Map<Integer, Node> nodeMap;

    /**
     * Creates an empty cache: the two sentinels linked to each other and an empty map.
     *
     * <p>Time Complexity: O(1)
     *
     * @param capacity maximum number of entries (at least 1)
     */
    public LRUCache(int capacity) {
        this.capacity = capacity;
        head = new Node(-1, -1);
        tail = new Node (-1, -1);
        nodeMap = new HashMap<>();

        head.next = tail;
        tail.prev = head;
    }

    /**
     * Returns the value for {@code key} and marks it as the most recently used, by moving its node
     * to the front of the list.
     *
     * <p>Time Complexity: O(1)
     *
     * @param key the key to look up
     * @return the key's value, or -1 if it is not in the cache
     */
    public int get(int key) {
        if (!nodeMap.containsKey(key)) {
            return -1;
        }

        Node node = nodeMap.get(key);
        delete(node);
        insert(node);

        return node.val;
    }

    /**
     * Adds or updates {@code key} and marks it as the most recently used.
     *
     * <ul>
     *   <li>If the key exists, its value is updated and its node moves to the front. The size
     *       doesn't change, so nothing is evicted.</li>
     *   <li>Otherwise, if the cache is full, the least recently used entry ({@code tail.prev}) is
     *       removed from the map and the list. A new node is then added to the map and to the
     *       front of the list.</li>
     * </ul>
     *
     * <p>Time Complexity: O(1)
     *
     * @param key   the key to add or update
     * @param value the value to store
     */
    public void put(int key, int value) {
        if (nodeMap.containsKey(key)) {
            Node node = nodeMap.get(key);
            node.val = value;

            delete(node);
            insert(node);
        } else {
            if (capacity == nodeMap.size()) {
                Node last = tail.prev;
                nodeMap.remove(last.key);
                delete(last);
            }

            Node node = new Node(key, value);
            nodeMap.put(key, node);
            insert(node);
        }
    }

    /**
     * Links {@code node} right after {@code head}, making it the most recently used entry.
     *
     * <p>Time Complexity: O(1)
     *
     * @param node the node to insert; it must not be in the list
     */
    private void insert(Node node) {
        Node first = head.next;

        head.next = node;
        node.prev = head;

        node.next = first;
        first.prev = node;
    }

    /**
     * Unlinks {@code node} from the list by joining its neighbours, and clears its own links.
     * Doesn't touch the map.
     *
     * <p>Time Complexity: O(1)
     *
     * @param node the node to remove; it must be in the list and must not be a sentinel
     */
    private void delete(Node node) {
        Node left = node.prev;
        Node right = node.next;

        node.next = null;
        node.prev = null;

        left.next = right;
        right.prev = left;
    }

    /**
     * Test driver: replays the LeetCode example step by step, then checks a few edge cases.
     * {@code put} has no return value, so its expected output is {@code null}.
     *
     * @param args unused command-line arguments
     */
    public static void main(String[] args) {
        // LeetCode example (capacity 2): each step is an operation, its arguments and the expected result
        String[] ops = {"put", "put", "get", "put", "get", "put", "get", "get", "get"};
        int[][] values = {{1, 1}, {2, 2}, {1}, {3, 3}, {2}, {4, 4}, {1}, {3}, {4}};
        Integer[] expected = {null, null, 1, null, -1, null, -1, 3, 4};

        LRUCache cache = new LRUCache(2);
        for (int t = 0; t < ops.length; t++) {
            Integer result = null;
            if (ops[t].equals("put")) {
                cache.put(values[t][0], values[t][1]);
            } else {
                result = cache.get(values[t][0]);
            }

            boolean ok = expected[t] == null ? result == null : expected[t].equals(result);
            System.out.println((ok ? "PASS" : "FAIL") + " - " + ops[t] + java.util.Arrays.toString(values[t])
                    + " (expected " + expected[t] + ", got " + result + ")");
        }

        // get on an empty cache
        cache = new LRUCache(2);
        int got = cache.get(1);
        System.out.println((got == -1 ? "PASS" : "FAIL") + " - get on empty cache (expected -1, got " + got + ")");

        // capacity 1: every new key evicts the previous one
        cache = new LRUCache(1);
        cache.put(1, 1);
        cache.put(2, 2);
        String gotStr = cache.get(1) + "," + cache.get(2);
        System.out.println((gotStr.equals("-1,2") ? "PASS" : "FAIL")
                + " - capacity 1 (expected -1,2, got " + gotStr + ")");

        // updating an existing key changes its value, doesn't evict, and makes it most recently used
        cache = new LRUCache(2);
        cache.put(1, 1);
        cache.put(2, 2);
        cache.put(1, 10);  // update: key 2 is now the least recently used
        cache.put(3, 3);   // evicts key 2, not key 1
        gotStr = cache.get(1) + "," + cache.get(2) + "," + cache.get(3);
        System.out.println((gotStr.equals("10,-1,3") ? "PASS" : "FAIL")
                + " - update refreshes recency (expected 10,-1,3, got " + gotStr + ")");

        // a failed get doesn't change the order
        cache = new LRUCache(2);
        cache.put(1, 1);
        cache.put(2, 2);
        cache.get(5);      // not found: key 1 is still the least recently used
        cache.put(3, 3);   // evicts key 1
        gotStr = cache.get(1) + "," + cache.get(2) + "," + cache.get(3);
        System.out.println((gotStr.equals("-1,2,3") ? "PASS" : "FAIL")
                + " - missing get leaves order unchanged (expected -1,2,3, got " + gotStr + ")");
    }
}
