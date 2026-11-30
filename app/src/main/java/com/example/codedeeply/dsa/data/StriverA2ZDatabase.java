package com.example.codedeeply.dsa.data;

import android.util.Log;
import android.widget.Toast;

import com.example.codedeeply.R;
import com.example.codedeeply.dsa.models.DSAProblem;
import com.example.codedeeply.dsa.models.DSAProblem.Solution;
import com.example.codedeeply.dsa.models.DSAProblem.TestCase;

import java.util.*;

public class StriverA2ZDatabase {

    private static StriverA2ZDatabase instance;
    private Map<String, DSAProblem> problems = new LinkedHashMap<>();
    private Map<String, List<DSAProblem>> problemsByTopic = new LinkedHashMap<>();

    private StriverA2ZDatabase() {
        initializeDatabase();
    }

    public static synchronized StriverA2ZDatabase getInstance() {
        if (instance == null) {
            instance = new StriverA2ZDatabase();
        }
        return instance;
    }

    public void testDatabase() {
        Log.d("StriverDB", "=== TEST DATABASE ===");

        // Test 1: Check if maps are initialized
        Log.d("StriverDB", "problems map size: " + problems.size());
        Log.d("StriverDB", "problemsByTopic map size: " + problemsByTopic.size());

        // Test 2: Check if arrays topic exists
        if (problemsByTopic.containsKey("arrays")) {
            List<DSAProblem> arrayProblems = problemsByTopic.get("arrays");
            Log.d("StriverDB", "Found 'arrays' topic with " + arrayProblems.size() + " problems");

            for (DSAProblem p : arrayProblems) {
                Log.d("StriverDB", "  - " + p.getTitle() + " (ID: " + p.getId() + ")");
            }
        } else {
            Log.d("StriverDB", "ERROR: 'arrays' topic NOT FOUND in problemsByTopic!");

            // List all available topics
            Log.d("StriverDB", "Available topics:");
            for (String topic : problemsByTopic.keySet()) {
                Log.d("StriverDB", "  - " + topic);
            }
        }

        // Test 3: Check if constructor was called
        Log.d("StriverDB", "Constructor called, initializeDatabase() should have run");
    }
    private DSAProblem createTwoSumProblem() {
        DSAProblem problem = new DSAProblem("two-sum", "Two Sum", "Easy", "arrays");
        problem.setDescription("Given an array of integers nums and an integer target, return indices of the two numbers such that they add up to target.\n\n" +
            "You may assume that each input would have exactly one solution, and you may not use the same element twice.\n\n" +
            "Example 1:\nInput: nums = [2,7,11,15], target = 9\nOutput: [0,1]\n\n" +
            "Constraints:\n• 2 <= nums.length <= 10^4\n• -10^9 <= nums[i] <= 10^9\n• -10^9 <= target <= 10^9");
        problem.setAcceptanceRate(45.7);
        problem.addTag("Hash Table");
        problem.addTag("Two Pointers");
        problem.addCompany("Google");
        problem.addCompany("Amazon");
        problem.addCompany("Facebook");
        problem.setFrequency(0.95);

        // Add test cases
        problem.addTestCase(new TestCase(
            "nums = [2,7,11,15], target = 9",
            "[0,1]",
            "2 + 7 = 9",
            true
        ));
        problem.addTestCase(new TestCase(
            "nums = [3,2,4], target = 6",
            "[1,2]",
            "2 + 4 = 6",
            true
        ));
        problem.addTestCase(new TestCase(
            "nums = [3,3], target = 6",
            "[0,1]",
            "The two equal values are at different indices.",
            true
        ));

        // Add solution
        Solution solution = new Solution();
        solution.setLanguage("Java");
        solution.setCode("class Solution {\n" +
            "    public int[] twoSum(int[] nums, int target) {\n" +
            "        Map<Integer, Integer> map = new HashMap<>();\n" +
            "        for (int i = 0; i < nums.length; i++) {\n" +
            "            int complement = target - nums[i];\n" +
            "            if (map.containsKey(complement)) {\n" +
            "                return new int[]{map.get(complement), i};\n" +
            "            }\n" +
            "            map.put(nums[i], i);\n" +
            "        }\n" +
            "        return new int[]{};\n" +
            "    }\n" +
            "}");
        solution.setTimeComplexity("O(n)");
        solution.setSpaceComplexity("O(n)");
        solution.setExplanation("Use hash map to store numbers and indices.");
        problem.addSolution(solution);

        return problem;
    }

