package dsa.design;

import java.util.HashMap;
import java.util.Map;

/**
 * LFU Cache (LeetCode 460)
 *
 * <p>A key-value cache with a fixed {@code capacity} that evicts the <b>least frequently used</b>
 * key when it is full. Every {@code get} or {@code put} of a key adds one to that key's use
 * count. When two or more keys share the lowest count, the <b>least recently used</b> of them is
 * evicted. It supports:
 * <ul>
 *   <li>{@code get(key)}: return the key's value, or -1 if it is not in the cache.</li>
 *   <li>{@code put(key, value)}: add the key, or update its value if it is already there. If
 *       adding a new key goes over {@code capacity}, a key is evicted first, as above.</li>
 * </ul>
 *
 * <p><b>Idea:</b> group the entries by use count, with one LRU list per count.
 * <ul>
 *   <li>{@code nodeMap} goes from a key to its node, so a node is found in O(1).</li>
 *   <li>{@code frequencyMap} goes from a count {@code f} to a doubly linked list of all the
 *       nodes used exactly {@code f} times, most recently used at the front. The node to evict
 *       for a count is the one just before that list's tail.</li>
 *   <li>{@code minFrequency} is the lowest count of any key in the cache, so the list to evict
 *       from is found in O(1) with no search.</li>
 * </ul>
 * Using a key moves its node from list {@code f} to the front of list {@code f + 1}. If that
 * empties the {@code minFrequency} list, {@code minFrequency} goes up by one. A new key always
 * has count 1, so adding one sets {@code minFrequency} back to 1.
 *
 * <p>Time complexity: O(1) for {@code get} and {@code put}. Space complexity: O(capacity) for
 * the nodes, plus a list for each count in use.
 *
 * <p>Example: with capacity 2, put(1, 1) and put(2, 2), then get(1) makes cnt(1) = 2. put(3, 3)
 * evicts key 2, which has the lowest count. After get(3), keys 1 and 3 both have count 2, so
 * put(4, 4) evicts key 1, the least recently used of the two.
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 * @see LRUCache
 * @see leetcode.LC0460_LFUCache
 * @see dsa.linkedlist.LFUCache
 */
public class LFUCache {

    /** One cache entry: its key, value, use count and neighbours in its count's list. */
    public class Node {
        int key;
        int val;
        int frequency;
        Node prev;
        Node next;

        /**
         * Creates an entry with no links and a use count of 1.
         *
         * @param key the entry's key
         * @param val the entry's value
         */
        public Node(int key, int val) {
            this.key = key;
            this.val = val;
            frequency = 1;
        }

        /**
         * Returns this entry's key.
         *
         * @return the key
         */
        public int getKey() {
            return key;
        }

        /**
         * Returns how many times this entry has been used.
         *
         * @return the use count
         */
        public int getFrequency() {
            return frequency;
        }

        /**
         * Sets this entry's use count.
         *
         * @param freq the new use count
         */
        public void setFrequency(int freq) {
            frequency = freq;
        }
    }

    /**
     * The entries that share one use count, in order of use: most recently used right after
     * {@code head}, least recently used right before {@code tail}. {@code head} and {@code tail}
     * are sentinel nodes, so inserting and deleting never has to handle an empty list.
     */
    public class DoublyLinkedList {
        Node head;
        Node tail;
        /** Number of real nodes in the list, not counting the sentinels. */
        int size;

        /**
         * Creates an empty list: the two sentinels linked to each other.
         *
         * <p>Time Complexity: O(1)
         */
        public DoublyLinkedList() {
            head = new Node(-1, -1);
            tail = new Node(-1, -1);

            head.next = tail;
            tail.prev = head;
        }

        /**
         * Returns the tail sentinel. {@code getTail().prev} is the least recently used entry.
         *
         * @return the tail sentinel
         */
        public Node getTail() {
            return tail;
        }

        /**
         * Returns the head sentinel. {@code getHead().next} is the most recently used entry.
         *
         * @return the head sentinel
         */
        public Node getHead() {
            return head;
        }

