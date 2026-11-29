package leetcode;

import java.util.HashMap;
import java.util.Map;

/**
 * LeetCode Problem 460: LFU Cache
 * Difficulty: Hard
 *
 * <p>Design and implement a data structure for a Least Frequently Used (LFU) cache.
 * Implement the {@code LFUCache} class:
 * <ul>
 *   <li>{@code LFUCache(int capacity)} initializes the object with the capacity of the data
 *       structure.</li>
 *   <li>{@code int get(int key)} gets the value of the key if the key exists in the cache.
 *       Otherwise, returns -1.</li>
 *   <li>{@code void put(int key, int value)} updates the value of the key if present, or inserts
 *       the key if not already present. When the cache reaches its capacity, it should invalidate
 *       and remove the least frequently used key before inserting a new item. For this problem,
 *       when there is a tie (i.e., two or more keys with the same frequency), the least recently
 *       used key would be invalidated.</li>
 * </ul>
 * To determine the least frequently used key, a use counter is maintained for each key in the
 * cache. The key with the smallest use counter is the least frequently used key. When a key is
 * first inserted into the cache, its use counter is set to 1 (due to the put operation). The use
 * counter for a key in the cache is incremented when either a get or put operation is called on
 * it. The functions get and put must each run in O(1) average time complexity.
 *
 * <p>Example 1:
 * <pre>
 * Input
 * ["LFUCache", "put", "put", "get", "put", "get", "get", "put", "get", "get", "get"]
 * [[2], [1, 1], [2, 2], [1], [3, 3], [2], [3], [4, 4], [1], [3], [4]]
 * Output
 * [null, null, null, 1, null, -1, 3, null, -1, 3, 4]
 *
 * Explanation
 * // cnt(x) = the use counter for key x
 * // cache=[] will show the last used order for tiebreakers (leftmost element is most recent)
 * LFUCache lfu = new LFUCache(2);
 * lfu.put(1, 1);   // cache=[1,_], cnt(1)=1
 * lfu.put(2, 2);   // cache=[2,1], cnt(2)=1, cnt(1)=1
 * lfu.get(1);      // return 1
 *                  // cache=[1,2], cnt(2)=1, cnt(1)=2
 * lfu.put(3, 3);   // 2 is the LFU key because cnt(2)=1 is the smallest, invalidate 2.
 *                  // cache=[3,1], cnt(3)=1, cnt(1)=2
 * lfu.get(2);      // return -1 (not found)
 * lfu.get(3);      // return 3
 *                  // cache=[3,1], cnt(3)=2, cnt(1)=2
 * lfu.put(4, 4);   // Both 1 and 3 have the same cnt, but 1 is LRU, invalidate 1.
 *                  // cache=[4,3], cnt(4)=1, cnt(3)=2
 * lfu.get(1);      // return -1 (not found)
 * lfu.get(3);      // return 3
 *                  // cache=[3,4], cnt(4)=1, cnt(3)=3
 * lfu.get(4);      // return 4
 *                  // cache=[4,3], cnt(4)=2, cnt(3)=3
 * </pre>
 *
 * <p>Constraints: {@code 1 <= capacity <= 10^4}, {@code 0 <= key <= 10^5},
 * {@code 0 <= value <= 10^9}, at most {@code 2 * 10^5} calls to get and put.
 *
 * <p><b>Idea:</b> {@code nodeMap} finds a key's node; {@code frequencyMap} keeps one LRU doubly
 * linked list per use count; {@code minFrequency} names the list to evict from. A use moves a
 * node from list {@code f} to the front of list {@code f + 1}; a new key resets
 * {@code minFrequency} to 1.
 *
 * <p>Time complexity: O(1) for get and put. Space complexity: O(capacity).
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 * @see dsa.linkedlist.LFUCache
 */
public class LC0460_LFUCache {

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
    public LC0460_LFUCache(int capacity) {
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

        LC0460_LFUCache cache = new LC0460_LFUCache(2);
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
        cache = new LC0460_LFUCache(0);
        cache.put(1, 1);
        int got = cache.get(1);
        System.out.println((got == -1 ? "PASS" : "FAIL") + " - capacity 0 (expected -1, got " + got + ")");

        // capacity 1: every new key evicts the previous one, whatever its count
        cache = new LC0460_LFUCache(1);
        cache.put(1, 1);
        cache.get(1);      // cnt(1) = 2
        cache.put(2, 2);   // the only entry is evicted
        String gotStr = cache.get(1) + "," + cache.get(2);
        System.out.println((gotStr.equals("-1,2") ? "PASS" : "FAIL")
                + " - capacity 1 (expected -1,2, got " + gotStr + ")");

        // updating an existing key changes its value, doesn't evict, and counts as a use
        cache = new LC0460_LFUCache(2);
        cache.put(1, 1);
        cache.put(2, 2);
        cache.put(1, 10);  // cnt(1) = 2, cnt(2) = 1
        cache.put(3, 3);   // evicts key 2, the lowest count
        gotStr = cache.get(1) + "," + cache.get(2) + "," + cache.get(3);
        System.out.println((gotStr.equals("10,-1,3") ? "PASS" : "FAIL")
                + " - update counts as a use (expected 10,-1,3, got " + gotStr + ")");

        // a tie on the lowest count is broken by least recently used
        cache = new LC0460_LFUCache(2);
        cache.put(1, 1);
        cache.put(2, 2);
        cache.get(1);      // cnt(1) = 2
        cache.get(2);      // cnt(2) = 2, and key 1 is now the least recently used
        cache.put(3, 3);   // evicts key 1
        gotStr = cache.get(1) + "," + cache.get(2) + "," + cache.get(3);
        System.out.println((gotStr.equals("-1,2,3") ? "PASS" : "FAIL")
                + " - tie broken by LRU (expected -1,2,3, got " + gotStr + ")");

        // a new key resets minFrequency to 1, so the next eviction takes the new key, not the hot one
        cache = new LC0460_LFUCache(2);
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