    private DSAProblem createBestTimeStockProblem() {
        DSAProblem problem = new DSAProblem("best-time-stock", "Best Time to Buy and Sell Stock", "Easy", "arrays");
        problem.setDescription("You are given an array prices where prices[i] is the price of a given stock on the ith day.\n\n" +
            "You want to maximize your profit by choosing a single day to buy one stock and choosing a different day in the future to sell that stock.\n\n" +
            "Return the maximum profit you can achieve from this transaction.\n\n" +
            "Example 1:\nInput: prices = [7,1,5,3,6,4]\nOutput: 5");
        problem.setAcceptanceRate(52.3);
        problem.addTag("Dynamic Programming");
        problem.addTag("Array");
        problem.addCompany("Amazon");
        problem.addCompany("Microsoft");
        return problem;
    }

    private DSAProblem createMaxSubarrayProblem() {
        DSAProblem problem = new DSAProblem("max-subarray", "Maximum Subarray", "Medium", "arrays");
        problem.setDescription("Given an integer array nums, find the contiguous subarray (containing at least one number) which has the largest sum and return its sum.\n\n" +
            "Example:\nInput: nums = [-2,1,-3,4,-1,2,1,-5,4]\nOutput: 6");
        problem.setAcceptanceRate(48.5);
        problem.addTag("Dynamic Programming");
        problem.addTag("Divide and Conquer");
        return problem;
    }

    private DSAProblem createContainsDuplicateProblem() {
        DSAProblem problem = new DSAProblem("contains-duplicate", "Contains Duplicate", "Easy", "arrays");
        problem.setDescription("Given an integer array nums, return true if any value appears at least twice in the array, and return false if every element is distinct.");
        problem.setAcceptanceRate(55.8);
        problem.addTag("Hash Table");
        problem.addTag("Sorting");
        return problem;
    }

    private DSAProblem createProductArrayProblem() {
        DSAProblem problem = new DSAProblem("product-array", "Product of Array Except Self", "Medium", "arrays");
        problem.setDescription("Given an integer array nums, return an array answer such that answer[i] is equal to the product of all the elements of nums except nums[i].\n\n" +
            "You must write an algorithm that runs in O(n) time and without using the division operation.");
        problem.setAcceptanceRate(62.1);
        problem.addTag("Array");
        problem.addTag("Prefix Sum");
        return problem;
    }
    private void initializeDatabase() {
        createArrayProblems();
        createLinkedListProblems();
        createTreeProblems();
        createGraphProblems();
        createDPProblems();
        createStringProblems();
        createStackQueueProblems();
        createSortingSearchingProblems();
        createRecursionBacktrackingProblems();
        createGreedyProblems();
        createBinarySearchProblems();
        createBitManipulationProblems();
    }
    // ===================== ARRAY PROBLEMS =====================
    private void createArrayProblems() {
        List<DSAProblem> arrayProblems = new ArrayList<>();

        arrayProblems.add(createTwoSumProblem());
        arrayProblems.add(createBestTimeStockProblem());
        arrayProblems.add(createMaxSubarrayProblem());
        arrayProblems.add(createContainsDuplicateProblem());
        arrayProblems.add(createProductArrayProblem());
        arrayProblems.add(createMaxProductSubarrayProblem());
        arrayProblems.add(createFindMinRotatedSortedProblem());
        arrayProblems.add(createSearchRotatedSortedProblem());
        arrayProblems.add(createThreeSumProblem());
        arrayProblems.add(createContainerMostWaterProblem());
        arrayProblems.add(createNextPermutationProblem());
        arrayProblems.add(createMergeIntervalsProblem());
        arrayProblems.add(createSetMatrixZeroesProblem());
        arrayProblems.add(createRotateImageProblem());
        arrayProblems.add(createSpiralMatrixProblem());

        problemsByTopic.put("arrays", arrayProblems);

        // Add to main problems map
        for (DSAProblem problem : arrayProblems) {
            problems.put(problem.getId(), problem);
            Log.d("StriverDB", "Added array problem: " + problem.getTitle() + " (ID: " + problem.getId() + ", Topic: " + problem.getTopicId() + ")");
        }
    }

    private DSAProblem createMaxProductSubarrayProblem() {
        DSAProblem problem = new DSAProblem("max-product-subarray", "Maximum Product Subarray", "Medium", "arrays");
        problem.setDescription("Given an integer array nums, find a contiguous non-empty subarray within the array that has the largest product, and return the product.");
        problem.setAcceptanceRate(34.2);
        problem.addTag("Dynamic Programming");
        return problem;
    }

