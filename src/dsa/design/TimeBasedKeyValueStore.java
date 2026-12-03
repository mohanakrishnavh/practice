package dsa.design;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Time Based Key-Value Store (LeetCode 981)
 *
 * <p>A key-value store that keeps every value set for a key, each with its timestamp, and can
 * return the value a key had at a given time. It supports:
 * <ul>
 *   <li>{@code set(key, value, timestamp)}: store {@code value} for {@code key} at
 *       {@code timestamp}.</li>
 *   <li>{@code get(key, timestamp)}: return the value set for {@code key} at the largest
 *       timestamp {@code <= timestamp}, or {@code ""} if there is none.</li>
 * </ul>
 * For each key, {@code set} is called with strictly increasing timestamps.
 *
 * <p><b>Idea:</b> map each key to a list of (timestamp, value) pairs. Because timestamps arrive in
 * increasing order, appending keeps every list sorted by timestamp with no sorting needed. A
 * {@code get} is then a binary search for the <b>floor</b> of {@code timestamp}: the last pair
 * whose timestamp is {@code <= timestamp}.
 *
 * <p>Time complexity: {@code set} is O(1) amortized; {@code get} is O(log k), where k is the
 * number of values stored for the key. Space complexity: O(n) for the n values stored.
 *
 * <p>Example: after set("foo", "bar", 1), get("foo", 1) and get("foo", 3) both return "bar". After
 * set("foo", "bar2", 4), get("foo", 4) and get("foo", 5) return "bar2".
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 * @see leetcode.LC0981_TimeBasedKeyValueStore
 */
public class TimeBasedKeyValueStore {

    /** One stored value and the timestamp it was set at. */
    public class TimeValuePair {
        int timestamp;
        String value;

        /**
         * Creates a pair.
         *
         * @param timestamp the time the value was set
         * @param value     the value
         */
        public TimeValuePair(int timestamp, String value) {
            this.timestamp = timestamp;
            this.value = value;
        }

        /**
         * Returns the stored value.
         *
         * @return the value
         */
        public String getValue() {
            return value;
        }

        /**
         * Returns the time the value was set.
         *
         * @return the timestamp
         */
        public int getTimestamp() {
            return timestamp;
        }
    }

    /** Key to its values, sorted by timestamp because they are added in increasing time order. */
    Map<String, List<TimeValuePair>> timeMap;

    /**
     * Creates an empty store.
     *
     * <p>Time Complexity: O(1)
     */
    public TimeBasedKeyValueStore() {
        timeMap = new HashMap<>();
    }

    /**
     * Stores {@code value} for {@code key} at {@code timestamp}, creating the key's list if this is
     * its first value. The pair is appended, which keeps the list sorted.
     *
     * <p>Time Complexity: O(1) amortized
     *
     * @param key       the key
     * @param value     the value to store
     * @param timestamp the time of the set; larger than any earlier timestamp for this key
     */
    public void set(String key, String value, int timestamp) {
        timeMap.computeIfAbsent(key, k -> new ArrayList<>());
        timeMap.get(key).add(new TimeValuePair(timestamp, value));
    }

    /**
     * Returns the value {@code key} had at {@code timestamp}: the value set at the largest
     * timestamp {@code <= timestamp}.
     *
     * <p>Time Complexity: O(log k), k = number of values stored for the key
     *
     * @param key       the key
     * @param timestamp the time to look up
     * @return the value at that time, or {@code ""} if the key is unknown or was first set later
     */
    public String get(String key, int timestamp) {
        String value = "";
        if (timeMap.containsKey(key)) {
            value = search(timeMap.get(key), timestamp);
        }

        return value;
    }

