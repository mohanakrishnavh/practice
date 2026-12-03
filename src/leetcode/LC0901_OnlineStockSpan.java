package leetcode;

import java.util.Stack;

class LC0901_OnlineStockSpan {
    Stack<int[]> stack;

    public LC0901_OnlineStockSpan() {
        stack = new Stack<>();
    }

    public int next(int price) {
        int span = 1;
        while(!stack.isEmpty() && stack.peek()[0] <= price) {
            span += stack.pop()[1];
        }

        stack.push(new int[]{price, span});
        return span;
    }
}