    private DSAProblem createFindMinRotatedSortedProblem() {
        DSAProblem problem = new DSAProblem("find-min-rotated-sorted", "Find Minimum in Rotated Sorted Array", "Medium", "arrays");
        problem.setDescription("Suppose an array of length n sorted in ascending order is rotated between 1 and n times. Given the sorted rotated array nums of unique elements, return the minimum element of this array.\n\n" +
            "You must write an algorithm that runs in O(log n) time.");
        problem.setAcceptanceRate(46.8);
        problem.addTag("Binary Search");
        return problem;
    }
    public void debugDatabase() {
        Log.d("StriverDB", "=== DATABASE DEBUG ===");
        Log.d("StriverDB", "Total problems in map: " + problems.size());
        Log.d("StriverDB", "Topics in problemsByTopic: " + problemsByTopic.size());

        for (Map.Entry<String, List<DSAProblem>> entry : problemsByTopic.entrySet()) {
            Log.d("StriverDB", "Topic '" + entry.getKey() + "' has " +
                entry.getValue().size() + " problems");
        }

        // Print first few problems
        int count = 0;
        for (DSAProblem problem : problems.values()) {
            if (count++ < 5) {
                Log.d("StriverDB", "Problem: " + problem.getTitle() +
                    ", ID: " + problem.getId() +
                    ", Topic: " + problem.getTopicId());
            }
        }
    }
    private DSAProblem createSearchRotatedSortedProblem() {
        DSAProblem problem = new DSAProblem("search-rotated-sorted", "Search in Rotated Sorted Array", "Medium", "arrays");
        problem.setDescription("There is an integer array nums sorted in ascending order (with distinct values).\n\n" +
            "Given the array nums after the possible rotation and an integer target, return the index of target if it is in nums, or -1 if it is not in nums.\n\n" +
            "You must write an algorithm with O(log n) runtime complexity.");
        problem.setAcceptanceRate(37.6);
        problem.addTag("Binary Search");
        return problem;
    }

    private DSAProblem createThreeSumProblem() {
        DSAProblem problem = new DSAProblem("3sum", "3Sum", "Medium", "arrays");
        problem.setDescription("Given an integer array nums, return all the triplets [nums[i], nums[j], nums[k]] such that i != j, i != k, and j != k, and nums[i] + nums[j] + nums[k] == 0.\n\n" +
            "Notice that the solution set must not contain duplicate triplets.");
        problem.setAcceptanceRate(29.2);
        problem.addTag("Two Pointers");
        problem.addTag("Sorting");
        return problem;
    }

    private DSAProblem createContainerMostWaterProblem() {
        DSAProblem problem = new DSAProblem("container-most-water", "Container With Most Water", "Medium", "arrays");
        problem.setDescription("You are given an integer array height of length n. There are n vertical lines drawn such that the two endpoints of the ith line are (i, 0) and (i, height[i]).\n\n" +
            "Find two lines that together with the x-axis form a container, such that the container contains the most water.");
        problem.setAcceptanceRate(53.4);
        problem.addTag("Two Pointers");
        return problem;
    }

    private DSAProblem createNextPermutationProblem() {
        DSAProblem problem = new DSAProblem("next-permutation", "Next Permutation", "Medium", "arrays");
        problem.setDescription("A permutation of an array of integers is an arrangement of its members into a sequence or linear order.\n\n" +
            "The next permutation of an array of integers is the next lexicographically greater permutation of its integer.");
        problem.setAcceptanceRate(35.6);
        problem.addTag("Array");
        problem.addTag("Two Pointers");
        return problem;
    }

    private DSAProblem createMergeIntervalsProblem() {
        DSAProblem problem = new DSAProblem("merge-intervals", "Merge Intervals", "Medium", "arrays");
        problem.setDescription("Given an array of intervals where intervals[i] = [starti, endi], merge all overlapping intervals, " +
            "and return an array of the non-overlapping intervals that cover all the intervals in the input.");
        problem.setAcceptanceRate(42.8);
        problem.addTag("Array");
        problem.addTag("Sorting");
        return problem;
    }