    /**
     * Binary search for the floor of {@code timestamp} in a list sorted by timestamp.
     *
     * <p>Returns straight away on an exact match. Otherwise, whenever the middle pair is earlier
     * than {@code timestamp}, it's a candidate: {@code floor} remembers it and the search moves
     * right to look for a later one. A later pair moves the search left. When the range is empty,
     * {@code floor} is the last pair before {@code timestamp}, or -1 if there is none.
     *
     * <p>Time Complexity: O(log k), k = size of the list
     *
     * @param values    a key's pairs, sorted by timestamp
     * @param timestamp the time to look up
     * @return the value of the floor pair, or {@code ""} if every pair is later than
     *         {@code timestamp}
     */
    private String search(List<TimeValuePair> values, int timestamp) {
        int start = 0, end = values.size() - 1;
        int floor = -1;
        while (start <= end) {
            int mid = start + (end - start)/2;

            if (values.get(mid).getTimestamp() == timestamp) {
                return values.get(mid).getValue();
            }

            if (values.get(mid).getTimestamp() < timestamp) {
                floor = mid;
                start = mid + 1;
            } else {
                end = mid - 1;
            }
        }

        return floor == -1 ? "" : values.get(floor).getValue();
    }

    /**
     * Test driver: replays the LeetCode example step by step, then checks a few edge cases.
     * {@code set} has no return value, so its expected output is {@code null}.
     *
     * @param args unused command-line arguments
     */
    public static void main(String[] args) {
        // LeetCode example: each step is an operation, its arguments and the expected result
        String[] ops = {"set", "get", "get", "set", "get", "get"};
        String[][] values = {{"foo", "bar", "1"}, {"foo", "1"}, {"foo", "3"}, {"foo", "bar2", "4"}, {"foo", "4"},
                {"foo", "5"}};
        String[] expected = {null, "bar", "bar", null, "bar2", "bar2"};

        TimeBasedKeyValueStore store = new TimeBasedKeyValueStore();
        for (int t = 0; t < ops.length; t++) {
            String result = null;
            if (ops[t].equals("set")) {
                store.set(values[t][0], values[t][1], Integer.parseInt(values[t][2]));
            } else {
                result = store.get(values[t][0], Integer.parseInt(values[t][1]));
            }

            boolean ok = expected[t] == null ? result == null : expected[t].equals(result);
            System.out.println((ok ? "PASS" : "FAIL") + " - " + ops[t] + java.util.Arrays.toString(values[t])
                    + " (expected " + expected[t] + ", got " + result + ")");
        }

        // a key that was never set
        store = new TimeBasedKeyValueStore();
        String got = store.get("missing", 10);
        System.out.println((got.equals("") ? "PASS" : "FAIL") + " - unknown key (expected \"\", got \"" + got + "\")");

        // a time before the key's first value
        store = new TimeBasedKeyValueStore();
        store.set("k", "v", 5);
        got = store.get("k", 4);
        System.out.println((got.equals("") ? "PASS" : "FAIL")
                + " - before the first value (expected \"\", got \"" + got + "\")");

        // floor search across several values: before, exact, between and after
        store = new TimeBasedKeyValueStore();
        store.set("k", "a", 1);
        store.set("k", "b", 5);
        store.set("k", "c", 10);
        store.set("k", "d", 20);
        got = store.get("k", 0) + "|" + store.get("k", 1) + "|" + store.get("k", 7) + "|" + store.get("k", 10)
                + "|" + store.get("k", 19) + "|" + store.get("k", 100);
        System.out.println((got.equals("|a|b|c|c|d") ? "PASS" : "FAIL")
                + " - floor across 4 values (expected |a|b|c|c|d, got " + got + ")");

        // keys are independent
        store = new TimeBasedKeyValueStore();
        store.set("x", "x1", 1);
        store.set("y", "y1", 2);
        store.set("x", "x2", 3);
        got = store.get("x", 2) + "," + store.get("y", 2) + "," + store.get("x", 3) + "," + store.get("y", 1);
        System.out.println((got.equals("x1,y1,x2,") ? "PASS" : "FAIL")
                + " - independent keys (expected x1,y1,x2,, got " + got + ")");
    }
}