        /**
         * Unlinks {@code node} by joining its neighbours, clears its own links and decreases
         * {@code size}.
         *
         * <p>Time Complexity: O(1)
         *
         * @param node the node to remove; it must be in this list and must not be a sentinel
         */
        public  void delete(Node node) {
            Node left = node.prev;
            Node right = node.next;

            // detach the node
            node.next = null;
            node.prev = null;

            // join its neighbours to each other
            left.next = right;
            right.prev = left;

            size--;
        }

        /**
         * Links {@code node} right after {@code head}, making it this list's most recently used
         * entry, and increases {@code size}.
         *
         * <p>Time Complexity: O(1)
         *
         * @param node the node to insert; it must not be in any list
         */
        public void insert(Node node) {
            Node first = head.next;

            // head <-> node
            head.next = node;
            node.prev = head;

            // node <-> old first entry
            node.next = first;
            first.prev = node;

            size++;
        }
    }


    /** Maximum number of entries the cache holds. */
    final int capacity;
    /** Number of entries currently in the cache. */
    int size;
    /** Key to its node, for O(1) lookup. */
    Map<Integer, Node> nodeMap;

    /** The lowest use count of any entry in the cache: the count whose list is evicted from. */
    int minFrequency;
    /** Use count to the list of entries with exactly that count. */
    Map<Integer, DoublyLinkedList> frequencyMap;

    /**
     * Creates an empty cache.
     *
     * <p>Time Complexity: O(1)
     *
     * @param capacity maximum number of entries; with 0, nothing is ever stored
     */
    public LFUCache(int capacity) {
        this.capacity = capacity;
        size = 0;
        minFrequency = 0;

        nodeMap = new HashMap<>();
        frequencyMap = new HashMap<>();
    }

    /**
     * Returns the value for {@code key} and counts it as a use, which moves the key up to the
     * next use count.
     *
     * <p>Time Complexity: O(1)
     *
     * @param key the key to look up
     * @return the key's value, or -1 if it is not in the cache
     */
    public int get(int key) {
        // missing key: not a use of anything, so nothing changes
        if (!nodeMap.containsKey(key)) {
            return -1;
        }

        // found: count the use, then return the value
        Node node = nodeMap.get(key);
        update(node);

        return node.val;
    }

    /**
     * Adds or updates {@code key}; either way it counts as a use.
     *
     * <ul>
     *   <li>If the key exists, its value is updated and its count goes up by one. The size
     *       doesn't change, so nothing is evicted.</li>
     *   <li>Otherwise, if the cache is full, the least recently used entry of the
     *       {@code minFrequency} list is evicted. The new entry then goes into the count-1 list,
     *       and {@code minFrequency} becomes 1.</li>
     * </ul>
     *
     * <p>Time Complexity: O(1)
     *
     * @param key   the key to add or update
     * @param value the value to store
     */
    public void put(int key, int value) {
        // a cache with no room can never store anything
        if (capacity == 0) {
            return;
        }

        if (nodeMap.containsKey(key)) {
            // existing key: replace the value and count the use
            Node node = nodeMap.get(key);
            node.val = value;
            update(node);
        } else {
            // new key: make room first if adding it goes over capacity
            size++;
            if (size > capacity) {
                // evict the least recently used entry among those with the lowest count
                DoublyLinkedList minFreqList = frequencyMap.get(minFrequency);
                Node last = minFreqList.getTail().prev;

                nodeMap.remove(last.getKey());
                minFreqList.delete(last);
                size--;
            }

            // a new entry has been used once, so it now has the lowest count
            minFrequency = 1;
            Node node = new Node(key, value);

            // add it to the front of the count-1 list, creating that list if needed
            DoublyLinkedList list = frequencyMap.getOrDefault(1, new DoublyLinkedList());
            list.insert(node);
            nodeMap.put(key, node);
            frequencyMap.put(1, list);
        }
    }