    private DSAProblem createSetMatrixZeroesProblem() {
        DSAProblem problem = new DSAProblem("set-matrix-zeroes", "Set Matrix Zeroes", "Medium", "arrays");
        problem.setDescription("Given an m x n integer matrix matrix, if an element is 0, set its entire row and column to 0's.\n\n" +
            "You must do it in place.");
        problem.setAcceptanceRate(47.2);
        problem.addTag("Array");
        problem.addTag("Hash Table");
        return problem;
    }

    private DSAProblem createRotateImageProblem() {
        DSAProblem problem = new DSAProblem("rotate-image", "Rotate Image", "Medium", "arrays");
        problem.setDescription("You are given an n x n 2D matrix representing an image, rotate the image by 90 degrees (clockwise).\n\n" +
            "You have to rotate the image in-place, which means you have to modify the input 2D matrix directly.");
        problem.setAcceptanceRate(65.3);
        problem.addTag("Array");
        return problem;
    }

    private DSAProblem createSpiralMatrixProblem() {
        DSAProblem problem = new DSAProblem("spiral-matrix", "Spiral Matrix", "Medium", "arrays");
        problem.setDescription("Given an m x n matrix, return all elements of the matrix in spiral order.");
        problem.setAcceptanceRate(38.7);
        problem.addTag("Array");
        problem.addTag("Matrix");
        return problem;
    }

    // ===================== LINKED LIST PROBLEMS =====================
    private void createLinkedListProblems() {
        List<DSAProblem> linkedListProblems = new ArrayList<>();

        linkedListProblems.add(createReverseListProblem());
        linkedListProblems.add(createDetectCycleProblem());
        linkedListProblems.add(createMergeTwoSortedListsProblem());
        linkedListProblems.add(createRemoveNthNodeProblem());
        linkedListProblems.add(createAddTwoNumbersProblem());
        linkedListProblems.add(createIntersectionTwoListsProblem());
        linkedListProblems.add(createPalindromeLinkedListProblem());

        problemsByTopic.put("linkedlists", linkedListProblems);

        for (DSAProblem problem : linkedListProblems) {
            problems.put(problem.getId(), problem);
        }
    }

    private DSAProblem createReverseListProblem() {
        DSAProblem problem = new DSAProblem("reverse-list", "Reverse Linked List", "Easy", "linkedlists");
        problem.setDescription("Given the head of a singly linked list, reverse the list, and return the reversed list.");
        problem.setAcceptanceRate(68.9);
        problem.addTag("Linked List");
        problem.addTag("Recursion");
        return problem;
    }

    private DSAProblem createDetectCycleProblem() {
        DSAProblem problem = new DSAProblem("detect-cycle", "Linked List Cycle", "Easy", "linkedlists");
        problem.setDescription("Given head, the head of a linked list, determine if the linked list has a cycle in it.");
        problem.setAcceptanceRate(45.2);
        problem.addTag("Two Pointers");
        problem.addTag("Hash Table");
        return problem;
    }

    private DSAProblem createMergeTwoSortedListsProblem() {
        DSAProblem problem = new DSAProblem("merge-two-sorted-lists", "Merge Two Sorted Lists", "Easy", "linkedlists");
        problem.setDescription("You are given the heads of two sorted linked lists list1 and list2.\n\n" +
            "Merge the two lists in a one sorted list. The list should be made by splicing together the nodes of the first two lists.");
        problem.setAcceptanceRate(55.6);
        problem.addTag("Linked List");
        problem.addTag("Recursion");
        return problem;
    }

    private DSAProblem createRemoveNthNodeProblem() {
        DSAProblem problem = new DSAProblem("remove-nth-node", "Remove Nth Node From End of List", "Medium", "linkedlists");
        problem.setDescription("Given the head of a linked list, remove the nth node from the end of the list and return its head.");
        problem.setAcceptanceRate(38.9);
        problem.addTag("Linked List");
        problem.addTag("Two Pointers");
        return problem;
    }

    private DSAProblem createAddTwoNumbersProblem() {
        DSAProblem problem = new DSAProblem("add-two-numbers", "Add Two Numbers", "Medium", "linkedlists");
        problem.setDescription("You are given two non-empty linked lists representing two non-negative integers. " +
            "The digits are stored in reverse order, and each of their nodes contains a single digit. " +
            "Add the two numbers and return the sum as a linked list.");
        problem.setAcceptanceRate(36.5);
        problem.addTag("Linked List");
        problem.addTag("Math");
        return problem;
    }

