package leetcode;

/**
 * LeetCode Problem 1472: Design Browser History
 * Difficulty: Medium
 *
 * <p>You have a browser of one tab where you start on the {@code homepage} and you can visit
 * another {@code url}, get back in the history number of {@code steps} or move forward in the
 * history number of {@code steps}. Implement the {@code BrowserHistory} class:
 * <ul>
 *   <li>{@code BrowserHistory(string homepage)} initializes the object with the homepage of the
 *       browser.</li>
 *   <li>{@code void visit(string url)} visits {@code url} from the current page. It clears up all
 *       the forward history.</li>
 *   <li>{@code string back(int steps)} moves {@code steps} back in history. If you can only return
 *       {@code x} steps in the history and {@code steps > x}, you will return only {@code x} steps.
 *       Return the current url after moving back in history at most {@code steps}.</li>
 *   <li>{@code string forward(int steps)} moves {@code steps} forward in history. If you can only
 *       forward {@code x} steps in the history and {@code steps > x}, you will forward only
 *       {@code x} steps. Return the current url after forwarding in history at most
 *       {@code steps}.</li>
 * </ul>
 *
 * <p>Example:
 * <pre>
 * Input:
 * ["BrowserHistory","visit","visit","visit","back","back","forward","visit","forward","back","back"]
 * [["leetcode.com"],["google.com"],["facebook.com"],["youtube.com"],[1],[1],[1],["linkedin.com"],[2],[2],[7]]
 * Output:
 * [null,null,null,null,"facebook.com","google.com","facebook.com",null,"linkedin.com","google.com","leetcode.com"]
 * </pre>
 *
 * <p><b>Idea:</b> keep the history as a doubly linked list with a {@code current} pointer.
 * {@code back} and {@code forward} walk {@code prev} or {@code next}, stopping at either end;
 * {@code visit} links the new page after {@code current}, which drops the old forward pages.
 *
 * <p>Time complexity: {@code visit} is O(1); {@code back} and {@code forward} are
 * O(min(steps, pages in that direction)). Space complexity: O(n) for the n pages kept.
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 * @see dsa.linkedlist.BrowserHistory
 */
public class LC1472_BrowserHistory {

    /**
     * One page in the history: its URL plus links to the page before ({@code prev}) and after
     * ({@code next}) it.
     */
    public class Node {
        String url;
        Node prev;
        Node next;

        /**
         * Creates a page with no links.
         *
         * @param url the page's URL
         */
        public Node(String url) {
            this.url = url;
        }

        /**
         * Returns this page's URL.
         *
         * @return the URL
         */
        public String getUrl() {
            return url;
        }
    }

    /** The page currently shown in the tab. */
    Node current;

    /**
     * Opens the tab on {@code homepage}, with no back or forward history.
     *
     * <p>Time Complexity: O(1)
     *
     * @param homepage the first page of the history
     */
    public LC1472_BrowserHistory(String homepage) {
        Node node = new Node(homepage);
        current = node;
    }

    /**
     * Visits {@code url} from the current page and clears all forward history.
     *
     * <p>The new page is linked after {@code current} in both directions and becomes the current
     * page. Setting {@code current.next} to the new page cuts off the old forward pages, which
     * are no longer reachable and get garbage-collected.
     *
     * <p>Time Complexity: O(1)
     *
     * @param url the URL to visit
     */
    public void visit(String url) {
        Node node = new Node(url);
        current.next = node;
        node.prev = current;

        current = current.next;
    }

    /**
     * Moves back up to {@code steps} pages, stopping early at the first page.
     *
     * <p>Time Complexity: O(min(steps, pages behind the current one))
     *
     * @param steps maximum number of pages to move back
     * @return the URL of the page shown after moving
     */
    public String back(int steps) {
        while(current.prev != null && steps > 0) {
            current = current.prev;
            steps--;
        }

        return current.getUrl();
    }

    /**
     * Moves forward up to {@code steps} pages, stopping early at the last page.
     *
     * <p>Time Complexity: O(min(steps, pages ahead of the current one))
     *
     * @param steps maximum number of pages to move forward
     * @return the URL of the page shown after moving
     */
    public String forward(int steps) {
        while(current.next != null && steps > 0) {
            current = current.next;
            steps--;
        }

        return current.getUrl();
    }

    /**
     * Test driver: replays the LeetCode example step by step, then checks a few edge cases.
     * {@code visit} has no return value, so its expected output is {@code null}.
     *
     * @param args unused command-line arguments
     */
    public static void main(String[] args) {
        // LeetCode example: each step is an operation, its argument and the expected return value
        String[] ops = {"visit", "visit", "visit", "back", "back", "forward", "visit", "forward", "back", "back"};
        String[] values = {"google.com", "facebook.com", "youtube.com", "1", "1", "1", "linkedin.com", "2", "2", "7"};
        String[] expected = {null, null, null, "facebook.com", "google.com", "facebook.com", null, "linkedin.com",
                "google.com", "leetcode.com"};

        LC1472_BrowserHistory history = new LC1472_BrowserHistory("leetcode.com");
        for (int t = 0; t < ops.length; t++) {
            String result = null;
            if (ops[t].equals("visit")) {
                history.visit(values[t]);
            } else if (ops[t].equals("back")) {
                result = history.back(Integer.parseInt(values[t]));
            } else {
                result = history.forward(Integer.parseInt(values[t]));
            }

            boolean ok = expected[t] == null ? result == null : expected[t].equals(result);
            System.out.println((ok ? "PASS" : "FAIL") + " - " + ops[t] + "(" + values[t] + ") (expected "
                    + expected[t] + ", got " + result + ")");
        }

        // only the homepage: back and forward have nowhere to go
        history = new LC1472_BrowserHistory("home.com");
        String got = history.back(3) + "," + history.forward(3);
        System.out.println((got.equals("home.com,home.com") ? "PASS" : "FAIL")
                + " - homepage only: back(3), forward(3) (expected home.com,home.com, got " + got + ")");

        // zero steps stay on the current page
        history = new LC1472_BrowserHistory("a.com");
        history.visit("b.com");
        got = history.back(0) + "," + history.forward(0);
        System.out.println((got.equals("b.com,b.com") ? "PASS" : "FAIL")
                + " - back(0), forward(0) (expected b.com,b.com, got " + got + ")");

        // visiting from the middle replaces the whole forward history, not just the next page
        history = new LC1472_BrowserHistory("a.com");
        history.visit("b.com");
        history.visit("c.com");
        history.visit("d.com");
        history.back(2);         // on b.com, with c.com and d.com ahead
        history.visit("x.com");  // c.com and d.com are gone
        got = history.forward(5) + "," + history.back(5);
        System.out.println((got.equals("x.com,a.com") ? "PASS" : "FAIL")
                + " - visit from the middle clears forward history (expected x.com,a.com, got " + got + ")");

        // walking to each end in steps of one, then past it
        history = new LC1472_BrowserHistory("a.com");
        history.visit("b.com");
        history.visit("c.com");
        got = history.back(1) + "," + history.back(1) + "," + history.back(1) + ","
                + history.forward(1) + "," + history.forward(1) + "," + history.forward(1);
        System.out.println((got.equals("b.com,a.com,a.com,b.com,c.com,c.com") ? "PASS" : "FAIL")
                + " - step by step to both ends (expected b.com,a.com,a.com,b.com,c.com,c.com, got " + got + ")");
    }
}
