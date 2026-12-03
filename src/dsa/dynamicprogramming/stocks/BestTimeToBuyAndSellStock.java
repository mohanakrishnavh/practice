package dsa.dynamicprogramming.stocks;

/**
 * Best Time to Buy and Sell Stock.
 * 
 * <p>You are given an array prices where prices[i] is the price of a given stock on the ith day.
 * You want to maximize your profit by choosing a single day to buy and another day in the future to sell.
 * 
 * <p>This is a greedy algorithm problem where we track:
 * - Minimum price seen so far (best day to buy)
 * - Maximum profit achievable (difference between current price and min price)
 * 
 * <p>Time Complexity: O(n) - Single pass through array
 * <p>Space Complexity: O(1) - Only two variables
 * 
 * <p>Example: For [7, 1, 5, 3, 6, 4], buy at 1 and sell at 6 for profit of 5
 * 
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 */
public class BestTimeToBuyAndSellStock {
    /**
     * Finds maximum profit with single buy-sell transaction.
     * 
     * <p>Greedy approach: Track minimum price and maximum profit in one pass.
     * 
     * <p>Time Complexity: O(n) - Single pass
     * <p>Space Complexity: O(1) - Two variables
     * 
     * @param prices array of stock prices
     * @return maximum profit achievable
     */
    public int maxProfit(int[] prices) {
        int min = prices[0], profit = 0, maxProfit = 0;
        for (int i = 1; i < prices.length; i++) {
            profit = prices[i] - min;
            maxProfit = Math.max(maxProfit, profit);
            min = Math.min(min, prices[i]);
        }

        return maxProfit;
    }

    /**
     * Test driver covering the LeetCode examples and edge cases.
     *
     * @param args unused command-line arguments
     */
    public static void main(String[] args) {
        int[][] inputs = {
                {7, 1, 5, 3, 6, 4},  // Example 1: buy at 1 (day 2), sell at 6 (day 5)
                {7, 6, 4, 3, 1},     // Example 2: prices only fall, so no transaction
                {5},                 // a single day: can't buy and sell
                {1, 2},              // two days, price rises
                {2, 1},              // two days, price falls
                {3, 3, 3},           // flat prices
                {1, 2, 3, 4, 5},     // rising every day: buy first day, sell last day
                {2, 4, 1},           // the lowest price is last, too late to sell after it
                {3, 8, 1, 9},        // a later, lower buy gives the best profit
        };
        int[] expected = {5, 0, 0, 1, 0, 0, 4, 2, 8};

        BestTimeToBuyAndSellStock solver = new BestTimeToBuyAndSellStock();
        for (int t = 0; t < inputs.length; t++) {
            int result = solver.maxProfit(inputs[t]);
            System.out.println((result == expected[t] ? "PASS" : "FAIL") + " - " + java.util.Arrays.toString(inputs[t])
                    + " (expected " + expected[t] + ", got " + result + ")");
        }
    }
}