    private DSAProblem createIntersectionTwoListsProblem() {
        DSAProblem problem = new DSAProblem("intersection-two-lists", "Intersection of Two Linked Lists", "Easy", "linkedlists");
        problem.setDescription("Given the heads of two singly linked-lists headA and headB, return the node at which the two lists intersect. " +
            "If the two linked lists have no intersection at all, return null.");
        problem.setAcceptanceRate(44.3);
        problem.addTag("Linked List");
        problem.addTag("Two Pointers");
        return problem;
    }

    private DSAProblem createPalindromeLinkedListProblem() {
        DSAProblem problem = new DSAProblem("palindrome-linked-list", "Palindrome Linked List", "Easy", "linkedlists");
        problem.setDescription("Given the head of a singly linked list, return true if it is a palindrome or false otherwise.");
        problem.setAcceptanceRate(42.7);
        problem.addTag("Linked List");
        problem.addTag("Two Pointers");
        return problem;
    }

    // ===================== TREE PROBLEMS =====================
    private void createTreeProblems() {
        List<DSAProblem> treeProblems = new ArrayList<>();

        treeProblems.add(createMaxDepthProblem());
        treeProblems.add(createValidateBSTProblem());
        treeProblems.add(createInvertBinaryTreeProblem());
        treeProblems.add(createLevelOrderProblem());
        treeProblems.add(createLCAProblem());
        treeProblems.add(createSubtreeProblem());
        treeProblems.add(createConstructBinaryTreeProblem());
        treeProblems.add(createPathSumProblem());

        problemsByTopic.put("trees", treeProblems);

        for (DSAProblem problem : treeProblems) {
            problems.put(problem.getId(), problem);
        }
    }

    private DSAProblem createMaxDepthProblem() {
        DSAProblem problem = new DSAProblem("max-depth", "Maximum Depth of Binary Tree", "Easy", "trees");
        problem.setDescription("Given the root of a binary tree, return its maximum depth.\n\n" +
            "A binary tree's maximum depth is the number of nodes along the longest path from the root node down to the farthest leaf node.");
        problem.setAcceptanceRate(70.5);
        problem.addTag("Tree");
        problem.addTag("DFS");
        return problem;
    }

    private DSAProblem createValidateBSTProblem() {
        DSAProblem problem = new DSAProblem("validate-bst", "Validate Binary Search Tree", "Medium", "trees");
        problem.setDescription("Given the root of a binary tree, determine if it is a valid binary search tree (BST).\n\n" +
            "A valid BST is defined as:\n• The left subtree of a node contains only nodes with keys less than the node's key.\n" +
            "• The right subtree of a node contains only nodes with keys greater than the node's key.\n" +
            "• Both the left and right subtrees must also be binary search trees.");
        problem.setAcceptanceRate(30.8);
        problem.addTag("Tree");
        problem.addTag("DFS");
        return problem;
    }

    private DSAProblem createInvertBinaryTreeProblem() {
        DSAProblem problem = new DSAProblem("invert-binary-tree", "Invert Binary Tree", "Easy", "trees");
        problem.setDescription("Given the root of a binary tree, invert the tree, and return its root.");
        problem.setAcceptanceRate(69.3);
        problem.addTag("Tree");
        problem.addTag("DFS");
        return problem;
    }

    private DSAProblem createLevelOrderProblem() {
        DSAProblem problem = new DSAProblem("binary-tree-level-order", "Binary Tree Level Order Traversal", "Medium", "trees");
        problem.setDescription("Given the root of a binary tree, return the level order traversal of its nodes' values. " +
            "(i.e., from left to right, level by level).");
        problem.setAcceptanceRate(58.7);
        problem.addTag("Tree");
        problem.addTag("BFS");
        return problem;
    }

    private DSAProblem createLCAProblem() {
        DSAProblem problem = new DSAProblem("lowest-common-ancestor", "Lowest Common Ancestor of BST", "Easy", "trees");
        problem.setDescription("Given a binary search tree (BST), find the lowest common ancestor (LCA) of two given nodes in the BST.");
        problem.setAcceptanceRate(54.2);
        problem.addTag("Tree");
        problem.addTag("BST");
        return problem;
    }

    private DSAProblem createSubtreeProblem() {
        DSAProblem problem = new DSAProblem("subtree-of-another-tree", "Subtree of Another Tree", "Easy", "trees");
        problem.setDescription("Given the roots of two binary trees root and subRoot, return true if there is a subtree of root with the same structure and node values of subRoot and false otherwise.");
        problem.setAcceptanceRate(46.8);
        problem.addTag("Tree");
        problem.addTag("DFS");
        return problem;
    }

