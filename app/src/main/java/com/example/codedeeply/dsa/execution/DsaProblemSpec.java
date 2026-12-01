package com.example.codedeeply.dsa.execution;

import com.example.codedeeply.dsa.models.DSAProblem;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Input/output contract and local judge cases for every problem shown in the DSA catalog. */
public final class DsaProblemSpec {
    public final String inputFormat;
    public final String outputFormat;
    private final List<DSAProblem.TestCase> cases;

    private DsaProblemSpec(String inputFormat, String outputFormat, List<DSAProblem.TestCase> cases) {
        this.inputFormat = inputFormat;
        this.outputFormat = outputFormat;
        this.cases = cases;
    }

    private static final Map<String, DsaProblemSpec> SPECS = new LinkedHashMap<>();

    static {
        add("two-sum", "n target, followed by n integers", "Print the two zero-based indices in ascending order.",
                "4 9\n2 7 11 15", "0 1", "3 6\n3 2 4", "1 2", "2 6\n3 3", "0 1");
        add("best-time-stock", "n, followed by n daily prices", "Print the maximum achievable profit.",
                "6\n7 1 5 3 6 4", "5", "5\n7 6 4 3 1", "0");
        add("max-subarray", "n, followed by n integers", "Print the largest contiguous-subarray sum.",
                "9\n-2 1 -3 4 -1 2 1 -5 4", "6", "5\n5 4 -1 7 8", "23");
        add("contains-duplicate", "n, followed by n integers", "Print true if a value occurs more than once; otherwise false.",
                "4\n1 2 3 1", "true", "4\n1 2 3 4", "false");
        add("product-array", "n, followed by n integers", "Print the product-except-self values, space separated.",
                "4\n1 2 3 4", "24 12 8 6", "3\n-1 1 0", "0 0 -1");
        add("max-product-subarray", "n, followed by n integers", "Print the maximum product of a non-empty contiguous subarray.",
                "4\n2 3 -2 4", "6", "3\n-2 0 -1", "0");
        add("find-min-rotated-sorted", "n, followed by n distinct rotated sorted integers", "Print the minimum value.",
                "7\n4 5 6 7 0 1 2", "0", "5\n3 4 5 1 2", "1");
        add("search-rotated-sorted", "n target, followed by n distinct rotated sorted integers", "Print the zero-based index, or -1 when absent.",
                "7 0\n4 5 6 7 0 1 2", "4", "7 3\n4 5 6 7 0 1 2", "-1");
        add("3sum", "n, followed by n integers", "Print each unique zero-sum triplet on its own line, sorted internally and lexicographically.",
                "6\n-1 0 1 2 -1 -4", "-1 -1 2\n-1 0 1", "3\n0 0 0", "0 0 0");
        add("container-most-water", "n, followed by n non-negative heights", "Print the maximum water area.",
                "9\n1 8 6 2 5 4 8 3 7", "49", "2\n1 1", "1");
        add("next-permutation", "n, followed by n integers", "Print the next lexicographic permutation; wrap to the first permutation if needed.",
                "3\n1 2 3", "1 3 2", "3\n3 2 1", "1 2 3");
        add("merge-intervals", "n, followed by n start/end pairs", "Print merged intervals, one pair per line, ordered by start.",
                "4\n1 3\n2 6\n8 10\n15 18", "1 6\n8 10\n15 18", "2\n1 4\n4 5", "1 5");
        add("set-matrix-zeroes", "rows columns, followed by the matrix row by row", "Print the resulting matrix, one row per line.",
                "3 3\n1 1 1\n1 0 1\n1 1 1", "1 0 1\n0 0 0\n1 0 1", "2 3\n0 1 2\n3 4 5", "0 0 0\n0 4 5");
        add("rotate-image", "n, followed by an n by n matrix", "Print the matrix rotated 90 degrees clockwise, one row per line.",
                "3\n1 2 3\n4 5 6\n7 8 9", "7 4 1\n8 5 2\n9 6 3", "2\n1 2\n3 4", "3 1\n4 2");
        add("spiral-matrix", "rows columns, followed by the matrix row by row", "Print values in clockwise spiral order.",
                "3 3\n1 2 3\n4 5 6\n7 8 9", "1 2 3 6 9 8 7 4 5", "2 4\n1 2 3 4\n5 6 7 8", "1 2 3 4 8 7 6 5");

        add("reverse-list", "n, followed by n linked-list values", "Print the reversed list values, space separated.",
                "5\n1 2 3 4 5", "5 4 3 2 1", "2\n1 2", "2 1");
        add("detect-cycle", "n pos, followed by n values; pos is the zero-based node joined to the tail, or -1", "Print true when a cycle exists; otherwise false.",
                "4 1\n3 2 0 -4", "true", "1 -1\n1", "false");
        add("merge-two-sorted-lists", "n m, followed by n values and then m sorted values", "Print the merged sorted values.",
                "3 3\n1 2 4\n1 3 4", "1 1 2 3 4 4", "0 2\n\n0 1", "0 1");
        add("remove-nth-node", "n k, followed by n values; k is counted from the end", "Print the remaining values, or EMPTY when the list is empty.",
                "5 2\n1 2 3 4 5", "1 2 3 5", "1 1\n9", "EMPTY");
        add("add-two-numbers", "n, n reversed-order digits, m, then m reversed-order digits", "Print the sum digits in reversed order.",
                "3\n2 4 3\n3\n5 6 4", "7 0 8", "1\n0\n1\n0", "0");
        add("intersection-two-lists", "prefixA prefixB shared, then each list's unique prefix and the shared suffix", "Print the first shared value, or -1 if the lists do not intersect.",
                "2 1 2\n4 1\n5\n8 4", "8", "2 2 0\n1 2\n3 4", "-1");
        add("palindrome-linked-list", "n, followed by n linked-list values", "Print true if the values read the same in both directions; otherwise false.",
                "4\n1 2 2 1", "true", "3\n1 2 3", "false");

        add("max-depth", "n, followed by n level-order tree tokens; use # for a missing child", "Print the tree's maximum depth.",
                "7\n3 9 20 # # 15 7", "3", "1\n1", "1");
        add("validate-bst", "n, followed by n level-order tree tokens; use # for a missing child", "Print true if the tree is a valid binary search tree; otherwise false.",
                "5\n2 1 3 # #", "true", "7\n5 1 4 # # 3 6", "false");
        add("invert-binary-tree", "n, followed by n level-order tree tokens; use # for a missing child", "Print the inverted tree in level order, omitting trailing # tokens.",
                "7\n4 2 7 1 3 6 9", "4 7 2 9 6 3 1", "3\n2 1 3", "2 3 1");
        add("binary-tree-level-order", "n, followed by n level-order tree tokens; use # for a missing child", "Print node values in breadth-first order on one line.",
                "7\n3 9 20 # # 15 7", "3 9 20 15 7", "3\n1 2 3", "1 2 3");
        add("lowest-common-ancestor", "n p q, followed by n level-order tokens for a BST; use # for a missing child", "Print the value of the lowest common ancestor of p and q.",
                "11 2 8\n6 2 8 0 4 7 9 # # 3 5", "6", "7 2 4\n6 2 8 0 4 7 9", "2");
        add("subtree-of-another-tree", "n m, followed by n level-order tokens for the main tree and m tokens for the candidate subtree; use # for missing children", "Print true if the second tree is a subtree of the first; otherwise false.",
                "7 3\n3 4 5 1 2 # #\n4 1 2", "true", "3 1\n1 2 3\n4", "false");
        add("construct-binary-tree", "n, followed by n preorder values and then n inorder values", "Print the constructed tree in level order.",
                "5\n3 9 20 15 7\n9 3 15 20 7", "3 9 20 15 7", "1\n1\n1", "1");
        add("path-sum", "target, n, then n level-order tree tokens; use # for a missing child", "Print true if a root-to-leaf path sums to target; otherwise false.",
                "22 9\n5 4 8 11 # 13 4 7 2 # # # 1", "true", "5 3\n1 2 3", "false");

        add("clone-graph", "n m followed by m undirected edges (node labels are 1..n)", "Print one sorted adjacency row per node: node label followed by its sorted neighbors.",
                "4 3\n1 2\n2 3\n3 4", "1 2\n2 1 3\n3 2 4\n4 3", "1 0", "1");
        add("course-schedule", "n m followed by m prerequisite pairs course prerequisite", "Print true if all courses can be completed; otherwise false.",
                "2 1\n1 0", "true", "2 2\n1 0\n0 1", "false");
        add("number-of-islands", "rows columns followed by a grid of 0/1 cells", "Print the number of four-directionally connected islands.",
                "4 5\n1 1 1 1 0\n1 1 0 1 0\n1 1 0 0 0\n0 0 0 0 0", "1", "3 3\n1 1 0\n0 1 0\n0 0 1", "2");

        add("climbing-stairs", "n, the number of steps", "Print the number of distinct one-step/two-step climbs.",
                "5", "8", "1", "1");
        add("coin-change", "amount coinCount, followed by coinCount denominations", "Print the minimum number of coins, or -1 if the amount cannot be made.",
                "11 3\n1 2 5", "3", "3 2\n2 4", "-1");
        add("longest-increasing-subsequence", "n, followed by n integers", "Print the length of the longest strictly increasing subsequence.",
                "8\n10 9 2 5 3 7 101 18", "4", "4\n0 1 0 3", "3");

        add("longest-substring", "One non-empty string without spaces", "Print the length of its longest substring without repeated characters.",
                "abcabcbb", "3", "bbbbb", "1");
        add("longest-palindromic-substring", "One non-empty string without spaces", "Print the longest palindromic substring; choose the leftmost answer when lengths tie.",
                "babad", "bab", "cbbd", "bb");
        add("valid-parentheses", "One string containing only bracket characters", "Print true if every bracket is correctly matched and nested; otherwise false.",
                "()[]{}", "true", "(]", "false");
        add("queue-using-stacks", "q followed by q operations: push x, pop, peek, or empty", "For pop/peek print the value; for empty print true or false. Print one result per query.",
                "7\npush 1\npush 2\npeek\npop\nempty\npop\nempty", "1\n1\nfalse\n2\ntrue", "3\npush 5\npop\nempty", "5\ntrue");

        add("merge-sort", "n, followed by n integers", "Print the values in ascending order.",
                "6\n5 2 3 1 4 2", "1 2 2 3 4 5", "1\n-3", "-3");
        add("quick-sort", "n, followed by n integers", "Print the values in ascending order.",
                "6\n5 2 3 1 4 2", "1 2 2 3 4 5", "4\n9 -1 4 0", "-1 0 4 9");
        add("subsets", "n, followed by n distinct integers", "Print subsets in lexicographic order, one per line; print - for the empty subset.",
                "2\n1 2", "-\n1\n1 2\n2", "1\n0", "-\n0");
        add("permutations", "n, followed by n distinct integers", "Print every permutation on its own line in lexicographic order.",
                "3\n1 2 3", "1 2 3\n1 3 2\n2 1 3\n2 3 1\n3 1 2\n3 2 1", "2\n0 1", "0 1\n1 0");
        add("jump-game", "n, followed by n non-negative maximum jump lengths", "Print true if the last index is reachable; otherwise false.",
                "5\n2 3 1 1 4", "true", "5\n3 2 1 0 4", "false");
        add("binary-search", "n target, followed by n sorted integers", "Print the target's zero-based index, or -1 if absent.",
                "6 9\n-1 0 3 5 9 12", "4", "6 2\n-1 0 3 5 9 12", "-1");
        add("number-of-1-bits", "One non-negative 32-bit integer", "Print the number of set bits in its binary representation.",
                "11", "3", "0", "0");
    }

    private static void add(String id, String inputFormat, String outputFormat, String... inputOutputPairs) {
        List<DSAProblem.TestCase> cases = new ArrayList<>();
        for (int i = 0; i < inputOutputPairs.length; i += 2) {
            cases.add(new DSAProblem.TestCase(
                    inputOutputPairs[i], inputOutputPairs[i + 1],
                    i == 0 ? "Example input" : "Additional judge case", i == 0));
        }
        SPECS.put(id, new DsaProblemSpec(inputFormat, outputFormat, cases));
    }

    public static DsaProblemSpec get(String problemId) {
        return SPECS.get(problemId);
    }

    public static int size() {
        return SPECS.size();
    }

    public List<DSAProblem.TestCase> getCases() {
        return new ArrayList<>(cases);
    }
}
