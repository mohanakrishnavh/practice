package dsa.design;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Design Hit Counter (LeetCode 362)
 *
 * <p>Counts the hits received in the past 5 minutes (300 seconds). It supports:
 * <ul>
 *   <li>{@code hit(timestamp)}: record a hit at {@code timestamp} (in seconds). Several hits may
 *       share a timestamp.</li>
 *   <li>{@code getHits(timestamp)}: return the number of hits in the 300 seconds up to and
 *       including {@code timestamp}, that is, with times in {@code (timestamp - 300, timestamp]}.</li>
 * </ul>
 * Calls come in time order: each timestamp is greater than or equal to the previous one.
 *
 * <p><b>Idea:</b> because timestamps arrive in order, a queue of hit times is always sorted, oldest
 * at the front. {@code getHits} removes hits from the front while they are 300 or more seconds
 * old; whatever is left is exactly the hits in the window, so the answer is the queue's size.
 * Since time only moves forward, a removed hit could never be counted again, so dropping it is
 * safe.
 *
 * <p>Time complexity: {@code hit} is O(1); {@code getHits} is O(1) amortized, since each hit is
 * added and removed at most once. Space complexity: O(number of hits in the last 300 seconds),
 * plus older hits not yet removed by a {@code getHits} call.
 *
 * <p>Example: after hits at 1, 2 and 3, getHits(4) returns 3. After another hit at 300,
 * getHits(300) returns 4 and getHits(301) returns 3, because the hit at 1 is exactly 300
 * seconds old by then.
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 */
class HitCounter {

    /** Hit timestamps in the order they arrived, oldest at the front. */
    Queue<Integer> hits;

    /**
     * Creates a counter with no hits.
     *
     * <p>Time Complexity: O(1)
     */
    public HitCounter() {
        hits = new LinkedList<>();
    }

    /**
     * Records a hit at {@code timestamp} by adding it to the back of the queue.
     *
     * <p>Time Complexity: O(1)
     *
     * @param timestamp time of the hit in seconds; not less than any earlier timestamp
     */
    public void hit(int timestamp) {
        hits.offer(timestamp);
    }

    /**
     * Returns the number of hits in the past 300 seconds, counting back from {@code timestamp}.
     *
     * <p>Removes hits from the front of the queue while they are at or before
     * {@code timestamp - 300}, which is outside the window. The hits left are all in the window,
     * so the answer is the queue's size.
     *
     * <p>Time Complexity: O(1) amortized - each hit is removed at most once over all calls
     *
     * @param timestamp current time in seconds; not less than any earlier timestamp
     * @return the number of hits with times in {@code (timestamp - 300, timestamp]}
     */
    public int getHits(int timestamp) {
        while(!hits.isEmpty() && hits.peek() <= (timestamp - 300)) {
            hits.poll();
        }

        return hits.size();
    }

    /**
     * Test driver: replays the LeetCode example step by step, then checks a few edge cases.
     * {@code hit} has no return value, so its expected output is {@code null}.
     *
     * @param args unused command-line arguments
     */
    public static void main(String[] args) {
        // LeetCode example: each step is an operation, its timestamp and the expected result
        String[] ops = {"hit", "hit", "hit", "getHits", "hit", "getHits", "getHits"};
        int[] times = {1, 2, 3, 4, 300, 300, 301};
        Integer[] expected = {null, null, null, 3, null, 4, 3};

        HitCounter counter = new HitCounter();
        for (int t = 0; t < ops.length; t++) {
            Integer result = null;
            if (ops[t].equals("hit")) {
                counter.hit(times[t]);
            } else {
                result = counter.getHits(times[t]);
            }

            boolean ok = expected[t] == null ? result == null : expected[t].equals(result);
            System.out.println((ok ? "PASS" : "FAIL") + " - " + ops[t] + "(" + times[t] + ") (expected "
                    + expected[t] + ", got " + result + ")");
        }

        // no hits at all
        counter = new HitCounter();
        int got = counter.getHits(1);
        System.out.println((got == 0 ? "PASS" : "FAIL") + " - no hits (expected 0, got " + got + ")");

        // several hits at the same timestamp all count
        counter = new HitCounter();
        counter.hit(5);
        counter.hit(5);
        counter.hit(5);
        got = counter.getHits(5);
        System.out.println((got == 3 ? "PASS" : "FAIL") + " - 3 hits at the same time (expected 3, got " + got + ")");

        // the window boundary: a hit at 1 still counts at 300 but not at 301
        counter = new HitCounter();
        counter.hit(1);
        String gotStr = counter.getHits(300) + "," + counter.getHits(301);
        System.out.println((gotStr.equals("1,0") ? "PASS" : "FAIL")
                + " - window boundary (expected 1,0, got " + gotStr + ")");

        // after a long gap every old hit has expired, and new hits still count
        counter = new HitCounter();
        counter.hit(1);
        counter.hit(2);
        counter.hit(1000);
        gotStr = counter.getHits(1000) + "," + counter.getHits(2000);
        System.out.println((gotStr.equals("1,0") ? "PASS" : "FAIL")
                + " - long gap (expected 1,0, got " + gotStr + ")");
    }
}

/**
 * Your HitCounter object will be instantiated and called as such:
 * HitCounter obj = new HitCounter();
 * obj.hit(timestamp);
 * int param_2 = obj.getHits(timestamp);
 */