    private DSAProblem createConstructBinaryTreeProblem() {
        DSAProblem problem = new DSAProblem("construct-binary-tree", "Construct Binary Tree from Preorder and Inorder Traversal", "Medium", "trees");
        problem.setDescription("Given two integer arrays preorder and inorder where preorder is the preorder traversal of a binary tree and inorder is the inorder traversal of the same tree, construct and return the binary tree.");
        problem.setAcceptanceRate(55.3);
        problem.addTag("Tree");
        problem.addTag("Array");
        return problem;
    }

    private DSAProblem createPathSumProblem() {
        DSAProblem problem = new DSAProblem("path-sum", "Path Sum", "Easy", "trees");
        problem.setDescription("Given the root of a binary tree and an integer targetSum, return true if the tree has a root-to-leaf path such that adding up all the values along the path equals targetSum.");
        problem.setAcceptanceRate(44.9);
        problem.addTag("Tree");
        problem.addTag("DFS");
        return problem;
    }

    // ===================== GRAPH PROBLEMS =====================
    private void createGraphProblems() {
        List<DSAProblem> graphProblems = new ArrayList<>();

        graphProblems.add(createCloneGraphProblem());
        graphProblems.add(createCourseScheduleProblem());
        graphProblems.add(createNumberOfIslandsProblem());

        problemsByTopic.put("graphs", graphProblems);

        for (DSAProblem problem : graphProblems) {
            problems.put(problem.getId(), problem);
        }
    }

    private DSAProblem createCloneGraphProblem() {
        DSAProblem problem = new DSAProblem("clone-graph", "Clone Graph", "Medium", "graphs");
        problem.setDescription("Given a reference of a node in a connected undirected graph.\n\n" +
            "Return a deep copy (clone) of the graph.");
        problem.setAcceptanceRate(42.3);
        problem.addTag("Graph");
        problem.addTag("DFS");
        problem.addTag("BFS");
        return problem;
    }

    private DSAProblem createCourseScheduleProblem() {
        DSAProblem problem = new DSAProblem("course-schedule", "Course Schedule", "Medium", "graphs");
        problem.setDescription("There are a total of numCourses courses you have to take, labeled from 0 to numCourses - 1.\n\n" +
            "You are given an array prerequisites where prerequisites[i] = [ai, bi] indicates that you must take course bi first if you want to take course ai.");
        problem.setAcceptanceRate(44.8);
        problem.addTag("Graph");
        problem.addTag("Topological Sort");
        return problem;
    }

    private DSAProblem createNumberOfIslandsProblem() {
        DSAProblem problem = new DSAProblem("number-of-islands", "Number of Islands", "Medium", "graphs");
        problem.setDescription("Given an m x n 2D binary grid grid which represents a map of '1's (land) and '0's (water), return the number of islands.");
        problem.setAcceptanceRate(52.1);
        problem.addTag("Graph");
        problem.addTag("DFS");
        problem.addTag("BFS");
        return problem;
    }

    // ===================== DYNAMIC PROGRAMMING PROBLEMS =====================
    private void createDPProblems() {
        List<DSAProblem> dpProblems = new ArrayList<>();

        dpProblems.add(createClimbingStairsProblem());
        dpProblems.add(createCoinChangeProblem());
        dpProblems.add(createLongestIncreasingSubsequenceProblem());

        problemsByTopic.put("dp", dpProblems);

        for (DSAProblem problem : dpProblems) {
            problems.put(problem.getId(), problem);
        }
    }

    private DSAProblem createClimbingStairsProblem() {
        DSAProblem problem = new DSAProblem("climbing-stairs", "Climbing Stairs", "Easy", "dp");
        problem.setDescription("You are climbing a staircase. It takes n steps to reach the top.\n\n" +
            "Each time you can either climb 1 or 2 steps. In how many distinct ways can you climb to the top?");
        problem.setAcceptanceRate(49.8);
        problem.addTag("Dynamic Programming");
        problem.addTag("Memoization");
        return problem;
    }

    private DSAProblem createCoinChangeProblem() {
        DSAProblem problem = new DSAProblem("coin-change", "Coin Change", "Medium", "dp");
        problem.setDescription("You are given an integer array coins representing coins of different denominations and an integer amount representing a total amount of money.\n\n" +
            "Return the fewest number of coins that you need to make up that amount.");
        problem.setAcceptanceRate(38.7);
        problem.addTag("Dynamic Programming");
        problem.addTag("Breadth-First Search");
        return problem;
    }

