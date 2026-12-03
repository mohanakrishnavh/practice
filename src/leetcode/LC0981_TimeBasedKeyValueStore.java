package leetcode;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * LeetCode Problem 981: Time Based Key-Value Store
 * Difficulty: Medium
 *
 * <p>Design a time-based key-value data structure that can store multiple values for the same key
 * at different time stamps and retrieve the key's value at a certain timestamp. Implement the
 * {@code TimeMap} class:
 * <ul>
 *   <li>{@code TimeMap()} initializes the object of the data structure.</li>
 *   <li>{@code void set(String key, String value, int timestamp)} stores the key {@code key} with
 *       the value {@code value} at the given time {@code timestamp}.</li>
 *   <li>{@code String get(String key, int timestamp)} returns a value such that {@code set} was
 *       called previously, with {@code timestamp_prev <= timestamp}. If there are multiple such
 *       values, it returns the value associated with the largest {@code timestamp_prev}. If there
 *       are no values, it returns {@code ""}.</li>
 * </ul>
 *
 * <p>Example 1:
 * <pre>
 * Input
 * ["TimeMap", "set", "get", "get", "set", "get", "get"]
 * [[], ["foo", "bar", 1], ["foo", 1], ["foo", 3], ["foo", "bar2", 4], ["foo", 4], ["foo", 5]]
 * Output
 * [null, null, "bar", "bar", null, "bar2", "bar2"]
 *
 * Explanation
 * TimeMap timeMap = new TimeMap();
 * timeMap.set("foo", "bar", 1);  // store the key "foo" and value "bar" along with timestamp = 1.
 * timeMap.get("foo", 1);         // return "bar"
 * timeMap.get("foo", 3);         // return "bar", since there is no value corresponding to foo at
 *                                // timestamp 3 and timestamp 2, then the only value is at
 *                                // timestamp 1 is "bar".
 * timeMap.set("foo", "bar2", 4); // store the key "foo" and value "bar2" along with timestamp = 4.
 * timeMap.get("foo", 4);         // return "bar2"
 * timeMap.get("foo", 5);         // return "bar2"
 * </pre>
 *
 * <p>Constraints: {@code 1 <= key.length, value.length <= 100}, {@code key} and {@code value}
 * consist of lowercase English letters and digits, {@code 1 <= timestamp <= 10^7}, all the
 * timestamps of {@code set} are strictly increasing, and at most {@code 2 * 10^5} calls will be
 * made to set and get.
 *
 * <p><b>Idea:</b> map each key to a list of (timestamp, value) pairs. Timestamps arrive in
 * increasing order, so each list stays sorted, and {@code get} is a binary search for the last
 * pair with timestamp {@code <= timestamp}.
 *
 * <p>Time complexity: set O(1) amortized, get O(log k). Space complexity: O(n).
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 * @see dsa.design.TimeBasedKeyValueStore
 */
public class LC0981_TimeBasedKeyValueStore {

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
    public LC0981_TimeBasedKeyValueStore() {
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

        LC0981_TimeBasedKeyValueStore store = new LC0981_TimeBasedKeyValueStore();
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
        store = new LC0981_TimeBasedKeyValueStore();
        String got = store.get("missing", 10);
        System.out.println((got.equals("") ? "PASS" : "FAIL") + " - unknown key (expected \"\", got \"" + got + "\")");

        // a time before the key's first value
        store = new LC0981_TimeBasedKeyValueStore();
        store.set("k", "v", 5);
        got = store.get("k", 4);
        System.out.println((got.equals("") ? "PASS" : "FAIL")
                + " - before the first value (expected \"\", got \"" + got + "\")");

        // floor search across several values: before, exact, between and after
        store = new LC0981_TimeBasedKeyValueStore();
        store.set("k", "a", 1);
        store.set("k", "b", 5);
        store.set("k", "c", 10);
        store.set("k", "d", 20);
        got = store.get("k", 0) + "|" + store.get("k", 1) + "|" + store.get("k", 7) + "|" + store.get("k", 10)
                + "|" + store.get("k", 19) + "|" + store.get("k", 100);
        System.out.println((got.equals("|a|b|c|c|d") ? "PASS" : "FAIL")
                + " - floor across 4 values (expected |a|b|c|c|d, got " + got + ")");

        // keys are independent
        store = new LC0981_TimeBasedKeyValueStore();
        store.set("x", "x1", 1);
        store.set("y", "y1", 2);
        store.set("x", "x2", 3);
        got = store.get("x", 2) + "," + store.get("y", 2) + "," + store.get("x", 3) + "," + store.get("y", 1);
        System.out.println((got.equals("x1,y1,x2,") ? "PASS" : "FAIL")
                + " - independent keys (expected x1,y1,x2,, got " + got + ")");
    }
}