    /**
     * Counts one use of {@code node}: moves it from the list for its current count {@code f} to
     * the front of the list for {@code f + 1}. If that leaves the {@code minFrequency} list
     * empty, {@code minFrequency} goes up to {@code f + 1}, where the node now is.
     *
     * <p>Time Complexity: O(1)
     *
     * @param node a node already in the cache
     */
    private void update(Node node) {
        // take the node out of its current count's list
        int frequency = node.getFrequency();
        DoublyLinkedList list = frequencyMap.get(frequency);
        list.delete(node);

        // if it was the last entry with the lowest count, the lowest count is now one higher
        if (frequency == minFrequency && list.size == 0) {
            minFrequency++;
        }

        // raise its count
        node.setFrequency(frequency + 1);

        // put it at the front (most recently used) of the new count's list, creating it if needed
        DoublyLinkedList newList = frequencyMap.getOrDefault(node.getFrequency(), new DoublyLinkedList());
        newList.insert(node);
        frequencyMap.put(node.getFrequency(), newList);
    }

    /**
     * Test driver: replays the LeetCode example step by step, then checks a few edge cases.
     * {@code put} has no return value, so its expected output is {@code null}.
     *
     * @param args unused command-line arguments
     */
    public static void main(String[] args) {
        // LeetCode example (capacity 2): each step is an operation, its arguments and the expected result
        String[] ops = {"put", "put", "get", "put", "get", "get", "put", "get", "get", "get"};
        int[][] values = {{1, 1}, {2, 2}, {1}, {3, 3}, {2}, {3}, {4, 4}, {1}, {3}, {4}};
        Integer[] expected = {null, null, 1, null, -1, 3, null, -1, 3, 4};

        LFUCache cache = new LFUCache(2);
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

        // capacity 0: nothing is stored
        cache = new LFUCache(0);
        cache.put(1, 1);
        int got = cache.get(1);
        System.out.println((got == -1 ? "PASS" : "FAIL") + " - capacity 0 (expected -1, got " + got + ")");

        // capacity 1: every new key evicts the previous one, whatever its count
        cache = new LFUCache(1);
        cache.put(1, 1);
        cache.get(1);      // cnt(1) = 2
        cache.put(2, 2);   // the only entry is evicted
        String gotStr = cache.get(1) + "," + cache.get(2);
        System.out.println((gotStr.equals("-1,2") ? "PASS" : "FAIL")
                + " - capacity 1 (expected -1,2, got " + gotStr + ")");

        // updating an existing key changes its value, doesn't evict, and counts as a use
        cache = new LFUCache(2);
        cache.put(1, 1);
        cache.put(2, 2);
        cache.put(1, 10);  // cnt(1) = 2, cnt(2) = 1
        cache.put(3, 3);   // evicts key 2, the lowest count
        gotStr = cache.get(1) + "," + cache.get(2) + "," + cache.get(3);
        System.out.println((gotStr.equals("10,-1,3") ? "PASS" : "FAIL")
                + " - update counts as a use (expected 10,-1,3, got " + gotStr + ")");

        // a tie on the lowest count is broken by least recently used
        cache = new LFUCache(2);
        cache.put(1, 1);
        cache.put(2, 2);
        cache.get(1);      // cnt(1) = 2
        cache.get(2);      // cnt(2) = 2, and key 1 is now the least recently used
        cache.put(3, 3);   // evicts key 1
        gotStr = cache.get(1) + "," + cache.get(2) + "," + cache.get(3);
        System.out.println((gotStr.equals("-1,2,3") ? "PASS" : "FAIL")
                + " - tie broken by LRU (expected -1,2,3, got " + gotStr + ")");

        // a new key resets minFrequency to 1, so the next eviction takes the new key, not the hot one
        cache = new LFUCache(2);
        cache.put(1, 1);
        cache.get(1);
        cache.get(1);      // cnt(1) = 3, minFrequency = 3
        cache.put(2, 2);   // cnt(2) = 1, minFrequency back to 1
        cache.put(3, 3);   // evicts key 2, not key 1
        gotStr = cache.get(1) + "," + cache.get(2) + "," + cache.get(3);
        System.out.println((gotStr.equals("1,-1,3") ? "PASS" : "FAIL")
                + " - new key resets minFrequency (expected 1,-1,3, got " + gotStr + ")");
    }
}