    private DSAProblem createLongestIncreasingSubsequenceProblem() {
        DSAProblem problem = new DSAProblem("longest-increasing-subsequence", "Longest Increasing Subsequence", "Medium", "dp");
        problem.setDescription("Given an integer array nums, return the length of the longest strictly increasing subsequence.");
        problem.setAcceptanceRate(51.3);
        problem.addTag("Dynamic Programming");
        problem.addTag("Binary Search");
        return problem;
    }

    // ===================== STRING PROBLEMS =====================
    private void createStringProblems() {
        List<DSAProblem> stringProblems = new ArrayList<>();

        stringProblems.add(createLongestSubstringProblem());
        stringProblems.add(createLongestPalindromicSubstringProblem());

        problemsByTopic.put("strings", stringProblems);

        for (DSAProblem problem : stringProblems) {
            problems.put(problem.getId(), problem);
        }
    }

    private DSAProblem createLongestSubstringProblem() {
        DSAProblem problem = new DSAProblem("longest-substring", "Longest Substring Without Repeating Characters", "Medium", "strings");
        problem.setDescription("Given a string s, find the length of the longest substring without repeating characters.");
        problem.setAcceptanceRate(33.8);
        problem.addTag("String");
        problem.addTag("Sliding Window");
        return problem;
    }

    private DSAProblem createLongestPalindromicSubstringProblem() {
        DSAProblem problem = new DSAProblem("longest-palindromic-substring", "Longest Palindromic Substring", "Medium", "strings");
        problem.setDescription("Given a string s, return the longest palindromic substring in s.");
        problem.setAcceptanceRate(31.5);
        problem.addTag("String");
        problem.addTag("Dynamic Programming");
        return problem;
    }

    // ===================== STACK & QUEUE PROBLEMS =====================
    private void createStackQueueProblems() {
        List<DSAProblem> stackQueueProblems = new ArrayList<>();

        stackQueueProblems.add(createValidParenthesesProblem());
        stackQueueProblems.add(createQueueUsingStacksProblem());

        problemsByTopic.put("stacks", stackQueueProblems);

        for (DSAProblem problem : stackQueueProblems) {
            problems.put(problem.getId(), problem);
        }
    }

    private DSAProblem createValidParenthesesProblem() {
        DSAProblem problem = new DSAProblem("valid-parentheses", "Valid Parentheses", "Easy", "stacks");
        problem.setDescription("Given a string s containing just the characters '(', ')', '{', '}', '[' and ']', determine if the input string is valid.");
        problem.setAcceptanceRate(40.2);
        problem.addTag("Stack");
        problem.addTag("String");
        return problem;
    }

    private DSAProblem createQueueUsingStacksProblem() {
        DSAProblem problem = new DSAProblem("queue-using-stacks", "Implement Queue using Stacks", "Easy", "stacks");
        problem.setDescription("Implement a first in first out (FIFO) queue using only two stacks.");
        problem.setAcceptanceRate(56.7);
        problem.addTag("Stack");
        problem.addTag("Design");
        return problem;
    }

    // ===================== SORTING & SEARCHING PROBLEMS =====================
    private void createSortingSearchingProblems() {
        List<DSAProblem> sortingProblems = new ArrayList<>();

        sortingProblems.add(createMergeSortProblem());
        sortingProblems.add(createQuickSortProblem());

        problemsByTopic.put("sorting", sortingProblems);

        for (DSAProblem problem : sortingProblems) {
            problems.put(problem.getId(), problem);
        }
    }

    private DSAProblem createMergeSortProblem() {
        DSAProblem problem = new DSAProblem("merge-sort", "Merge Sort", "Medium", "sorting");
        problem.setDescription("Implement merge sort algorithm to sort an array.");
        problem.setAcceptanceRate(65.4);
        problem.addTag("Sorting");
        problem.addTag("Divide and Conquer");
        return problem;
    }

    private DSAProblem createQuickSortProblem() {
        DSAProblem problem = new DSAProblem("quick-sort", "Quick Sort", "Medium", "sorting");
        problem.setDescription("Implement quick sort algorithm to sort an array.");
        problem.setAcceptanceRate(62.8);
        problem.addTag("Sorting");
        problem.addTag("Divide and Conquer");
        return problem;
    }

