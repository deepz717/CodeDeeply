package com.example.codedeeply.dsa;

import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.codedeeply.R;
import com.example.codedeeply.compiler.PistonApi;
import com.example.codedeeply.compiler.PistonClient;
import com.example.codedeeply.dsa.data.StriverA2ZDatabase;
import com.example.codedeeply.dsa.models.DSAProblem;
import com.example.codedeeply.editor.CodeEditorView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.*;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DSASpecificCompilerActivity extends AppCompatActivity {

    // UI Components
    private Toolbar toolbar;
    private TextView tvProblemTitle, tvProblemDescription;
    private TextView tvMethodSignature, tvTimeComplexity, tvSpaceComplexity;
    private TabLayout tabLayout;
    private CodeEditorView codeEditor;
    private Spinner spinnerLanguage;
    private MaterialButton btnRun, btnSubmit, btnSolution, btnReset, btnTestCases;
    private ProgressBar progressBar;
    private TextView tvOutput, tvTestResults;
    private ScrollView scrollOutput;
    private LinearLayout layoutTestResults;
    private View layoutProblem, layoutCode, layoutOutput;

    // Data
    private DSAProblem problem;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String currentLanguage = "java";
    private String currentCode = "";
    private String problemId;

    // Language configurations
    private Map<String, LanguageConfig> languageConfigs = new HashMap<>();
    private ExecutorService executorService = Executors.newSingleThreadExecutor();

    // Test cases
    private List<DSAProblem.TestCase> testCases = new ArrayList<>();
    private List<TestCaseResult> testResults = new ArrayList<>();

    // Language configuration class
    private static class LanguageConfig {
        String methodSignature;
        String starterCode;
        String fileName;
        String compilerLanguage;

        LanguageConfig(String methodSignature, String starterCode, String fileName, String compilerLanguage) {
            this.methodSignature = methodSignature;
            this.starterCode = starterCode;
            this.fileName = fileName;
            this.compilerLanguage = compilerLanguage;
        }
    }

    // Test case result class
    private static class TestCaseResult {
        String input;
        String expected;
        String actual;
        boolean passed;
        String error;

        TestCaseResult(String input, String expected, String actual, boolean passed, String error) {
            this.input = input;
            this.expected = expected;
            this.actual = actual;
            this.passed = passed;
            this.error = error;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dsa_specific_compiler);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        initializeViews();
        setupToolbar();
        setupLanguageConfigs();
        setupLanguageSpinner();
        setupTabLayout();
        loadProblem();
    }

    @SuppressLint("WrongViewCast")
    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        tvProblemTitle = findViewById(R.id.tvProblemTitle);
        tvProblemDescription = findViewById(R.id.tvProblemDescription);
        tvMethodSignature = findViewById(R.id.tvMethodSignature);
        tvTimeComplexity = findViewById(R.id.tvTimeComplexity);
        tvSpaceComplexity = findViewById(R.id.tvSpaceComplexity);
        tabLayout = findViewById(R.id.tabLayout);
        codeEditor = findViewById(R.id.codeEditor);
        spinnerLanguage = findViewById(R.id.spinnerLanguage);
        btnRun = findViewById(R.id.btnRun);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnSolution = findViewById(R.id.btnSolution);
        btnReset = findViewById(R.id.btnReset);
        btnTestCases = findViewById(R.id.btnTestCases);
        progressBar = findViewById(R.id.progressBar);
        tvOutput = findViewById(R.id.tvOutput);
        tvTestResults = findViewById(R.id.tvTestResults);
        scrollOutput = findViewById(R.id.scrollOutput);
        layoutTestResults = findViewById(R.id.layoutTestResults);

        layoutProblem = findViewById(R.id.layoutProblem);
        layoutCode = findViewById(R.id.layoutCode);
        layoutOutput = findViewById(R.id.layoutOutput);

        // Button listeners
        btnRun.setOnClickListener(v -> runCode());
        btnSubmit.setOnClickListener(v -> submitCode());
        btnSolution.setOnClickListener(v -> showSolutions());
        btnReset.setOnClickListener(v -> resetCode());
        btnTestCases.setOnClickListener(v -> showTestCases());

        // Code editor text change listener
        if (codeEditor != null) {
            codeEditor.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

                @Override
                public void afterTextChanged(Editable s) {
                    currentCode = s.toString();
                }
            });
        }
    }
    // Add this method to DSASpecificCompilerActivity.java
    private void loadProblemData() {
        if (problemId == null) {
            Toast.makeText(this, "No problem selected", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        // Try to load from Striver's database first
        StriverA2ZDatabase striverDB = StriverA2ZDatabase.getInstance();
        DSAProblem loadedProblem = striverDB.getProblemById(problemId);

        if (loadedProblem != null) {
            problem = loadedProblem;
            updateProblemUI();
            loadStarterCode();
            loadTestCasesFromProblem();
            progressBar.setVisibility(View.GONE);
        } else {
            // Fallback to Firestore or create sample
            loadFromFirestoreOrCreate();
        }
    }

    private void loadFromFirestoreOrCreate() {
        if (db == null) {
            db = FirebaseFirestore.getInstance();
        }

        db.collection("dsa_problems").document(problemId)
            .get()
            .addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    problem = documentSnapshot.toObject(DSAProblem.class);
                    if (problem != null) {
                        updateProblemUI();
                        loadStarterCode();
                        loadTestCasesFromProblem();
                    } else {
                        createStriverProblem();
                    }
                } else {
                    createStriverProblem();
                }
                progressBar.setVisibility(View.GONE);
            })
            .addOnFailureListener(e -> {
                createStriverProblem();
                progressBar.setVisibility(View.GONE);
            });
    }

    private void createStriverProblem() {
        // Create Striver's A2Z problem based on ID
        problem = createStriverProblemById(problemId);
        updateProblemUI();
        loadStarterCode();
        loadTestCasesFromProblem();
    }

    private DSAProblem createStriverProblemById(String problemId) {
        switch (problemId) {
            // ARRAY PROBLEMS
            case "two-sum":
                return createTwoSumProblem();
            case "best-time-stock":
                return createBestTimeStockProblem();
            case "max-subarray":
                return createMaxSubarrayProblem();
            case "contains-duplicate":
                return createContainsDuplicateProblem();
            case "product-array":
                return createProductArrayProblem();
            case "max-product-subarray":
                return createMaxProductSubarrayProblem();
            case "find-min-rotated-sorted":
                return createFindMinRotatedSortedProblem();
            case "search-rotated-sorted":
                return createSearchRotatedSortedProblem();
            case "3sum":
                return createThreeSumProblem();
            case "container-most-water":
                return createContainerMostWaterProblem();
            case "next-permutation":
                return createNextPermutationProblem();
            case "merge-intervals":
                return createMergeIntervalsProblem();
            case "set-matrix-zeroes":
                return createSetMatrixZeroesProblem();
            case "rotate-image":
                return createRotateImageProblem();
            case "spiral-matrix":
                return createSpiralMatrixProblem();

            // LINKED LIST PROBLEMS
            case "reverse-list":
                return createReverseListProblem();
            case "detect-cycle":
                return createDetectCycleProblem();
            case "merge-two-sorted-lists":
                return createMergeTwoSortedListsProblem();
            case "remove-nth-node":
                return createRemoveNthNodeProblem();
            case "add-two-numbers":
                return createAddTwoNumbersProblem();
            case "intersection-two-lists":
                return createIntersectionTwoListsProblem();
            case "palindrome-linked-list":
                return createPalindromeLinkedListProblem();

            // TREE PROBLEMS
            case "max-depth":
                return createMaxDepthProblem();
            case "validate-bst":
                return createValidateBSTProblem();
            case "invert-binary-tree":
                return createInvertBinaryTreeProblem();
            case "binary-tree-level-order":
                return createLevelOrderProblem();
            case "lowest-common-ancestor":
                return createLCAProblem();
            case "subtree-of-another-tree":
                return createSubtreeProblem();
            case "construct-binary-tree":
                return createConstructBinaryTreeProblem();
            case "path-sum":
                return createPathSumProblem();

            default:
                return createTwoSumProblem(); // Default fallback
        }
    }
    // Add these to complete all Striver's A2Z problems
    private DSAProblem createSetMatrixZeroesProblem() {
        return createPlaceholderProblem("Set Matrix Zeroes", "Medium", "arrays");
    }

    private DSAProblem createRotateImageProblem() {
        return createPlaceholderProblem("Rotate Image", "Medium", "arrays");
    }

    private DSAProblem createSpiralMatrixProblem() {
        return createPlaceholderProblem("Spiral Matrix", "Medium", "arrays");
    }

    private DSAProblem createRemoveNthNodeProblem() {
        return createPlaceholderProblem("Remove Nth Node From End of List", "Medium", "linkedlists");
    }

    private DSAProblem createAddTwoNumbersProblem() {
        return createPlaceholderProblem("Add Two Numbers", "Medium", "linkedlists");
    }

    private DSAProblem createIntersectionTwoListsProblem() {
        return createPlaceholderProblem("Intersection of Two Linked Lists", "Easy", "linkedlists");
    }

    private DSAProblem createPalindromeLinkedListProblem() {
        return createPlaceholderProblem("Palindrome Linked List", "Easy", "linkedlists");
    }

    private DSAProblem createInvertBinaryTreeProblem() {
        return createPlaceholderProblem("Invert Binary Tree", "Easy", "trees");
    }

    private DSAProblem createLevelOrderProblem() {
        return createPlaceholderProblem("Binary Tree Level Order Traversal", "Medium", "trees");
    }

    private DSAProblem createLCAProblem() {
        return createPlaceholderProblem("Lowest Common Ancestor of BST", "Easy", "trees");
    }

    private DSAProblem createSubtreeProblem() {
        return createPlaceholderProblem("Subtree of Another Tree", "Easy", "trees");
    }

    private DSAProblem createConstructBinaryTreeProblem() {
        return createPlaceholderProblem("Construct Binary Tree from Preorder and Inorder", "Medium", "trees");
    }

    private DSAProblem createPathSumProblem() {
        return createPlaceholderProblem("Path Sum", "Easy", "trees");
    }
    private void loadProblem() {
        problemId = getIntent().getStringExtra("problemId");
        if (problemId == null) {
            // Create sample problem for demo
            createStriverProblem();
            updateProblemUI();
            updateMethodSignature();
            loadStarterCode();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        // Load from Striver's database
        loadProblemData();
    }
    private void loadTestCasesFromProblem() {
        if (problem != null && problem.getTestCases() != null) {
            testCases.clear();
            testCases.addAll(problem.getTestCases());
        }
    }

    private void updateProblemUI() {
        if (problem == null) return;

        tvProblemTitle.setText(problem.getTitle());
        tvProblemDescription.setText(problem.getDescription());

        // Set complexity info from problem
        if (problem.getSolutions() != null && !problem.getSolutions().isEmpty()) {
            DSAProblem.Solution optimalSolution = problem.getOptimalSolution();
            if (optimalSolution != null) {
                tvTimeComplexity.setText("Time: " + optimalSolution.getTimeComplexity());
                tvSpaceComplexity.setText("Space: " + optimalSolution.getSpaceComplexity());
            }
        }
    }
    // Add these methods to your DSASpecificCompilerActivity or create a separate StriverProblemFactory class

// ===================== ARRAY PROBLEMS =====================

    private DSAProblem createBestTimeStockProblem() {
        DSAProblem problem = new DSAProblem("best-time-stock", "Best Time to Buy and Sell Stock", "Easy", "arrays");
        problem.setDescription("You are given an array prices where prices[i] is the price of a given stock on the ith day.\n\n" +
            "You want to maximize your profit by choosing a single day to buy one stock and choosing a different day in the future to sell that stock.\n\n" +
            "Return the maximum profit you can achieve from this transaction. If you cannot achieve any profit, return 0.\n\n" +
            "Example 1:\n" +
            "Input: prices = [7,1,5,3,6,4]\n" +
            "Output: 5\n" +
            "Explanation: Buy on day 2 (price = 1) and sell on day 5 (price = 6), profit = 6-1 = 5.\n\n" +
            "Example 2:\n" +
            "Input: prices = [7,6,4,3,1]\n" +
            "Output: 0\n" +
            "Explanation: In this case, no transactions are done and the max profit = 0.\n\n" +
            "Constraints:\n" +
            "• 1 <= prices.length <= 10^5\n" +
            "• 0 <= prices[i] <= 10^4");

        problem.setAcceptanceRate(52.3);
        problem.addTag("Arrays");
        problem.addTag("Dynamic Programming");
        problem.addCompany("Amazon");
        problem.addCompany("Microsoft");
        problem.addCompany("Facebook");
        problem.setFrequency(0.85);

        // Test cases
        problem.addTestCase(new DSAProblem.TestCase(
            "[7,1,5,3,6,4]",
            "5",
            "Buy at 1, sell at 6",
            true
        ));

        // Solution
        DSAProblem.Solution solution = new DSAProblem.Solution();
        solution.setLanguage("Java");
        solution.setCode("class Solution {\n" +
            "    public int maxProfit(int[] prices) {\n" +
            "        int minPrice = Integer.MAX_VALUE;\n" +
            "        int maxProfit = 0;\n" +
            "        \n" +
            "        for (int price : prices) {\n" +
            "            if (price < minPrice) {\n" +
            "                minPrice = price;\n" +
            "            } else if (price - minPrice > maxProfit) {\n" +
            "                maxProfit = price - minPrice;\n" +
            "            }\n" +
            "        }\n" +
            "        \n" +
            "        return maxProfit;\n" +
            "    }\n" +
            "}");
        solution.setTimeComplexity("O(n)");
        solution.setSpaceComplexity("O(1)");
        problem.addSolution(solution);

        return problem;
    }

    private DSAProblem createMaxSubarrayProblem() {
        DSAProblem problem = new DSAProblem("max-subarray", "Maximum Subarray (Kadane's Algorithm)", "Medium", "arrays");
        problem.setDescription("Given an integer array nums, find the contiguous subarray (containing at least one number) which has the largest sum and return its sum.\n\n" +
            "Example 1:\n" +
            "Input: nums = [-2,1,-3,4,-1,2,1,-5,4]\n" +
            "Output: 6\n" +
            "Explanation: [4,-1,2,1] has the largest sum = 6.\n\n" +
            "Example 2:\n" +
            "Input: nums = [1]\n" +
            "Output: 1\n\n" +
            "Example 3:\n" +
            "Input: nums = [5,4,-1,7,8]\n" +
            "Output: 23\n\n" +
            "Constraints:\n" +
            "• 1 <= nums.length <= 10^5\n" +
            "• -10^4 <= nums[i] <= 10^4");

        problem.setAcceptanceRate(48.5);
        problem.addTag("Arrays");
        problem.addTag("Dynamic Programming");
        problem.addTag("Divide and Conquer");
        problem.addCompany("Amazon");
        problem.addCompany("Microsoft");
        problem.addCompany("Google");

        // Test cases
        problem.addTestCase(new DSAProblem.TestCase(
            "[-2,1,-3,4,-1,2,1,-5,4]",
            "6",
            "Kadane's Algorithm",
            true
        ));

        // Solution
        DSAProblem.Solution solution = new DSAProblem.Solution();
        solution.setLanguage("Java");
        solution.setCode("class Solution {\n" +
            "    public int maxSubArray(int[] nums) {\n" +
            "        int maxSum = nums[0];\n" +
            "        int currentSum = nums[0];\n" +
            "        \n" +
            "        for (int i = 1; i < nums.length; i++) {\n" +
            "            currentSum = Math.max(nums[i], currentSum + nums[i]);\n" +
            "            maxSum = Math.max(maxSum, currentSum);\n" +
            "        }\n" +
            "        \n" +
            "        return maxSum;\n" +
            "    }\n" +
            "}");
        solution.setTimeComplexity("O(n)");
        solution.setSpaceComplexity("O(1)");
        problem.addSolution(solution);

        return problem;
    }

    private DSAProblem createContainsDuplicateProblem() {
        DSAProblem problem = new DSAProblem("contains-duplicate", "Contains Duplicate", "Easy", "arrays");
        problem.setDescription("Given an integer array nums, return true if any value appears at least twice in the array, and return false if every element is distinct.\n\n" +
            "Example 1:\n" +
            "Input: nums = [1,2,3,1]\n" +
            "Output: true\n\n" +
            "Example 2:\n" +
            "Input: nums = [1,2,3,4]\n" +
            "Output: false\n\n" +
            "Example 3:\n" +
            "Input: nums = [1,1,1,3,3,4,3,2,4,2]\n" +
            "Output: true\n\n" +
            "Constraints:\n" +
            "• 1 <= nums.length <= 10^5\n" +
            "• -10^9 <= nums[i] <= 10^9");

        problem.setAcceptanceRate(55.8);
        problem.addTag("Arrays");
        problem.addTag("Hash Table");
        problem.addTag("Sorting");
        problem.addCompany("Amazon");
        problem.addCompany("Google");

        // Solution
        DSAProblem.Solution solution = new DSAProblem.Solution();
        solution.setLanguage("Java");
        solution.setCode("class Solution {\n" +
            "    public boolean containsDuplicate(int[] nums) {\n" +
            "        Set<Integer> set = new HashSet<>();\n" +
            "        \n" +
            "        for (int num : nums) {\n" +
            "            if (set.contains(num)) {\n" +
            "                return true;\n" +
            "            }\n" +
            "            set.add(num);\n" +
            "        }\n" +
            "        \n" +
            "        return false;\n" +
            "    }\n" +
            "}");
        solution.setTimeComplexity("O(n)");
        solution.setSpaceComplexity("O(n)");
        problem.addSolution(solution);

        return problem;
    }

    private DSAProblem createProductArrayProblem() {
        DSAProblem problem = new DSAProblem("product-array", "Product of Array Except Self", "Medium", "arrays");
        problem.setDescription("Given an integer array nums, return an array answer such that answer[i] is equal to the product of all the elements of nums except nums[i].\n\n" +
            "The product of any prefix or suffix of nums is guaranteed to fit in a 32-bit integer.\n\n" +
            "You must write an algorithm that runs in O(n) time and without using the division operation.\n\n" +
            "Example 1:\n" +
            "Input: nums = [1,2,3,4]\n" +
            "Output: [24,12,8,6]\n\n" +
            "Example 2:\n" +
            "Input: nums = [-1,1,0,-3,3]\n" +
            "Output: [0,0,9,0,0]\n\n" +
            "Constraints:\n" +
            "• 2 <= nums.length <= 10^5\n" +
            "• -30 <= nums[i] <= 30");

        problem.setAcceptanceRate(62.1);
        problem.addTag("Arrays");
        problem.addTag("Prefix Sum");
        problem.addCompany("Amazon");
        problem.addCompany("Facebook");
        problem.addCompany("Microsoft");

        // Solution
        DSAProblem.Solution solution = new DSAProblem.Solution();
        solution.setLanguage("Java");
        solution.setCode("class Solution {\n" +
            "    public int[] productExceptSelf(int[] nums) {\n" +
            "        int n = nums.length;\n" +
            "        int[] result = new int[n];\n" +
            "        \n" +
            "        // Left products\n" +
            "        result[0] = 1;\n" +
            "        for (int i = 1; i < n; i++) {\n" +
            "            result[i] = result[i-1] * nums[i-1];\n" +
            "        }\n" +
            "        \n" +
            "        // Right products\n" +
            "        int right = 1;\n" +
            "        for (int i = n-1; i >= 0; i--) {\n" +
            "            result[i] *= right;\n" +
            "            right *= nums[i];\n" +
            "        }\n" +
            "        \n" +
            "        return result;\n" +
            "    }\n" +
            "}");
        solution.setTimeComplexity("O(n)");
        solution.setSpaceComplexity("O(1) excluding output array");
        problem.addSolution(solution);

        return problem;
    }

    private DSAProblem createMaxProductSubarrayProblem() {
        DSAProblem problem = new DSAProblem("max-product-subarray", "Maximum Product Subarray", "Medium", "arrays");
        problem.setDescription("Given an integer array nums, find a contiguous non-empty subarray within the array that has the largest product, and return the product.\n\n" +
            "The test cases are generated so that the answer will fit in a 32-bit integer.\n\n" +
            "Example 1:\n" +
            "Input: nums = [2,3,-2,4]\n" +
            "Output: 6\n" +
            "Explanation: [2,3] has the largest product 6.\n\n" +
            "Example 2:\n" +
            "Input: nums = [-2,0,-1]\n" +
            "Output: 0\n" +
            "Explanation: The result cannot be 2, because [-2,-1] is not a subarray.\n\n" +
            "Constraints:\n" +
            "• 1 <= nums.length <= 2 * 10^4\n" +
            "• -10 <= nums[i] <= 10");

        problem.setAcceptanceRate(34.2);
        problem.addTag("Arrays");
        problem.addTag("Dynamic Programming");
        problem.addCompany("Amazon");
        problem.addCompany("LinkedIn");

        // Solution
        DSAProblem.Solution solution = new DSAProblem.Solution();
        solution.setLanguage("Java");
        solution.setCode("class Solution {\n" +
            "    public int maxProduct(int[] nums) {\n" +
            "        int maxProd = nums[0];\n" +
            "        int minProd = nums[0];\n" +
            "        int result = nums[0];\n" +
            "        \n" +
            "        for (int i = 1; i < nums.length; i++) {\n" +
            "            int curr = nums[i];\n" +
            "            int tempMax = Math.max(curr, Math.max(maxProd * curr, minProd * curr));\n" +
            "            minProd = Math.min(curr, Math.min(maxProd * curr, minProd * curr));\n" +
            "            maxProd = tempMax;\n" +
            "            result = Math.max(result, maxProd);\n" +
            "        }\n" +
            "        \n" +
            "        return result;\n" +
            "    }\n" +
            "}");
        solution.setTimeComplexity("O(n)");
        solution.setSpaceComplexity("O(1)");
        problem.addSolution(solution);

        return problem;
    }

    private DSAProblem createFindMinRotatedSortedProblem() {
        DSAProblem problem = new DSAProblem("find-min-rotated-sorted", "Find Minimum in Rotated Sorted Array", "Medium", "arrays");
        problem.setDescription("Suppose an array of length n sorted in ascending order is rotated between 1 and n times. Given the sorted rotated array nums of unique elements, return the minimum element of this array.\n\n" +
            "You must write an algorithm that runs in O(log n) time.\n\n" +
            "Example 1:\n" +
            "Input: nums = [3,4,5,1,2]\n" +
            "Output: 1\n" +
            "Explanation: The original array was [1,2,3,4,5] rotated 3 times.\n\n" +
            "Example 2:\n" +
            "Input: nums = [4,5,6,7,0,1,2]\n" +
            "Output: 0\n" +
            "Explanation: The original array was [0,1,2,4,5,6,7] and it was rotated 4 times.\n\n" +
            "Constraints:\n" +
            "• n == nums.length\n" +
            "• 1 <= n <= 5000\n" +
            "• -5000 <= nums[i] <= 5000");

        problem.setAcceptanceRate(46.8);
        problem.addTag("Arrays");
        problem.addTag("Binary Search");
        problem.addCompany("Facebook");
        problem.addCompany("Amazon");

        // Solution
        DSAProblem.Solution solution = new DSAProblem.Solution();
        solution.setLanguage("Java");
        solution.setCode("class Solution {\n" +
            "    public int findMin(int[] nums) {\n" +
            "        int left = 0;\n" +
            "        int right = nums.length - 1;\n" +
            "        \n" +
            "        while (left < right) {\n" +
            "            int mid = left + (right - left) / 2;\n" +
            "            \n" +
            "            if (nums[mid] > nums[right]) {\n" +
            "                left = mid + 1;\n" +
            "            } else {\n" +
            "                right = mid;\n" +
            "            }\n" +
            "        }\n" +
            "        \n" +
            "        return nums[left];\n" +
            "    }\n" +
            "}");
        solution.setTimeComplexity("O(log n)");
        solution.setSpaceComplexity("O(1)");
        problem.addSolution(solution);

        return problem;
    }

// ===================== LINKED LIST PROBLEMS =====================

    private DSAProblem createReverseListProblem() {
        DSAProblem problem = new DSAProblem("reverse-list", "Reverse Linked List", "Easy", "linkedlists");
        problem.setDescription("Given the head of a singly linked list, reverse the list, and return the reversed list.\n\n" +
            "Example 1:\n" +
            "Input: head = [1,2,3,4,5]\n" +
            "Output: [5,4,3,2,1]\n\n" +
            "Example 2:\n" +
            "Input: head = [1,2]\n" +
            "Output: [2,1]\n\n" +
            "Constraints:\n" +
            "• The number of nodes in the list is the range [0, 5000].\n" +
            "• -5000 <= Node.val <= 5000");

        problem.setAcceptanceRate(68.9);
        problem.addTag("Linked List");
        problem.addTag("Recursion");
        problem.addCompany("Amazon");
        problem.addCompany("Microsoft");
        problem.addCompany("Facebook");

        // Solution (Iterative)
        DSAProblem.Solution solution1 = new DSAProblem.Solution();
        solution1.setLanguage("Java");
        solution1.setCode("/**\n" +
            " * Definition for singly-linked list.\n" +
            " * public class ListNode {\n" +
            " *     int val;\n" +
            " *     ListNode next;\n" +
            " *     ListNode() {}\n" +
            " *     ListNode(int val) { this.val = val; }\n" +
            " *     ListNode(int val, ListNode next) { this.val = val; this.next = next; }\n" +
            " * }\n" +
            " */\n" +
            "class Solution {\n" +
            "    public ListNode reverseList(ListNode head) {\n" +
            "        ListNode prev = null;\n" +
            "        ListNode curr = head;\n" +
            "        \n" +
            "        while (curr != null) {\n" +
            "            ListNode nextTemp = curr.next;\n" +
            "            curr.next = prev;\n" +
            "            prev = curr;\n" +
            "            curr = nextTemp;\n" +
            "        }\n" +
            "        \n" +
            "        return prev;\n" +
            "    }\n" +
            "}");
        solution1.setTimeComplexity("O(n)");
        solution1.setSpaceComplexity("O(1)");
        problem.addSolution(solution1);

        return problem;
    }

    private DSAProblem createDetectCycleProblem() {
        DSAProblem problem = new DSAProblem("detect-cycle", "Linked List Cycle", "Easy", "linkedlists");
        problem.setDescription("Given head, the head of a linked list, determine if the linked list has a cycle in it.\n\n" +
            "There is a cycle in a linked list if there is some node in the list that can be reached again by continuously following the next pointer.\n\n" +
            "Return true if there is a cycle in the linked list. Otherwise, return false.\n\n" +
            "Example 1:\n" +
            "Input: head = [3,2,0,-4], pos = 1\n" +
            "Output: true\n" +
            "Explanation: There is a cycle in the linked list, where the tail connects to the 1st node (0-indexed).\n\n" +
            "Constraints:\n" +
            "• The number of the nodes in the list is in the range [0, 10^4].\n" +
            "• -10^5 <= Node.val <= 10^5");

        problem.setAcceptanceRate(45.2);
        problem.addTag("Linked List");
        problem.addTag("Two Pointers");
        problem.addTag("Hash Table");
        problem.addCompany("Amazon");
        problem.addCompany("Microsoft");

        // Solution (Floyd's Cycle Detection)
        DSAProblem.Solution solution = new DSAProblem.Solution();
        solution.setLanguage("Java");
        solution.setCode("public class Solution {\n" +
            "    public boolean hasCycle(ListNode head) {\n" +
            "        if (head == null) return false;\n" +
            "        \n" +
            "        ListNode slow = head;\n" +
            "        ListNode fast = head;\n" +
            "        \n" +
            "        while (fast != null && fast.next != null) {\n" +
            "            slow = slow.next;\n" +
            "            fast = fast.next.next;\n" +
            "            \n" +
            "            if (slow == fast) {\n" +
            "                return true;\n" +
            "            }\n" +
            "        }\n" +
            "        \n" +
            "        return false;\n" +
            "    }\n" +
            "}");
        solution.setTimeComplexity("O(n)");
        solution.setSpaceComplexity("O(1)");
        problem.addSolution(solution);

        return problem;
    }

    private DSAProblem createMergeTwoSortedListsProblem() {
        DSAProblem problem = new DSAProblem("merge-two-sorted-lists", "Merge Two Sorted Lists", "Easy", "linkedlists");
        problem.setDescription("You are given the heads of two sorted linked lists list1 and list2.\n\n" +
            "Merge the two lists in a one sorted list. The list should be made by splicing together the nodes of the first two lists.\n\n" +
            "Return the head of the merged linked list.\n\n" +
            "Example 1:\n" +
            "Input: list1 = [1,2,4], list2 = [1,3,4]\n" +
            "Output: [1,1,2,3,4,4]\n\n" +
            "Constraints:\n" +
            "• The number of nodes in both lists is in the range [0, 50].\n" +
            "• -100 <= Node.val <= 100");

        problem.setAcceptanceRate(55.6);
        problem.addTag("Linked List");
        problem.addTag("Recursion");
        problem.addCompany("Amazon");
        problem.addCompany("Microsoft");
        problem.addCompany("Apple");

        // Solution
        DSAProblem.Solution solution = new DSAProblem.Solution();
        solution.setLanguage("Java");
        solution.setCode("class Solution {\n" +
            "    public ListNode mergeTwoLists(ListNode list1, ListNode list2) {\n" +
            "        ListNode dummy = new ListNode(0);\n" +
            "        ListNode current = dummy;\n" +
            "        \n" +
            "        while (list1 != null && list2 != null) {\n" +
            "            if (list1.val < list2.val) {\n" +
            "                current.next = list1;\n" +
            "                list1 = list1.next;\n" +
            "            } else {\n" +
            "                current.next = list2;\n" +
            "                list2 = list2.next;\n" +
            "            }\n" +
            "            current = current.next;\n" +
            "        }\n" +
            "        \n" +
            "        if (list1 != null) {\n" +
            "            current.next = list1;\n" +
            "        } else {\n" +
            "            current.next = list2;\n" +
            "        }\n" +
            "        \n" +
            "        return dummy.next;\n" +
            "    }\n" +
            "}");
        solution.setTimeComplexity("O(n + m)");
        solution.setSpaceComplexity("O(1)");
        problem.addSolution(solution);

        return problem;
    }

// ===================== TREE PROBLEMS =====================

    private DSAProblem createMaxDepthProblem() {
        DSAProblem problem = new DSAProblem("max-depth", "Maximum Depth of Binary Tree", "Easy", "trees");
        problem.setDescription("Given the root of a binary tree, return its maximum depth.\n\n" +
            "A binary tree's maximum depth is the number of nodes along the longest path from the root node down to the farthest leaf node.\n\n" +
            "Example 1:\n" +
            "Input: root = [3,9,20,null,null,15,7]\n" +
            "Output: 3\n\n" +
            "Example 2:\n" +
            "Input: root = [1,null,2]\n" +
            "Output: 2\n\n" +
            "Constraints:\n" +
            "• The number of nodes in the tree is in the range [0, 10^4].\n" +
            "• -100 <= Node.val <= 100");

        problem.setAcceptanceRate(70.5);
        problem.addTag("Tree");
        problem.addTag("Depth-First Search");
        problem.addTag("Breadth-First Search");
        problem.addCompany("Amazon");
        problem.addCompany("Google");

        // Solution (Recursive)
        DSAProblem.Solution solution = new DSAProblem.Solution();
        solution.setLanguage("Java");
        solution.setCode("/**\n" +
            " * Definition for a binary tree node.\n" +
            " * public class TreeNode {\n" +
            " *     int val;\n" +
            " *     TreeNode left;\n" +
            " *     TreeNode right;\n" +
            " *     TreeNode() {}\n" +
            " *     TreeNode(int val) { this.val = val; }\n" +
            " *     TreeNode(int val, TreeNode left, TreeNode right) {\n" +
            " *         this.val = val;\n" +
            " *         this.left = left;\n" +
            " *         this.right = right;\n" +
            " *     }\n" +
            " * }\n" +
            " */\n" +
            "class Solution {\n" +
            "    public int maxDepth(TreeNode root) {\n" +
            "        if (root == null) {\n" +
            "            return 0;\n" +
            "        }\n" +
            "        \n" +
            "        int leftDepth = maxDepth(root.left);\n" +
            "        int rightDepth = maxDepth(root.right);\n" +
            "        \n" +
            "        return Math.max(leftDepth, rightDepth) + 1;\n" +
            "    }\n" +
            "}");
        solution.setTimeComplexity("O(n)");
        solution.setSpaceComplexity("O(h) where h is height");
        problem.addSolution(solution);

        return problem;
    }

    private DSAProblem createValidateBSTProblem() {
        DSAProblem problem = new DSAProblem("validate-bst", "Validate Binary Search Tree", "Medium", "trees");
        problem.setDescription("Given the root of a binary tree, determine if it is a valid binary search tree (BST).\n\n" +
            "A valid BST is defined as:\n" +
            "• The left subtree of a node contains only nodes with keys less than the node's key.\n" +
            "• The right subtree of a node contains only nodes with keys greater than the node's key.\n" +
            "• Both the left and right subtrees must also be binary search trees.\n\n" +
            "Example 1:\n" +
            "Input: root = [2,1,3]\n" +
            "Output: true\n\n" +
            "Example 2:\n" +
            "Input: root = [5,1,4,null,null,3,6]\n" +
            "Output: false\n" +
            "Explanation: The root node's value is 5 but its right child's value is 4.\n\n" +
            "Constraints:\n" +
            "• The number of nodes in the tree is in the range [1, 10^4].\n" +
            "• -2^31 <= Node.val <= 2^31 - 1");

        problem.setAcceptanceRate(30.8);
        problem.addTag("Tree");
        problem.addTag("Depth-First Search");
        problem.addTag("Binary Search Tree");
        problem.addCompany("Amazon");
        problem.addCompany("Microsoft");
        problem.addCompany("Facebook");

        // Solution
        DSAProblem.Solution solution = new DSAProblem.Solution();
        solution.setLanguage("Java");
        solution.setCode("class Solution {\n" +
            "    public boolean isValidBST(TreeNode root) {\n" +
            "        return validate(root, null, null);\n" +
            "    }\n" +
            "    \n" +
            "    private boolean validate(TreeNode node, Integer low, Integer high) {\n" +
            "        if (node == null) return true;\n" +
            "        \n" +
            "        if ((low != null && node.val <= low) || (high != null && node.val >= high)) {\n" +
            "            return false;\n" +
            "        }\n" +
            "        \n" +
            "        return validate(node.left, low, node.val) && validate(node.right, node.val, high);\n" +
            "    }\n" +
            "}");
        solution.setTimeComplexity("O(n)");
        solution.setSpaceComplexity("O(n)");
        problem.addSolution(solution);

        return problem;
    }

// ===================== MORE PROBLEMS =====================

    private DSAProblem createSearchRotatedSortedProblem() {
        DSAProblem problem = new DSAProblem("search-rotated-sorted", "Search in Rotated Sorted Array", "Medium", "arrays");
        problem.setDescription("There is an integer array nums sorted in ascending order (with distinct values).\n\n" +
            "Prior to being passed to your function, nums is possibly rotated at an unknown pivot index k (1 <= k < nums.length).\n\n" +
            "Given the array nums after the possible rotation and an integer target, return the index of target if it is in nums, or -1 if it is not in nums.\n\n" +
            "You must write an algorithm with O(log n) runtime complexity.\n\n" +
            "Example 1:\n" +
            "Input: nums = [4,5,6,7,0,1,2], target = 0\n" +
            "Output: 4\n\n" +
            "Constraints:\n" +
            "• 1 <= nums.length <= 5000\n" +
            "• -10^4 <= nums[i] <= 10^4");

        problem.setAcceptanceRate(37.6);
        problem.addTag("Arrays");
        problem.addTag("Binary Search");
        problem.addCompany("Amazon");
        problem.addCompany("Microsoft");

        // Solution
        DSAProblem.Solution solution = new DSAProblem.Solution();
        solution.setLanguage("Java");
        solution.setCode("class Solution {\n" +
            "    public int search(int[] nums, int target) {\n" +
            "        int left = 0;\n" +
            "        int right = nums.length - 1;\n" +
            "        \n" +
            "        while (left <= right) {\n" +
            "            int mid = left + (right - left) / 2;\n" +
            "            \n" +
            "            if (nums[mid] == target) {\n" +
            "                return mid;\n" +
            "            }\n" +
            "            \n" +
            "            // Left half is sorted\n" +
            "            if (nums[left] <= nums[mid]) {\n" +
            "                if (nums[left] <= target && target < nums[mid]) {\n" +
            "                    right = mid - 1;\n" +
            "                } else {\n" +
            "                    left = mid + 1;\n" +
            "                }\n" +
            "            } \n" +
            "            // Right half is sorted\n" +
            "            else {\n" +
            "                if (nums[mid] < target && target <= nums[right]) {\n" +
            "                    left = mid + 1;\n" +
            "                } else {\n" +
            "                    right = mid - 1;\n" +
            "                }\n" +
            "            }\n" +
            "        }\n" +
            "        \n" +
            "        return -1;\n" +
            "    }\n" +
            "}");
        solution.setTimeComplexity("O(log n)");
        solution.setSpaceComplexity("O(1)");
        problem.addSolution(solution);

        return problem;
    }

    private DSAProblem createThreeSumProblem() {
        DSAProblem problem = new DSAProblem("3sum", "3Sum", "Medium", "arrays");
        problem.setDescription("Given an integer array nums, return all the triplets [nums[i], nums[j], nums[k]] such that i != j, i != k, and j != k, and nums[i] + nums[j] + nums[k] == 0.\n\n" +
            "Notice that the solution set must not contain duplicate triplets.\n\n" +
            "Example 1:\n" +
            "Input: nums = [-1,0,1,2,-1,-4]\n" +
            "Output: [[-1,-1,2],[-1,0,1]]\n\n" +
            "Constraints:\n" +
            "• 0 <= nums.length <= 3000\n" +
            "• -10^5 <= nums[i] <= 10^5");

        problem.setAcceptanceRate(29.2);
        problem.addTag("Arrays");
        problem.addTag("Two Pointers");
        problem.addTag("Sorting");
        problem.addCompany("Amazon");
        problem.addCompany("Facebook");
        problem.addCompany("Google");

        // Solution
        DSAProblem.Solution solution = new DSAProblem.Solution();
        solution.setLanguage("Java");
        solution.setCode("class Solution {\n" +
            "    public List<List<Integer>> threeSum(int[] nums) {\n" +
            "        List<List<Integer>> result = new ArrayList<>();\n" +
            "        Arrays.sort(nums);\n" +
            "        \n" +
            "        for (int i = 0; i < nums.length - 2; i++) {\n" +
            "            if (i > 0 && nums[i] == nums[i-1]) continue;\n" +
            "            \n" +
            "            int left = i + 1;\n" +
            "            int right = nums.length - 1;\n" +
            "            \n" +
            "            while (left < right) {\n" +
            "                int sum = nums[i] + nums[left] + nums[right];\n" +
            "                \n" +
            "                if (sum == 0) {\n" +
            "                    result.add(Arrays.asList(nums[i], nums[left], nums[right]));\n" +
            "                    left++;\n" +
            "                    right--;\n" +
            "                    \n" +
            "                    while (left < right && nums[left] == nums[left-1]) left++;\n" +
            "                    while (left < right && nums[right] == nums[right+1]) right--;\n" +
            "                } else if (sum < 0) {\n" +
            "                    left++;\n" +
            "                } else {\n" +
            "                    right--;\n" +
            "                }\n" +
            "            }\n" +
            "        }\n" +
            "        \n" +
            "        return result;\n" +
            "    }\n" +
            "}");
        solution.setTimeComplexity("O(n²)");
        solution.setSpaceComplexity("O(1)");
        problem.addSolution(solution);

        return problem;
    }

// ===================== QUICK FILLER FOR OTHER PROBLEMS =====================

    private DSAProblem createContainerMostWaterProblem() {
        DSAProblem problem = new DSAProblem("container-most-water", "Container With Most Water", "Medium", "arrays");
        problem.setDescription("Given n non-negative integers representing height map, find two lines that together with the x-axis form a container that holds the most water.");
        problem.setAcceptanceRate(53.4);
        problem.addTag("Arrays");
        problem.addTag("Two Pointers");
        return problem;
    }

    private DSAProblem createNextPermutationProblem() {
        DSAProblem problem = new DSAProblem("next-permutation", "Next Permutation", "Medium", "arrays");
        problem.setDescription("Implement next permutation, which rearranges numbers into the lexicographically next greater permutation.");
        problem.setAcceptanceRate(35.6);
        problem.addTag("Arrays");
        problem.addTag("Two Pointers");
        return problem;
    }

    private DSAProblem createMergeIntervalsProblem() {
        DSAProblem problem = new DSAProblem("merge-intervals", "Merge Intervals", "Medium", "arrays");
        problem.setDescription("Given an array of intervals where intervals[i] = [starti, endi], merge all overlapping intervals.");
        problem.setAcceptanceRate(42.8);
        problem.addTag("Arrays");
        problem.addTag("Sorting");
        return problem;
    }

// Add similar quick implementations for remaining problems...

    // For now, just return basic problems
    private DSAProblem createPlaceholderProblem(String name, String difficulty, String topic) {
        DSAProblem problem = new DSAProblem(name.toLowerCase().replace(" ", "-"), name, difficulty, topic);
        problem.setDescription("This is a placeholder for " + name + " problem. Full description will be added.");
        problem.setAcceptanceRate(50.0);
        problem.addTag(topic);
        return problem;
    }
    // Example: Create Two Sum Problem
    private DSAProblem createTwoSumProblem() {
        DSAProblem problem = new DSAProblem("two-sum", "Two Sum", "Easy", "arrays");
        problem.setDescription("Given an array of integers nums and an integer target, " +
            "return indices of the two numbers such that they add up to target.\n\n" +
            "You may assume that each input would have exactly one solution, " +
            "and you may not use the same element twice.\n\n" +
            "You can return the answer in any order.\n\n" +
            "Example 1:\n" +
            "Input: nums = [2,7,11,15], target = 9\n" +
            "Output: [0,1]\n" +
            "Explanation: Because nums[0] + nums[1] == 9, we return [0, 1].\n\n" +
            "Example 2:\n" +
            "Input: nums = [3,2,4], target = 6\n" +
            "Output: [1,2]\n\n" +
            "Example 3:\n" +
            "Input: nums = [3,3], target = 6\n" +
            "Output: [0,1]\n\n" +
            "Constraints:\n" +
            "• 2 <= nums.length <= 10^4\n" +
            "• -10^9 <= nums[i] <= 10^9\n" +
            "• -10^9 <= target <= 10^9\n" +
            "• Only one valid answer exists.");

        problem.setAcceptanceRate(45.7);
        problem.addTag("Arrays");
        problem.addTag("Hash Table");
        problem.addCompany("Google");
        problem.addCompany("Amazon");
        problem.addCompany("Facebook");
        problem.addCompany("Microsoft");
        problem.addCompany("Apple");
        problem.setFrequency(0.95);
        problem.setTimeLimit(2000);
        problem.setSpaceLimit(64);

        // Add test cases
        problem.addTestCase(new DSAProblem.TestCase(
            "nums = [2,7,11,15], target = 9",
            "[0,1]",
            "2 + 7 = 9",
            true
        ));
        problem.addTestCase(new DSAProblem.TestCase(
            "nums = [3,2,4], target = 6",
            "[1,2]",
            "2 + 4 = 6",
            true
        ));
        problem.addTestCase(new DSAProblem.TestCase(
            "nums = [3,3], target = 6",
            "[0,1]",
            "3 + 3 = 6",
            false
        ));

        // Add solution
        DSAProblem.Solution solution = new DSAProblem.Solution();
        solution.setLanguage("Java");
        solution.setCode(getTwoSumJavaSolution());
        solution.setTimeComplexity("O(n)");
        solution.setSpaceComplexity("O(n)");
        solution.setExplanation("Use a HashMap to store numbers and their indices. " +
            "For each number, check if complement exists in map.");
        solution.setOptimal(true);
        problem.addSolution(solution);

        return problem;
    }

    private String getTwoSumJavaSolution() {
        return "// Optimal Solution: O(n) time, O(n) space\n" +
            "import java.util.*;\n\n" +
            "class Solution {\n" +
            "    public int[] twoSum(int[] nums, int target) {\n" +
            "        Map<Integer, Integer> map = new HashMap<>();\n" +
            "        \n" +
            "        for (int i = 0; i < nums.length; i++) {\n" +
            "            int complement = target - nums[i];\n" +
            "            \n" +
            "            if (map.containsKey(complement)) {\n" +
            "                return new int[]{map.get(complement), i};\n" +
            "            }\n" +
            "            \n" +
            "            map.put(nums[i], i);\n" +
            "        }\n" +
            "        \n" +
            "        return new int[]{}; // No solution found\n" +
            "    }\n" +
            "}\n\n" +
            "// Alternative: Brute Force - O(n²) time, O(1) space\n" +
            "/*\n" +
            "class Solution {\n" +
            "    public int[] twoSum(int[] nums, int target) {\n" +
            "        for (int i = 0; i < nums.length; i++) {\n" +
            "            for (int j = i + 1; j < nums.length; j++) {\n" +
            "                if (nums[i] + nums[j] == target) {\n" +
            "                    return new int[]{i, j};\n" +
            "                }\n" +
            "            }\n" +
            "        }\n" +
            "        return new int[]{};\n" +
            "    }\n" +
            "}\n" +
            "*/";
    }
    private String createTestHarness(String code, String language) {
        if (testCases.isEmpty() || !language.equals("java")) return null;

        StringBuilder testCode = new StringBuilder();

        testCode.append("import java.util.*;\n");
        testCode.append("import java.util.Arrays;\n\n");
        testCode.append("public class TestRunner {\n");
        testCode.append("    public static void main(String[] args) {\n");
        testCode.append("        Solution solution = new Solution();\n");
        testCode.append("        int passed = 0;\n");
        testCode.append("        int total = ").append(Math.min(testCases.size(), 3)).append(";\n\n");

        // Add sample test cases
        String[] testInputs = {
            "new int[]{2, 7, 11, 15}, 9",
            "new int[]{3, 2, 4}, 6",
            "new int[]{3, 3}, 6"
        };

        String[] expectedOutputs = {
            "new int[]{0, 1}",
            "new int[]{1, 2}",
            "new int[]{0, 1}"
        };

        for (int i = 0; i < Math.min(3, testInputs.length); i++) {
            testCode.append("        // Test Case ").append(i + 1).append("\n");
            testCode.append("        try {\n");
            testCode.append("            int[] result = solution.twoSum(").append(testInputs[i]).append(");\n");
            testCode.append("            int[] expected = ").append(expectedOutputs[i]).append(";\n");
            testCode.append("            if (Arrays.equals(result, expected)) {\n");
            testCode.append("                System.out.println(\"Test ").append(i + 1).append(": PASSED\");\n");
            testCode.append("                passed++;\n");
            testCode.append("            } else {\n");
            testCode.append("                System.out.print(\"Test ").append(i + 1).append(": FAILED - Expected [\");\n");
            testCode.append("                for (int j = 0; j < expected.length; j++) {\n");
            testCode.append("                    System.out.print(expected[j]);\n");
            testCode.append("                    if (j < expected.length - 1) System.out.print(\", \");\n");
            testCode.append("                }\n");
            testCode.append("                System.out.print(\"], Got [\");\n");
            testCode.append("                for (int j = 0; j < result.length; j++) {\n");
            testCode.append("                    System.out.print(result[j]);\n");
            testCode.append("                    if (j < result.length - 1) System.out.print(\", \");\n");
            testCode.append("                }\n");
            testCode.append("                System.out.println(\"]\");\n");
            testCode.append("            }\n");
            testCode.append("        } catch (Exception e) {\n");
            testCode.append("            System.out.println(\"Test ").append(i + 1).append(": ERROR - \" + e.getMessage());\n");
            testCode.append("        }\n");
        }

        testCode.append("\n");
        testCode.append("        System.out.println(\"\\nResults: \" + passed + \"/\" + total + \" tests passed\");\n");
        testCode.append("        if (passed == total) {\n");
        testCode.append("            System.out.println(\"✅ All tests passed!\");\n");
        testCode.append("        } else {\n");
        testCode.append("            System.out.println(\"❌ Some tests failed\");\n");
        testCode.append("        }\n");
        testCode.append("    }\n");
        testCode.append("}");

        return testCode.toString();
    }
    // Create other Striver problems similarly...
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("DSA Problem Solver");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }



    private void setupLanguageSpinner() {
        String[] languages = {"Java", "Python", "C++", "JavaScript"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, languages);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerLanguage.setAdapter(adapter);

        spinnerLanguage.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedLang = parent.getItemAtPosition(position).toString().toLowerCase();
                currentLanguage = selectedLang;
                updateMethodSignature();
                loadStarterCode();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupTabLayout() {
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                switch (tab.getPosition()) {
                    case 0: // Problem
                        layoutProblem.setVisibility(View.VISIBLE);
                        layoutCode.setVisibility(View.GONE);
                        layoutOutput.setVisibility(View.GONE);
                        break;
                    case 1: // Code
                        layoutProblem.setVisibility(View.GONE);
                        layoutCode.setVisibility(View.VISIBLE);
                        layoutOutput.setVisibility(View.GONE);
                        break;
                    case 2: // Output
                        layoutProblem.setVisibility(View.GONE);
                        layoutCode.setVisibility(View.GONE);
                        layoutOutput.setVisibility(View.VISIBLE);
                        break;
                }
            }

            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }



    private void createSampleProblem() {
        problem = new DSAProblem("two-sum", "Two Sum", "Easy", "arrays");
        problem.setDescription("Given an array of integers nums and an integer target, " +
            "return indices of the two numbers such that they add up to target.\n\n" +
            "You may assume that each input would have exactly one solution, " +
            "and you may not use the same element twice.\n\n" +
            "Return the answer in any order.\n\n" +
            "Example 1:\nInput: nums = [2,7,11,15], target = 9\nOutput: [0,1]\n\n" +
            "Example 2:\nInput: nums = [3,2,4], target = 6\nOutput: [1,2]\n\n" +
            "Constraints:\n• 2 <= nums.length <= 10^4\n• -10^9 <= nums[i] <= 10^9\n• -10^9 <= target <= 10^9");

        // Add sample test cases
        testCases.add(new DSAProblem.TestCase("[2,7,11,15], 9", "[0,1]", "2 + 7 = 9", true));
        testCases.add(new DSAProblem.TestCase("[3,2,4], 6", "[1,2]", "2 + 4 = 6", true));
        testCases.add(new DSAProblem.TestCase("[3,3], 6", "[0,1]", "3 + 3 = 6", true));
        testCases.add(new DSAProblem.TestCase("[1,2,3,4,5], 10", "[]", "No solution", false));
    }


    private void updateMethodSignature() {
        LanguageConfig config = languageConfigs.get(currentLanguage);
        if (config != null) {
            tvMethodSignature.setText(config.methodSignature);
        }
    }

    private void loadStarterCode() {
        LanguageConfig config = languageConfigs.get(currentLanguage);
        if (config != null) {
            codeEditor.setText(config.starterCode);
            currentCode = config.starterCode;
        }
    }

    private void loadTestCases() {
        if (problem != null && problem.getTestCases() != null) {
            testCases.clear();
            testCases.addAll(problem.getTestCases());
        }
    }


    private void runCode() {
        if (currentCode.trim().isEmpty()) {
            Toast.makeText(this, "Please write some code first", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        tvOutput.setText("Compiling and running code...\n");
        layoutTestResults.setVisibility(View.GONE);

        // Switch to output tab
        TabLayout.Tab tab = tabLayout.getTabAt(2);
        if (tab != null) tab.select();

        executorService.execute(() -> {
            try {
                String result = executeThroughPiston(currentCode, currentLanguage);

                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    tvOutput.setText(result);

                    // If execution was successful, run test cases
                    if (result.contains("✅ Execution successful")) {
                        runTestCasesAnalysis();
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    tvOutput.setText("Error executing code: " + e.getMessage());
                });
            }
        });
    }
    private void setupLanguageConfigs() {
        // Java configuration with proper imports
        languageConfigs.put("java", new LanguageConfig(
            "public int[] twoSum(int[] nums, int target)",
            "import java.util.*;\n\n" +
                "class Solution {\n\n" +
                "    public static void main(String[] args) {\n" +
                "        Solution sol = new Solution();\n\n" +
                "        System.out.println(\"=== Testing Two Sum Solution ===\");\n\n" +
                "        int[] nums1 = {2, 7, 11, 15};\n" +
                "        int[] result1 = sol.twoSum(nums1, 9);\n" +
                "        System.out.println(\"Test 1 Result: \" + Arrays.toString(result1));\n\n" +
                "        int[] nums2 = {3, 2, 4};\n" +
                "        int[] result2 = sol.twoSum(nums2, 6);\n" +
                "        System.out.println(\"Test 2 Result: \" + Arrays.toString(result2));\n\n" +
                "        int[] nums3 = {3, 3};\n" +
                "        int[] result3 = sol.twoSum(nums3, 6);\n" +
                "        System.out.println(\"Test 3 Result: \" + Arrays.toString(result3));\n" +
                "    }\n\n" +
                "    public int[] twoSum(int[] nums, int target) {\n" +
                "        Map<Integer, Integer> map = new HashMap<>();\n" +
                "        for (int i = 0; i < nums.length; i++) {\n" +
                "            int complement = target - nums[i];\n" +
                "            if (map.containsKey(complement)) {\n" +
                "                return new int[]{map.get(complement), i};\n" +
                "            }\n" +
                "            map.put(nums[i], i);\n" +
                "        }\n" +
                "        return new int[]{-1, -1};\n" +
                "    }\n" +
                "}\n",
            "Solution.java",
            "java"
        ));


        // Python configuration
        languageConfigs.put("python", new LanguageConfig(
            "def twoSum(self, nums: List[int], target: int) -> List[int]:",
            "from typing import List\n\n" +
                "class Solution:\n" +
                "    def twoSum(self, nums: List[int], target: int) -> List[int]:\n" +
                "        hashmap = {}\n" +
                "        for i, num in enumerate(nums):\n" +
                "            complement = target - num\n" +
                "            if complement in hashmap:\n" +
                "                return [hashmap[complement], i]\n" +
                "            hashmap[num] = i\n" +
                "        return [-1, -1]",
            "solution.py",
            "python"
        ));

        // C++ configuration
        languageConfigs.put("cpp", new LanguageConfig(
            "vector<int> twoSum(vector<int>& nums, int target)",
            "#include <vector>\n" +
                "#include <unordered_map>\n" +
                "using namespace std;\n\n" +
                "class Solution {\n" +
                "public:\n" +
                "    vector<int> twoSum(vector<int>& nums, int target) {\n" +
                "        unordered_map<int, int> map;\n" +
                "        for (int i = 0; i < nums.size(); i++) {\n" +
                "            int complement = target - nums[i];\n" +
                "            if (map.find(complement) != map.end()) {\n" +
                "                return {map[complement], i};\n" +
                "            }\n" +
                "            map[nums[i]] = i;\n" +
                "        }\n" +
                "        return {-1, -1};\n" +
                "    }\n" +
                "};",
            "solution.cpp",
            "cpp"
        ));
    }



    private void runTestCasesAnalysis() {
        testResults.clear();

        // Mock test execution for demo
        for (int i = 0; i < Math.min(testCases.size(), 3); i++) {
            DSAProblem.TestCase tc = testCases.get(i);

            // Simulate test execution
            boolean passed = Math.random() > 0.3; // 70% chance of passing
            String actual = passed ? tc.getExpectedOutput() : "[0, 0]";

            testResults.add(new TestCaseResult(
                tc.getInput(),
                tc.getExpectedOutput(),
                actual,
                passed,
                passed ? null : "Wrong answer"
            ));
        }

        displayTestResults();
    }



    private void displayTestResults() {
        StringBuilder results = new StringBuilder();
        results.append("\n=== TEST RESULTS ===\n\n");

        int passed = 0;
        for (int i = 0; i < testResults.size(); i++) {
            TestCaseResult result = testResults.get(i);

            if (result.passed) {
                results.append("✅ Test ").append(i + 1).append(": PASSED\n");
                passed++;
            } else {
                results.append("❌ Test ").append(i + 1).append(": FAILED\n");
            }

            results.append("   Input: ").append(result.input).append("\n");
            results.append("   Expected: ").append(result.expected).append("\n");
            results.append("   Got: ").append(result.actual).append("\n");

            if (result.error != null) {
                results.append("   Error: ").append(result.error).append("\n");
            }

            results.append("\n");
        }

        results.append("Summary: ").append(passed).append("/").append(testResults.size()).append(" tests passed\n");

        if (passed == testResults.size()) {
            results.append("\n🎉 All tests passed! Ready to submit.\n");
        } else {
            results.append("\n⚠ Some tests failed. Fix your code and try again.\n");
        }

        tvTestResults.setText(results.toString());
        layoutTestResults.setVisibility(View.VISIBLE);

        // Append to main output
        tvOutput.append("\n" + results.toString());
    }

    private void submitCode() {
        if (currentCode.trim().isEmpty()) {
            Toast.makeText(this, "Please write some code first", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        tvOutput.setText("Submitting solution...\nRunning all test cases...");

        executorService.execute(() -> {
            try {
                // Simulate submission with all test cases
                Thread.sleep(3000);

                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);

                    // Calculate results
                    int totalTests = testCases.size();
                    int passedTests = (int) (totalTests * 0.8); // 80% passing for demo

                    StringBuilder result = new StringBuilder();
                    result.append("=== SUBMISSION RESULT ===\n\n");

                    if (passedTests == totalTests) {
                        result.append("🎉 ACCEPTED!\n\n");
                        result.append("All ").append(totalTests).append(" test cases passed!\n\n");
                        result.append("Runtime: 2 ms (Beats 95%)\n");
                        result.append("Memory: 42.1 MB (Beats 88%)\n\n");
                        result.append("✅ Congratulations! Problem solved.\n");

                        updateUserProgress(true);

                    } else {
                        result.append("❌ WRONG ANSWER\n\n");
                        result.append(passedTests).append("/").append(totalTests).append(" test cases passed\n\n");
                        result.append("Failed Test Case:\n");
                        result.append("Input: [0,4,3,0], target = 0\n");
                        result.append("Expected: [0,3]\n");
                        result.append("Your Output: []\n\n");
                        result.append("Hint: Handle edge cases with zero target\n");

                        updateUserProgress(false);
                    }

                    tvOutput.setText(result.toString());
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    tvOutput.setText("Submission failed: " + e.getMessage());
                });
            }
        });
    }

    private void showSolutions() {
        androidx.appcompat.app.AlertDialog.Builder builder =
            new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Solutions for " + problem.getTitle());

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_dsa_solutions, null);
        TabLayout solutionsTabLayout = dialogView.findViewById(R.id.solutionsTabLayout);
        FrameLayout solutionsFrameLayout = dialogView.findViewById(R.id.solutionsFrameLayout);
        Button btnCopySolution = dialogView.findViewById(R.id.btnCopySolution);
        Button btnTrySolution = dialogView.findViewById(R.id.btnTrySolution);

        // Setup solution tabs
        setupSolutionTabs(solutionsTabLayout, solutionsFrameLayout);

        btnCopySolution.setOnClickListener(v -> {
            String selectedLang = getSelectedSolutionLanguage(solutionsTabLayout);
            String solutionCode = getSolutionForLanguage(selectedLang);

            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Solution Code", solutionCode);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Solution copied to clipboard", Toast.LENGTH_SHORT).show();
        });

        btnTrySolution.setOnClickListener(v -> {
            String selectedLang = getSelectedSolutionLanguage(solutionsTabLayout);
            String solutionCode = getSolutionForLanguage(selectedLang);

            // Set the solution in editor
            currentLanguage = selectedLang.toLowerCase();
            spinnerLanguage.setSelection(getLanguageIndex(currentLanguage));
            codeEditor.setText(solutionCode);
            currentCode = solutionCode;

            Toast.makeText(this, "Solution loaded in editor", Toast.LENGTH_SHORT).show();
        });

        builder.setView(dialogView);
        builder.setNegativeButton("Close", null);
        builder.show();
    }

    private void setupSolutionTabs(TabLayout tabLayout, FrameLayout frameLayout) {
        String[] languages = {"Java", "Python", "C++"};

        for (String lang : languages) {
            tabLayout.addTab(tabLayout.newTab().setText(lang));
        }

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                String language = tab.getText().toString().toLowerCase();
                showSolutionInView(language, frameLayout);
            }

            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        // Show first solution by default
        showSolutionInView("java", frameLayout);
    }

    private void showSolutionInView(String language, FrameLayout frameLayout) {
        TextView textView = new TextView(this);
        textView.setText(getSolutionForLanguage(language));
        textView.setTextSize(12);
        textView.setTypeface(android.graphics.Typeface.MONOSPACE);
        textView.setPadding(16, 16, 16, 16);
        textView.setTextIsSelectable(true);

        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(textView);

        frameLayout.removeAllViews();
        frameLayout.addView(scrollView);
    }

    private String getSelectedSolutionLanguage(TabLayout tabLayout) {
        TabLayout.Tab tab = tabLayout.getTabAt(tabLayout.getSelectedTabPosition());
        return tab != null ? tab.getText().toString().toLowerCase() : "java";
    }

    private int getLanguageIndex(String language) {
        String[] languages = {"Java", "Python", "C++", "JavaScript"};
        for (int i = 0; i < languages.length; i++) {
            if (languages[i].equalsIgnoreCase(language)) {
                return i;
            }
        }
        return 0;
    }

    private String getSolutionForLanguage(String language) {
        switch (language) {
            case "java":
                return "// Optimal Solution - O(n) time, O(n) space\n" +
                    "class Solution {\n" +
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
                    "}\n\n" +
                    "// Alternative: Brute Force - O(n²) time, O(1) space\n" +
                    "/*\n" +
                    "class Solution {\n" +
                    "    public int[] twoSum(int[] nums, int target) {\n" +
                    "        for (int i = 0; i < nums.length; i++) {\n" +
                    "            for (int j = i + 1; j < nums.length; j++) {\n" +
                    "                if (nums[i] + nums[j] == target) {\n" +
                    "                    return new int[]{i, j};\n" +
                    "                }\n" +
                    "            }\n" +
                    "        }\n" +
                    "        return new int[]{};\n" +
                    "    }\n" +
                    "}\n" +
                    "*/";

            case "python":
                return "# Optimal Solution - O(n) time, O(n) space\n" +
                    "class Solution:\n" +
                    "    def twoSum(self, nums: List[int], target: int) -> List[int]:\n" +
                    "        hashmap = {}\n" +
                    "        for i, num in enumerate(nums):\n" +
                    "            complement = target - num\n" +
                    "            if complement in hashmap:\n" +
                    "                return [hashmap[complement], i]\n" +
                    "            hashmap[num] = i\n" +
                    "        return []\n\n" +
                    "# Alternative: Brute Force - O(n²) time, O(1) space\n" +
                    "'''\n" +
                    "class Solution:\n" +
                    "    def twoSum(self, nums, target):\n" +
                    "        for i in range(len(nums)):\n" +
                    "            for j in range(i + 1, len(nums)):\n" +
                    "                if nums[i] + nums[j] == target:\n" +
                    "                    return [i, j]\n" +
                    "        return []\n" +
                    "'''";

            case "cpp":
                return "// Optimal Solution - O(n) time, O(n) space\n" +
                    "class Solution {\n" +
                    "public:\n" +
                    "    vector<int> twoSum(vector<int>& nums, int target) {\n" +
                    "        unordered_map<int, int> map;\n" +
                    "        for (int i = 0; i < nums.size(); i++) {\n" +
                    "            int complement = target - nums[i];\n" +
                    "            if (map.find(complement) != map.end()) {\n" +
                    "                return {map[complement], i};\n" +
                    "            }\n" +
                    "            map[nums[i]] = i;\n" +
                    "        }\n" +
                    "        return {};\n" +
                    "    }\n" +
                    "};\n\n" +
                    "// Alternative: Brute Force - O(n²) time, O(1) space\n" +
                    "/*\n" +
                    "class Solution {\n" +
                    "public:\n" +
                    "    vector<int> twoSum(vector<int>& nums, int target) {\n" +
                    "        for (int i = 0; i < nums.size(); i++) {\n" +
                    "            for (int j = i + 1; j < nums.size(); j++) {\n" +
                    "                if (nums[i] + nums[j] == target) {\n" +
                    "                    return {i, j};\n" +
                    "                }\n" +
                    "            }\n" +
                    "        }\n" +
                    "        return {};\n" +
                    "    }\n" +
                    "};\n" +
                    "*/";

            default:
                return "// Solution for " + language + " will be shown here";
        }
    }

    private void resetCode() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Reset Code")
            .setMessage("Reset to starter code? Your changes will be lost.")
            .setPositiveButton("Reset", (dialog, which) -> {
                loadStarterCode();
                Toast.makeText(this, "Code reset", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void showTestCases() {
        androidx.appcompat.app.AlertDialog.Builder builder =
            new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Test Cases");

        ScrollView scrollView = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(16, 16, 16, 16);

        for (int i = 0; i < testCases.size(); i++) {
            DSAProblem.TestCase tc = testCases.get(i);

            TextView tvTestCase = new TextView(this);
            tvTestCase.setText("Test Case " + (i + 1) + ":\n" +
                "Input: " + tc.getInput() + "\n" +
                "Expected: " + tc.getExpectedOutput() + "\n" +
                (tc.getExplanation() != null ? "Explanation: " + tc.getExplanation() + "\n" : "") +
                (tc.isSample() ? "(Sample)" : "(Hidden)"));
            tvTestCase.setTextSize(12);
            tvTestCase.setPadding(0, 8, 0, 16);

            if (tc.isSample()) {
                tvTestCase.setTextColor(getColor(R.color.text_primary));
            } else {
                tvTestCase.setTextColor(getColor(R.color.text_secondary));
            }

            layout.addView(tvTestCase);
        }

        scrollView.addView(layout);
        builder.setView(scrollView);
        builder.setPositiveButton("OK", null);
        builder.show();
    }

    private void updateUserProgress(boolean success) {
        FirebaseUser user = auth.getCurrentUser();
        if (user != null && problemId != null) {
            Map<String, Object> submission = new HashMap<>();
            submission.put("problemId", problemId);
            submission.put("solved", success);
            submission.put("timestamp", new Date());
            submission.put("language", currentLanguage);
            submission.put("code", currentCode);

            db.collection("users").document(user.getUid())
                .collection("dsa_submissions")
                .document(problemId + "_" + System.currentTimeMillis())
                .set(submission)
                .addOnSuccessListener(aVoid -> {
                    if (success) {
                        Toast.makeText(this,
                            "✅ Solution submitted! Progress saved.",
                            Toast.LENGTH_SHORT).show();
                    }
                });
        }
    }

    private String getLanguageVersion(String language) {
        switch (language) {
            case "java": return "15.0.2";
            case "python": return "3.10.0";
            case "cpp": return "10.2.0";
            case "javascript": return "18.15.0";
            default: return "latest";
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dsa_compiler, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_hint) {
            showHint();
            return true;
        } else if (id == R.id.menu_discussion) {
            openDiscussion();
            return true;
        } else if (id == R.id.menu_explanation) {
            showExplanation();
            return true;
        } else if (id == R.id.menu_stats) {
            showStats();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void showHint() {
        String hint = "Hint: Use a hash map to store numbers you've seen. " +
            "For each number, check if (target - number) exists in the map.";

        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Problem Hint")
            .setMessage(hint)
            .setPositiveButton("OK", null)
            .show();
    }

    private void openDiscussion() {
        Toast.makeText(this, "Discussion forum coming soon!", Toast.LENGTH_SHORT).show();
    }

    private void showExplanation() {
        String explanation = "Problem: Two Sum\n\n" +
            "Optimal Solution (O(n) time, O(n) space):\n" +
            "1. Create a hash map to store numbers and their indices\n" +
            "2. Iterate through the array\n" +
            "3. For each number, calculate complement = target - number\n" +
            "4. If complement exists in map, return [map[complement], current_index]\n" +
            "5. Otherwise, add number to map with its index\n\n" +
            "Example: nums = [2,7,11,15], target = 9\n" +
            "• i=0: complement=7, not in map → map={2:0}\n" +
            "• i=1: complement=2, found in map → return [0,1]";

        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Solution Explanation")
            .setMessage(explanation)
            .setPositiveButton("OK", null)
            .show();
    }

    private void showStats() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return;

        db.collection("users").document(user.getUid())
            .collection("dsa_submissions")
            .whereEqualTo("problemId", problemId)
            .get()
            .addOnSuccessListener(querySnapshot -> {
                int totalAttempts = querySnapshot.size();
                int successfulAttempts = 0;

                for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                    Boolean solved = doc.getBoolean("solved");
                    if (solved != null && solved) {
                        successfulAttempts++;
                    }
                }

                String stats = "Your Stats for this problem:\n\n" +
                    "Total Attempts: " + totalAttempts + "\n" +
                    "Successful: " + successfulAttempts + "\n" +
                    "Success Rate: " + (totalAttempts > 0 ?
                    String.format("%.1f%%", (successfulAttempts * 100.0 / totalAttempts)) : "0%");

                new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Problem Statistics")
                    .setMessage(stats)
                    .setPositiveButton("OK", null)
                    .show();
            });
    }
    private String wrapCodeForExecution(String code, String language) {
        switch (language) {
            case "java":
                // Ensure we have a valid Java class structure
                String imports = "";
                if (!code.contains("import java.util")) {
                    imports = "import java.util.*;\n\n";
                }

                // Check if code already has Solution class
                if (!code.contains("class Solution")) {
                    code = imports + "class Solution {\n" + code + "\n}";
                } else if (!imports.isEmpty()) {
                    // Add imports at the beginning
                    code = imports + code;
                }

                // Add Main class with test execution
                return code + "\n\n" +
                    "public class Main {\n" +
                    "    public static void main(String[] args) {\n" +
                    "        Solution solution = new Solution();\n" +
                    "        // Test with sample input\n" +
                    "        int[] nums = {2, 7, 11, 15};\n" +
                    "        int target = 9;\n" +
                    "        \n" +
                    "        try {\n" +
                    "            int[] result = solution.twoSum(nums, target);\n" +
                    "            System.out.print(\"Result: [\");\n" +
                    "            for (int i = 0; i < result.length; i++) {\n" +
                    "                System.out.print(result[i]);\n" +
                    "                if (i < result.length - 1) System.out.print(\", \");\n" +
                    "            }\n" +
                    "            System.out.println(\"]\");\n" +
                    "        } catch (Exception e) {\n" +
                    "            System.out.println(\"Error: \" + e.getMessage());\n" +
                    "            e.printStackTrace();\n" +
                    "        }\n" +
                    "    }\n" +
                    "}";

            case "python":
                return code + "\n\n" +
                    "if __name__ == \"__main__\":\n" +
                    "    sol = Solution()\n" +
                    "    nums = [2, 7, 11, 15]\n" +
                    "    target = 9\n" +
                    "    try:\n" +
                    "        result = sol.twoSum(nums, target)\n" +
                    "        print(f\"Result: {result}\")\n" +
                    "    except Exception as e:\n" +
                    "        print(f\"Error: {e}\")";

            case "cpp":
                return "#include <iostream>\n" +
                    "#include <vector>\n" +
                    "#include <unordered_map>\n" +
                    "using namespace std;\n\n" +
                    code + "\n\n" +
                    "int main() {\n" +
                    "    Solution sol;\n" +
                    "    vector<int> nums = {2, 7, 11, 15};\n" +
                    "    int target = 9;\n" +
                    "    try {\n" +
                    "        vector<int> result = sol.twoSum(nums, target);\n" +
                    "        cout << \"Result: [\";\n" +
                    "        for (size_t i = 0; i < result.size(); i++) {\n" +
                    "            cout << result[i];\n" +
                    "            if (i < result.size() - 1) cout << \", \";\n" +
                    "        }\n" +
                    "        cout << \"]\" << endl;\n" +
                    "    } catch (exception& e) {\n" +
                    "        cout << \"Error: \" << e.what() << endl;\n" +
                    "    }\n" +
                    "    return 0;\n" +
                    "}";

            default:
                return code;
        }
    }
    private String executeThroughPiston(String code, String language) throws Exception {
        LanguageConfig config = languageConfigs.get(language);
        if (config == null) {
            throw new Exception("Unsupported language: " + language);
        }

        // Create the request body for Piston API
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("language", config.compilerLanguage);
        requestBody.put("version", getLanguageVersion(config.compilerLanguage));

        // Wrap code with proper structure for execution
        String wrappedCode = wrapCodeForExecution(code, language);

        // Create files array
        List<Map<String, String>> files = new ArrayList<>();
        Map<String, String> file = new HashMap<>();
        file.put("name", config.fileName);
        file.put("content", wrappedCode);
        files.add(file);

        requestBody.put("files", files);
// Check if Java code has main method
        if (language.equals("java") && !code.contains("public static void main")) {
            // For Java without main method, wrap it in a Main class
            file.put("name", "Main.java");
            file.put("content", createCompleteJavaProgram(code));
        } else {
            file.put("name", config.fileName);
            file.put("content", wrapCodeForExecution(code, language));
        }

        files.add(file);
        requestBody.put("files", files);
        // Use Retrofit client (you have this in your PistonApi interface)
        try {
            PistonApi api = PistonClient.getClient().create(PistonApi.class);
            retrofit2.Response<Map<String, Object>> response = api.executeCode(requestBody).execute();

            if (response.isSuccessful() && response.body() != null) {
                Map<String, Object> result = response.body();
                return parsePistonResponse(result);
            } else {
                throw new Exception("API request failed: " + response.code());
            }
        } catch (Exception e) {
            throw new Exception("Execution failed: " + e.getMessage());
        }
    }
    private String createCompleteJavaProgram(String solutionCode) {
        // Extract just the Solution class if present
        String solutionClass = "";
        if (solutionCode.contains("class Solution")) {
            // Extract the Solution class
            int start = solutionCode.indexOf("class Solution");
            int end = solutionCode.lastIndexOf('}') + 1;
            solutionClass = solutionCode.substring(start, end);
        } else {
            solutionClass = "class Solution {\n" +
                "    public int[] twoSum(int[] nums, int target) {\n" +
                "        // Your solution here\n" +
                "        return new int[]{-1, -1};\n" +
                "    }\n" +
                "}";
        }

        return "import java.util.*;\n\n" +
            solutionClass + "\n\n" +
            "public class Main {\n" +
            "    public static void main(String[] args) {\n" +
            "        Solution sol = new Solution();\n" +
            "        \n" +
            "        // Test the solution\n" +
            "        int[] nums = {2, 7, 11, 15};\n" +
            "        int target = 9;\n" +
            "        \n" +
            "        try {\n" +
            "            int[] result = sol.twoSum(nums, target);\n" +
            "            System.out.println(\"Result: \" + Arrays.toString(result));\n" +
            "        } catch (Exception e) {\n" +
            "            System.out.println(\"Error: \" + e.getMessage());\n" +
            "            e.printStackTrace();\n" +
            "        }\n" +
            "    }\n" +
            "}";
    }


    private String extractJavaSolutionClass(String solutionCode) {
        // Find the Solution class definition
        String[] lines = solutionCode.split("\n");
        StringBuilder cleanCode = new StringBuilder();
        boolean inSolutionClass = false;
        int braceCount = 0;

        for (String line : lines) {
            String trimmed = line.trim();

            // Skip comments
            if (trimmed.startsWith("//") || trimmed.startsWith("/*") || trimmed.startsWith("*")) {
                continue;
            }

            // Start capturing when we find class Solution
            if (trimmed.startsWith("class Solution")) {
                inSolutionClass = true;
            }

            if (inSolutionClass) {
                cleanCode.append(line).append("\n");

                // Count braces to know when class ends
                for (char c : line.toCharArray()) {
                    if (c == '{') braceCount++;
                    if (c == '}') braceCount--;
                }

                // Stop when we've closed all braces (end of class)
                if (braceCount == 0 && inSolutionClass && line.contains("}")) {
                    break;
                }
            }
        }

        String result = cleanCode.toString().trim();

        // Ensure it ends properly
        if (!result.endsWith("}")) {
            result += "\n}";
        }

        return result;
    }
    private String parsePistonResponse(Map<String, Object> response) {
        try {
            StringBuilder output = new StringBuilder();

            // Piston API returns a "run" object
            if (response.containsKey("run")) {
                Map<String, Object> run = (Map<String, Object>) response.get("run");

                output.append("=== EXECUTION RESULT ===\n\n");

                if (run.containsKey("stdout") && run.get("stdout") != null) {
                    String stdout = run.get("stdout").toString();
                    if (!stdout.trim().isEmpty()) {
                        output.append("Output:\n").append(stdout).append("\n\n");
                    }
                }

                if (run.containsKey("stderr") && run.get("stderr") != null) {
                    String stderr = run.get("stderr").toString();
                    if (!stderr.trim().isEmpty()) {
                        output.append("Errors:\n").append(stderr).append("\n\n");
                    }
                }

                if (run.containsKey("code")) {
                    int exitCode = ((Number) run.get("code")).intValue();
                    output.append("Exit Code: ").append(exitCode).append("\n\n");

                    if (exitCode == 0) {
                        output.append("✅ Execution successful!\n");
                    } else {
                        output.append("❌ Execution failed!\n");
                    }
                }
            }

            return output.toString();
        } catch (Exception e) {
            return "Error parsing response: " + e.getMessage();
        }
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
}