    // ===================== RECURSION & BACKTRACKING PROBLEMS =====================
    private void createRecursionBacktrackingProblems() {
        List<DSAProblem> recursionProblems = new ArrayList<>();

        recursionProblems.add(createSubsetsProblem());
        recursionProblems.add(createPermutationsProblem());

        problemsByTopic.put("recursion", recursionProblems);

        for (DSAProblem problem : recursionProblems) {
            problems.put(problem.getId(), problem);
        }
    }

    private DSAProblem createSubsetsProblem() {
        DSAProblem problem = new DSAProblem("subsets", "Subsets", "Medium", "recursion");
        problem.setDescription("Given an integer array nums of unique elements, return all possible subsets (the power set).");
        problem.setAcceptanceRate(70.1);
        problem.addTag("Backtracking");
        problem.addTag("Bit Manipulation");
        return problem;
    }

    private DSAProblem createPermutationsProblem() {
        DSAProblem problem = new DSAProblem("permutations", "Permutations", "Medium", "recursion");
        problem.setDescription("Given an array nums of distinct integers, return all the possible permutations.");
        problem.setAcceptanceRate(68.9);
        problem.addTag("Backtracking");
        return problem;
    }

    // ===================== GREEDY PROBLEMS =====================
    private void createGreedyProblems() {
        List<DSAProblem> greedyProblems = new ArrayList<>();

        greedyProblems.add(createJumpGameProblem());

        problemsByTopic.put("greedy", greedyProblems);

        for (DSAProblem problem : greedyProblems) {
            problems.put(problem.getId(), problem);
        }
    }

    private DSAProblem createJumpGameProblem() {
        DSAProblem problem = new DSAProblem("jump-game", "Jump Game", "Medium", "greedy");
        problem.setDescription("You are given an integer array nums. You are initially positioned at the array's first index.\n\n" +
            "Each element in the array represents your maximum jump length at that position.\n\n" +
            "Return true if you can reach the last index, or false otherwise.");
        problem.setAcceptanceRate(38.2);
        problem.addTag("Greedy");
        problem.addTag("Dynamic Programming");
        return problem;
    }

    // ===================== BINARY SEARCH PROBLEMS =====================
    private void createBinarySearchProblems() {
        List<DSAProblem> binarySearchProblems = new ArrayList<>();

        binarySearchProblems.add(createBinarySearchProblem());

        problemsByTopic.put("searching", binarySearchProblems);

        for (DSAProblem problem : binarySearchProblems) {
            problems.put(problem.getId(), problem);
        }
    }

    private DSAProblem createBinarySearchProblem() {
        DSAProblem problem = new DSAProblem("binary-search", "Binary Search", "Easy", "searching");
        problem.setDescription("Given an array of integers nums which is sorted in ascending order, and an integer target, write a function to search target in nums.");
        problem.setAcceptanceRate(54.9);
        problem.addTag("Binary Search");
        return problem;
    }

    // ===================== BIT MANIPULATION PROBLEMS =====================
    private void createBitManipulationProblems() {
        List<DSAProblem> bitProblems = new ArrayList<>();

        bitProblems.add(createNumberOf1BitsProblem());

        problemsByTopic.put("bit", bitProblems);

        for (DSAProblem problem : bitProblems) {
            problems.put(problem.getId(), problem);
        }
    }

    private DSAProblem createNumberOf1BitsProblem() {
        DSAProblem problem = new DSAProblem("number-of-1-bits", "Number of 1 Bits", "Easy", "bit");
        problem.setDescription("Write a function that takes an unsigned integer and returns the number of '1' bits it has (also known as the Hamming weight).");
        problem.setAcceptanceRate(58.3);
        problem.addTag("Bit Manipulation");
        return problem;
    }

    // ===================== PUBLIC METHODS =====================

    public DSAProblem getProblemById(String problemId) {
        return problems.get(problemId);
    }

    public List<DSAProblem> getProblemsByTopic(String topicId) {
        return new ArrayList<>(problemsByTopic.getOrDefault(topicId, new ArrayList<>()));
    }

    public List<DSAProblem> getAllProblems() {
        return new ArrayList<>(problems.values());
    }

    public List<String> getAllProblemIds() {
        return new ArrayList<>(problems.keySet());
    }

    public int getTotalProblemCount() {
        return problems.size();
    }

    public Map<String, Integer> getTopicWiseCount() {
        Map<String, Integer> counts = new HashMap<>();
        for (Map.Entry<String, List<DSAProblem>> entry : problemsByTopic.entrySet()) {
            counts.put(entry.getKey(), entry.getValue().size());
        }
        return counts;
    }
}
